package com.twinstech.ecom.controller;

import com.jayway.jsonpath.JsonPath;
import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.exception.GlobalException;
import com.twinstech.ecom.service.CategoryService;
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
class CategoryControllerTest {
    private static final String PATH = "/api/categories";
    private final String key = UUID.randomUUID().toString();
    @Autowired private CategoryService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new CategoryController(service))
                .setControllerAdvice(new GlobalException()).build();
    }

    @Test
    void managesCategoriesAndHidesDeletedRows() throws Exception {
        String body = """
                {"name":" %s ","slug":"%s"}
                """.formatted(key, key);
        String result = mvc.perform(post(PATH).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value(key))
                .andExpect(jsonPath("$.data.displayOrder").value(1000))
                .andExpect(jsonPath("$.data.active").value(true))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(result, "$.data.id");
        String path = PATH + "/" + id;
        mvc.perform(put(path).contentType(APPLICATION_JSON).content("""
                {"name":"%s","slug":"new-%s","displayOrder":0,"active":false}
                """.formatted(key, key))).andExpect(status().isOk());
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.slug").value("new-" + key))
                .andExpect(jsonPath("$.data.displayOrder").value(0))
                .andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(get(PATH)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(id)));
        mvc.perform(delete(path)).andExpect(status().isOk());
        mvc.perform(get(PATH)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", not(hasItem(id))));
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    void protectsParentRelationships() throws Exception {
        int root = service.create(new CategoryRequest(null, key, key, null, null)).id();
        int child = service.create(new CategoryRequest(root, key + "a", key + "a", null, null)).id();
        mvc.perform(get(PATH + "/" + child)).andExpect(jsonPath("$.data.parentId").value(root));
        mvc.perform(delete(PATH + "/" + root)).andExpect(status().isConflict());
        mvc.perform(put(PATH + "/" + root).contentType(APPLICATION_JSON).content("""
                {"name":"%s","slug":"%s","parentId":%d}
                """.formatted(key, key, child))).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidInputAndDuplicateSlugs() throws Exception {
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content("""
                {"name":" ","slug":"abc","displayOrder":-1}
                """)).andExpect(status().isBadRequest());
        service.create(new CategoryRequest(null, key, key, null, null));
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content("""
                {"name":"other-%s","slug":"%s"}
                """.formatted(key, key))).andExpect(status().isConflict());
    }

    @Test
    void rejectsNamesThatDifferOnlyByCase() throws Exception {
        service.create(new CategoryRequest(null, "Category-" + key, key, null, null));
        mvc.perform(post(PATH).contentType(APPLICATION_JSON).content("""
                {"name":"CATEGORY-%s","slug":"other-%s"}
                """.formatted(key, key))).andExpect(status().isConflict());
    }
}
