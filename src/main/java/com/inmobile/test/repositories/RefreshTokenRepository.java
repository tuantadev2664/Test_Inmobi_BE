package com.inmobile.test.repositories;

import com.inmobile.test.models.RefreshToken;
import com.inmobile.test.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    boolean existsRefreshTokenByRefreshToken(String refreshToken);
    Optional<RefreshToken> findByRefreshToken(String refreshToken);
    @Transactional
    void deleteByUserId(Long userId);
}
