package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;

public interface UserDAO {

    /**
     * Creates a new user.
     * 
     * @param user the user to create
     * @return the user object
     * @throws IOException if an error occurs during creation
     */
    User createUser(User user) throws IOException;


    /**
     * Searches for users containing a substring.
     * 
     * @return an array of matching users
     * @throws IOException
     */
    User[] searchUsers(String substring) throws IOException;


    /**
     * Retrieves all users.
     * 
     * @return an array of all users
     * @throws IOException if an error occurs during retrieval
     */
    User[] getUsers() throws IOException;


    /**
     * Updates an existing user.
     * 
     * @param user the updated user object
     * @return the updated user, or null if the user does not exist
     * @throws IOException if an error occurs during update
     */
    User updateUser(User user) throws IOException;

    
    /**
     * Deletes a user by their username.
     * 
     * @param id the username of the user to delete
     * @return true if the user was deleted, false if the user was not found
     * @throws IOException if an error occurs during deletion
     */
    boolean deleteUser(String username) throws IOException;

    /**
     * Adds a need to the given user's basket
     * @param user the user who's basket is being modified
     * @param need the need to add to the basket
     */
    void addToBasket(User user, Need need) throws IOException;

    /**
     * Removes a need from the given user's basket
     * @param user the user who's basket is being modified
     * @param need the need to remove
     * @return the removed need
     * @throws IOException if an error occurs during save();
     */
    Need removeFromBasket(User user, Need need) throws IOException;

    /**
     * Clears a given user's basket
     * @param user the user who's basket is being modified
     * @throws IOException if an error occurs during saving
     */
    void checkoutBasket(User user) throws IOException;

    /**
     * Calculates and returns the total cost of all items in the specified user's basket.
     *
     * @param username the username of the user whose basket total is being calculated
     * @return the total cost of the basket, or 0.0 if the user is not found
     * @throws IOException if an error occurs during data access
     */
    double getTotalBasketCost(User user) throws IOException;
}
