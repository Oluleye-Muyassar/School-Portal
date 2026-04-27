package com.security.Service;

import com.security.DTO.AuthenticationRequest;
import com.security.DTO.AuthenticationResponse;
import com.security.DTO.RegisterRequest;
import com.security.Model.AuthProvider;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import com.security.security.JwtService;
import com.security.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationResponse register (RegisterRequest request) {

        if(userRepo.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.toRole())
                .provider(AuthProvider.LOCAL)
                .emailVerified(false)
                .enabled(true)
                .build();

        userRepo.save(user);

        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthenticationResponse(token,
                user.getEmail(),
                user.getRole().name(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getImageUrl());
    }

    public AuthenticationResponse authenticate (AuthenticationRequest authenticationRequest) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authenticationRequest.email(), authenticationRequest.password())
        );

        User user = userRepo.findByEmail(authenticationRequest.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthenticationResponse(token,
                user.getEmail(),
                user.getRole().name(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getImageUrl());


    }
}
