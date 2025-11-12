package com.atithinivas.hotel.roomservice.service.implementation;

import com.atithinivas.hotel.roomservice.dto.RoomDTO;
import com.atithinivas.hotel.roomservice.dto.RoomUpdateDTO;
import com.atithinivas.hotel.roomservice.entity.Hotel;
import com.atithinivas.hotel.roomservice.entity.Room;
import com.atithinivas.hotel.roomservice.repository.HotelRepository;
import com.atithinivas.hotel.roomservice.repository.RoomRepository;
import com.atithinivas.hotel.roomservice.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    // Constructor injection for dependencies
    public RoomServiceImpl(RoomRepository roomRepository, HotelRepository hotelRepository) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
    }

    // --- Private Mapping Methods ---

    private Room convertToEntity(RoomDTO dto) {
        String user = dto.getManagerName() != null && !dto.getManagerName().isEmpty() ? dto.getManagerName() : "ADMIN_DEFAULT";

        Hotel hotel = hotelRepository.findByHotelId(dto.getHotelId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found with ID: " + dto.getHotelId()));

        return Room.builder()
                .availability(dto.getAvailability())
                .type(dto.getType())
                .price(dto.getPrice())
                .features(dto.getFeatures())
                .createdBy(user)
                .updatedBy(user)
                .hotel(hotel) // ✅ set actual Hotel entity
                .build();
    }


    private RoomDTO convertToDTO(Room entity) {
        return RoomDTO.builder()
                .roomId(entity.getRoomId())
                .hotelId(entity.getHotel().getHotelId()) // ✅ extract UUID from Hotel
                .availability(entity.getAvailability())
                .type(entity.getType())
                .price(entity.getPrice())
                .features(entity.getFeatures())
                .managerName(entity.getCreatedBy())
                .build();
    }


    // --- CRUD Implementations ---

    @Override
    public RoomDTO createRoom(UUID hotelId, RoomDTO request) {
        // NEGATIVE FLOW: Check if the Hotel exists (404 Not Found scenario)
        if (!hotelRepository.existsByHotelId(hotelId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found with ID: " + hotelId);
        }

        // Ensure the room is associated with the hotelId from the path
        request.setHotelId(hotelId);
        request.setAvailability(true);

        Room roomEntity = convertToEntity(request);


        Room saved = roomRepository.save(roomEntity);
        return convertToDTO(saved);
    }

    @Override
    public List<RoomDTO> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RoomDTO getRoomById(int id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found with ID: " + id));
        return convertToDTO(room);
    }

    @Override
    public RoomDTO updateRoom(int id, RoomUpdateDTO roomDetails,UUID hotelId) {
    	Hotel hotel = hotelRepository.findByHotelId(hotelId)
    		    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));


        Room existingRoom = roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found with ID: " + id));
        existingRoom.setHotel(hotel);

        existingRoom.setAvailability(roomDetails.getAvailability());
        existingRoom.setType(roomDetails.getType());
        existingRoom.setPrice(roomDetails.getPrice());
        existingRoom.setFeatures(roomDetails.getFeatures());

        // Set the updatedBy field

            existingRoom.setUpdatedBy(existingRoom.getCreatedBy() != null ? existingRoom.getCreatedBy() : "ADMIN_DEFAULT");
        
        Room updated = roomRepository.save(existingRoom);
        return convertToDTO(updated);
    }

    @Override
    public void deleteRoom(int id) {
        if (!roomRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found with ID: " + id);
        }
        roomRepository.deleteById(id);
    }

    // --- Custom Queries Implementations ---

    @Override
    public List<RoomDTO> getRoomsByHotelId(UUID hotelId) {
        return roomRepository.findByHotel_HotelId(hotelId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomDTO> getRoomsByAvailability(Boolean availability) {
        return roomRepository.findByAvailability(availability).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}