package com.atithinivas.reviewservice.pojos;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Booking {
	private int bookingId;
    private int userId;
    private UUID hotelId;
    private int roomId;

}
