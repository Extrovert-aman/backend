package com.atithinivas.hotel.roomservice.service;

import com.atithinivas.hotel.roomservice.dto.HotelDTO;
import com.atithinivas.hotel.roomservice.dto.HotelResponseDTO;
import com.atithinivas.hotel.roomservice.dto.HotelUpdateDTO;
import com.atithinivas.hotel.roomservice.dto.HotelWithRoomsDTO;
import com.atithinivas.hotel.roomservice.dto.SearchRequestDTO;

import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public interface HotelService {
    HotelDTO createHotel(HotelDTO hotelDto,int id,MultipartFile imageFile);
    List<HotelDTO> getAllHotels();
    HotelDTO getHotelByHotelId(UUID id);
    HotelDTO updateHotel(UUID hotelId, HotelUpdateDTO hotelDetails,int managerId);
    void deleteHotel(UUID id);

    // Custom queries
    List<HotelDTO> getHotelsByLocation(String location);
    List<HotelDTO> getHotelsByRating(String rating);

    // NEW: Hotel Search API contract
    List<HotelWithRoomsDTO> searchHotels(SearchRequestDTO request);
//	HotelDTO getHotelByHotelId(String id);
	List<HotelResponseDTO> getAllHotelsByManagerId(int id);
}