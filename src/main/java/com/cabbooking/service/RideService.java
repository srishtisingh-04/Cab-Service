package com.cabbooking.service;

import com.cabbooking.dto.RideRequestDTO;
import com.cabbooking.dto.RideResponseDTO;
import com.cabbooking.model.*;
import com.cabbooking.repository.RideRepository;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private UserRepository userRepository;

    public RideResponseDTO requestRide(Long passengerId, RideRequestDTO rideRequestDTO) {
        // Find passenger
        Optional<User> passengerOptional = userRepository.findById(passengerId);
        if (passengerOptional.isEmpty()) {
            throw new RuntimeException("Passenger not found");
        }

        User passenger = passengerOptional.get();

        // Calculate estimated fare (simple calculation based on distance)
        Double estimatedFare = calculateEstimatedFare(
            rideRequestDTO.getPickupLatitude(), rideRequestDTO.getPickupLongitude(),
            rideRequestDTO.getDestinationLatitude(), rideRequestDTO.getDestinationLongitude()
        );

        // Create ride
        Ride ride = new Ride();
        ride.setPassenger(passenger);
        ride.setPickupLatitude(rideRequestDTO.getPickupLatitude());
        ride.setPickupLongitude(rideRequestDTO.getPickupLongitude());
        ride.setDestinationLatitude(rideRequestDTO.getDestinationLatitude());
        ride.setDestinationLongitude(rideRequestDTO.getDestinationLongitude());
        ride.setPickupAddress(rideRequestDTO.getPickupAddress());
        ride.setDestinationAddress(rideRequestDTO.getDestinationAddress());
        ride.setEstimatedFare(estimatedFare);
        ride.setStatus(RideStatus.REQUESTED);

        Ride savedRide = rideRepository.save(ride);
        return convertToRideResponseDTO(savedRide);
    }

    public RideResponseDTO acceptRide(Long driverId, Long rideId) {
        // Find driver
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        Driver driver = driverOptional.get();
        if (!driver.getIsAvailable()) {
            throw new RuntimeException("Driver is not available");
        }

        // Find ride
        Optional<Ride> rideOptional = rideRepository.findById(rideId);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }

        Ride ride = rideOptional.get();
        if (ride.getStatus() != RideStatus.REQUESTED) {
            throw new RuntimeException("Ride is not available for acceptance");
        }

        // Update ride
        ride.setDriver(driver);
        ride.setStatus(RideStatus.ACCEPTED);
        ride.setAcceptedAt(LocalDateTime.now());

        // Update driver status
        driver.setStatus(DriverStatus.BUSY);
        driver.setIsAvailable(false);
        driverRepository.save(driver);

        Ride savedRide = rideRepository.save(ride);
        return convertToRideResponseDTO(savedRide);
    }

    public RideResponseDTO startRide(Long driverId, Long rideId) {
        Optional<Ride> rideOptional = rideRepository.findByIdAndStatus(rideId, RideStatus.ACCEPTED);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found or not in accepted status");
        }

        Ride ride = rideOptional.get();
        if (!ride.getDriver().getId().equals(driverId)) {
            throw new RuntimeException("Unauthorized to start this ride");
        }

        ride.setStatus(RideStatus.STARTED);
        ride.setStartedAt(LocalDateTime.now());

        Ride savedRide = rideRepository.save(ride);
        return convertToRideResponseDTO(savedRide);
    }

    public RideResponseDTO completeRide(Long driverId, Long rideId, Double actualFare) {
        Optional<Ride> rideOptional = rideRepository.findByIdAndStatus(rideId, RideStatus.STARTED);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found or not in started status");
        }

        Ride ride = rideOptional.get();
        if (!ride.getDriver().getId().equals(driverId)) {
            throw new RuntimeException("Unauthorized to complete this ride");
        }

        ride.setStatus(RideStatus.COMPLETED);
        ride.setActualFare(actualFare);
        ride.setCompletedAt(LocalDateTime.now());

        // Update driver status
        Driver driver = ride.getDriver();
        driver.setStatus(DriverStatus.ONLINE);
        driver.setIsAvailable(true);
        driverRepository.save(driver);

        Ride savedRide = rideRepository.save(ride);
        return convertToRideResponseDTO(savedRide);
    }

    public RideResponseDTO cancelRide(Long userId, Long rideId, String reason) {
        Optional<Ride> rideOptional = rideRepository.findById(rideId);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }

        Ride ride = rideOptional.get();
        
        // Check if user is authorized to cancel this ride
        if (!ride.getPassenger().getId().equals(userId) && 
            (ride.getDriver() == null || !ride.getDriver().getId().equals(userId))) {
            throw new RuntimeException("Unauthorized to cancel this ride");
        }

        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed ride");
        }

        ride.setStatus(RideStatus.CANCELLED);
        ride.setCancelledAt(LocalDateTime.now());
        ride.setCancellationReason(reason);

        // If driver was assigned, make them available again
        if (ride.getDriver() != null) {
            Driver driver = ride.getDriver();
            driver.setStatus(DriverStatus.ONLINE);
            driver.setIsAvailable(true);
            driverRepository.save(driver);
        }

        Ride savedRide = rideRepository.save(ride);
        return convertToRideResponseDTO(savedRide);
    }

    public RideResponseDTO getRideById(Long id) {
        Optional<Ride> rideOptional = rideRepository.findById(id);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }
        return convertToRideResponseDTO(rideOptional.get());
    }

    public List<RideResponseDTO> getRidesByPassenger(Long passengerId) {
        return rideRepository.findByPassenger_Id(passengerId).stream()
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getRidesByDriver(Long driverId) {
        return rideRepository.findByDriver_Id(driverId).stream()
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getPendingRides() {
        return rideRepository.findByStatus(RideStatus.REQUESTED).stream()
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    private Double calculateEstimatedFare(Double pickupLat, Double pickupLng, 
                                        Double destLat, Double destLng) {
        // Simple distance calculation using Haversine formula
        final int R = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(destLat - pickupLat);
        double lonDistance = Math.toRadians(destLng - pickupLng);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(pickupLat)) * Math.cos(Math.toRadians(destLat))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c; // Distance in km

        // Simple fare calculation: base fare + distance * rate
        double baseFare = 50.0; // Base fare in rupees
        double ratePerKm = 15.0; // Rate per km in rupees
        return baseFare + (distance * ratePerKm);
    }

    private RideResponseDTO convertToRideResponseDTO(Ride ride) {
        RideResponseDTO dto = new RideResponseDTO();
        dto.setId(ride.getId());
        dto.setPassengerId(ride.getPassenger().getId());
        dto.setPassengerName(ride.getPassenger().getName());
        
        if (ride.getDriver() != null) {
            dto.setDriverId(ride.getDriver().getId());
            dto.setDriverName(ride.getDriver().getUser().getName());
            dto.setDriverPhone(ride.getDriver().getUser().getPhoneNumber());
            dto.setVehicleNumber(ride.getDriver().getVehicleNumber());
        }
        
        dto.setPickupLatitude(ride.getPickupLatitude());
        dto.setPickupLongitude(ride.getPickupLongitude());
        dto.setDestinationLatitude(ride.getDestinationLatitude());
        dto.setDestinationLongitude(ride.getDestinationLongitude());
        dto.setPickupAddress(ride.getPickupAddress());
        dto.setDestinationAddress(ride.getDestinationAddress());
        dto.setStatus(ride.getStatus());
        dto.setEstimatedFare(ride.getEstimatedFare());
        dto.setActualFare(ride.getActualFare());
        dto.setDistance(ride.getDistance());
        dto.setEstimatedDuration(ride.getEstimatedDuration());
        dto.setRequestedAt(ride.getRequestedAt());
        dto.setAcceptedAt(ride.getAcceptedAt());
        dto.setStartedAt(ride.getStartedAt());
        dto.setCompletedAt(ride.getCompletedAt());
        dto.setCancelledAt(ride.getCancelledAt());
        dto.setCancellationReason(ride.getCancellationReason());
        
        return dto;
    }
}
