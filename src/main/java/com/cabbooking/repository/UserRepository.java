package com.cabbooking.repository;

import com.cabbooking.model.User;
import com.cabbooking.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    List<User> findByRole(UserRole role);
    List<User> findByIsActive(Boolean isActive);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}
