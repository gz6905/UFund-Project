package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;


public class User {
    static final String STRING_FORMAT = "User [userName=%s ]";
    @JsonProperty("username") String username;

    /**
     * Creates a user object.
     * 
     * @return the user object
     */
    public User(@JsonProperty("username") String username){
        this.username = username;  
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
     * Returns a string representation of the object
     * 
     * @return the string
     */
    @Override
    public String toString(){
        return String.format(STRING_FORMAT, username);
    }
}