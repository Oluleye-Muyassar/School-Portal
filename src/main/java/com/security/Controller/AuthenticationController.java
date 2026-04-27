package com.security.Controller;

import com.security.DTO.AuthenticationResponse;
import com.security.Model.AuthProvider;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import com.security.Service.AuthenticationService;
import com.security.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserRepo userRepo;
    private final PasswordEncoder encoder;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody com.security.DTO.RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody com.security.DTO.AuthenticationRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody com.security.DTO.ChangePasswordRequest request) {

        User user = userPrincipal.getUser();

        if(user.getProvider() != AuthProvider.LOCAL) {
            throw new IllegalArgumentException("Password change is only allowed for local accounts");
        }

        if (!request.passwordsMatch()) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        if (! encoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(encoder.encode(request.newPassword()));
        userRepo.save(user);

        return ResponseEntity.noContent().build();
    }
}
