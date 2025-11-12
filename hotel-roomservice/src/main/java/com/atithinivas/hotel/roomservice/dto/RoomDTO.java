package com.atithinivas.hotel.roomservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomDTO {
    private int roomId;
    private UUID hotelId;
    private Boolean availability;
    private String type;
    private Double price;
    private List<String> features;
    private String managerName;  // Maps to createdBy/updatedBy
}