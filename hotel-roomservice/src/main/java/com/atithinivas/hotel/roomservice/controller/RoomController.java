package com.atithinivas.hotel.roomservice.controller;

import com.atithinivas.hotel.roomservice.dto.RoomDTO;
import com.atithinivas.hotel.roomservice.dto.RoomUpdateDTO;
import com.atithinivas.hotel.roomservice.entity.Room;
import com.atithinivas.hotel.roomservice.exception.ResourceNotFoundException;
import com.atithinivas.hotel.roomservice.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
// CHANGED: Set a higher-level base for the API version
@RequestMapping("/api/v1")
public class RoomController {

    @Autowired
    private RoomService roomService;
    

    // ✅ Create Room
    // NEW PATH: POST /api/v1/hotels/{hotelId}/rooms
    @PostMapping("/hotels/{hotelId}/rooms")
    public ResponseEntity<RoomDTO> createRoom(@PathVariable UUID hotelId, @Valid @RequestBody RoomDTO room, @RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int id) {
    	if ("HOTELMANAGER".equals(role)) {
    		return ResponseEntity.status(HttpStatus.CREATED).body(roomService.createRoom(hotelId, room));            
        }
    	throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    }

    // ✅ Get All Rooms (Adapted to nested path: /api/v1/hotels/{hotelId}/rooms)
    @GetMapping("/hotels/{hotelId}/rooms")
    public ResponseEntity<List<RoomDTO>> getRoomsByHotelId(@PathVariable UUID hotelId) {
        // Renamed from getAllRooms in the context of a hotel resource
        return ResponseEntity.ok(roomService.getRoomsByHotelId(hotelId));
    }

    // NOTE: The following methods are kept for general CRUD but assume the user still needs them, even if the path structure is less RESTful.

    // ✅ Get Room by Internal ID (Keeping previous functional structure)
    @GetMapping("/hotels/{hotelId}/rooms/{id}")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable int id,@PathVariable UUID hotelId) {
        return ResponseEntity.ok(roomService.getRoomById(id));
    }
    

    // ✅ Update Room (Keeping previous functional structure)
    @PutMapping("/hotels/{hotelId}/rooms/{id}")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable int id, @Valid @RequestBody RoomUpdateDTO room,@PathVariable UUID hotelId , @RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int managerId) {
    	if("HOTELMANAGER".equals(role)) {
    		return ResponseEntity.ok(roomService.updateRoom(id, room,hotelId));
    	}
    	throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    }

    // ✅ Delete Room (Keeping previous functional structure)
    @DeleteMapping("/hotels/{hotelId}/rooms/{id}")
    public ResponseEntity<String> deleteRoom(@PathVariable int id, @RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int managerId){
            	if("HOTELMANAGER".equals(role)) {
            		
            		roomService.deleteRoom(id);
            		return ResponseEntity.ok("Room deleted successfully");
            	}
            	throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
            		
    }

    // ✅ Get Rooms by Availability (Keeping previous functional structure)
    @GetMapping("/hotels/{hotelId}/rooms/availability/{availability}")
    public ResponseEntity<List<RoomDTO>> getRoomsByAvailability(@PathVariable Boolean availability) {
        return ResponseEntity.ok(roomService.getRoomsByAvailability(availability));
    }
}