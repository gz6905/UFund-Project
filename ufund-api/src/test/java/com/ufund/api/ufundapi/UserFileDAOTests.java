package com.ufund.api.ufundapi;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import org.mockito.MockitoAnnotations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.UserFileDAO;

public class UserFileDAOTests {

    @Mock
    private ObjectMapper objectMapper;

    private UserFileDAO userFileDAO;
    private Map<String, User> users;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        users = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        
        // Initialize DAO with test file and inject mock ObjectMapper
        userFileDAO = new UserFileDAO("test_users.json", objectMapper);
        
        // Inject mock users map using reflection
        Field usersField = UserFileDAO.class.getDeclaredField("users");
        usersField.setAccessible(true);
        usersField.set(userFileDAO, users);
    }

    private User createTestUser(String username, String role) {
        return new User(username, "password", role);
    }

    private Need createTestNeed() {
        return new Need("Food", 10.99f, 5, 1, "Essentials");
    }

    // ======================== CREATE USER TESTS ========================
    @Test
    void testCreateUser_Success() throws IOException {
        User newUser = createTestUser("newUser", "USER");
        User result = userFileDAO.createUser(newUser);
        
        assertNotNull(result);
        assertTrue(users.containsKey("newuser")); // Case-insensitive check
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    @Test
    void testCreateUser_InvalidRole() throws IOException {
        User invalidUser = createTestUser("invalidUser", "GUEST");
        assertNull(userFileDAO.createUser(invalidUser));
    }

    // ======================== SEARCH USERS TESTS ========================
    @Test
    void testSearchUsers_MatchFound() throws IOException {
        users.put("alice", createTestUser("Alice", "USER"));
        users.put("bob", createTestUser("Bob", "ADMIN"));
        
        User[] results = userFileDAO.searchUsers("lic");
        assertEquals(1, results.length);
        assertEquals("Alice", results[0].getUsername());
    }

    @Test
    void testSearchUsers_NoMatch() throws IOException {
        users.put("alice", createTestUser("Alice", "USER"));
        User[] results = userFileDAO.searchUsers("xyz");
        assertEquals(0, results.length);
    }

    // ======================== UPDATE USER TESTS ========================
    @Test
    void testUpdateUser_Success() throws IOException {
        User existingUser = createTestUser("existing", "USER");
        users.put("existing", existingUser);
        
        User updatedUser = createTestUser("existing", "ADMIN");
        User result = userFileDAO.updateUser(updatedUser);
        
        assertNotNull(result);
        assertEquals("ADMIN", users.get("existing").getRole());
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    @Test
    void testUpdateUser_NotFound() throws IOException {
        User nonExistingUser = createTestUser("ghost", "USER");
        assertNull(userFileDAO.updateUser(nonExistingUser));
    }

    // ======================== BASKET OPERATIONS TESTS ========================
    @Test
    void testAddToBasket_Success() throws IOException {
        User user = createTestUser("user1", "USER");
        Need need = createTestNeed();
        
        userFileDAO.addToBasket(user, need);
        assertTrue(Arrays.asList(user.getBasket()).contains(need));
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    @Test
    void testRemoveFromBasket_Success() throws IOException {
        User user = createTestUser("user1", "USER");
        Need need = createTestNeed();
        user.addNeed(need);
        
        Need removed = userFileDAO.removeFromBasket(user, need);
        assertNotNull(removed);
        assertFalse(Arrays.asList(user.getBasket()).contains(need));
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    @Test
    void testCheckoutBasket_Success() throws IOException {
        User user = createTestUser("user1", "USER");
        user.addNeed(createTestNeed());
        
        userFileDAO.checkoutBasket(user);
        assertEquals(0, user.getBasket().length);
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    // ======================== DELETE USER TESTS ========================
    @Test
    void testDeleteUser_Success() throws IOException {
        users.put("deleteme", createTestUser("DeleteMe", "USER"));
        assertTrue(userFileDAO.deleteUser("deleteme"));
        verify(objectMapper).writeValue(any(File.class), anyCollection());
    }

    @Test
    void testDeleteUser_NotFound() throws IOException {
        assertFalse(userFileDAO.deleteUser("ghost"));
    }

    // ======================== GET USERS TESTS ========================
    @Test
    void testGetUsers_Success() throws IOException {
        users.put("user1", createTestUser("User1", "USER"));
        users.put("user2", createTestUser("User2", "ADMIN"));
        
        User[] result = userFileDAO.getUsers();
        assertEquals(2, result.length);
    }

    @Test
void testGetTotalBasketCost() throws IOException {
    // Create test user and add needs
    User user = createTestUser("user1", "USER");
    Need blanket = new Need("Blanket", 15.99f, 1, 10, "Clothing");
    Need pillow = new Need("Pillow", 5.99f, 1, 5, "Clothing");

    // Add needs to user's basket
    user.addNeed(blanket);
    user.addNeed(pillow);
    
    // Add user to users map (this is essential for the method to work correctly)
    users.put(user.getUsername().toLowerCase(), user);

    // Call the method and check the result
    double totalCost = userFileDAO.getTotalBasketCost(user);
    
    // Calculate the expected total cost
    double expectedTotalCost = (15.99f * 10) + (5.99f * 5);
    
    // Round to two decimal places for comparison
    BigDecimal roundedTotalCost = new BigDecimal(expectedTotalCost).setScale(2, RoundingMode.HALF_UP);
    double roundedTotalCostDouble = roundedTotalCost.doubleValue();
    
    // Assert that the total basket cost is the same as the expected cost
    assertEquals(roundedTotalCostDouble, totalCost, 0.01);
}

}