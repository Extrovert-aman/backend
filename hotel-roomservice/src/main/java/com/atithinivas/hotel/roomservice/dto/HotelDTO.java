package com.atithinivas.hotel.roomservice.dto;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelDTO {
    private UUID hotelId;      // UUID-style ID
    private String name;
    private String location;
    private String imageUrl;
    private List<String> amenities;
    private String rating;
    private String managerName;  // Derived from User entity
    
}