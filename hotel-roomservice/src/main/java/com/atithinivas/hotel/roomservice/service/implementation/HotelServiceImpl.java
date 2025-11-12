package com.atithinivas.hotel.roomservice.service.implementation;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.atithinivas.hotel.roomservice.dto.HotelDTO;
import com.atithinivas.hotel.roomservice.dto.HotelResponseDTO;
import com.atithinivas.hotel.roomservice.dto.HotelUpdateDTO;
import com.atithinivas.hotel.roomservice.dto.HotelWithRoomsDTO; // NEW IMPORT
import com.atithinivas.hotel.roomservice.dto.RoomDTO; // NEW IMPORT
import com.atithinivas.hotel.roomservice.dto.SearchRequestDTO; // NEW IMPORT
import com.atithinivas.hotel.roomservice.entity.Hotel;
import com.atithinivas.hotel.roomservice.entity.Room; // NEW IMPORT
import com.atithinivas.hotel.roomservice.exception.ResourceNotFoundException;
import com.atithinivas.hotel.roomservice.repository.HotelRepository;
import com.atithinivas.hotel.roomservice.repository.RoomRepository; // NEW IMPORT
import com.atithinivas.hotel.roomservice.service.HotelService;

@Service
public class HotelServiceImpl implements HotelService {
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository; // NEW DEPENDENCY
    
    @Value("${file.upload-dir}")
    private String uploadDir;

    // Constructor injection is the preferred way for dependencies
    // UPDATED Constructor to include RoomRepository
    public HotelServiceImpl(HotelRepository hotelRepository, RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    // --- Private Mapping Methods ---

    /** Converts HotelDTO to Hotel Entity. Assumes default user if managerName is not provided. */
    private Hotel convertToEntity(HotelDTO dto) {
        // NOTE: createdBy/updatedBy are being populated from the DTO's managerName field.
        String user = dto.getManagerName() != null && !dto.getManagerName()
                .isEmpty() ? dto.getManagerName() : "ADMIN_DEFAULT";
        return Hotel.builder()
                .hotelId(dto.getHotelId())
                .name(dto.getName())
                .location(dto.getLocation())
                .amenities(dto.getAmenities())
                .rating(dto.getRating())
                .createdBy(user)
                .updatedBy(user)
                .build();
    }

    /** Converts Hotel Entity to HotelDTO. Assumes createdBy is the manager's name for the DTO. */
    private HotelDTO convertToDTO(Hotel entity) {
        return HotelDTO.builder()
                .hotelId(entity.getHotelId())
                .name(entity.getName())
                .location(entity.getLocation())
                .amenities(entity.getAmenities()) 
                .rating(entity.getRating())
                .managerName(entity.getCreatedBy()) // Assuming createdBy is the manager
                .imageUrl(entity.getImageUrl())     // ✅ include image URL
                .build();
    }


    private HotelResponseDTO convertToResponseDTO(Hotel entity) {
        return HotelResponseDTO.builder()
                .hotelId(entity.getHotelId())
                .name(entity.getName())
                .location(entity.getLocation())
                .amenities(entity.getAmenities())
                .rating(entity.getRating())
                .managerId(entity.getManagerId())
                .imageUrl(entity.getImageUrl())     // ✅ include image URL
                .build();
    }



    //  Maps Room Entity to Room DTO
    private RoomDTO convertRoomToDTO(Room entity) {
        return RoomDTO.builder()
                .roomId(entity.getRoomId())
                .hotelId(entity.getHotel().getHotelId())
                .availability(entity.getAvailability())
                .type(entity.getType())
                .price(entity.getPrice())
                .features(entity.getFeatures())
                .managerName(entity.getCreatedBy())
                .build();
    }

    private Hotel convertImageToEntity(HotelDTO dto) {
        // map DTO → Entity
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setLocation(dto.getLocation());
        return hotel;
    }

    private HotelDTO convertImageToDTO(Hotel entity) {
        // map Entity → DTO
        HotelDTO dto = new HotelDTO();
        dto.setName(entity.getName());
        dto.setLocation(entity.getLocation());
        dto.setImageUrl(entity.getImageUrl());
        return dto;
    }

    //  Search Implementation ---
    @Override
    public List<HotelWithRoomsDTO> searchHotels(SearchRequestDTO request) {
        // 1. Search Hotels by Location (City parameter from DTO)
        List<Hotel> matchingHotels = hotelRepository.findByLocation(request.getCity());

        // 2. Filter and Map Results
        return matchingHotels.stream()
                .map(hotel -> {
                    // Convert Hotel Entity details into the composite DTO
                    HotelWithRoomsDTO dto = HotelWithRoomsDTO.builder()
                            .hotelId(hotel.getHotelId())
                            .name(hotel.getName())
                            .location(hotel.getLocation())
                            .rating(hotel.getRating())
                            .amenities(hotel.getAmenities())
                            .build();

                    // 3. Find available rooms for this hotel
                    // SIMPLIFIED LOGIC: Find all rooms associated with the hotelId that are marked 'available=true'.
                    List<Room> availableRooms = roomRepository.findByHotel_HotelId(hotel.getHotelId()).stream()
                            .filter(Room::getAvailability)
                            .collect(Collectors.toList());

                    // Convert Room Entities to RoomDTOs
                    List<RoomDTO> roomDTOs = availableRooms.stream()
                            .map(this::convertRoomToDTO)
                            .collect(Collectors.toList());

                    dto.setAvailableRooms(roomDTOs);
                    return dto;
                })
                .filter(dto -> !dto.getAvailableRooms().isEmpty()) // Only return hotels that have available rooms
                .collect(Collectors.toList());
    }

    // --- Existing CRUD Implementations ---

    @Override
    public HotelDTO createHotel(HotelDTO request, int managerId, MultipartFile imageFile) {
        Hotel hotelEntity = new Hotel();
        hotelEntity.setAmenities(request.getAmenities());
        hotelEntity.setHotelId(request.getHotelId());
        hotelEntity.setLocation(request.getLocation());
        hotelEntity.setRating(request.getRating());
        hotelEntity.setName(request.getName());
        hotelEntity.setManagerId(managerId);

        // ✅ Handle image upload safely
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Ensure directory exists
                File directory = new File(uploadDir);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // Generate unique filename
                String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();

                // Build full path
                Path filePath = Paths.get(uploadDir, fileName);

                // Save file
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // Save relative URL in DB (served via /uploads/** mapping)
                hotelEntity.setImageUrl("/uploads/images/" + fileName);

            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image: " + e.getMessage(), e);
            }
        }

