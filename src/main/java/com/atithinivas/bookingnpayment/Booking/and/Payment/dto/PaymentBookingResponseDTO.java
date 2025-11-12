package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;

import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Booking;
import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Payment;

import lombok.Data;

@Data
public class PaymentBookingResponseDTO {

    private PaymentResponseDTO payment;
    private BookingResponseDTO booking;

    public static PaymentBookingResponseDTO fromDTOs(PaymentResponseDTO payment, BookingResponseDTO booking) {
        PaymentBookingResponseDTO response = new PaymentBookingResponseDTO();
        response.setPayment(payment);
        response.setBooking(booking);
        return response;
    }

}
