package com.example.shipments_service.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.shipments_service.Config.PartnerFeginClient;
import com.example.shipments_service.Config.PartnerResponse;
import com.example.shipments_service.Config.ResponseUserDto;
import com.example.shipments_service.Config.UserFeignClient;
import com.example.shipments_service.Dto.CreateShipmentRequest;
import com.example.shipments_service.Dto.ShipmentResponse;
import com.example.shipments_service.Dto.ShipmentResponseTracking;
import com.example.shipments_service.exception.ResourceNotFoundException;
import com.example.shipments_service.Model.Shipment;
import com.example.shipments_service.Repository.ShipmentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final UserFeignClient userFeignClient;
    private final PartnerFeginClient partnerFeginClient;

    public ShipmentResponse createShipment(
            CreateShipmentRequest request, String userId) {

        // Fetch sender details from user-service
        ResponseUserDto senderInfo = userFeignClient.getUserById(userId);

        if (senderInfo == null) {
            throw new ResourceNotFoundException(
                    "Sender not found with user ID: " + userId);
        }

        // Fetch partner details from partner-service
        PartnerResponse partnerInfo =
                partnerFeginClient.getPartnerById(request.getPartnerId());

        if (partnerInfo == null) {
            throw new ResourceNotFoundException(
                    "Partner not found with ID: " + request.getPartnerId());
        }

        // Create shipment
        Shipment shipment = Shipment.builder()
                .trackingNumber("TM" + System.currentTimeMillis())
                .senderEmail(senderInfo.getEmail())
                .senderName(senderInfo.getFirstName() + " " + senderInfo.getLastName())
                .senderPhone(senderInfo.getPhoneNumber())
                .partnerEmail(partnerInfo.getEmail())
                .deliveryAgentId(request.getDeliveryAgentId())
                .receiverName(request.getReceiverName())
                .receiverPhone(request.getReceiverPhone())
                .pickupAddress(senderInfo.getAddress())
                .deliveryAddress(request.getDeliveryAddress())
                .weight(request.getWeight())
                .shipmentType(request.getShipmentType())
                .paymentStatus(request.getPaymentStatus())
                .totalItems(request.getTotalItems())
                .build();

        Shipment savedShipment = shipmentRepository.save(shipment);

        log.info("Shipment created successfully. Tracking number: {}",
                savedShipment.getTrackingNumber());

        return mapToShipmentResponseDto(savedShipment);
    }

    public ShipmentResponse mapToShipmentResponseDto(Shipment shipment) {

        return ShipmentResponse.builder()
                .id(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .senderName(shipment.getSenderName())
                .senderEmail(shipment.getSenderEmail())
                .senderPhone(shipment.getSenderPhone())
                .partnerEmail(shipment.getPartnerEmail())
                .deliveryAgentId(shipment.getDeliveryAgentId())
                .receiverName(shipment.getReceiverName())
                .receiverPhone(shipment.getReceiverPhone())
                .pickupAddress(shipment.getPickupAddress())
                .deliveryAddress(shipment.getDeliveryAddress())
                .weight(shipment.getWeight())
                .shipmentType(shipment.getShipmentType())
                .response(shipment.getTracking())
                .paymentStatus(shipment.getPaymentStatus())
                .totalItems(shipment.getTotalItems())
                .build();
    }

    public ShipmentResponseTracking getShipmentById(String shipmentId) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with ID: " + shipmentId));

        return mapToShipmentResponseTrackingDto(shipment);
    }

    public ShipmentResponseTracking mapToShipmentResponseTrackingDto(
            Shipment shipment) {

        return ShipmentResponseTracking.builder()
                .id(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .build();
    }

    public ShipmentResponse getShipmentByTracking(String trackingNumber) {

        Shipment shipment = shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with tracking number: " + trackingNumber));

        return mapToShipmentResponseDto(shipment);
    }

    public List<ShipmentResponse> getloggedInUserShipments(String email) {

        List<Shipment> shipments =
                shipmentRepository.findBySenderEmail(email);

        return shipments.stream()
                .map(this::mapToShipmentResponseDto)
                .toList();
    }
}