package com.pmc.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByIdAndRole(Long id, Role role);

    @Query("""
        SELECT u FROM User u
        WHERE u.role = :role
        AND (:status IS NULL OR u.status = :status)
        AND (
            :search IS NULL
            OR LOWER(u.fullName) LIKE
                LOWER(CONCAT('%', :search, '%'))
            OR LOWER(u.email) LIKE
                LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<User> searchTeachers(
            @Param("role") Role role,
            @Param("status") UserStatus status,
            @Param("search") String search,
            Pageable pageable);
    
    long countByRole(Role role);

    long countByRoleAndStatus(
            Role role,
            UserStatus status);
}