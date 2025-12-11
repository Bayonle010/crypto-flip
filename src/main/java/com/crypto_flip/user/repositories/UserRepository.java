package com.crypto_flip.user.repositories;

import com.crypto_flip.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByPhoneNumber(String phoneNumber);

    // Page<User> findByWallet_Tier_Level(int level, Pageable pageable);
    @Query("""
        SELECT u
        FROM Wallet w
        JOIN w.user u
        WHERE w.tier.level = :level
    """)
    Page<User> findUsersByTierLevel(@Param("level") int level, Pageable pageable);

    @Query("""
        SELECT u FROM User u 
        JOIN u.roles r 
        WHERE r.authority = 'ROLE_ADMIN'
    """)
    List<User> findAllAdmins();
}
