package com.wedding.auth.controller;

import com.wedding.auth.dto.LoginRequest;
import com.wedding.auth.dto.LoginResponse;
import com.wedding.auth.dto.OperatorProfileResponse;
import com.wedding.auth.service.JwtService;
import com.wedding.auth.service.OperatorPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
        );
        OperatorPrincipal principal = (OperatorPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        OperatorProfileResponse profile = new OperatorProfileResponse(
                principal.getId(),
                principal.getUsername(),
                principal.getFullName(),
                principal.getRole()
        );
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), profile));
    }

    @GetMapping("/me")
    public ResponseEntity<OperatorProfileResponse> me(@AuthenticationPrincipal OperatorPrincipal principal) {
        return ResponseEntity.ok(new OperatorProfileResponse(
                principal.getId(),
                principal.getUsername(),
                principal.getFullName(),
                principal.getRole()
        ));
    }
}
