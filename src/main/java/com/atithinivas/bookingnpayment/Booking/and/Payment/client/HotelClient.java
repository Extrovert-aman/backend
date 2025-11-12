package com.atithinivas.bookingnpayment.Booking.and.Payment.client;

import java.util.Optional;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.atithinivas.bookingnpayment.Booking.and.Payment.pojos.Hotel;
import com.atithinivas.bookingnpayment.Booking.and.Payment.pojos.Room;

@FeignClient(name = "hotelService")
public interface HotelClient {
	
	@GetMapping("api/v1/hotels/{id}")
    Optional<Hotel> getHotelById(@PathVariable UUID id);
	
	@GetMapping("api/v1/hotels/{hotelId}/rooms/{id}")
    Optional<Room> getRoomById(@PathVariable int id,@PathVariable UUID hotelId);

}
