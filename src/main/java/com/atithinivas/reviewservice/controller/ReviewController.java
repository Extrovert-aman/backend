package com.atithinivas.reviewservice.controller;
import com.atithinivas.reviewservice.dto.*;
import com.atithinivas.reviewservice.exception.ResourceNotFoundException;
import com.atithinivas.reviewservice.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/*
API endpoints:
GET    /api/v1/reviews
GET    /api/v1/reviews/{reviewId}
GET    /api/v1/reviews/user/{userId}
GET    /api/v1/reviews/hotel/{hotelId}
POST   /api/v1/reviews
PATCH  /api/v1/reviews/{reviewId}            -> guest partial update (comment/rating)
PATCH  /api/v1/reviews/{reviewId}/response   -> manager response (managerResponse + responseDate)
DELETE /api/v1/reviews/{reviewId}
*/

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // GET /api/v1/reviews
    // → Fetch all reviews (admin/general listing)
    @GetMapping
    public ResponseEntity<List<ReviewResponseDto>> getAllReviews(@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    		return ResponseEntity.ok(reviewService.getAllReviews());    		
    	
//    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // GET /api/v1/reviews/{reviewId}
    // → Fetch a specific review by its ID
    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewResponseDto> getReviewById(@PathVariable Long reviewId,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("ADMIN".equals(role)) {
    		return ResponseEntity.ok(reviewService.getReviewById(reviewId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // GET /api/v1/reviews/user/{userId}
    // → Fetch all reviews written by a specific user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewResponseDto>> getReviewsByUser(@PathVariable int userId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(reviewService.getReviewsByUser(userId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // GET /api/v1/reviews/hotel/{hotelId}
    // → Fetch all reviews for a specific hotel
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<List<ReviewResponseDto>> getReviewsByHotel(@PathVariable UUID hotelId,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(reviewService.getReviewsByHotel(hotelId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }
    
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ReviewResponseDto> getReviewsByBookingId(@PathVariable int bookingId,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) { 
    		return ResponseEntity.ok(reviewService.getReviewsByBookingId(bookingId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // POST /api/v1/reviews
    // → Create a new review (by guest)
    @PostMapping
    public ResponseEntity<ReviewResponseDto> createReview(@Valid @RequestBody ReviewRequestDto requestDto, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		ReviewResponseDto created = reviewService.createReview(requestDto);
    		return ResponseEntity.status(HttpStatus.CREATED).body(created);    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // PATCH /api/v1/reviews/{reviewId}
    // → Update review (guest can edit only comment/rating)
    @PatchMapping("/{reviewId}")
    public ResponseEntity<ReviewResponseDto> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewUpdateDto updateDto, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(reviewService.updateReview(reviewId, updateDto));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // PATCH /api/v1/reviews/{reviewId}/response
    // → Add or update manager response for a review
    @PatchMapping("/{reviewId}/response")
    public ResponseEntity<ReviewResponseDto> updateManagerResponse(
            @PathVariable Long reviewId,
            @Valid @RequestBody ManagerResponseDto responseDto,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("HOTELMANAGER".equals(role)) {
    		return ResponseEntity.ok(reviewService.updateManagerResponse(reviewId, responseDto));
    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // DELETE /api/v1/reviews/{reviewId}
    // → Delete a review (admin or internal use)
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.noContent().build();
    }
}