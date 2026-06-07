package com.auth.controller;

import com.auth.config.JwtUtils;
import com.auth.dto.AuthResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.RegisterRequest;
import com.auth.entity.User;
import com.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.authenticate(request.getUsername(), request.getPassword());
            String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

            AuthResponse response = new AuthResponse();
            response.setSuccess(true);
            response.setMessage("登录成功");
            response.setUsername(user.getUsername());
            response.setUserId(user.getId());
            response.setRole(user.getRole());
            response.setToken(token);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            AuthResponse response = new AuthResponse();
            response.setSuccess(false);
            response.setMessage(e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

            AuthResponse response = new AuthResponse();
            response.setSuccess(true);
            response.setMessage("注册成功");
            response.setUsername(user.getUsername());
            response.setUserId(user.getId());
            response.setRole(user.getRole());
            response.setToken(token);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            AuthResponse response = new AuthResponse();
            response.setSuccess(false);
            response.setMessage(e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "OK");
        result.put("message", "Rui Tea Auth System is running");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/user-info/{userId}")
    public ResponseEntity<Map<String, Object>> getUserInfo(@PathVariable Long userId) {
        try {
            User user = userService.getUserById(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("id", user.getId());
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
            result.put("email", user.getEmail());
            result.put("phone", user.getPhone());
            result.put("createdAt", user.getCreatedAt());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
