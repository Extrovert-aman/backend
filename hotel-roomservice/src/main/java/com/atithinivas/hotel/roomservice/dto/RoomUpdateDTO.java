package com.atithinivas.hotel.roomservice.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateDTO {
    private int roomId;
    private Boolean availability;
    private String type;
    private Double price;
    private List<String> features;
    private String managerName;  // Maps to createdBy/updatedBy
}