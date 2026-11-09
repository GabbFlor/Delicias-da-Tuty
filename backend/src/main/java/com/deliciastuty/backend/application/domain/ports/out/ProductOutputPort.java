package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.objects.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.math.BigDecimal;
import java.util.Optional;

public interface ProductOutputPort {
    Product save (Product product);

    Optional<Product> findOneById(String id);

    Page<Product> findAll(
            String name,
            BigDecimal minValue,
            BigDecimal maxValue,
            ProductType type,
            Pageable pageable
    );

    void subtractProduct(String product_id, int amount);

    void addProduct(String product_id, int amount);
}
