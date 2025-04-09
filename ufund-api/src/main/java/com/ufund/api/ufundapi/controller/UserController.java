package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private final UserDAO userDao;
    private final NeedDAO needDao;

    public UserController(UserDAO userDao, NeedDAO needDao) {
        this.userDao = userDao;
        this.needDao = needDao;
    }


    @GetMapping("/{username}")
    public ResponseEntity<User> getUser(@PathVariable String username) {
        LOG.info("GET /users/" + username);
        try {
            User[] users = userDao.searchUsers(username);
            if (users.length == 1) {
                return new ResponseEntity<>(users[0], HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error retrieving user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("")
    public ResponseEntity<User[]> getUsers() {
        LOG.info("GET /users");
        try {
            User[] users = userDao.getUsers();
            return new ResponseEntity<>(users, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error fetching users", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/")
    public ResponseEntity<User[]> searchUsers(@RequestParam String name) {
        LOG.info("GET /users/?name=" + name);
        try {
            User[] users = userDao.searchUsers(name);
            if (users.length > 0) {
                return new ResponseEntity<>(users, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error searching users", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/{name}/")
    public ResponseEntity<Need[]> getBasket(@PathVariable String name, @RequestParam boolean basket){
        LOG.info("GET /user/?basket=" + basket);
        try {
            if(basket = true){
                User user = userDao.searchUsers(name)[0]; //just getting the 0th element because that's what you do in get user
                Need[] needs = user.getBasket();
                return new ResponseEntity<Need[]>(needs, HttpStatus.OK);
            }
            else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping("")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        LOG.info("POST /users " + user.getUsername());
        try {
            User[] existingUsers = userDao.searchUsers(user.getUsername());
            if (existingUsers != null && existingUsers.length > 0) {
                return new ResponseEntity<>(HttpStatus.CONFLICT);
            }
    
            if (!"USER".equalsIgnoreCase(user.getRole())) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
    
            User newUser = userDao.createUser(user);
            return new ResponseEntity<>(newUser, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error creating user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    


    @PutMapping("/{name}/{id}")
    public ResponseEntity<Need> addToBasket(@PathVariable String name, @PathVariable int id, @RequestParam int quantity) {
        LOG.info("PUT /user/" + name + "/id/" + id + "?quantity=" + quantity);
        try {
            User user = userDao.searchUsers(name)[0]; 
            Need need = needDao.getNeed(id);
            
            if (need == null || quantity > need.getQuantity()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
    
            need.setQuantity(need.getQuantity() - quantity);
            needDao.updateNeed(need);
    
            boolean flag = true;
            Need[] basket = user.getBasket();
            for(int i = 0; i < basket.length; i++){
                if(basket[i].getId() == id){
                    int oldQuantity = basket[i].getQuantity();
                    basket[i].setQuantity(oldQuantity + quantity);
                    flag = false;
                    userDao.updateUser(user);
                    return new ResponseEntity<>(basket[i], HttpStatus.OK);
                }
            }
             
            if (flag) {
                Need selectedNeed = new Need(need.getName(), need.getCost(), need.getId(), quantity, need.getType());
                user.addNeed(selectedNeed);
                userDao.updateUser(user);
                return new ResponseEntity<>(selectedNeed, HttpStatus.OK);
            }
 
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    

    @PutMapping("")
    public ResponseEntity<User> updateUser(@RequestBody User user) {
        LOG.info("PUT /users " + user.getUsername());
        try {
            User updatedUser = userDao.updateUser(user);
            if (updatedUser == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error updating user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    

    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteUser(@PathVariable String username) {
        LOG.info("DELETE /users/" + username);
        try {
            if (userDao.deleteUser(username)) {
                return new ResponseEntity<>(HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error deleting user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


@DeleteMapping("/{name}/{id}")
public ResponseEntity<Need> removeFromBasket(@PathVariable String name, @PathVariable int id) {
    LOG.info("DELETE /user/" + name + "/id/" + id);
    try {
        User user = userDao.searchUsers(name)[0];
        Need need = needDao.getNeed(id);

        Need removedNeed = userDao.removeFromBasket(user, need);
        
        if (removedNeed != null) {

            need.setQuantity(need.getQuantity() + removedNeed.getQuantity());

            needDao.updateNeed(need);

            return new ResponseEntity<>(removedNeed, HttpStatus.OK);

        }
        
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (Exception e) {
        LOG.log(Level.SEVERE, e.getLocalizedMessage());
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}


    
    @DeleteMapping("/{name}/checkout")
    public ResponseEntity<User> checkoutBasket(@PathVariable String name){
        LOG.info("DELETE /user/" + name + "/checkout");
        try {
            User user = userDao.searchUsers(name)[0]; //just getting the 0th element because that's what you do in get user
            userDao.checkoutBasket(user);
            return new ResponseEntity<User>(user, HttpStatus.OK);
        } catch (Exception e) {
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping("/login")
    public ResponseEntity<User> loginUser(@RequestBody User loginUser) {
        LOG.info("POST /users/login " + loginUser.getUsername());
        try {
            User[] users = userDao.searchUsers(loginUser.getUsername());
            if (users.length == 1) {
                User foundUser = users[0];
                if (foundUser.getPassword().equals(loginUser.getPassword())) {
                    return new ResponseEntity<>(foundUser, HttpStatus.OK);
                }
            }
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error during login", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * GET endpoint to retrieve the total cost of all items in a user's basket.
     *
     * @param username the username of the user
     * @return the total basket cost and HTTP status
     */
    @GetMapping("/{username}/basket/total")
    public ResponseEntity<Double> getBasketTotal(@PathVariable String username) {
        LOG.info("GET /users/" + username + "/basket/total");
        try {
            User[] users = userDao.searchUsers(username);
            if (users.length == 0) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            User user = users[0];
            double total = userDao.getTotalBasketCost(user);
            return new ResponseEntity<>(total, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error calculating basket total", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}