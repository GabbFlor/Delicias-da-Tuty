package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.objects.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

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
