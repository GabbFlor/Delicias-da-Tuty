package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductResponseDTO;
import com.deliciastuty.backend.application.domain.ports.out.FileStorageOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.ProductOutputPort;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Product;
import com.deliciastuty.backend.application.domain.ports.in.ProductUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCases {
    private final ProductOutputPort productOutputPort;
    private final FileStorageOutputPort fileStorageOutputPort;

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

    @Override
    public AddProductResponseDTO editProduct(String id, AddProductDTO productDTO) {
        Product productDB = productOutputPort.findOneById(id).orElseThrow(() ->
                new ProductNotFoundException("The product with these parameters was not found"));

        productDB.setName(productDTO.name());
        productDB.setValue(productDTO.value());
        productDB.setType(productDTO.type());
        productDB.setAmount(productDTO.amount());
        productDB.setDescription(productDTO.description());

        productOutputPort.save(productDB);

        return new AddProductResponseDTO(productDB);
    }

    @Override
    public AddProductResponseDTO updateProductImage(String id, MultipartFile file) {
        Product productDB = productOutputPort.findOneById(id).orElseThrow(() ->
                new ProductNotFoundException("The product with these parameters was not found"));

        if (productDB.getImageUrl() != null) {
            fileStorageOutputPort.deleteFileByUrl(productDB.getImageUrl());
        }

        String newImageUrl = fileStorageOutputPort.saveProductImage(file);
        productDB.setImageUrl(newImageUrl);

        Product updatedProduct = productOutputPort.save(productDB);
        return new AddProductResponseDTO(updatedProduct);
    }
}
