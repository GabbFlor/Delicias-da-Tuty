package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductResponseDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.ProductDoc;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.ports.in.ProductUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/v1/product")
@RequiredArgsConstructor
public class ProductController implements ProductDoc {
    private final ProductUseCases productUseCases;

    @Override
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

    @Override
    @GetMapping
    public ResponseEntity<Page<AddProductResponseDTO>> searchProductsPaginated(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minValue,
            @RequestParam(required = false) BigDecimal maxValue,
            @RequestParam(required = false) ProductType type,
            @PageableDefault(page = 0, size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
            ) {
        Page<AddProductResponseDTO> response = productUseCases.searchAllProducts(name, minValue, maxValue, type, pageable);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AddProductResponseDTO> searchProductById(@PathVariable("id") String id) {
        AddProductResponseDTO response = productUseCases.findProductById(id);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<AddProductResponseDTO> editProductById(
            @PathVariable("id") String id,
            @RequestBody @Valid AddProductDTO bodyDTO
    ) {
        AddProductResponseDTO response = productUseCases.editProduct(id, bodyDTO);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AddProductResponseDTO> uploadProductImage(
            @PathVariable("id") String id,
            @RequestParam("file") MultipartFile file
    ) {
        AddProductResponseDTO response = productUseCases.updateProductImage(id, file);
        return ResponseEntity.status(200).body(response);
    }
}
