package com.deliciastuty.backend.application.adapters.out.specs;

import com.deliciastuty.backend.application.adapters.out.ProductEntity;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public class ProductSpecs {
    private ProductSpecs() {}

    public static Specification<ProductEntity> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return null;
            }

            // cb.lower transforma o bgl do banco em minuscula, e name.toLower transforma a busca em minuscula tbm
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<ProductEntity> valueGreaterThanOrEqualTo(BigDecimal minValue) {
        return (root, query, db) -> {
            if (minValue == null) {
                return null;
            }

            return db.greaterThanOrEqualTo(root.get("value"), minValue);
        };
    }

    public static Specification<ProductEntity> valueLessThanOrEqualTo(BigDecimal maxValue) {
        return (root, query, cb) -> {
            if(maxValue == null) {
                return null;
            }

            return cb.lessThanOrEqualTo(root.get("value"), maxValue);
        };
    }

    public static Specification<ProductEntity> hasType(ProductType type) {
        return (root, query, cb) -> {
            if (type == null) {
                return null;
            }

            return cb.equal(root.get("type"), type);
        };
    }

    public static Specification<ProductEntity> isActive() {
        return (root, query, cb) ->  cb.equal(root.get("active"), true);
    }
}
