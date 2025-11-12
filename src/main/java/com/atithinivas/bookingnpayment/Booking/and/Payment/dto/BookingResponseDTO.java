package com.atithinivas.bookingnpayment.Booking.and.Payment.dto;

import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Booking;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;


@Data
public class BookingResponseDTO {

    private int bookingId;
    private int userId;
    private UUID hotelId;
    private int roomId;
    private LocalDateTime checkInDate;
    private LocalDateTime checkOutDate;
    private Booking.Status status;
    private Integer paymentId;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private Long version;


    private String createdBy; // <-- ADD THIS
    private String updatedBy; // <-- ADD THIS



    public static BookingResponseDTO fromEntity(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setBookingId(booking.getBookingId());
        dto.setCreatedBy(booking.getCreatedBy()); // <-- ADD THIS
        dto.setUpdatedBy(booking.getUpdatedBy());
        dto.setUserId(booking.getUserId());
        dto.setHotelId(booking.getHotelId());
        dto.setRoomId(booking.getRoomId());
        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setStatus(booking.getStatus());
        dto.setPaymentId(booking.getPaymentId());
        dto.setCreatedOn(booking.getCreatedOn());
        dto.setUpdatedOn(booking.getUpdatedOn());
        dto.setVersion(booking.getVersion());
        return dto;
    }
}





