package com.budget.application.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.budget.application.models.User;
import com.budget.application.security.JwtUtil;
import com.budget.application.services.BudgetService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/budget/auth")
public class AuthController {
@Autowired
private JwtUtil jutUtil;

@Autowired
private BudgetService budgetService;
@Autowired
private final AuthenticationManager authenticationManager;
@Autowired
private final UserDetailsService userDetailsService;


@PostMapping("/signup")
public ResponseEntity<User> signup(@RequestBody User user) {
    return ResponseEntity.ok(budgetService.registerUser(user));
}
@PostMapping("/login")
public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.get("username"), request.get("password"))
    );
    final UserDetails userDetails = userDetailsService.loadUserByUsername(request.get("username"));
    final String jwt = jutUtil.generateToken(userDetails);
    return ResponseEntity.ok(Map.of("token", jwt));
}
public AuthController(BudgetService service, AuthenticationManager manager, JwtUtil jwtUtil, @Lazy UserDetailsService details) {
    this.budgetService = service;
    this.authenticationManager = manager;
    this.jutUtil = jwtUtil;
    this.userDetailsService = details;
}
}
