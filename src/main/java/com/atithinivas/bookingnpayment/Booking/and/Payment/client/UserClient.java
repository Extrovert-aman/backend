package com.atithinivas.bookingnpayment.Booking.and.Payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.atithinivas.bookingnpayment.Booking.and.Payment.pojos.User;


@FeignClient(name="UserService")
public interface UserClient {
	
	@GetMapping("/api/v1/users")
    public ResponseEntity<User> getUserById(@RequestHeader("X-User-Id") String headerUserId,
            @RequestHeader("X-Role") String role);

}
