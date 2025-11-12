
package com.atithinivas.bookingnpayment.Booking.and.Payment.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "bookings")
@EntityListeners(AuditingEntityListener.class) // For @CreatedDate and @LastModifiedDate
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bookingId;

    @Column(nullable = false)
    private int userId;

    @Column(nullable = false)
    private UUID hotelId;

    @Column(nullable = false)
    private int roomId;

    @Column( nullable = false)
    private LocalDateTime checkInDate;

    @Column(nullable = false)
    private LocalDateTime checkOutDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status;

    private int paymentId;

    // Auditing fields from ER diagram
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdOn;

    @LastModifiedDate
    private LocalDateTime updatedOn;

    @CreatedBy // <-- ADD THIS
    @Column(length = 255, nullable = false, updatable = false)
    private String createdBy;

    @LastModifiedBy // <-- ADD THIS
    @Column(length = 255)
    private String updatedBy;

    @Version
    @Column(name = "version")
    private Long version;

    public enum Status {
        PENDING,
        CONFIRMED,
        CANCELLED,
        CHECKED_IN,
        COMPLETED
    }

    @PrePersist
    public void setDefaultStatus() {
        if (this.status == null) {
            this.status = Status.PENDING;
        }
    }
}



