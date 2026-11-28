package com.smartfood.repository;

import com.smartfood.domain.User;

/**
 * Defines storage operations for users.
 */
public interface UserRepository {

    /**
     * Saves a user.
     *
     * @param user the user to save
     */
    void save(User user);

    /**
     * Finds a user by username.
     *
     * @param username the username
     * @return the user, or null if not found
     */
    User findByUsername(String username);

}