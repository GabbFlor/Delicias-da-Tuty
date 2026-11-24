package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.ProductEntity;
import com.deliciastuty.backend.application.domain.objects.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public Product toDomain(ProductEntity entity) {
        if(entity == null) {
            return null;
        }

        Product product = new Product();
        product.setId(entity.getId());
        product.setName(entity.getName());
        product.setValue(entity.getValue());
        product.setType(entity.getType());
        product.setAmount(entity.getAmount());
        product.setDescription(entity.getDescription());
        product.setActive(entity.getActive());
        product.setImageUrl(entity.getImageUrl());
        product.setCreatedAt(entity.getCreatedAt());
        product.setUpdatedAt(entity.getUpdatedAt());

        return product;
    }

    public ProductEntity toEntity(Product product) {
        if(product == null) {
            return null;
        }

        ProductEntity entity = new ProductEntity();
        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setValue(product.getValue());
        entity.setType(product.getType());
        entity.setAmount(product.getAmount());
        entity.setDescription(product.getDescription());
        entity.setActive(product.getActive());
        entity.setImageUrl(product.getImageUrl());
        entity.setCreatedAt(product.getCreatedAt());
        entity.setUpdatedAt(product.getUpdatedAt());

        return entity;
    }
}
