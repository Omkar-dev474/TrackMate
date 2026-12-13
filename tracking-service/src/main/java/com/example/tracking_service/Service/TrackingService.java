package com.example.tracking_service.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import com.example.tracking_service.Config.ShipmentFeignClient;
import com.example.tracking_service.Config.ShipmentResponse;
import com.example.tracking_service.Dto.CreateTrackingRequest;
import com.example.tracking_service.Dto.TrackingResponse;
import com.example.tracking_service.exception.BadRequestException;
import com.example.tracking_service.exception.ResourceNotFoundException;
import com.example.tracking_service.Model.TrackingEvent;
import com.example.tracking_service.Repository.TrackingRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private final TrackingRepository trackingRepository;
    private final ShipmentFeignClient shipmentFeignClient;
    private final StreamBridge streamBridge;

    public TrackingResponse createRequest(CreateTrackingRequest request) {

        if (request == null ||
                request.getTrackingNumber() == null ||
                request.getTrackingNumber().isBlank()) {

            throw new BadRequestException("Tracking number is required");
        }

        // Get shipment details from shipment-service
        ShipmentResponse response =
                shipmentFeignClient.getTrackingnumber(request.getTrackingNumber());

        // Validate shipment response
        if (response == null ||
                response.getTrackingNumber() == null ||
                !Objects.equals(
                        request.getTrackingNumber(),
                        response.getTrackingNumber())) {

            throw new ResourceNotFoundException(
                    "Shipment not found with tracking number: "
                            + request.getTrackingNumber());
        }

        // Create tracking event
        TrackingEvent event = new TrackingEvent();

        event.setTrackingNumber(response.getTrackingNumber());
        event.setLocation(request.getLocation());
        event.setRemarks(request.getRemarks());
        event.setStatus(request.getStatus());
        event.setShipmentId(response.getId());

        // Save tracking event
        TrackingEvent savedEvent = trackingRepository.save(event);

        // Publish event to Kafka
        boolean published = streamBridge.send(
                "Shipment-details",
                mapDtoTrackingResponse(savedEvent));

        if (!published) {
            log.error(
                    "Failed to publish tracking event for tracking number: {}",
                    savedEvent.getTrackingNumber());
        }

        return mapDtoTrackingResponse(savedEvent);
    }

    public TrackingResponse mapDtoTrackingResponse(TrackingEvent event) {

        return TrackingResponse.builder()
                .id(event.getId())
                .trackingNumber(event.getTrackingNumber())
                .location(event.getLocation())
                .remarks(event.getRemarks())
                .status(event.getStatus())
                .shipmentId(event.getShipmentId())
                .timestamp(event.getTimestamp())
                .build();
    }

    public List<TrackingResponse> getAllTracking() {

        return trackingRepository.findAll()
                .stream()
                .map(this::mapDtoTrackingResponse)
                .collect(Collectors.toList());
    }
}