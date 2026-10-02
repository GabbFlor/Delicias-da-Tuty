package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.adapters.out.contracts.ProductOutputPort;
import com.deliciastuty.backend.application.adapters.out.mappers.ProductMapper;
import com.deliciastuty.backend.application.adapters.out.specs.ProductSpecs;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.objects.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;


import java.math.BigDecimal;
import java.util.List;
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

    @Override
    public Page<Product> findAll(String name, BigDecimal minValue, BigDecimal maxValue, ProductType type, Pageable pageable) {
        Specification<ProductEntity> spec = Specification
                .where(ProductSpecs.isActive())
                .and(ProductSpecs.hasName(name))
                .and(ProductSpecs.valueGreaterThanOrEqualTo(minValue))
                .and(ProductSpecs.valueLessThanOrEqualTo(maxValue))
                .and(ProductSpecs.hasType(type));

        Page<ProductEntity> productPage = productJpa.findAll(spec, pageable);

        return productPage.map(productMapper::toDomain);
    }


}
