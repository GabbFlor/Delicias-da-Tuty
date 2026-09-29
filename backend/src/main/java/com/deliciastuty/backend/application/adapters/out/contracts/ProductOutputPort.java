package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.Product;

import java.util.Optional;

public interface ProductOutputPort {
    Product save (Product product);

    Optional<Product> findOneById(String id);
}
