package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    static final String STRING_FORMAT = "User [username=%s, role=%s]";
    
    @JsonProperty("username") 
    private String username;
    
    @JsonProperty("password") 
    private String password;

    @JsonProperty("role") 
    private String role;  // "ADMIN" or "USER"

    public User(@JsonProperty("username") String username,
                @JsonProperty("password") String password,
                @JsonProperty("role") String role) {
        this.username = username;
        this.password = password;
        this.role = role;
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
     * Returns a string representation of the object
     * 
     * @return the string
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, username, role);
    }
}