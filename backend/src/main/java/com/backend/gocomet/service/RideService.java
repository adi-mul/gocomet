package com.backend.gocomet.service;

import com.backend.gocomet.dto.RideRequest;
import com.backend.gocomet.entity.Ride;
import com.backend.gocomet.repository.RideRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class RideService {
    private final RideRepository repository;
    private final DriverService driverService;
    private final SimpMessagingTemplate messaging;

    public RideService(RideRepository repository, DriverService driverService, SimpMessagingTemplate messaging) {
        this.repository = repository;
        this.driverService = driverService;
        this.messaging = messaging;
    }

    @Transactional
    public Ride requestRide(RideRequest req) {
        Ride ride = new Ride();
        ride.setRiderId(req.riderId());
        ride.setPickupLat(req.lat());
        ride.setPickupLng(req.lng());
        ride.setStatus("REQUESTED");
        return repository.save(ride);
    }

    @Transactional
    public void matchDriver(String rideId) {
        Ride ride = repository.findById(rideId).orElseThrow();
        List<String> drivers = driverService.findNearbyDrivers(ride.getPickupLat(), ride.getPickupLng());

        if (!drivers.isEmpty()) {
            ride.setDriverId(drivers.get(0));
            ride.setStatus("ACCEPTED");
            repository.save(ride);
            // Notify frontend
            messaging.convertAndSend("/topic/ride/" + rideId, ride);
        }
    }
}
