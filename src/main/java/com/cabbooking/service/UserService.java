package com.cabbooking.service;

import com.cabbooking.dto.*;
import com.cabbooking.model.*;
import com.cabbooking.repository.UserRepository;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthResponseDTO registerUser(UserRegistrationDTO registrationDTO) {
        // Check if user already exists
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new RuntimeException("User with this email already exists");
        }
        if (userRepository.existsByPhoneNumber(registrationDTO.getPhoneNumber())) {
            throw new RuntimeException("User with this phone number already exists");
        }

        // Create new user
        User user = new User();
        user.setName(registrationDTO.getName());
        user.setEmail(registrationDTO.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setPhoneNumber(registrationDTO.getPhoneNumber());
        user.setRole(UserRole.PASSENGER);

        User savedUser = userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getEmail());

        // Create response DTO
        UserResponseDTO userResponseDTO = convertToUserResponseDTO(savedUser);

        return new AuthResponseDTO(token, "User registered successfully", userResponseDTO);
    }

    public AuthResponseDTO registerDriver(DriverRegistrationDTO registrationDTO) {
        // Check if user already exists
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new RuntimeException("User with this email already exists");
        }
        if (userRepository.existsByPhoneNumber(registrationDTO.getPhoneNumber())) {
            throw new RuntimeException("User with this phone number already exists");
        }
        if (driverRepository.existsByLicenseNumber(registrationDTO.getLicenseNumber())) {
            throw new RuntimeException("Driver with this license number already exists");
        }
        if (driverRepository.existsByVehicleNumber(registrationDTO.getVehicleNumber())) {
            throw new RuntimeException("Driver with this vehicle number already exists");
        }

        // Create user
        User user = new User();
        user.setName(registrationDTO.getName());
        user.setEmail(registrationDTO.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setPhoneNumber(registrationDTO.getPhoneNumber());
        user.setRole(UserRole.DRIVER);

        User savedUser = userRepository.save(user);

        // Create driver
        Driver driver = new Driver();
        driver.setUser(savedUser);
        driver.setLicenseNumber(registrationDTO.getLicenseNumber());
        driver.setVehicleNumber(registrationDTO.getVehicleNumber());
        driver.setVehicleModel(registrationDTO.getVehicleModel());
        driver.setVehicleColor(registrationDTO.getVehicleColor());

        driverRepository.save(driver);

        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getEmail());

        // Create response DTO
        UserResponseDTO userResponseDTO = convertToUserResponseDTO(savedUser);

        return new AuthResponseDTO(token, "Driver registered successfully", userResponseDTO);
    }

    public AuthResponseDTO login(LoginDTO loginDTO) {
        Optional<User> userOptional = userRepository.findByEmail(loginDTO.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOptional.get();
        
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Account is deactivated");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        // Create response DTO
        UserResponseDTO userResponseDTO = convertToUserResponseDTO(user);

        return new AuthResponseDTO(token, "Login successful", userResponseDTO);
    }

    public UserResponseDTO getUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        return convertToUserResponseDTO(userOptional.get());
    }

    public UserResponseDTO getUserByEmail(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        return convertToUserResponseDTO(userOptional.get());
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserResponseDTO)
                .collect(Collectors.toList());
    }

    public UserResponseDTO updateUser(Long id, UserRegistrationDTO updateDTO) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOptional.get();
        user.setName(updateDTO.getName());
        user.setPhoneNumber(updateDTO.getPhoneNumber());
        
        if (updateDTO.getPassword() != null && !updateDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(updateDTO.getPassword()));
        }

        User savedUser = userRepository.save(user);
        return convertToUserResponseDTO(savedUser);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }


    private UserResponseDTO convertToUserResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());
        dto.setIsActive(user.getIsActive());
        return dto;
    }
}
