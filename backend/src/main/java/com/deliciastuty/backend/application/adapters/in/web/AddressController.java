package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.AddressDoc;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.services.usesCases.AddressUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/address")
@RequiredArgsConstructor
public class AddressController implements AddressDoc {
    private final AddressUseCases addressUseCases;

    @Override
    @PostMapping
    public ResponseEntity<AddAddressResponseDTO> registerNewAddress(
            @RequestBody @Valid AddAddressDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        AddAddressResponseDTO response = addressUseCases.save(bodyDTO, user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AddAddressResponseDTO> searchAddressById(
            @PathVariable("id") String id,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        AddAddressResponseDTO response = addressUseCases.findByIdAndUser(id, user);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @GetMapping()
    public ResponseEntity<List<AddAddressResponseDTO>> searchAllAddressOfTheUser(@AuthenticationPrincipal(expression = "user") User user) {
        List<AddAddressResponseDTO> response = addressUseCases.findAllByUser(user);

        if(response.isEmpty()) {
            return ResponseEntity.status(204).build();
        }

        return ResponseEntity.status(200).body(response);
    }
}
