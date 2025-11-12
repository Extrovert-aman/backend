package com.atithinivas.bookingnpayment.Booking.and.Payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.LoyaltyRequestDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.LoyaltyResponseDTO;

@FeignClient(name="loyaltyService")
public interface LoyaltyClient {

	@PostMapping("/api/v1/loyalty/redeem")
    public LoyaltyResponseDTO redeem(@RequestBody LoyaltyRequestDTO req,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id);
}
