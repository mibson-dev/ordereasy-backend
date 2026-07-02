package com.example.ordereasy.controller;

import com.example.ordereasy.DTO.LoginRequestDTO;
import com.example.ordereasy.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody @Valid LoginRequestDTO dto) {
        String token = authService.login(dto.email(), dto.senha());
        return ResponseEntity.ok(token);
    }
}