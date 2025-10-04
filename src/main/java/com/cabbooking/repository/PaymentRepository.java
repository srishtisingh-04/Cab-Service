package com.cabbooking.repository;

import com.cabbooking.model.Payment;
import com.cabbooking.model.PaymentStatus;
import com.cabbooking.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRide(Ride ride);
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByRide_Passenger_Id(Long passengerId);
    List<Payment> findByRide_Driver_Id(Long driverId);
    Optional<Payment> findByTransactionId(String transactionId);
}
