//package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;
//
//import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Payment;
//import lombok.Data;
//
//
//@Data
//public class PaymentRequestDTO {
//
//    private String userId;
//    private String bookingid;
//    private Double amount;
//    private String paymentMethod;
//
//}


package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;


@Data
public class PaymentRequestDTO {


    @NotNull(message = "Booking ID is required")
    private int bookingId;

    @Nullable
    private Long loyaltyPoints;
    
    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be at least 1")
    private int amount; // As per ER diagram 'amount INT'

    @NotEmpty(message = "Payment method is required")
    private String paymentMethod; // e.g., "CREDIT_CARD", "PAYPAL"

    // Card details (only for validation, not for saving)
    // These fields are optional and only validated if paymentMethod is "CREDIT_CARD"
    private String cardNumber;

    @Pattern(regexp = "^(0[1-9]|1[0-2])/([0-9]{2})$", message = "Expiry date must be in MM/YY format")
    private String expiryDate;

    @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
    private String cvv;
    
    @NotNull(message = "Hotel ID is required")
    private UUID hotelId;

    @NotNull(message = "Room ID is required")
    private int roomId;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date must be in the present or future")
    private LocalDateTime checkInDate;

    @NotNull(message = "Check-out date is required")
    @Future(message = "Check-out date must be in the future")
    private LocalDateTime checkOutDate;

}
