package com.security.DTO;

public record AuthenticationResponse(

        String token,

        String type,

        String email,

        String role,

        Long userId,

        String firstName,

        String lastName,

        String imageUrl) {


        public AuthenticationResponse(String token, String email, String role, Long userId, String firstName, String lastName, String imageUrl) {

            this(token, "Bearer", email, role, userId,firstName, lastName, imageUrl);
        }

}
