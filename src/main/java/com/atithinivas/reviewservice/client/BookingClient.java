package com.atithinivas.reviewservice.client;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.atithinivas.reviewservice.pojos.Booking;




@FeignClient(name="bookingPayment")
public interface BookingClient {
	
	@GetMapping("api/v1/bookings/{bookingId}")
    public Optional<Booking> getBookingById(@PathVariable int bookingId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id );

}
