package com.rental.repository;

import com.rental.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.user
            JOIN FETCH r.vehicleCategory
            LEFT JOIN FETCH r.vehicleVariant
            WHERE r.user.id = :userId
            ORDER BY r.createdAt DESC
            """)
    List<Reservation> findByUserIdOrderByCreatedAtDesc(@Param("userId") UUID userId);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.user
            JOIN FETCH r.vehicleCategory
            LEFT JOIN FETCH r.vehicleVariant
            WHERE r.id = :id AND r.user.id = :userId
            """)
    Optional<Reservation> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);
}
