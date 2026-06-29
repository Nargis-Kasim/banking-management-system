package org.project.bankingmanagementsystem.service;

import org.project.bankingmanagementsystem.entity.User;
import org.project.bankingmanagementsystem.repository.UserRepository;
import org.project.bankingmanagementsystem.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationConfiguration authenticationConfiguration;


    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuthenticationConfiguration authenticationConfiguration) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationConfiguration = authenticationConfiguration;
    }

    // 1. Handle User Registration
    public String registerUser(User user) {
        if (userRepository.findByUserName(user.getUserName()).isPresent()) {
            throw new RuntimeException("Username is already taken!");
        }
        // Encrypt the password before storing it in MySQL
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");

        userRepository.save(user);
        return "User registered successfully!";
    }

    // 2. Handle user Login & Token Generation
    public String loginUser(String userName, String password) {
        try {
            //Lazily pull the manager directly from the framework configuration at invocation time
            AuthenticationManager authenticationManager = authenticationConfiguration.getAuthenticationManager();
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userName, password)
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid Username or Password");
        }

        User foundUser = userRepository.findByUserName(userName)
                .orElseThrow(() -> new RuntimeException("User Not Found!"));
        return jwtUtil.generateToken(foundUser.getUserName(), foundUser.getRole());
    }
}


