package com.linkflow.linkflow;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UrlRepository extends JpaRepository<Url, Long> {

    // Find a URL using its short code
    Optional<Url> findByShortCode(String shortCode);

    // Find a URL belonging to a specific user
    Optional<Url> findByShortCodeAndOwnerId(
            String shortCode,
            Long ownerId
    );

    // Find all URLs belonging to a specific user
    List<Url> findAllByOwnerId(Long ownerId);

    // Increment clicks and update the last-clicked timestamp
    @Modifying
    @Query("""
        UPDATE Url u
        SET u.clickCount = u.clickCount + 1,
            u.lastClickedAt = CURRENT_TIMESTAMP
        WHERE u.shortCode = :shortCode
    """)
    int incrementClickCount(@Param("shortCode") String shortCode);

}
