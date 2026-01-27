package com.backend.gocomet.controller;

import com.backend.gocomet.dto.LocationUpdate;
import com.backend.gocomet.dto.RideRequest;
import com.backend.gocomet.entity.Ride;
import com.backend.gocomet.service.DriverService;
import com.backend.gocomet.service.RideService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/v1/rides")
//@RequiredArgsConstructor
public class RideController {
    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    public ResponseEntity<Ride> create(@RequestBody RideRequest req) {
        Ride ride = rideService.requestRide(req);
        // Start matching asynchronously so API response is fast
        CompletableFuture.runAsync(() -> rideService.matchDriver(ride.getId()));
        return ResponseEntity.ok(ride);
    }
}


