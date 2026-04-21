package com.hotelbook.service;

import com.hotelbook.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.hotelbook.repository.HotelRepository;
import com.hotelbook.entity.Hotel;
import java.util.List;

@Service
public class HotelService {
    private static final Logger logger = LoggerFactory.getLogger(HotelService.class);

    private HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public List<Hotel> getAllHotels() {
        logger.debug("Fetching all hotels");
        List<Hotel> hotels = hotelRepository.findAll();
        logger.debug("Found {} hotels", hotels.size());
        return hotels;
    }

    public Hotel getHotelById(int id) {
        logger.debug("Fetching hotel by id: {}", id);
        return hotelRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Hotel with id {} not found", id);
                    return new ResourceNotFoundException("Hotel with id " + id + " not found");
                });
    }

    public Hotel createHotel(Hotel hotel) {
        logger.info("Creating hotel: name={}, location={}", hotel.getName(),
                hotel.getLocation());
        Hotel saved = hotelRepository.save(hotel);
        logger.info("Hotel created successfully with id: {}", saved.getId());
        return saved;
    }
}
