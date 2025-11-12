
package com.atithinivas.hotel.roomservice.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelUpdateDTO {
    private String name;
    private String location;
    private List<String> amenities;
    private String rating;
    private String updatedBy;
}
