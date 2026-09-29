package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.adapters.out.contracts.ProductOutputPort;
import com.deliciastuty.backend.application.adapters.out.mappers.ProductMapper;
import com.deliciastuty.backend.application.domain.objects.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductRepository implements ProductOutputPort {
    private final ProductJpa productJpa;

    private final ProductMapper productMapper;

    @Override
    public Product save(Product product) {
        return productMapper.toDomain(productJpa.save(productMapper.toEntity(product)));
    }

    @Override
    public Optional<Product> findOneById(String id) {
        return productJpa.findById(id).map(productMapper::toDomain);
    }
}
