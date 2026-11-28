package com.smartfood.repository;

import com.smartfood.domain.Restaurant;
import java.util.List;

/**
 * Defines storage operations for restaurants.
 */
public interface RestaurantRepository {

    /**
     * Saves a restaurant with its menu.
     *
     * @param restaurant the restaurant to save
     */
    void save(Restaurant restaurant);

    /**
     * Returns all restaurants.
     *
     * @return list of all restaurants
     */
    List<Restaurant> findAll();

    /**
     * Finds a restaurant by name.
     *
     * @param name the restaurant name
     * @return the restaurant, or null if not found
     */
    Restaurant findByName(String name);
}