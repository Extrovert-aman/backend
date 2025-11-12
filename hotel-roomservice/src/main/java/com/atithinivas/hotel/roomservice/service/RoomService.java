package com.atithinivas.hotel.roomservice.service;

import com.atithinivas.hotel.roomservice.dto.RoomDTO;
import com.atithinivas.hotel.roomservice.dto.RoomUpdateDTO;
import com.atithinivas.hotel.roomservice.entity.Room;

import java.util.List;
import java.util.UUID;

public interface RoomService {

    // UPDATED: Accepts hotelId from the URL path for nested resource creation
    RoomDTO createRoom(UUID hotelId, RoomDTO request);

    List<RoomDTO> getAllRooms();
    RoomDTO getRoomById(int id);
    RoomDTO updateRoom(int id, RoomUpdateDTO roomDetails, UUID hotelId);
    void deleteRoom(int id);

    // Custom queries
    List<RoomDTO> getRoomsByHotelId(UUID hotelId);
    List<RoomDTO> getRoomsByAvailability(Boolean availability);
}