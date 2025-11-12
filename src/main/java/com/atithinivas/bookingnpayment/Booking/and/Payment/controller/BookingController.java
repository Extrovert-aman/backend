package com.atithinivas.bookingnpayment.Booking.and.Payment.controller;

import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.BookingRequestDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.BookingResponseDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.exception.ResourceNotFoundException;
import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Booking;
import com.atithinivas.bookingnpayment.Booking.and.Payment.service.BookingService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public List<BookingResponseDTO> getAllBookings(@RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int id) {
    	if("HOTELMANAGER".equals(role)) {
    		return bookingService.getAllBookings();
    	}
    	throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable Integer bookingId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id ) {
    	if("USER".equals(role)) {
    		return bookingService.getBookingById(bookingId)
    				.map(ResponseEntity::ok)
    				.orElse(ResponseEntity.notFound().build());        
    	}
    	throw new ResourceNotFoundException("User Not Authorized", HttpStatus.UNAUTHORIZED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByUserId(@PathVariable Integer userId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id")int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(bookingService.getBookingsByUserId(userId));    		
    	}
    	throw new ResourceNotFoundException("User not Authorized", HttpStatus.UNAUTHORIZED);
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByRoomId(@PathVariable Integer roomId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("HOTELMANAGER".equals(role)) {
    		return ResponseEntity.ok(bookingService.getBookingsByRoomId(roomId)); 
    	}
    	throw new ResourceNotFoundException("User Not Authorized", HttpStatus.UNAUTHORIZED);
    }
    		
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByHotelId(@PathVariable UUID hotelId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("HOTELMANAGER".equals(role)) {
    		return ResponseEntity.ok(bookingService.getBookingsByHotelId(hotelId));    		
    	}
    	throw new ResourceNotFoundException("User Not Authorized", HttpStatus.UNAUTHORIZED);
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequestDTO request,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
        try {
        	if("USER".equals(role)) {
        		BookingResponseDTO savedBooking = bookingService.createBooking(request,id);
        		return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);	
        	}
        	throw new ResourceNotFoundException("User Not Authorized", HttpStatus.UNAUTHORIZED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating booking: " + e.getMessage());
        }
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<?> updateBooking(@PathVariable Integer bookingId, @RequestBody Map<String, Object> updates, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
        try {
        	if("USER".equals(role)) {
        		Booking.Status status = updates.containsKey("status") ? Booking.Status.valueOf(((String) updates.get("status")).toUpperCase()) : null;
        		Integer paymentId = updates.containsKey("payment_id") ? (Integer) updates.get("payment_id") : null;
        		
        		BookingResponseDTO updatedBooking = bookingService.updateBooking(bookingId, status, paymentId);
        		return ResponseEntity.ok(updatedBooking);        		
        	}
        	throw new ResourceNotFoundException("User Not Authorised", HttpStatus.UNAUTHORIZED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status or payment_id value provided.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Integer bookingId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
        try {
            bookingService.deleteBooking(bookingId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Handles validation exceptions from @Valid
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }
}