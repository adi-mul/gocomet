package com.backend.gocomet.controller;

import com.backend.gocomet.dto.LocationUpdate;
import com.backend.gocomet.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/drivers")

public class DriverController {
    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping("/location")
    public void updateLoc(@RequestBody LocationUpdate update) {

        driverService.updateLocation(update);
    }
}