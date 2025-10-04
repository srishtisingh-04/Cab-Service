package com.cabbooking.repository;

import com.cabbooking.model.Driver;
import com.cabbooking.model.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUser_Id(Long userId);
    Optional<Driver> findByLicenseNumber(String licenseNumber);
    Optional<Driver> findByVehicleNumber(String vehicleNumber);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByVehicleNumber(String vehicleNumber);
    List<Driver> findByStatus(DriverStatus status);
    List<Driver> findByIsAvailable(Boolean isAvailable);
    
    @Query("SELECT d FROM Driver d WHERE d.status = :status AND d.isAvailable = true")
    List<Driver> findAvailableDriversByStatus(@Param("status") DriverStatus status);
    
    @Query("SELECT d FROM Driver d WHERE d.status = 'ONLINE' AND d.isAvailable = true " +
           "ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(d.currentLatitude)) * " +
           "cos(radians(d.currentLongitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(d.currentLatitude))))")
    List<Driver> findNearestAvailableDrivers(@Param("lat") Double latitude, @Param("lng") Double longitude);
}
