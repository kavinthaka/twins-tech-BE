package com.twinstech.ecom.service.impl;

import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.repository.ProductImageRepository;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductImageServiceImplTest {
    @Test
    void signsDistinctImagesInRequestOrder() {
        try (var signer = S3Presigner.builder().region(Region.AP_SOUTHEAST_2)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
                .build()) {
            var repository = mock(ProductImageRepository.class);
            var images = new ProductImageServiceImpl(repository, null, signer, "test-bucket", "cdn.example.com");
            var tickets = images.presignImages(1, List.of(
                    new ImageUpload("image/png", 123), new ImageUpload("image/jpeg", 456)));
            assertEquals(2, tickets.size());
            var first = tickets.get(0).id();
            var second = tickets.get(1).id();
            assertNotEquals(first, second);
            verify(repository).insert(first, 1L, "products/1/" + first + ".png", "image/png", 123L);
            verify(repository).insert(second, 1L, "products/1/" + second + ".jpg", "image/jpeg", 456L);
        }
    }

    @Test
    void signsBrowserHeadersAndRejectsSvg() {
        try (var signer = S3Presigner.builder().region(Region.AP_SOUTHEAST_2)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
                .build()) {
            var repository = mock(ProductImageRepository.class);
            var images = new ProductImageServiceImpl(repository, null, signer, "test-bucket", "cdn.example.com");
            assertThrows(ResponseStatusException.class,
                    () -> images.presign(1, new ImageUpload("image/svg+xml", 123)));
            var ticket = images.presign(1, new ImageUpload("image/png", 123));
            verify(repository).insert(ticket.id(), 1L, "products/1/" + ticket.id() + ".png", "image/png", 123L);
            String url = URLDecoder.decode(ticket.uploadUrl(), StandardCharsets.UTF_8);
            assertTrue(url.contains("/products/1/" + ticket.id() + ".png"));
            assertTrue(url.contains("X-Amz-Expires=300"));
            assertTrue(url.contains("X-Amz-SignedHeaders=content-length;content-type;host;if-none-match"), url);
        }
    }
}
