package com.example.shipments_service.Controller;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.shipments_service.Dto.CreateShipmentRequest;
import com.example.shipments_service.Dto.ShipmentResponse;
import com.example.shipments_service.Dto.ShipmentResponseTracking;
import com.example.shipments_service.Service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping("/shipments")
    public ResponseEntity<ShipmentResponse> createShipment(
            @Valid @RequestBody CreateShipmentRequest request,
            @RequestHeader("X-USER-ID") String userId) {

        ShipmentResponse response =
                shipmentService.createShipment(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/UsersShipments")
    public ResponseEntity<List<ShipmentResponse>> getallshipmentsOfLoggedUser(
            @RequestHeader("X-USER-EMAIL") String email) {

        List<ShipmentResponse> response =
                shipmentService.getloggedInUserShipments(email);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentResponseTracking> getShipmentById(
            @PathVariable String shipmentId) {

        ShipmentResponseTracking response =
                shipmentService.getShipmentById(shipmentId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tracking/{trackingNumber}")
    @Cacheable(value = "Shipment", key = "#trackingNumber")
    public ResponseEntity<ShipmentResponse> getTrackingnumber(
            @PathVariable String trackingNumber) {

        ShipmentResponse response =
                shipmentService.getShipmentByTracking(trackingNumber);

        return ResponseEntity.ok(response);
    }
}