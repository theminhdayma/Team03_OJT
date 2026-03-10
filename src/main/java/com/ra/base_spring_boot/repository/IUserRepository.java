package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.model.constants.Provider;
import com.ra.base_spring_boot.model.constants.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<User, Long>
{
    boolean existsByEmail(String email);
    User findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.dateVerify IS NULL AND u.createdAt <= :threshold")
    List<User> findUnverifiedUsersBefore(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT u FROM User u " +
            "JOIN u.roles r " +
            "WHERE u.status = :status " +
            "AND r.roleName <> 'ROLE_ADMIN'")
    List<User> findUsersByStatusExcludingAdmin(@Param("status") Status status);

    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN u.roles r
            WHERE r.roleName = 'ROLE_USER'
              AND u.status = 'ACTIVE'
              AND CONCAT(u.firstName, u.lastName) LIKE %:name%
        """)
    Page<User> findUsersByNameContainingIgnoreCase(@Param("name") String name, Pageable pageable);
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN u.roles r
            WHERE r.roleName = 'ROLE_USER'
              AND u.status = 'ACTIVE'
              AND u.email LIKE %:email%
        """)
    Page<User> findByEmailContainingIgnoreCase(@Param("email") String email, Pageable pageable);
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN u.roles r
            WHERE r.roleName = 'ROLE_USER'
              AND u.status = 'ACTIVE'
              AND u.phone LIKE %:phone%
        """)
    Page<User> findByPhoneContainingIgnoreCase(@Param("phone") String phone, Pageable pageable);
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.roleName = 'ROLE_USER' AND u.status = 'ACTIVE'")
    Page<User> findAllActive(Pageable pageable);


    Optional<User> findByEmailAndProvider(String email, Provider provider);
}
