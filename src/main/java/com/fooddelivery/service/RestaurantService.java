package com.fooddelivery.service;

import com.fooddelivery.dto.request.RestaurantRequest;
import com.fooddelivery.dto.response.RestaurantResponse;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public Page<RestaurantResponse> getActiveRestaurants(Pageable pageable) {
        return restaurantRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    public List<RestaurantResponse> getByCuisine(String cuisine) {
        return restaurantRepository.findByCuisineIgnoreCaseAndActiveTrue(cuisine)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<RestaurantResponse> getByMinRating(Double minRating) {
        return restaurantRepository.findByRatingGreaterThanEqualAndActiveTrue(minRating)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RestaurantResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public RestaurantResponse create(RestaurantRequest request) {
        Restaurant r = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .cuisine(request.getCuisine())
                .rating(request.getRating() != null ? request.getRating() : 0.0)
                .build();
        return toResponse(restaurantRepository.save(r));
    }

    @Transactional
    public RestaurantResponse update(Long id, RestaurantRequest request) {
        Restaurant r = findOrThrow(id);
        r.setName(request.getName());
        r.setAddress(request.getAddress());
        r.setCuisine(request.getCuisine());
        if (request.getRating() != null) r.setRating(request.getRating());
        return toResponse(restaurantRepository.save(r));
    }

    @Transactional
    public void delete(Long id) {
        Restaurant r = findOrThrow(id);
        r.setActive(false);
        restaurantRepository.save(r);
    }

    private Restaurant findOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
    }

    private RestaurantResponse toResponse(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId()).name(r.getName()).address(r.getAddress())
                .cuisine(r.getCuisine()).rating(r.getRating()).active(r.getActive())
                .createdAt(r.getCreatedAt()).createdBy(r.getCreatedBy())
                .build();
    }
}
