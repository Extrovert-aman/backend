package com.atithinivas.reviewservice.repository;

import com.atithinivas.reviewservice.dto.ReviewResponseDto;
import com.atithinivas.reviewservice.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {

    // Fetch all reviews written by a specific user
    List<ReviewEntity> findByUserId(int userId);

    // Fetch all reviews for a specific hotel
    List<ReviewEntity> findByHotelId(UUID hotelId);

	Optional<ReviewEntity> findByBookingId(int bookingId);
}