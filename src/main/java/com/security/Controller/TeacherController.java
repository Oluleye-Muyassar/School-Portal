package com.security.Controller;

import com.security.DTO.UserResponse;
import com.security.Model.Role;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final UserRepo repo;

    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> teachers() {
        List<User> teachers = repo.findByRole(Role.TEACHER);
        List<UserResponse> response = teachers.stream().map(this::mapToUserResponse).toList();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> promoteToAdmin(@PathVariable long id) {
        User teacher = repo.findById(id).orElseThrow(() -> new RuntimeException("teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException("user is not a teacher");
        }
        teacher.setRole(Role.ADMIN);
        User promoted = repo.save(teacher);

        return ResponseEntity.ok(mapToUserResponse(promoted));
    }

    @PutMapping("/{id}/demote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> demoteToTeacher(@PathVariable long id) {
        User admin = repo.findById(id).orElseThrow(() -> new RuntimeException("admin not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("user is not an admin");
        }

        admin.setRole(Role.TEACHER);
        User demoted = repo.save(admin);

        return ResponseEntity.ok(mapToUserResponse(demoted));

    }

        private UserResponse mapToUserResponse (User user){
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
    }


