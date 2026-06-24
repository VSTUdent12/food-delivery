package com.fooddelivery.repository;

import com.fooddelivery.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Page<Restaurant> findByActiveTrue(Pageable pageable);
    List<Restaurant> findByCuisineIgnoreCaseAndActiveTrue(String cuisine);
    List<Restaurant> findByRatingGreaterThanEqualAndActiveTrue(Double minRating);
}
