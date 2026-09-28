package com.deliciastuty.backend.application.adapters.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressResponseDTO;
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
public class AddressController {
    private final AddressUseCases addressUseCases;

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

    @GetMapping("/{id}")
    public ResponseEntity<AddAddressResponseDTO> searchAddressById(@PathVariable("id") String id) {
        AddAddressResponseDTO response = addressUseCases.findById(id);
        return ResponseEntity.status(200).body(response);
    }

    @GetMapping()
    public ResponseEntity<List<AddAddressResponseDTO>> searchAllAddressOfTheUser(@AuthenticationPrincipal(expression = "user") User user) {
        List<AddAddressResponseDTO> response = addressUseCases.findAllByUser(user);
        return ResponseEntity.status(200).body(response);
    }
}
