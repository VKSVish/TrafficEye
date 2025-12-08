package com.trafficeye.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.trafficeye.model.Officer;
import com.trafficeye.repository.OfficerRepository;
import com.trafficeye.security.JwtUtils;
import com.trafficeye.security.UserDetailsImpl;
import com.trafficeye.payload.request.LoginRequest;
import com.trafficeye.payload.request.SignupRequest;
import com.trafficeye.payload.response.JwtResponse;
import com.trafficeye.payload.response.MessageResponse;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    OfficerRepository officerRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getBadgeNumber(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRank(),
                roles));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signUpRequest) {
        if (officerRepository.existsByBadgeNumber(signUpRequest.getBadgeNumber())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Badge Number is already taken!"));
        }

        Officer officer = new Officer();
        officer.setBadgeNumber(signUpRequest.getBadgeNumber());
        officer.setName(signUpRequest.getName());
        officer.setRank(signUpRequest.getRank());
        officer.setRole(signUpRequest.getRole()); // e.g. ROLE_ADMIN or ROLE_OFFICER
        officer.setPassword(encoder.encode(signUpRequest.getPassword()));

        officerRepository.save(officer);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
