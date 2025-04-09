package com.ufund.api.ufundapi.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    static final String STRING_FORMAT = "User [username=%s, role=%s]";
    
    @JsonProperty("username") 
    private String username;
    
    @JsonProperty("password") 
    private String password;

    @JsonProperty("role") 
    private String role;  // "ADMIN" or "USER"

    @JsonProperty("basket")
    private List<Need> basket;

    public User(@JsonProperty("username") String username,
                @JsonProperty("password") String password,
                @JsonProperty("role") String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.basket = new ArrayList<Need>();
    }


    /**
     * Returns the username.
     * 
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username.
     * 
     * @param username the username to set to
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the password.
     * 
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password.
     * 
     * @param password the password to set to
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the role.
     * 
     * @return the role 
     */
    public String getRole() { 
        return role; 
    }
    
    /**
     * Sets the role.
     * 
     * @param role the role to set to
     */
    public void setRole(String role) { 
        this.role = role; 
    }

    /**
     * Adds a need to the user's funding basket
     * @param need the need to add
     */
    public void addNeed(Need need){
        this.basket.add(need);
    }

    /**
     * Gets a need in a user's basket at the given index
     * @param index
     * @return Need at that index
     */

    public Need getNeed(int index){
        return this.basket.get(index);
    }

    /**
     * Removes a given need from the basket if it exists
     * @param need The need to remove
     * @return The removed need
     */

    public Need removeNeed(Need need) {
        for (int i = 0; i < basket.size(); i++) {
            if (basket.get(i).getId() == need.getId()) {
                return basket.remove(i);
            }}
        return null;
    }

    /**
     * clears the basket
     */
    public void checkout(){
        basket.clear();
    }

    /**
     * @return the size of the basket
     */
    public int getBasketSize(){
        return basket.size();
    }

    /**
     * Retrieves the basket of the user as an array
     * @return The basket as an array of Needs
     */
    public Need[] getBasket() {
        Need[] needs = new Need[basket.size()];
        return basket.toArray(needs);
    }


    /**
     * Returns a string representation of the object
     * 
     * @return the string
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, username, role);
    }


    /**
     * Calculates and returns the total cost of all items in the basket.
     * The cost is determined by multiplying each item's price by its quantity.
     *
     * @return the total cost of all items in the basket
     */
    public double getTotalCost() {
        double total = 0;
        for (Need need : this.basket) {
            total += need.getCost() * need.getQuantity();
        }
        BigDecimal roundedTotal = new BigDecimal(total).setScale(2, RoundingMode.HALF_UP);
        return roundedTotal.doubleValue();
    }
}