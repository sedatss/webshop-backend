package com.IPRWC.webshop_backend.security;

import com.IPRWC.webshop_backend.model.User;
import com.IPRWC.webshop_backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);


    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        logger.info("Login attempt by user: {}", username);

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            logger.warn("Login failed: missing username or password");
            return ResponseEntity.badRequest().body(Map.of("error", "Username or password cannot be empty"));
        }

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            logger.warn("Login failed: user '{}' not found", username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not found"));
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            logger.warn("Login failed: invalid password for user '{}'", username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid password"));
        }

        String token = jwtUtil.generateToken(username);
        logger.info("User '{}' logged in successfully", username);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("username", user.getUsername());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        logger.info("Registration attempt by user: {}", username);

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            logger.warn("Registration failed: missing username or password");
            return ResponseEntity.badRequest().body(Map.of("error", "Username or password cannot be empty"));
        }

        if (userRepository.findByUsername(username).isPresent()) {
            logger.warn("Registration failed: missing username or password");
            return ResponseEntity.badRequest().body(Map.of("error", "Username already in use"));
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole("CUSTOMER");

        userRepository.save(newUser);
        logger.info("New user '{}' registered successfully with role '{}'", username, newUser.getRole());


        String token = jwtUtil.generateToken(username);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "role", newUser.getRole(),
                "username", newUser.getUsername()
        ));
    }

}
