package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.controller.UserController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.UserDAO;

public class UserControllerTests {

    private UserDAO userDAO;
    private NeedDAO needDAO;
    private UserController userController;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        userDAO = mock(UserDAO.class);
        needDAO = mock(NeedDAO.class);
        userController = new UserController(userDAO, needDAO);
        cupboardController = new CupboardController(needDAO);
    }

    // TestAddToBasket
    @Test
    void testAddToBasket_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        Need need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenReturn(need);

        ResponseEntity<Need> response = userController.addToBasket("user1", 1, 1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getQuantity()); // Verify the quantity is 1
    }

    @Test
    void testAddToBasket_NeedNotFound() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenReturn(null);

        ResponseEntity<Need> response = userController.addToBasket("user1", 1, 1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()); // Expected 400, not 404
    }

    @Test
    void testAddToBasket_InternalServerError() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenThrow(new IOException("Database error"));

        ResponseEntity<Need> response = userController.addToBasket("user1", 1,1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestAdminLogin
    @Test
    void testAdminLogin_Success() throws IOException {
        User admin = new User("admin1", "password", "ADMIN");
        when(userDAO.searchUsers("admin1")).thenReturn(new User[] { admin });

        ResponseEntity<User> response = userController.loginUser(admin);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testAdminLogin_Unauthorized() throws IOException {
        User admin = new User("admin1", "password", "ADMIN");
        when(userDAO.searchUsers("admin1")).thenReturn(new User[] { admin });

        User wrongPasswordUser = new User("admin1", "wrongpassword", "ADMIN");

        ResponseEntity<User> response = userController.loginUser(wrongPasswordUser);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testAdminLogin_InternalServerError() throws IOException {
        when(userDAO.searchUsers("admin1")).thenThrow(new IOException("Database error"));

        User admin = new User("admin1", "password", "ADMIN");

        ResponseEntity<User> response = userController.loginUser(admin);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestCheckoutBasket
    @Test
    void testCheckoutBasket_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });

        ResponseEntity<User> response = userController.checkoutBasket("user1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, user.getBasketSize());
    }

    @Test
    void testCheckoutBasket_InternalServerError() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        doThrow(new IOException("Database error")).when(userDAO).checkoutBasket(user);

       
        ResponseEntity<User> response = userController.checkoutBasket("user1");

        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode()); // Expect 500
    }

    // TestHelperLogin
    @Test
    void testHelperLogin_Success() throws IOException {
        User helper = new User("helper1", "password", "USER");
        when(userDAO.searchUsers("helper1")).thenReturn(new User[] { helper });

        ResponseEntity<User> response = userController.loginUser(helper);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(helper, response.getBody());
    }

    @Test
    void testHelperLogin_Unauthorized() throws IOException {
        User helper = new User("helper1", "password", "USER");
        when(userDAO.searchUsers("helper1")).thenReturn(new User[] { helper });

        User wrongPasswordUser = new User("helper1", "wrongpassword", "USER");

        ResponseEntity<User> response = userController.loginUser(wrongPasswordUser);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testHelperLogin_InternalServerError() throws IOException {
        when(userDAO.searchUsers("helper1")).thenThrow(new IOException("Database error"));

        User helper = new User("helper1", "password", "USER");

        ResponseEntity<User> response = userController.loginUser(helper);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestHelperViewNeeds
    @Test
    void testHelperViewNeeds_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        Need need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        user.addNeed(need);
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });

        ResponseEntity<Need[]> response = userController.getBasket("user1", true);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().length);
        assertEquals(need, response.getBody()[0]);
    }

    @Test
    void testHelperViewNeeds_BasketFalse() throws IOException {
        ResponseEntity<Need[]> response = userController.getBasket("user1", false);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testHelperViewNeeds_UserNotFound() throws IOException {
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]);

        ResponseEntity<Need[]> response = userController.getBasket("user1", true);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testHelperViewNeeds_InternalServerError() throws IOException {
        when(userDAO.searchUsers("user1")).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = userController.getBasket("user1", true);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestManagerViewNeeds
    @Test
    void testManagerViewNeeds_Success() throws IOException {
        Need[] needs = new Need[] {
            new Need("Blanket", 15.99f, 1, 10, "Clothing"),
            new Need("Food", 5.99f, 2, 20, "Groceries")
        };
        when(needDAO.getNeeds()).thenReturn(needs);

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs.length, response.getBody().length);
        assertEquals(needs[0], response.getBody()[0]);
        assertEquals(needs[1], response.getBody()[1]);
    }

    @Test
    void testManagerViewNeeds_InternalServerError() throws IOException {
        when(needDAO.getNeeds()).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testManagerViewNeeds_NoNeedsFound() throws IOException {
        when(needDAO.getNeeds()).thenReturn(new Need[0]);

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().length);
    }

    // TestRemoveFromBasket
    @Test
    void testRemoveFromBasket_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        Need need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
    
        // Add the need to the user's basket directly
        user.addNeed(need);
    
        // Mock DAO calls
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenReturn(need);
        when(userDAO.removeFromBasket(user, need)).thenReturn(need); // Mock removeFromBasket
    
        // Call the controller method
        ResponseEntity<Need> response = userController.removeFromBasket("user1", 1);
    
        // Validate the response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
    }
    


    @Test
    void testRemoveFromBasket_NeedNotFound() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenReturn(null);

        ResponseEntity<Need> response = userController.removeFromBasket("user1", 1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testRemoveFromBasket_InternalServerError() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(needDAO.getNeed(1)).thenThrow(new IOException("Database error"));

        ResponseEntity<Need> response = userController.removeFromBasket("user1", 1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestCreateUser
    @Test
    void testCreateUser_Success() throws IOException {
        User newUser = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]); // No existing users
        when(userDAO.createUser(newUser)).thenReturn(newUser);

        ResponseEntity<User> response = userController.createUser(newUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(newUser, response.getBody());
    }

    @Test
    void testCreateUser_Conflict() throws IOException {
        User newUser = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { newUser }); // Conflict exists

        ResponseEntity<User> response = userController.createUser(newUser);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void testCreateUser_InvalidRole() throws IOException {
        User newUser = new User("user1", "password", "INVALID_ROLE");
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]); // No existing users

        ResponseEntity<User> response = userController.createUser(newUser);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode()); // Match controller logic
    }

    @Test
    void testCreateUser_InternalServerError() throws IOException {
        User newUser = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]); // No existing users
        when(userDAO.createUser(newUser)).thenThrow(new IOException());

        ResponseEntity<User> response = userController.createUser(newUser);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestGetUser
    @Test
    void testGetUser_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });

        ResponseEntity<User> response = userController.getUser("user1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(user, response.getBody());
    }

    @Test
    void testGetUser_NotFound() throws IOException {
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]);

        ResponseEntity<User> response = userController.getUser("user1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetUser_InternalServerError() throws IOException {
        when(userDAO.searchUsers("user1")).thenThrow(new IOException());

        ResponseEntity<User> response = userController.getUser("user1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestSearchUsers
    @Test
    void testSearchUsers_Success() throws IOException {
        User[] users = { new User("user1", "password", "USER") };
        when(userDAO.searchUsers("user1")).thenReturn(users);

        ResponseEntity<User[]> response = userController.searchUsers("user1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().length);
        assertEquals(users[0], response.getBody()[0]);
    }

    @Test
    void testSearchUsers_NotFound() throws IOException {
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]);

        ResponseEntity<User[]> response = userController.searchUsers("user1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testSearchUsers_InternalServerError() throws IOException {
        when(userDAO.searchUsers("user1")).thenThrow(new IOException());

        ResponseEntity<User[]> response = userController.searchUsers("user1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestUpdateUser
    @Test
    void testUpdateUser_Success() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.updateUser(user)).thenReturn(user);

        ResponseEntity<User> response = userController.updateUser(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(user, response.getBody());
    }

    @Test
    void testUpdateUser_NotFound() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.updateUser(user)).thenReturn(null);

        ResponseEntity<User> response = userController.updateUser(user);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testUpdateUser_InternalServerError() throws IOException {
        User user = new User("user1", "password", "USER");
        when(userDAO.updateUser(user)).thenThrow(new IOException());

        ResponseEntity<User> response = userController.updateUser(user);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestDeleteUser
    @Test
    void testDeleteUser_Success() throws IOException {
        when(userDAO.deleteUser("user1")).thenReturn(true);

        ResponseEntity<Void> response = userController.deleteUser("user1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testDeleteUser_NotFound() throws IOException {
        when(userDAO.deleteUser("user1")).thenReturn(false);

        ResponseEntity<Void> response = userController.deleteUser("user1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteUser_InternalServerError() throws IOException {
        when(userDAO.deleteUser("user1")).thenThrow(new IOException());

        ResponseEntity<Void> response = userController.deleteUser("user1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestGetUsers
    @Test
    void testGetUsers_Success() throws IOException {
        User[] users = { new User("user1", "password", "USER") };
        when(userDAO.getUsers()).thenReturn(users);

        ResponseEntity<User[]> response = userController.getUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().length);
        assertEquals(users[0], response.getBody()[0]);
    }

    @Test
    void testGetUsers_InternalServerError() throws IOException {
        when(userDAO.getUsers()).thenThrow(new IOException());

        ResponseEntity<User[]> response = userController.getUsers();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
    
    @Test
    void testGetBasketTotal_Success() throws IOException {
        // Mock user and basket items
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(userDAO.getTotalBasketCost(user)).thenReturn(100.50);

        // Call the controller method
        ResponseEntity<Double> response = userController.getBasketTotal("user1");

        // Validate the response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(100.50, response.getBody()); // Verify that the total cost is correct
    }

    @Test
    void testGetBasketTotal_UserNotFound() throws IOException {
        // Simulate user not found by returning an empty array
        when(userDAO.searchUsers("user1")).thenReturn(new User[0]);

        // Call the controller method
        ResponseEntity<Double> response = userController.getBasketTotal("user1");

        // Validate that the response status is NOT_FOUND if no user is found
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        // Optionally, ensure that the response body is null or appropriate in case of an empty user list
        assertNull(response.getBody());  // Verify that no body is returned
    }


    @Test
    void testGetBasketTotal_InternalServerError() throws IOException {
        // Mock user and simulate an error during total cost calculation
        User user = new User("user1", "password", "USER");
        when(userDAO.searchUsers("user1")).thenReturn(new User[] { user });
        when(userDAO.getTotalBasketCost(user)).thenThrow(new IOException("Database error"));

        // Call the controller method
        ResponseEntity<Double> response = userController.getBasketTotal("user1");

        // Validate the response
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode()); // Expected 500
    }
}
