package com.cabbooking.service;

import com.cabbooking.dto.PaymentDTO;
import com.cabbooking.model.*;
import com.cabbooking.repository.PaymentRepository;
import com.cabbooking.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RideRepository rideRepository;

    public Payment createPayment(PaymentDTO paymentDTO) {
        // Find ride
        Optional<Ride> rideOptional = rideRepository.findById(paymentDTO.getRideId());
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }

        Ride ride = rideOptional.get();
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new RuntimeException("Payment can only be processed for completed rides");
        }

        // Check if payment already exists
        Optional<Payment> existingPayment = paymentRepository.findByRide(ride);
        if (existingPayment.isPresent()) {
            throw new RuntimeException("Payment already exists for this ride");
        }

        // Create payment
        Payment payment = new Payment();
        payment.setRide(ride);
        payment.setAmount(paymentDTO.getAmount());
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId(UUID.randomUUID().toString());

        return paymentRepository.save(payment);
    }

    public Payment processPayment(Long paymentId) {
        Optional<Payment> paymentOptional = paymentRepository.findById(paymentId);
        if (paymentOptional.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }

        Payment payment = paymentOptional.get();
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException("Payment is not in pending status");
        }

        // Simulate payment processing
        try {
            // In a real application, you would integrate with payment gateways here
            // For now, we'll simulate successful payment
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setCompletedAt(LocalDateTime.now());
            payment.setPaymentGatewayResponse("Payment processed successfully");

            return paymentRepository.save(payment);
        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailedAt(LocalDateTime.now());
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);
            throw new RuntimeException("Payment processing failed: " + e.getMessage());
        }
    }

    public Payment refundPayment(Long paymentId, String reason) {
        Optional<Payment> paymentOptional = paymentRepository.findById(paymentId);
        if (paymentOptional.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }

        Payment payment = paymentOptional.get();
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new RuntimeException("Only completed payments can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setFailureReason(reason);

        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(Long id) {
        Optional<Payment> paymentOptional = paymentRepository.findById(id);
        if (paymentOptional.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }
        return paymentOptional.get();
    }

    public Payment getPaymentByRideId(Long rideId) {
        Optional<Ride> rideOptional = rideRepository.findById(rideId);
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }

        Optional<Payment> paymentOptional = paymentRepository.findByRide(rideOptional.get());
        if (paymentOptional.isEmpty()) {
            throw new RuntimeException("Payment not found for this ride");
        }
        return paymentOptional.get();
    }

    public List<Payment> getPaymentsByPassenger(Long passengerId) {
        return paymentRepository.findByRide_Passenger_Id(passengerId);
    }

    public List<Payment> getPaymentsByDriver(Long driverId) {
        return paymentRepository.findByRide_Driver_Id(driverId);
    }

    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    public Payment getPaymentByTransactionId(String transactionId) {
        Optional<Payment> paymentOptional = paymentRepository.findByTransactionId(transactionId);
        if (paymentOptional.isEmpty()) {
            throw new RuntimeException("Payment not found");
        }
        return paymentOptional.get();
    }
}
