package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;

@Component
public class UserFileDAO implements UserDAO {
    private static final Logger LOG = Logger.getLogger(NeedFileDAO.class.getName());
    private Map<String, User> users;
    private ObjectMapper objectMapper;
    private String filename;

    public UserFileDAO(@Value("${users.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    private void load() throws IOException {
        users = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        File file = new File(filename);
        if (file.exists() && file.length() > 0) {
            User[] userArray = objectMapper.readValue(file, User[].class);
            for (User user : userArray) {
                users.put(user.getUsername(), user);
            }
        }
    }

    private void save() throws IOException {
        objectMapper.writeValue(new File(filename), users.values());
    }

    @Override
    public User createUser(User user) throws IOException {
        if (users.containsKey(user.getUsername())) {
            return null;
        }

        if (!user.getRole().equalsIgnoreCase("ADMIN") && !user.getRole().equalsIgnoreCase("USER")) {
            return null;
        }

        users.put(user.getUsername(), user);
        save();
        return user;
    }

    @Override
    public User[] searchUsers(String substring) throws IOException {
        List<User> matches = new ArrayList<>();
        String lowerSubstring = substring.toLowerCase();
        for (User user : users.values()) {
            if (user.getUsername().toLowerCase().contains(lowerSubstring)) {
                matches.add(user);
            }
        }
        return matches.toArray(new User[0]);
    }

    @Override
    public User[] getUsers() throws IOException {
        return users.values().toArray(new User[0]);
    }

    @Override
    public User updateUser(User user) throws IOException {
        if (!users.containsKey(user.getUsername())) {
            return null;
        }
        users.put(user.getUsername(), user);
        save();
        return user;
    }

    @Override
    public boolean deleteUser(String username) throws IOException {
        if (users.remove(username) != null) {
            save();
            return true;
        }
        return false;
    }

    @Override
    public void addToBasket(User user, Need need) throws IOException{
        synchronized(users){
            user.addNeed(need);
            save();
        }
    }

    @Override
    public Need removeFromBasket(User user, Need need) throws IOException{
        synchronized(users){
            Need removedNeed = user.removeNeed(need);
            save();
            return removedNeed;
        }
    }

    @Override
    public void checkoutBasket(User user) throws IOException{
        synchronized(users){
            user.checkout();
            save();
        }
    }

    @Override
    public double getTotalBasketCost(User user) throws IOException{
        synchronized(users) {
            return user.getTotalCost();
        }
    }
}
