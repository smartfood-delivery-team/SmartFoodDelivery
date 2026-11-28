package com.smartfood.security;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Hashes and verifies passwords using BCrypt.
 */
public class PasswordHasher {

    /**
     * Creates a password hasher.
     */
    public PasswordHasher() {
        // No initialization required.
    }
    /**
     * Hashes a password with a random salt.
     *
     * @param password the plain password
     * @return the BCrypt hash
     * @throws IllegalArgumentException if the password is empty
     */
    public String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    /**
     * Checks a plain password against a stored hash.
     *
     * @param password the plain password
     * @param storedHash the stored BCrypt hash
     * @return true if the password matches
     */
    public boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        return BCrypt.checkpw(password, storedHash);
    }

}
