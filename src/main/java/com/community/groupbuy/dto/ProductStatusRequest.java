package com.community.groupbuy.dto;

import com.community.groupbuy.domain.ProductStatus;

public class ProductStatusRequest {
    private ProductStatus status;

    public ProductStatus getStatus() {
        return status;
    }

    public void setStatus(ProductStatus status) {
        this.status = status;
    }
}
