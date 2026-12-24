package com.twinstech.ecom.controller;

import com.twinstech.ecom.entity.Brand;
import com.twinstech.ecom.exception.GlobalException;
import com.twinstech.ecom.repository.BrandRepository;
import com.twinstech.ecom.service.impl.BrandServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BrandControllerTest {
    private BrandRepository repository;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        repository = mock(BrandRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(new BrandController(new BrandServiceImpl(repository)))
                .setControllerAdvice(new GlobalException()).build();
    }

    @Test
    void managesBrands() throws Exception {
        when(repository.saveAndFlush(any(Brand.class))).thenAnswer(invocation -> {
            Brand brand = invocation.getArgument(0);
            ReflectionTestUtils.setField(brand, "id", 1);
            when(repository.findById(1)).thenReturn(Optional.of(brand));
            when(repository.findAll(Sort.by("name"))).thenReturn(List.of(brand));
            return brand;
        });

        mvc.perform(post("/api/brands").contentType(APPLICATION_JSON).content("{\"name\":\" Acer \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status_code").value(201))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Acer"));
        mvc.perform(get("/api/brands")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Acer"));
        mvc.perform(put("/api/brands/1").contentType(APPLICATION_JSON).content("{\"name\":\"Dell\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Dell"));
        mvc.perform(get("/api/brands/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Dell"));
        mvc.perform(delete("/api/brands/1")).andExpect(status().isOk());
        verify(repository).delete(any(Brand.class));
    }

    @Test
    void rejectsInvalidNamesAndMissingBrands() throws Exception {
        for (String name : List.of(" ", "a".repeat(101))) {
            mvc.perform(post("/api/brands").contentType(APPLICATION_JSON).content("{\"name\":\"" + name + "\"}"))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(repository);
        mvc.perform(get("/api/brands/1")).andExpect(status().isNotFound());
    }

    @Test
    void reportsConflictsForDuplicateNamesAndReferencedBrands() throws Exception {
        when(repository.saveAndFlush(any(Brand.class))).thenThrow(new DataIntegrityViolationException("duplicate"));
        mvc.perform(post("/api/brands").contentType(APPLICATION_JSON).content("{\"name\":\"Dell\"}"))
                .andExpect(status().isConflict());

        when(repository.findById(1)).thenReturn(Optional.of(new Brand()));
        when(repository.isInUse(1)).thenReturn(true);
        mvc.perform(delete("/api/brands/1")).andExpect(status().isConflict());
        verify(repository, never()).delete(any(Brand.class));
    }
}
