package com.deliciastuty.backend.application.adapters.in.DTOs;

import com.deliciastuty.backend.application.domain.services.usesCases.ProductUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/v1/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductUseCases productUseCases;

    @PostMapping
    public ResponseEntity<AddProductResponseDTO> registerNewProduct(
            @RequestBody @Valid AddProductDTO bodyDTO
    ) {
        AddProductResponseDTO response = productUseCases.insertNewProduct(bodyDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
}
