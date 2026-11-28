package com.smartfood.repository;

import com.smartfood.domain.Driver;
import java.util.List;

/**
 * Defines storage operations for delivery drivers.
 */
public interface DriverStore {

    /**
     * Saves a new driver or updates an existing one.
     *
     * @param driver the driver to save
     */
    void save(Driver driver);

    /**
     * Finds a driver by ID.
     *
     * @param id the driver ID
     * @return the driver, or null if not found
     */
    Driver findById(String id);

    /**
     * Returns all drivers.
     *
     * @return list of all drivers
     */
    List<Driver> findAll();

    /**
     * Returns drivers that are currently available.
     *
     * @return list of available drivers
     */
    List<Driver> findAvailableDrivers();
}