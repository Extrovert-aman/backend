package com.atithinivas.loyaltyservice.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RedeemResponseDto {
    private Boolean isSuccess;
    private String message;
    private Long newBalance;
    private String txnCode;
}