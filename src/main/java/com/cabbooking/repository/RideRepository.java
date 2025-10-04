package com.cabbooking.repository;

import com.cabbooking.model.Ride;
import com.cabbooking.model.RideStatus;
import com.cabbooking.model.User;
import com.cabbooking.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    List<Ride> findByPassenger(User passenger);
    List<Ride> findByDriver(Driver driver);
    List<Ride> findByStatus(RideStatus status);
    List<Ride> findByPassenger_Id(Long passengerId);
    List<Ride> findByDriver_Id(Long driverId);
    
    @Query("SELECT r FROM Ride r WHERE r.passenger.id = :passengerId AND r.status IN :statuses")
    List<Ride> findByPassengerIdAndStatusIn(@Param("passengerId") Long passengerId, @Param("statuses") List<RideStatus> statuses);
    
    @Query("SELECT r FROM Ride r WHERE r.driver.id = :driverId AND r.status IN :statuses")
    List<Ride> findByDriverIdAndStatusIn(@Param("driverId") Long driverId, @Param("statuses") List<RideStatus> statuses);
    
    @Query("SELECT r FROM Ride r WHERE r.status = 'REQUESTED' AND r.requestedAt >= :since")
    List<Ride> findPendingRidesSince(@Param("since") LocalDateTime since);
    
    Optional<Ride> findByIdAndStatus(Long id, RideStatus status);
}
