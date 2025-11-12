package com.atithinivas.hotel.roomservice.controller;

import com.atithinivas.hotel.roomservice.dto.HotelDTO;
import com.atithinivas.hotel.roomservice.dto.HotelResponseDTO;
import com.atithinivas.hotel.roomservice.dto.HotelUpdateDTO;
import com.atithinivas.hotel.roomservice.dto.HotelWithRoomsDTO; // NEW IMPORT
import com.atithinivas.hotel.roomservice.dto.SearchRequestDTO; // NEW IMPORT
import com.atithinivas.hotel.roomservice.entity.Hotel;
import com.atithinivas.hotel.roomservice.exception.ResourceNotFoundException;
import com.atithinivas.hotel.roomservice.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    // ✅ NEW: Hotel Search Endpoint
    // Handles GET /api/v1/hotels/search?city=...&checkIn=...
    @GetMapping("/hotels/search")
    public ResponseEntity<List<HotelWithRoomsDTO>> searchHotels(@Valid @ModelAttribute SearchRequestDTO request) {
    	return ResponseEntity.ok(hotelService.searchHotels(request));

        // Positive Flow: 200 OK
    }

    // ✅ Create Hotel
//    @PostMapping
//    public ResponseEntity<HotelDTO> createHotel(
//            @Valid @RequestBody HotelDTO hotel,
//            @RequestHeader("X-Role") String role,
//            @RequestHeader("X-User-Id") int id) {
//
//        if ("HOTELMANAGER".equals(role)) {
//            return ResponseEntity.status(HttpStatus.CREATED).body(hotelService.createHotel(hotel,id));
//        }
//
//        throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
//    }
    @PostMapping("/hotels/create")
    public ResponseEntity<HotelDTO> createHotel(
            @RequestPart("hotel") HotelDTO hotelDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int id) {
    	if ("HOTELMANAGER".equals(role)) { 

        HotelDTO saved = hotelService.createHotel(hotelDTO,id, imageFile);
        return ResponseEntity.ok(saved);
    	}
        throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    }



    // ✅ Get All Hotels
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelDTO>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }
    @GetMapping("/manager")
    public ResponseEntity<List<HotelResponseDTO>> getAllHotelsByManagerId(@RequestHeader("X-Role") String role,@RequestHeader("X-User-Id") int id) {
    	if("HOTELMANAGER".equals(role))
        return ResponseEntity.ok(hotelService.getAllHotelsByManagerId(id));
    	else
    		throw new ResourceNotFoundException("USER Not Authorized to access ", HttpStatus.FORBIDDEN);
    }

    // ✅ Get Hotel by ID
    @GetMapping("/hotels/{hotelId}")
    public ResponseEntity<HotelDTO> getHotelById(@PathVariable UUID hotelId) {
        return ResponseEntity.ok(hotelService.getHotelByHotelId(hotelId));
    }	

    // ✅ Update Hotel
    @PutMapping("/hotels/{hotelId}")
    public ResponseEntity<HotelDTO> updateHotel(@PathVariable UUID hotelId, @Valid @RequestBody HotelUpdateDTO hotel,@RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int id) {
    	 if ("HOTELMANAGER".equals(role)) {
        return ResponseEntity.ok(hotelService.updateHotel(hotelId, hotel,id));
    	 }
    	 throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    }

    // ✅ Delete Hotel
    @DeleteMapping("/hotels/{hotelId}")
    public ResponseEntity<String> deleteHotel(@PathVariable UUID hotelId,@RequestHeader("X-Role") String role,
            @RequestHeader("X-User-Id") int managerId) {
    	if ("HOTELMANAGER".equals(role)) {
        hotelService.deleteHotel(hotelId);
        return ResponseEntity.ok("Hotel deleted successfully");
    	}
    	throw new ResourceNotFoundException("Not Authorized to Use this Field", HttpStatus.FORBIDDEN);
    } 

    // ✅ Get Hotels by Location
    @GetMapping("/hotels/location/{location}")
    public ResponseEntity<List<HotelDTO>> getHotelsByLocation(@PathVariable String location) {
        return ResponseEntity.ok(hotelService.getHotelsByLocation(location));
    }

    // ✅ Get Hotels by Rating
    @GetMapping("/hotels/rating/{rating}")
    public ResponseEntity<List<HotelDTO>> getHotelsByRating(@PathVariable String rating) {
        return ResponseEntity.ok(hotelService.getHotelsByRating(rating));
    }
}