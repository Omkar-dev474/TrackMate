package com.example.tracking_service.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tracking_service.Dto.CreateTrackingRequest;
import com.example.tracking_service.Dto.TrackingResponse;
import com.example.tracking_service.Service.TrackingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingservice;

    @PostMapping("/createrequest")
    public ResponseEntity<TrackingResponse> createRequest(
            @Valid @RequestBody CreateTrackingRequest request) {

        TrackingResponse response = trackingservice.createRequest(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/getalltracking")
    public ResponseEntity<List<TrackingResponse>> getTracking() {

        List<TrackingResponse> response = trackingservice.getAllTracking();

        return ResponseEntity.ok(response);
    }
}