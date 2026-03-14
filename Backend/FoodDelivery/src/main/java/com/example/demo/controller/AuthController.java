package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.AuthResponse;
import com.example.demo.model.RefreshToken;
import com.example.demo.service.UserService;
import com.example.demo.service.JwtService;
import com.example.demo.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(UserService userService,
                          JwtService jwtService,
                          RefreshTokenService refreshTokenService) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        String fullName = body.get("fullName");
        String phone = body.get("phone");

        if (userService.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
        }

        User user = userService.registerUser(fullName, email, password, phone);

        // Default role USER
        String role = "USER";
        String token = jwtService.generateToken(user.getEmail(), List.of(role));
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

//        return ResponseEntity.ok(Map.of(
//                "token", token,
//                "role", role,
//                "refreshToken", refreshToken.getToken()
//        ));
        AuthResponse response = new AuthResponse(); 
        response.setUserId(user.getId()); 
        response.setFullName(user.getFullName()); 
        response.setEmail(user.getEmail()); 
        response.setPhone(user.getPhone()); 
        response.setRole(role); 
        response.setToken(token); 
        response.setRefreshToken(refreshToken.getToken()); 
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        return userService.findByEmail(email)
                .filter(u -> u.getPassword().equals(password)) // TODO: replace with BCrypt
                .map(user -> {
                    // Extract first role from user entity
                    String role = user.getRoles().iterator().next().getRol();
                    String token = jwtService.generateToken(user.getEmail(), List.of(role));
                    RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

//                    return ResponseEntity.ok(Map.of(
//                            "token", token,
//                            "role", role,
//                            "refreshToken", refreshToken.getToken()
//                    ));
                    AuthResponse response = new AuthResponse();
                    response.setUserId(user.getId()); 
                    response.setFullName(user.getFullName()); 
                    response.setEmail(user.getEmail()); 
                    response.setPhone(user.getPhone()); 
                    response.setRole(role); 
                    response.setToken(token); 
                    response.setRefreshToken(refreshToken.getToken()); 
                    
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(null));
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (jwtService.validateToken(token)) {
            List<String> roles = jwtService.extractRoles(token);
            return ResponseEntity.ok(Map.of("roles", roles));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshTokenStr = body.get("refreshToken");

        return refreshTokenService.findByToken(refreshTokenStr)
                .filter(rt -> refreshTokenService.validateRefreshToken(refreshTokenStr))
                .map(rt -> {
                    String role = rt.getUser().getRoles().iterator().next().getRol();
                    String newToken = jwtService.generateToken(rt.getUser().getEmail(), List.of(role));
                    return ResponseEntity.ok(Map.of("token", newToken, "role", role));
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid refresh token")));
    }
}
