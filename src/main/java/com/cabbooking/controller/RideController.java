package com.cabbooking.controller;

import com.cabbooking.dto.*;
import com.cabbooking.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rides")
@CrossOrigin(origins = "*")
public class RideController {

    @Autowired
    private RideService rideService;

    @PostMapping("/request")
    public ResponseEntity<?> requestRide(@RequestParam Long passengerId, @Valid @RequestBody RideRequestDTO rideRequestDTO) {
        try {
            RideResponseDTO ride = rideService.requestRide(passengerId, rideRequestDTO);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{rideId}/accept")
    public ResponseEntity<?> acceptRide(@RequestParam Long driverId, @PathVariable Long rideId) {
        try {
            RideResponseDTO ride = rideService.acceptRide(driverId, rideId);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{rideId}/start")
    public ResponseEntity<?> startRide(@RequestParam Long driverId, @PathVariable Long rideId) {
        try {
            RideResponseDTO ride = rideService.startRide(driverId, rideId);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{rideId}/complete")
    public ResponseEntity<?> completeRide(@RequestParam Long driverId, @PathVariable Long rideId, @RequestParam Double actualFare) {
        try {
            RideResponseDTO ride = rideService.completeRide(driverId, rideId, actualFare);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<?> cancelRide(@RequestParam Long userId, @PathVariable Long rideId, @RequestParam(required = false) String reason) {
        try {
            RideResponseDTO ride = rideService.cancelRide(userId, rideId, reason);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRideById(@PathVariable Long id) {
        try {
            RideResponseDTO ride = rideService.getRideById(id);
            return ResponseEntity.ok(ride);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<RideResponseDTO>> getRidesByPassenger(@PathVariable Long passengerId) {
        List<RideResponseDTO> rides = rideService.getRidesByPassenger(passengerId);
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<RideResponseDTO>> getRidesByDriver(@PathVariable Long driverId) {
        List<RideResponseDTO> rides = rideService.getRidesByDriver(driverId);
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<RideResponseDTO>> getPendingRides() {
        List<RideResponseDTO> rides = rideService.getPendingRides();
        return ResponseEntity.ok(rides);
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
