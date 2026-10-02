package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.ProductOutputPort;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Product;
import com.deliciastuty.backend.application.domain.services.usesCases.ProductUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCases {
    private final ProductOutputPort productOutputPort;

    @Override
    public AddProductResponseDTO insertNewProduct(AddProductDTO productDTO) {
        Product productInfo = Product.builder()
                .name(productDTO.name())
                .value(productDTO.value())
                .type(productDTO.type())
                .amount(productDTO.amount())
                .description(productDTO.description())
                .active(true)
                .build();

        Product savedProduct = productOutputPort.save(productInfo);

        return new AddProductResponseDTO(savedProduct);
    }

    @Override
    public AddProductResponseDTO findProductById(String id) {
        Product product = productOutputPort.findOneById(id).orElseThrow(() ->
                new ProductNotFoundException("The product with these parameters was not found")
        );

        return new AddProductResponseDTO(product);
    }

    @Override
    public Page<AddProductResponseDTO> searchAllProducts(String name, BigDecimal minValue, BigDecimal maxValue, ProductType type, Pageable pageable) {
        Page<Product> productPage = productOutputPort.findAll(name, minValue, maxValue, type, pageable);

        // mapeia cada conteúdo da lista no modelo do construtor do DTO
        return productPage.map(AddProductResponseDTO::new);
    }
}
