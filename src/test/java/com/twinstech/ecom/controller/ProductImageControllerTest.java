package com.twinstech.ecom.controller;

import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.dto.response.ImageTicket;
import com.twinstech.ecom.dto.response.ProductImageResponse;
import com.twinstech.ecom.service.ProductImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductImageControllerTest {
    private ProductImageService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        service = mock(ProductImageService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ProductImageController(service))
                .alwaysExpect(status().isOk())
                .alwaysExpect(jsonPath("$.status_code").value(200))
                .alwaysExpect(jsonPath("$.message_status").value("SUCCESS"))
                .alwaysExpect(jsonPath("$.message").isNotEmpty())
                .build();
    }

    @Test
    void wrapsImageResultsInSuccessResponses() throws Exception {
        var upload = new ImageUpload("image/png", 123);
        var ticket = new ImageTicket(UUID.randomUUID(), "https://example.com/upload", "products/1/image.png");
        var image = new ProductImageResponse(ticket.id(), "https://example.com/image.png");
        when(service.presign(1, upload)).thenReturn(ticket);
        when(service.presignImages(1, List.of(upload))).thenReturn(List.of(ticket));
        when(service.confirm(1, ticket.id())).thenReturn(image);
        when(service.list(1)).thenReturn(List.of(image));

        String path = "/api/products/1/images";
        String body = "{\"contentType\":\"image/png\",\"bytes\":123}";
        mvc.perform(post(path + "/presign").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.data.uploadUrl").value(ticket.uploadUrl()));
        mvc.perform(post(path + "/presign/batch").contentType(MediaType.APPLICATION_JSON).content("[" + body + "]"))
                .andExpect(jsonPath("$.data[0].uploadUrl").value(ticket.uploadUrl()));
        mvc.perform(post(path + "/{id}/confirm", ticket.id()))
                .andExpect(jsonPath("$.data.url").value(image.url()));
        mvc.perform(get(path)).andExpect(jsonPath("$.data[0].url").value(image.url()));
    }
}