        Hotel saved = hotelRepository.save(hotelEntity);
        return convertImageToDTO(saved);
    }

    @Override
    public List<HotelDTO> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public HotelDTO getHotelByHotelId(UUID hotelId) {
        Hotel hotel = hotelRepository.findByHotelId(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId,HttpStatus.NOT_FOUND));
        return convertToDTO(hotel);
    }

    @Override 
    public HotelDTO updateHotel(UUID hotelId, HotelUpdateDTO hotelDetails,int managerId) {
        Hotel existingHotel = hotelRepository.findByHotelId(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId,HttpStatus.NOT_FOUND));

        // Update mutable business fields from the request (hotelDetails)
        // Note: The controller sends a full Hotel entity in the request body for PUT.
        if(existingHotel.getManagerId()!=managerId) {
        	throw new ResourceNotFoundException("Cannot Update Other manager Hotels",HttpStatus.FORBIDDEN);
        }
        existingHotel.setName(hotelDetails.getName());
        existingHotel.setLocation(hotelDetails.getLocation());
        existingHotel.setAmenities(hotelDetails.getAmenities());
        existingHotel.setRating(hotelDetails.getRating());

        // Set the updatedBy field
        if (hotelDetails.getUpdatedBy() != null && !hotelDetails.getUpdatedBy().isEmpty()) {
            existingHotel.setUpdatedBy(hotelDetails.getUpdatedBy());
        } else {
            // Fallback to the original creator or default if updatedBy is not supplied
            existingHotel.setUpdatedBy(existingHotel.getCreatedBy() != null ? existingHotel.getCreatedBy() : "ADMIN_DEFAULT");
        }

        // PreUpdate will handle updatedOn
        Hotel updated = hotelRepository.save(existingHotel);
        return convertToDTO(updated);
    }

    @Override
    public void deleteHotel(UUID id) {
        Hotel hotel=hotelRepository.findById(id).orElseThrow(
        		()->new ResourceNotFoundException("Hotel Not Found",HttpStatus.NOT_FOUND)
        		);
        hotelRepository.deleteById(id);
    }

    // --- Custom Queries Implementations (using new repository methods) ---

    @Override
    public List<HotelDTO> getHotelsByLocation(String location) {
        return hotelRepository.findByLocation(location).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HotelDTO> getHotelsByRating(String rating) {
        return hotelRepository.findByRating(rating).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public HotelRepository getHotelRepository() {
        return hotelRepository;
    }

	@Override
	public List<HotelResponseDTO> getAllHotelsByManagerId(int id) {
		return hotelRepository.findAllByManagerId(id).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
	}
}