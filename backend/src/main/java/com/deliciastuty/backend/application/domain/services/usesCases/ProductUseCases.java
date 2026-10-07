package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductResponseDTO;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductUseCases {
    AddProductResponseDTO insertNewProduct(AddProductDTO productDTO);

    AddProductResponseDTO findProductById(String id);

    Page<AddProductResponseDTO> searchAllProducts(
            String name,
            BigDecimal minValue,
            BigDecimal maxValue,
            ProductType type,
            Pageable pageable
    );
}
