package com.example.demo.Services;

import com.example.demo.Entities.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityUtil securityUtil;

    public User saveUser(@Valid User user) {
        // Validate and sanitize user input
        if (user.getName() != null) {
            String sanitizedName = securityUtil.validateAndSanitizeName(user.getName());
            user.setName(sanitizedName);
        }

        // Validate and sanitize address if present
        if (user.getAddress() != null) {
            validateAndSanitizeAddress(user.getAddress());
        }

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        // Validate ID to prevent injection
        Long validatedId = securityUtil.validateId(id);
        return userRepository.findById(validatedId);
    }

    public void deleteUser(Long id) {
        Long validatedId = securityUtil.validateId(id);
        if (!userRepository.existsById(validatedId)) {
            throw new RuntimeException("User not found with id: " + validatedId);
        }
        userRepository.deleteById(validatedId);
    }

    private void validateAndSanitizeAddress(com.example.demo.Entities.Address address) {
        if (address.getStreet() != null) {
            String sanitizedStreet = securityUtil.validateAndSanitizeAddress(address.getStreet(), "Street");
            address.setStreet(sanitizedStreet);
        }

        if (address.getCity() != null) {
            String sanitizedCity = securityUtil.validateAndSanitizeCity(address.getCity());
            address.setCity(sanitizedCity);
        }

        if (address.getState() != null) {
            String sanitizedState = securityUtil.validateAndSanitizeState(address.getState());
            address.setState(sanitizedState);
        }

        if (address.getZip() != null) {
            String sanitizedZip = securityUtil.validateAndSanitizeZip(address.getZip());
            address.setZip(sanitizedZip);
        }
    }
}
