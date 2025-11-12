package com.atithinivas.hotel.roomservice.repository;

import com.atithinivas.hotel.roomservice.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HotelRepository extends JpaRepository<Hotel ,UUID> {

    // Required for the search function
    List<Hotel> findByLocation(String location);

    // Optional: find hotels by rating
    List<Hotel> findByRating(String rating);

    // Required for Room creation check
    boolean existsByHotelId(UUID hotelId);
    
//    @Query("SELECT h FROM Hotel h WHERE h.hotelId = :hotelId")
    Optional<Hotel> findByHotelId(UUID hotelId);

	List<Hotel> findAllByManagerId(int id);

}