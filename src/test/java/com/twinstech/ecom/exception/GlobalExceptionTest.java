package com.twinstech.ecom.exception;

import com.twinstech.ecom.controller.ProductImageController;
import com.twinstech.ecom.service.ProductImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionTest {
    private static final String PATH = "/api/products/1/images";
    private ProductImageService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        service = mock(ProductImageService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ProductImageController(service))
                .setControllerAdvice(new GlobalException()).build();
    }

    @Test
    void defaultsBusinessErrorsToBadRequest() throws Exception {
        when(service.list(1)).thenThrow(new CommonException("Invalid product"));
        mvc.perform(get(PATH)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status_code").value(400))
                .andExpect(jsonPath("$.message").value("Invalid product"));
    }

    @Test
    void returnsBusinessErrorDetails() throws Exception {
        when(service.list(1)).thenThrow(new CommonException(409, "Image limit reached", Map.of("limit", 5)));
        mvc.perform(get(PATH)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status_code").value(409))
                .andExpect(jsonPath("$.message_status").value("ERROR"))
                .andExpect(jsonPath("$.message").value("Image limit reached"))
                .andExpect(jsonPath("$.data.limit").value(5));
    }

    @Test
    void hidesServerErrorDetails() throws Exception {
        when(service.list(1)).thenThrow(new CommonException(502, "private details", "internal data"));
        mvc.perform(get(PATH)).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("An unexpected error occurred. Please try again later."))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void preservesServiceStatus() throws Exception {
        when(service.list(1)).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));
        mvc.perform(get(PATH)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.status_code").value(409))
                .andExpect(jsonPath("$.message_status").value("ERROR"));
    }

    @Test
    void rejectsInvalidUpload() throws Exception {
        mvc.perform(post(PATH + "/presign").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status_code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void preservesAllowedMethods() throws Exception {
        mvc.perform(delete(PATH)).andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status_code").value(405));
    }

    @Test
    void reportsForbidden() throws Exception {
        when(service.list(1)).thenThrow(new AccessDeniedException("denied"));
        mvc.perform(get(PATH)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message_status").value("FORBIDDEN"));
    }

    @Test
    void hidesInternalDetails() throws Exception {
        when(service.list(1)).thenThrow(new IllegalStateException("private details"));
        mvc.perform(get(PATH)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status_code").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred. Please try again later."));
    }
}
