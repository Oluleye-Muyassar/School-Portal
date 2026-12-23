package com.security.Controller;

import com.security.DTO.ChangePasswordRequest;
import com.security.DTO.UpdateProfileRequest;
import com.security.DTO.UserResponse;
import com.security.Model.Role;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import com.security.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final UserRepo userRepo;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal principal ){

        User user = principal.getUser();

        return ResponseEntity.ok(mapToUserResponse(user));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody UpdateProfileRequest updateProfileRequest){
        User user = principal.getUser();
        user.setFirstName(updateProfileRequest.firstName());
        user.setLastName(updateProfileRequest.lastName());

        User updatedUser = userRepo.save(user);

        return ResponseEntity.ok(mapToUserResponse(updatedUser));
    }

    @GetMapping("/")
    public ResponseEntity<List<UserResponse>> getAllStudents(){
        List<User> students = userRepo.findByRole(Role.STUDENT);

        List<UserResponse> responses = students.stream().map(this::mapToUserResponse).toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("#id == principal.getUser().getId() or hasAnyRole('TEACHER,ADMIN')")
    public ResponseEntity<UserResponse> getStudentById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal){

        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("student not found"));

        if(user.getRole() != Role.STUDENT){
            throw new AccessDeniedException("user is not a student ");
        }

        return ResponseEntity.ok(mapToUserResponse(user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("#id == principal.getUser.id or hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateRequest(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody UpdateProfileRequest request){
        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("Student not found "));

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        User updatedUser = userRepo.save(user);

        return ResponseEntity.ok(mapToUserResponse(updatedUser));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete (@PathVariable Long id){
        User u = userRepo.findById(id).orElseThrow(()-> new RuntimeException("Student not found "));

        if(u.getRole() != Role.STUDENT){
            throw new AccessDeniedException("can only delete student");
        }

        userRepo.delete(u);

        return ResponseEntity.noContent().build();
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
                user.getImageUrl()
        );
    }
}
