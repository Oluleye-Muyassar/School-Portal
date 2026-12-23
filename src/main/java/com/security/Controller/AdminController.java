package com.security.Controller;

import com.security.DTO.ChangePasswordRequest;
import com.security.DTO.ChangeRoleRequest;
import com.security.DTO.UserResponse;
import com.security.DTO.UserStatusResponse;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserRepo userRepo;

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserStatusResponse> stats() {
        Object[] stats = userRepo.getUserStatistic();

        return ResponseEntity.ok(new UserStatusResponse(
                toLong(stats[0]),
                toLong(stats[1]),
                toLong(stats[2]),
                toLong(stats[3]),
                toLong(stats[4]),
                toLong(stats[5]),
                toLong(stats[6])));
    }

    @PutMapping("users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> changeRole(@PathVariable long id,@RequestBody ChangeRoleRequest request){

        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("user not found"));

        user.setRole(request.toRole());

        User updatedUser = userRepo.save(user);

        return ResponseEntity.ok(mapToUserResponse(updatedUser));

    }

    @PutMapping("/users/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> enable (@PathVariable long id){

        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("user not found"));

        user.setEnabled(true);
        User enabled = userRepo.save(user);

        return ResponseEntity.ok(mapToUserResponse(enabled));
    }

    @PutMapping("/users/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> disable (@PathVariable long id){

        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("user not found"));

        user.setEnabled(false);
        User disabled = userRepo.save(user);

        return ResponseEntity.ok(mapToUserResponse(disabled));
    }

    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getFirstName() + " " + user.getLastName(),
                user.getRole().name(),
                user.isEnabled(),
                user.getProvider().name(),
                user.getImageUrl());

    }

    private long toLong(Object value){
        return value == null ? 0L : ((Number) value).longValue();
    }

}
