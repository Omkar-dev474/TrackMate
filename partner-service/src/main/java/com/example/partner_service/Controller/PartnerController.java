
package com.example.partner_service.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.partner_service.Dto.CreateDeliveryAgentRequest;
import com.example.partner_service.Dto.CreatePartnerRequest;
import com.example.partner_service.Dto.CreateVehicleRequest;
import com.example.partner_service.Dto.DeliveryAgentResponse;
import com.example.partner_service.Dto.PartnerResponse;
import com.example.partner_service.Dto.VehicleResponse;
import com.example.partner_service.Service.PartnerService;
import com.example.partner_service.exception.ResourceNotFoundException;
import com.example.partner_service.exception.BadRequestException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/partners")
@RequiredArgsConstructor
public class PartnerController {

    private final PartnerService partnerService;

    // Create partner
    @PostMapping("/partners")
    public ResponseEntity<PartnerResponse> createPartner(
            @Valid @RequestBody CreatePartnerRequest request,
            @RequestHeader("X-USER-ID") String userId) {

        PartnerResponse partner = partnerService.createPartner(request, userId);

        if (partner == null) {
            throw new BadRequestException("Failed to create partner");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(partner);
    }

    // Create delivery agent
    @PostMapping("/delivery-agents")
    public ResponseEntity<DeliveryAgentResponse> createDeliveryAgent(
            @Valid @RequestBody CreateDeliveryAgentRequest request) {

        DeliveryAgentResponse response =
                partnerService.createDeliveryAgent(request);

        if (response == null) {
            throw new BadRequestException("Failed to create delivery agent");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Create vehicle
    @PostMapping("/vechicles")
    public ResponseEntity<VehicleResponse> createVechicle(
            @Valid @RequestBody CreateVehicleRequest request) {

        VehicleResponse response = partnerService.createVechicle(request);

        if (response == null) {
            throw new BadRequestException("Failed to create vehicle");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Check partner existence
    @GetMapping("/{partnerId}/exists")
    public ResponseEntity<Boolean> checkPartnerExists(
            @PathVariable String partnerId) {

        boolean exists = partnerService.checkPartnerExists(partnerId);

        return ResponseEntity.ok(exists);
    }

    // Get partner by ID
    @GetMapping("/{partnerId}")
    public ResponseEntity<PartnerResponse> getPartnerById(
            @PathVariable String partnerId) {

        PartnerResponse response = partnerService.getPartnerById(partnerId);

        if (response == null) {
            throw new ResourceNotFoundException(
                    "Partner not found with ID: " + partnerId);
        }

        return ResponseEntity.ok(response);
    }
}
