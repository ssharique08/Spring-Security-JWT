package com.example.spring_security_day1.controller;

import com.example.spring_security_day1.entity.Users;
import com.example.spring_security_day1.service.JwtService;
import com.example.spring_security_day1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/hello")
    public String hello() {
        return "Hello world!!";
    }

    @PostMapping("/register")
    public Users registerUser(@RequestParam String name, @RequestParam String email, @RequestParam String password, @RequestParam(required = false) List<String> roles) {
        return userService.registerUser(name, email, password, roles);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestParam String email, @RequestParam String password) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        );
        
        UserDetails userDetails = User.withUsername(email)
            .password(password)
            .roles("USER")
            .build();
        String token = jwtService.generateToken(userDetails);
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("email", email);
        return response;
    }

    @GetMapping("/home")
    public String home() {
        return "Welcome to the home page!";
    }

    @GetMapping("/user/dashboard")
    public String userDashboard() {
        return "Welcome to the user dashboard!";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "Welcome to the admin dashboard!";
    }
}
