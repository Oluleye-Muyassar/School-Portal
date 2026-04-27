package com.security.Model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private AuthProvider provider;

    private String providerId;

    private String imageUrl;

    private boolean enabled = true;

    private boolean emailVerified = false ;

    private boolean accountLocked = false;

    private LocalDateTime lastLogin;

    private String getFullName() {
        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }

    public void linkProvider(AuthProvider provider, String providerId, String imageUrl){
        this.provider = provider;
        this.providerId = providerId;
        if(this.imageUrl == null){
            this.imageUrl = imageUrl;
        }
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

}
