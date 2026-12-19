package com.twinstech.ecom.controller;

import com.jayway.jsonpath.JsonPath;
import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.exception.GlobalException;
import com.twinstech.ecom.service.BrandService;
import com.twinstech.ecom.service.CategoryService;
import com.twinstech.ecom.service.StockItemService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class StockItemControllerTest {
    private static final String PATH = "/api/stock-items";
    @Autowired private StockItemService service;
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
        mvc = MockMvcBuilders.standaloneSetup(new StockItemController(service))
                .setControllerAdvice(new GlobalException()).build();
        categoryId = categories.create(new CategoryRequest(null, sku, sku, null, null)).id();
        brandId = brands.create(new BrandRequest(sku)).id();
        body = """
                {"sku":"%s","name":"Laptop","categoryId":%d,"brandId":%d,"price":125.50,
                 "imageKeys":["cover.jpg","side.jpg"],"specifications":{"ram":16}}
                """.formatted(sku, categoryId, brandId);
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
                .andExpect(jsonPath("$.data.imageKeys[0]").value("cover.jpg"))
                .andExpect(jsonPath("$.data.specifications.ram").value(16));

        String update = """
                {"sku":"%s","name":"Laptop","categoryId":%d,"price":100,"qty":3,
                 "itemCondition":"USED","imageKeys":["new.jpg"],"version":0,"active":false}
                """.formatted(sku, categoryId);
        mvc.perform(put(path).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.brandId").doesNotExist())
                .andExpect(jsonPath("$.data.qty").value(3))
                .andExpect(jsonPath("$.data.version").value(1));
        em.clear();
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
                 "imageKeys":["cover.jpg"],"version":9}
                """.formatted(sku, categoryId);
        mvc.perform(put(PATH + "/" + id).contentType(APPLICATION_JSON).content(staleUpdate))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidImagesAndPrices() throws Exception {
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body.replace("cover.jpg", " ")))
                .andExpect(status().isBadRequest());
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
