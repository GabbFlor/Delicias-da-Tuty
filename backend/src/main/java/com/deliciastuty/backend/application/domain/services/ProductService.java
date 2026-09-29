package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.ProductOutputPort;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Product;
import com.deliciastuty.backend.application.domain.services.usesCases.ProductUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
