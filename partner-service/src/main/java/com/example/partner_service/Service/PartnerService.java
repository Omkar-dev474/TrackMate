
package com.example.partner_service.Service;

import org.springframework.stereotype.Service;

import com.example.partner_service.Config.UserServiceClient;
import com.example.partner_service.Dto.CreateDeliveryAgentRequest;
import com.example.partner_service.Dto.CreatePartnerRequest;
import com.example.partner_service.Dto.CreateVehicleRequest;
import com.example.partner_service.Dto.DeliveryAgentResponse;
import com.example.partner_service.Dto.PartnerResponse;
import com.example.partner_service.Dto.VehicleResponse;
import com.example.partner_service.Model.DeliveryAgent;
import com.example.partner_service.Model.Partner;
import com.example.partner_service.Model.Vehicle;
import com.example.partner_service.Repository.DeliverAgentRepository;
import com.example.partner_service.Repository.PartnerRepository;
import com.example.partner_service.Repository.VechicleRepository;
import com.example.partner_service.exception.DuplicateResourceException;
import com.example.partner_service.exception.ResourceNotFoundException;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartnerService {

    private final PartnerRepository partnerRepository;
    private final UserServiceClient userServiceClient;
    private final DeliverAgentRepository deliverRepository;
    private final VechicleRepository vechicleRepository;

    // Create Partner
    public PartnerResponse createPartner(CreatePartnerRequest request, String userId) {

        // Check whether user exists in user-service
        Boolean userExists = userServiceClient.checkUser(userId);

        if (userExists == null || !userExists) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId);
        }

        // Check whether partner already exists for this user
        if (partnerRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException(
                    "Partner already exists for this user");
        }

        Partner partner = Partner.builder()
                .userId(userId)
                .companyName(request.getCompanyName())
                .gstNumber(request.getGstNumber())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .status("ACTIVE")
                .build();

        Partner savedPartner = partnerRepository.save(partner);

        return mapToResponse(savedPartner);
    }

    // Map Partner Entity to DTO
    private PartnerResponse mapToResponse(Partner partner) {

        return PartnerResponse.builder()
                .id(partner.getId())
                .userId(partner.getUserId())
                .companyName(partner.getCompanyName())
                .gstNumber(partner.getGstNumber())
                .contactPerson(partner.getContactPerson())
                .email(partner.getEmail())
                .phone(partner.getPhone())
                .address(partner.getAddress())
                .status(partner.getStatus())
                .createdAt(partner.getCreatedAt())
                .build();
    }

    // Create Delivery Agent
    public DeliveryAgentResponse createDeliveryAgent(
            CreateDeliveryAgentRequest request) {

        // Check partner exists
        Partner partner = partnerRepository.findById(request.getPartnerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Partner not found with ID: " + request.getPartnerId()));

        // Check vehicle exists
        Vehicle vehicle = vechicleRepository.findById(request.getVehicleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicle not found with ID: " + request.getVehicleId()));

        // Create delivery agent
        DeliveryAgent deliveryAgent = DeliveryAgent.builder()
                .partnerId(partner.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .name(request.getName())
                .phone(request.getPhone())
                .status("ACTIVE")
                .build();

        DeliveryAgent savedAgent = deliverRepository.save(deliveryAgent);

        return mapToDeliveryAgentResponse(savedAgent);
    }

    // Map DeliveryAgent Entity to DTO
    private DeliveryAgentResponse mapToDeliveryAgentResponse(
            DeliveryAgent deliveryAgent) {

        return DeliveryAgentResponse.builder()
                .id(deliveryAgent.getId())
                .partnerId(deliveryAgent.getPartnerId())
                .name(deliveryAgent.getName())
                .phone(deliveryAgent.getPhone())
                .status(deliveryAgent.getStatus())
                .vechicleNumber(deliveryAgent.getVehicleNumber())
                .build();
    }

    // Create Vehicle
    public VehicleResponse createVechicle(CreateVehicleRequest request) {

        // Check partner exists
        Partner partner = partnerRepository.findById(request.getPartnerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Partner not found with ID: " + request.getPartnerId()));

        // Check duplicate vehicle number
        if (vechicleRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new DuplicateResourceException(
                    "Vehicle number already registered: " + request.getVehicleNumber());
        }

        // Check duplicate registration number
        if (vechicleRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new DuplicateResourceException(
                    "Registration number already exists: " + request.getRegistrationNumber());
        }

        Vehicle vehicle = Vehicle.builder()
                .partnerId(partner.getId())
                .vehicleNumber(request.getVehicleNumber())
                .vehicleType(request.getVehicleType())
                .capacity(request.getCapacity())
                .insuranceNumber(request.getInsuranceNumber())
                .registrationNumber(request.getRegistrationNumber())
                .status("ACTIVE")
                .build();

        Vehicle savedVehicle = vechicleRepository.save(vehicle);

        return mapToVehicleResponse(savedVehicle);
    }

    // Map Vehicle Entity to DTO
    private VehicleResponse mapToVehicleResponse(Vehicle vehicle) {

        return VehicleResponse.builder()
                .id(vehicle.getId())
                .partnerId(vehicle.getPartnerId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleType(vehicle.getVehicleType())
                .capacity(vehicle.getCapacity())
                .status(vehicle.getStatus())
                .registrationNumber(vehicle.getRegistrationNumber())
                .insuranceNumber(vehicle.getInsuranceNumber())
                .build();
    }

    // Check Partner Exists
    public boolean checkPartnerExists(String partnerId) {
        return partnerRepository.existsById(partnerId);
    }

    // Get Partner By ID
    public PartnerResponse getPartnerById(String partnerId) {

        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Partner not found with ID: " + partnerId));

        return mapToResponse(partner);
    }
}