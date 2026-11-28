
package com.example.demo.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);

        User savedUser = userRepository.save(user);

        return Map.of(
            "message", "Registration successful",
            "id", savedUser.getId(),
            "name", savedUser.getName(),
            "email", savedUser.getEmail(),
            "password", savedUser.getPassword()
        );
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return "User not found";
        }

        if (!password.equals(user.getPassword())) {
            return "Invalid password";
        }

        String token = jwtService.generateToken(user.getEmail());

        return token;
    }

    @GetMapping("/profile")
    public String profile() {
        return "You are authenticated!";
    }
}
