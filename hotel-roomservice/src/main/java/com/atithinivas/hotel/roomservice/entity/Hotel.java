package com.atithinivas.hotel.roomservice.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "hotels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID hotelId;
    
    @Column(nullable = false)
    private int managerId; 

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    @Size(max = 255)
    private String location;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<String> amenities;
    
    @NotBlank(message = "Image URL cannot be blank")
    @Size(max = 500, message = "Image URL must be less than 500 characters")
    @Column(name = "image_url")
    private String imageUrl;


    // CORRECTED: Validation for a single digit 0, 1, 2, 3, 4, or 5
    @Pattern(regexp = "^[0-5]$", message = "Rating must be between 0 and 5")
    private String rating;

    @NotBlank
    private String createdBy;

    private LocalDateTime createdOn;
    private String updatedBy;
    private LocalDateTime updatedOn;

    @Version
    @JsonIgnore
    private Long version;


    @PrePersist
    public void prePersist() {
        createdOn = LocalDateTime.now();
        updatedOn = LocalDateTime.now();
        if (createdBy == null) {
            createdBy = "SYSTEM"; // fallback
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedOn = LocalDateTime.now();
    }


}