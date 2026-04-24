package com.nailsart.service;


import com.nailsart.dto.auth.LoginRequestDTO;
import com.nailsart.dto.auth.LoginResponseDTO;
import com.nailsart.dto.auth.RegisterRequestDTO;
import com.nailsart.entity.User;
import com.nailsart.entity.UserRole;
import com.nailsart.repository.UserRepository;
import com.nailsart.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(RegisterRequestDTO request) {

        String email = request.getEmail();

        if (email == null || email.isBlank()) {
            throw new RuntimeException("The email is required");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new RuntimeException("Invalid email format");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("The email address is already registered.");
        }

        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new RuntimeException("The password must be at least 6 characters long");
        }

        UserRole role = roleRepository.findByRoleName("CLIENT")
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        userRepository.save(user);

        return "Successfully registered user";
    }

    public LoginResponseDTO login(LoginRequestDTO request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Incorrect password");
        }

        String token = jwtService.generateToken(user);

        LoginResponseDTO response = new LoginResponseDTO();
        response.setMessage("Successful login");
        response.setToken(token);

        return response;
    }

    public String refreshToken(String token) {
        return jwtService.refreshToken(token);
    }
}
