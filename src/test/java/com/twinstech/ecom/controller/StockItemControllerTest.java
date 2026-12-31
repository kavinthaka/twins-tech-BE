package com.twinstech.ecom.controller;

import com.jayway.jsonpath.JsonPath;
import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.exception.GlobalException;
import com.twinstech.ecom.service.BrandService;
import com.twinstech.ecom.service.CategoryService;
import com.twinstech.ecom.service.ProductImageService;
import com.twinstech.ecom.service.StockItemService;
import com.twinstech.ecom.service.impl.ProductImageServiceImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class StockItemControllerTest {
    private static final String PATH = "/api/stock-items";
    @Autowired private StockItemService service;
    @Autowired private ProductImageService imageService;
    @Autowired private CategoryService categories;
    @Autowired private BrandService brands;
    @Autowired private EntityManager em;
    private MockMvc mvc;
    private String body;
    private final String sku = UUID.randomUUID().toString();
    private Integer categoryId;
    private Integer brandId;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new StockItemController(service, imageService))
                .setControllerAdvice(new GlobalException()).build();
        categoryId = categories.create(new CategoryRequest(null, sku, sku, null, null)).id();
        brandId = brands.create(new BrandRequest(sku)).id();
        body = """
                {"sku":"%s","name":"Laptop","categoryId":%d,"brandId":%d,"price":125.50,
                 "specifications":{"ram":16}}
                """.formatted(sku, categoryId, brandId);
    }

    @Test
    void savesImagesInTheStockItemFolder() throws Exception {
        String created = mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.imageKeys").isEmpty())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(created, "$.data.id");
        String imagesPath = PATH + "/" + id + "/images";
        String folder = "stock-items/" + id + "/";

        AwsBasicCredentials credentials = AwsBasicCredentials.create("test", "test");
        try (S3Presigner signer = S3Presigner.builder()
                .region(Region.AP_SOUTHEAST_2)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build()) {
            ProductImageService images = new ProductImageServiceImpl(null, null, signer, "test-bucket", "cdn.example.com");
            MockMvc localMvc = MockMvcBuilders.standaloneSetup(new StockItemController(service, images))
                    .setControllerAdvice(new GlobalException()).build();
            String uploads = """
                    [{"contentType":"image/png","bytes":123},{"contentType":"image/jpeg","bytes":456}]
                    """;
            String result = localMvc.perform(post(imagesPath + "/presign/batch")
                            .contentType(APPLICATION_JSON).content(uploads))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].imageKey").value(startsWith(folder)))
                    .andExpect(jsonPath("$.data[0].imageKey").value(endsWith(".png")))
                    .andExpect(jsonPath("$.data[1].imageKey").value(endsWith(".jpg")))
                    .andReturn().getResponse().getContentAsString();
            String firstKey = JsonPath.read(result, "$.data[0].imageKey");
            String secondKey = JsonPath.read(result, "$.data[1].imageKey");
            String request = """
                    {"imageKeys":["%s","%s"]}
                    """.formatted(firstKey, secondKey);
            mvc.perform(put(imagesPath).contentType(APPLICATION_JSON).content(request))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.imageKeys[0]").value(firstKey))
                    .andExpect(jsonPath("$.data.imageKeys[1]").value(secondKey));

            localMvc.perform(post(PATH + "/2147483647/images/presign/batch")
                            .contentType(APPLICATION_JSON).content(uploads))
                    .andExpect(status().isNotFound());
        }

        mvc.perform(put(imagesPath).contentType(APPLICATION_JSON).content("""
                {"imageKeys":["stock-items/other/cover.png"]}
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidImageBatches() throws Exception {
        String path = PATH + "/1/images/presign/batch";
        mvc.perform(post(path).contentType(APPLICATION_JSON).content("[]"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(path).contentType(APPLICATION_JSON).content("""
                [{"contentType":"image/png","bytes":0}]
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void pagesStockItemsInSkuOrderWhenNamesMatch() throws Exception {
        String secondItem = body.replace(sku, sku + "-2");
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(secondItem)).andExpect(status().isCreated());
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body)).andExpect(status().isCreated());

        String categoryPath = PATH + "?categoryId=" + categoryId + "&size=1";
        mvc.perform(get(categoryPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].sku").value(sku));
        mvc.perform(get(categoryPath + "&page=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sku").value(sku + "-2"));
        mvc.perform(get(categoryPath + "&page=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(PATH).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    void rejectsInvalidPagination() throws Exception {
        mvc.perform(get(PATH).param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get(PATH).param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get(PATH).param("size", "101")).andExpect(status().isBadRequest());
    }

    @Test
    void filtersByCategoryAndExcludesDeletedItems() throws Exception {
        String result = mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(result, "$.data.id");
        String otherName = sku + "-other";
        Integer otherId = categories.create(new CategoryRequest(null, otherName, otherName, null, null)).id();

        mvc.perform(get(PATH).param("categoryId", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(id))
                .andExpect(jsonPath("$.data[0].brandId").value(brandId))
                .andExpect(jsonPath("$.data[0].categoryName").value(sku))
                .andExpect(jsonPath("$.data[0].brandName").value(sku))
                .andExpect(jsonPath("$.data[0].specifications.ram").value(16));
        mvc.perform(get(PATH).param("categoryId", otherId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());

        mvc.perform(delete(PATH + "/" + id)).andExpect(status().isOk());
        mvc.perform(get(PATH).param("categoryId", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void managesStockItems() throws Exception {
        String result = mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.itemCondition").value("NEW"))
                .andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.qty").value(0))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(result, "$.data.id");
        String path = PATH + "/" + id;
        em.clear();
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.brandId").value(brandId))
                .andExpect(jsonPath("$.data.categoryId").value(categoryId))
                .andExpect(jsonPath("$.data.categoryName").value(sku))
                .andExpect(jsonPath("$.data.brandName").value(sku))
                .andExpect(jsonPath("$.data.specifications.ram").value(16));

        String update = """
                {"sku":"%s","name":"Laptop","categoryId":%d,"price":100,"qty":3,
                 "itemCondition":"USED","version":0,"active":false}
                """.formatted(sku, categoryId);
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.brandId").doesNotExist())
                .andExpect(jsonPath("$.data.qty").value(3))
                .andExpect(jsonPath("$.data.version").value(1));
        em.clear();
        mvc.perform(get(PATH).param("categoryId", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(id))
                .andExpect(jsonPath("$.data[0].categoryName").value(sku))
                .andExpect(jsonPath("$.data[0].brandName").doesNotExist());
        mvc.perform(get(PATH)).andExpect(jsonPath("$.data[*].id", hasItem(id)));
        mvc.perform(delete(path)).andExpect(status().isOk());
        em.clear();
        mvc.perform(get(path)).andExpect(status().isNotFound());
        mvc.perform(get(PATH)).andExpect(jsonPath("$.data[*].id", not(hasItem(id))));
    }

    @Test
    void rejectsDuplicateSku() throws Exception {
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    @Test
    void rejectsStaleVersion() throws Exception {
        String result = mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(result, "$.data.id");
        String staleUpdate = """
                {"sku":"%s","name":"Laptop","categoryId":%d,"price":125.50,
                 "version":9}
                """.formatted(sku, categoryId);
        mvc.perform(put(PATH + "/" + id).contentType(APPLICATION_JSON).content(staleUpdate))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidPrices() throws Exception {
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body.replace("125.50", "-1")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDeletedBrand() throws Exception {
        brands.delete(brandId);
        em.flush();
        em.clear();
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDeletedCategory() throws Exception {
        categories.delete(categoryId);
        em.flush();
        em.clear();
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body)).andExpect(status().isNotFound());
    }
}
