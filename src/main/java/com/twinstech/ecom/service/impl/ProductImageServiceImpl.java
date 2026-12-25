package com.twinstech.ecom.service.impl;

import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.dto.response.ImageTicket;
import com.twinstech.ecom.dto.response.ProductImageResponse;
import com.twinstech.ecom.repository.ProductImageRepository;
import com.twinstech.ecom.service.ProductImageService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductImageServiceImpl implements ProductImageService {
    private static final Map<String, String> TYPES = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");

    private final ProductImageRepository repository;
    private final S3Client s3;
    private final S3Presigner signer;
    private final String bucket;
    private final String domain;

    public ProductImageServiceImpl(ProductImageRepository repository, S3Client s3, S3Presigner signer,
                         @Value("${spring.aws.s3.bucket-name}") String bucket,
                         @Value("${spring.aws.cloudfront.base-url}") String domain) {
        this.repository = repository;
        this.s3 = s3;
        this.signer = signer;
        this.bucket = bucket;
        this.domain = domain;
    }

    @Override
    @Transactional
    public List<ImageTicket> presignImages(long productId, List<ImageUpload> uploads) {
        return uploads.stream()
                .map(upload -> presign(productId, upload))
                .toList();
    }

    @Override
    public ImageTicket presign(long productId, ImageUpload upload) {
        return signUpload("products/" + productId + "/", upload);
    }

    @Override
    public List<ImageTicket> presignStockItemImages(Integer stockItemId, List<ImageUpload> uploads) {
        String prefix = STOCK_ITEM_IMAGE_FOLDER + stockItemId + "/";
        List<ImageTicket> tickets = new ArrayList<>();
        for (ImageUpload upload : uploads) {
            tickets.add(signUpload(prefix, upload));
        }
        return tickets;
    }

    private ImageTicket signUpload(String prefix, ImageUpload upload) {
        String extension = TYPES.get(upload.contentType());
        if (extension == null) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        checkDomain();
        UUID id = UUID.randomUUID();
        String key = prefix + id + "." + extension;
        var put = PutObjectRequest.builder().bucket(bucket).key(key)
                .contentType(upload.contentType()).contentLength(upload.bytes()).ifNoneMatch("*").build();
        var signed = signer.presignPutObject(r -> r.signatureDuration(Duration.ofMinutes(5))
                .putObjectRequest(put));
        return new ImageTicket(id, signed.url().toString(), key);
    }

    @Override
    public ProductImageResponse confirm(long productId, UUID id) {
        checkDomain();
        var stored = repository.find(productId, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try {
            var head = s3.headObject(r -> r.bucket(bucket).key(stored.key()));
            if (head.contentLength() != stored.size() || !stored.type().equals(head.contentType())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        } catch (S3Exception ex) {
            if (ex.statusCode() == 404) throw new ResponseStatusException(HttpStatus.CONFLICT);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cannot verify upload", ex);
        }
        repository.confirm(id);
        return image(id, stored.key());
    }

    @Override
    public List<ProductImageResponse> list(long productId) {
        checkDomain();
        return repository.findConfirmed(productId).stream()
                .map(row -> image(row.id(), row.key())).toList();
    }

    private ProductImageResponse image(UUID id, String key) {
        return new ProductImageResponse(id, "https://" + domain + "/" + key);
    }

    private void checkDomain() {
        if (!domain.matches("[a-zA-Z0-9.-]+")) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
