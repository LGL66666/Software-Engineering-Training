package com.community.groupbuy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuy.common.BizException;
import com.community.groupbuy.common.PageResult;
import com.community.groupbuy.domain.ProductStatus;
import com.community.groupbuy.dto.ProductCreateRequest;
import com.community.groupbuy.mapper.ProductMapper;
import com.community.groupbuy.model.Product;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public Product create(ProductCreateRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BizException("Product name is required");
        }
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("Product price must be greater than 0");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new BizException("Product stock must be greater than or equal to 0");
        }

        Product product = new Product(
                null,
                request.getName(),
                request.getPrice(),
                request.getStock(),
                request.getDescription(),
                request.getImageUrl(),
                ProductStatus.ON_SHELF
        );
        productMapper.insert(product);
        return product;
    }

    public PageResult<Product> list(int page, int size) {
        Page<Product> mpPage = new Page<>(page, size);
        productMapper.selectPage(mpPage, Wrappers.<Product>lambdaQuery().orderByDesc(Product::getId));
        return PageResult.from(mpPage);
    }

    public Product getRequired(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException("Product not found");
        }
        return product;
    }

    public synchronized void reduceStock(Long productId, int quantity) {
        Product product = getRequired(productId);
        if (product.getStatus() != ProductStatus.ON_SHELF) {
            throw new BizException("Product is not on shelf");
        }
        if (quantity <= 0) {
            throw new BizException("Quantity must be greater than 0");
        }
        if (product.getStock() < quantity) {
            throw new BizException("Product stock is not enough");
        }
        product.reduceStock(quantity);
        productMapper.updateById(product);
    }

    public synchronized void restoreStock(Long productId, int quantity) {
        Product product = getRequired(productId);
        if (quantity <= 0) {
            throw new BizException("Quantity must be greater than 0");
        }
        product.restoreStock(quantity);
        productMapper.updateById(product);
    }

    public Product updateStatus(Long productId, ProductStatus status) {
        Product product = getRequired(productId);
        product.setStatus(status);
        productMapper.updateById(product);
        return product;
    }
}
