package com.atithinivas.hotel.roomservice.dto;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelResponseDTO {
    private UUID hotelId;      // UUID-style ID
    private String name;
    private String location;
    private List<String> amenities;
    private String rating;
    private int managerId;  // Derived from User entity
    private String imageUrl;
}