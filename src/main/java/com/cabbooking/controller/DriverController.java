package com.cabbooking.controller;

import com.cabbooking.dto.*;
import com.cabbooking.model.DriverStatus;
import com.cabbooking.service.DriverService;
import com.cabbooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/drivers")
@CrossOrigin(origins = "*")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerDriver(@Valid @RequestBody DriverRegistrationDTO registrationDTO) {
        try {
            AuthResponseDTO response = userService.registerDriver(registrationDTO);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDriverStatus(@PathVariable Long id, @RequestParam DriverStatus status) {
        try {
            DriverResponseDTO driver = driverService.updateDriverStatus(id, status);
            return ResponseEntity.ok(driver);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}/location")
    public ResponseEntity<?> updateDriverLocation(@PathVariable Long id, @Valid @RequestBody LocationUpdateDTO locationDTO) {
        try {
            DriverResponseDTO driver = driverService.updateDriverLocation(id, locationDTO);
            return ResponseEntity.ok(driver);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDriverById(@PathVariable Long id) {
        try {
            DriverResponseDTO driver = driverService.getDriverById(id);
            return ResponseEntity.ok(driver);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getDriverByUserId(@PathVariable Long userId) {
        try {
            DriverResponseDTO driver = driverService.getDriverByUserId(userId);
            return ResponseEntity.ok(driver);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<DriverResponseDTO>> getAllDrivers() {
        List<DriverResponseDTO> drivers = driverService.getAllDrivers();
        return ResponseEntity.ok(drivers);
    }

    @GetMapping("/available")
    public ResponseEntity<List<DriverResponseDTO>> getAvailableDrivers() {
        List<DriverResponseDTO> drivers = driverService.getAvailableDrivers();
        return ResponseEntity.ok(drivers);
    }

    @GetMapping("/nearest")
    public ResponseEntity<List<DriverResponseDTO>> getNearestDrivers(
            @RequestParam Double latitude, 
            @RequestParam Double longitude) {
        List<DriverResponseDTO> drivers = driverService.getNearestDrivers(latitude, longitude);
        return ResponseEntity.ok(drivers);
    }

    @PutMapping("/{id}/rating")
    public ResponseEntity<?> updateDriverRating(@PathVariable Long id, @RequestParam Double rating) {
        try {
            DriverResponseDTO driver = driverService.updateDriverRating(id, rating);
            return ResponseEntity.ok(driver);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    // Inner classes for response
    public static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
