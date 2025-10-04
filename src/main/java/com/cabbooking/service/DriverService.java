package com.cabbooking.service;

import com.cabbooking.dto.DriverResponseDTO;
import com.cabbooking.dto.LocationUpdateDTO;
import com.cabbooking.model.Driver;
import com.cabbooking.model.DriverStatus;
import com.cabbooking.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    public DriverResponseDTO updateDriverStatus(Long driverId, DriverStatus status) {
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        Driver driver = driverOptional.get();
        driver.setStatus(status);
        driver.setIsAvailable(status == DriverStatus.ONLINE);

        Driver savedDriver = driverRepository.save(driver);
        return convertToDriverResponseDTO(savedDriver);
    }

    public DriverResponseDTO updateDriverLocation(Long driverId, LocationUpdateDTO locationDTO) {
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        Driver driver = driverOptional.get();
        driver.setCurrentLatitude(locationDTO.getLatitude());
        driver.setCurrentLongitude(locationDTO.getLongitude());

        Driver savedDriver = driverRepository.save(driver);
        return convertToDriverResponseDTO(savedDriver);
    }

    public DriverResponseDTO getDriverById(Long id) {
        Optional<Driver> driverOptional = driverRepository.findById(id);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }
        return convertToDriverResponseDTO(driverOptional.get());
    }

    public DriverResponseDTO getDriverByUserId(Long userId) {
        Optional<Driver> driverOptional = driverRepository.findByUser_Id(userId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }
        return convertToDriverResponseDTO(driverOptional.get());
    }

    public List<DriverResponseDTO> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(this::convertToDriverResponseDTO)
                .collect(Collectors.toList());
    }

    public List<DriverResponseDTO> getAvailableDrivers() {
        return driverRepository.findAvailableDriversByStatus(DriverStatus.ONLINE).stream()
                .map(this::convertToDriverResponseDTO)
                .collect(Collectors.toList());
    }

    public List<DriverResponseDTO> getNearestDrivers(Double latitude, Double longitude) {
        return driverRepository.findNearestAvailableDrivers(latitude, longitude).stream()
                .map(this::convertToDriverResponseDTO)
                .collect(Collectors.toList());
    }

    public DriverResponseDTO updateDriverRating(Long driverId, Double rating) {
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        Driver driver = driverOptional.get();
        driver.setRating(rating);

        Driver savedDriver = driverRepository.save(driver);
        return convertToDriverResponseDTO(savedDriver);
    }

    public DriverResponseDTO incrementDriverRides(Long driverId) {
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isEmpty()) {
            throw new RuntimeException("Driver not found");
        }

        Driver driver = driverOptional.get();
        driver.setTotalRides(driver.getTotalRides() + 1);

        Driver savedDriver = driverRepository.save(driver);
        return convertToDriverResponseDTO(savedDriver);
    }

    private DriverResponseDTO convertToDriverResponseDTO(Driver driver) {
        DriverResponseDTO dto = new DriverResponseDTO();
        dto.setId(driver.getId());
        dto.setName(driver.getUser().getName());
        dto.setEmail(driver.getUser().getEmail());
        dto.setPhoneNumber(driver.getUser().getPhoneNumber());
        dto.setLicenseNumber(driver.getLicenseNumber());
        dto.setVehicleNumber(driver.getVehicleNumber());
        dto.setVehicleModel(driver.getVehicleModel());
        dto.setVehicleColor(driver.getVehicleColor());
        dto.setStatus(driver.getStatus());
        dto.setCurrentLatitude(driver.getCurrentLatitude());
        dto.setCurrentLongitude(driver.getCurrentLongitude());
        dto.setRating(driver.getRating());
        dto.setTotalRides(driver.getTotalRides());
        dto.setIsAvailable(driver.getIsAvailable());
        return dto;
    }
}
