package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;

public interface ProductUseCases {
    AddProductResponseDTO insertNewProduct(AddProductDTO productDTO);

    AddProductResponseDTO findProductById(String id);
}
