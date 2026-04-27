package com.security.Repo;

import com.security.Model.AuthProvider;
import com.security.Model.Role;
import com.security.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    Long countByRole(Role role);

    List<User> findByRoleAndEnabledTrue(Role role);

    Optional<User> findByEmailAndProvider(String email, AuthProvider provider);

    List<User> findByProvider(AuthProvider provider);

    long countByProvider(AuthProvider provider);

    List<User> findByEnabledTrue();

    List<User> findByEnabledFalse();

    List<User> findByAccountLockedTrue();

    long countByEnabledTrue();

    @Query(value = "SELECT " +
            "COUNT(*) as total, " +
            "SUM(CASE WHEN role = 'STUDENT' THEN 1 ELSE 0 END) as students, " +
            "SUM(CASE WHEN role = 'TEACHER' THEN 1 ELSE 0 END) as teachers, " +
            "SUM(CASE WHEN role = 'ADMIN' THEN 1 ELSE 0 END) as admins, " +
            "SUM(CASE WHEN enabled = true THEN 1 ELSE 0 END) as active, " +
            "SUM(CASE WHEN provider != 'LOCAL' THEN 1 ELSE 0 END) as oauth2, " +
            "SUM(CASE WHEN provider = 'LOCAL' THEN 1 ELSE 0 END) as local " +
            "FROM users",
            nativeQuery = true)
    Object[] getUserStatistic();
}
