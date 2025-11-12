package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoyaltyResponseDTO {
    private Boolean isSuccess;
    private String message;
    private Long newBalance;
    private String txnCode;
}