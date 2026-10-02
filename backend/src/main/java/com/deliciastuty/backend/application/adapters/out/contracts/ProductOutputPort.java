package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.objects.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.math.BigDecimal;
import java.util.List;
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
}
