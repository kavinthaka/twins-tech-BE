package com.twinstech.ecom.service;

import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.dto.response.ImageTicket;
import com.twinstech.ecom.dto.response.ProductImageResponse;

import java.util.List;
import java.util.UUID;

public interface ProductImageService {
    String STOCK_ITEM_IMAGE_FOLDER = "stock-items/";

    List<ImageTicket> presignStockItemImages(Integer stockItemId, List<ImageUpload> uploads);
    ImageTicket presign(long productId, ImageUpload upload);
    List<ImageTicket> presignImages(long productId, List<ImageUpload> uploads);
    ProductImageResponse confirm(long productId, UUID id);
    List<ProductImageResponse> list(long productId);
}
