package com.security.DTO;

public record UserStatusResponse(
        long totalUsers,
        long totalStudents,
        long totalTeachers,   // role = 'TEACHER'
        long totalAdmins,     // role = 'ADMIN'
        long activeUsers,     // enabled = true
        long oauth2Users,     // provider != 'LOCAL'
        long localUsers
) {
}
