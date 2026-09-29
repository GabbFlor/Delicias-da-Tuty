package com.deliciastuty.backend.application.adapters.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;
import com.deliciastuty.backend.application.domain.services.usesCases.ProductUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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

    @GetMapping("/{id}")
    public ResponseEntity<AddProductResponseDTO> searchProductById(@PathVariable("id") String id) {
        AddProductResponseDTO response = productUseCases.findProductById(id);
        return ResponseEntity.status(200).body(response);
    }
}
