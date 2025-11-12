package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class LoyaltyRequestDTO {
    private int userId;
    private Long points;      // to redeem
    private int bookingId; // optional
}