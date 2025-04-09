package com.ufund.api.ufundapi;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;

public class UserModelTests {

    private User user;
    private Need need;

    @BeforeEach
    void setUp() {
        user = new User("user1", "password", "USER");
        need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
    }

    // Test Constructor
    @Test
    void testUserConstructor() {
        assertEquals("user1", user.getUsername());
        assertEquals("password", user.getPassword());
        assertEquals("USER", user.getRole());
        assertEquals(0, user.getBasketSize());
    }

    // Test getUsername()
    @Test
    void testGetUsername() {
        assertEquals("user1", user.getUsername());
    }

    // Test setUsername(String)
    @Test
    void testSetUsername() {
        user.setUsername("newUser");
        assertEquals("newUser", user.getUsername());
    }

    // Test getPassword()
    @Test
    void testGetPassword() {
        assertEquals("password", user.getPassword());
    }

    // Test setPassword(String)
    @Test
    void testSetPassword() {
        user.setPassword("newPassword");
        assertEquals("newPassword", user.getPassword());
    }

    // Test getRole()
    @Test
    void testGetRole() {
        assertEquals("USER", user.getRole());
    }

    // Test setRole(String)
    @Test
    void testSetRole() {
        user.setRole("ADMIN");
        assertEquals("ADMIN", user.getRole());
    }

    // Test addNeed(Need)
    @Test
    void testAddNeed() {
        user.addNeed(need);
        assertEquals(1, user.getBasketSize());
        assertEquals(need, user.getNeed(0));
    }

    // Test getNeed(int)
    @Test
    void testGetNeed() {
        user.addNeed(need);
        assertEquals(need, user.getNeed(0));
    }

    // Test removeNeed(Need)
    @Test
    void testRemoveNeed_Success() {
        user.addNeed(need);
        Need removedNeed = user.removeNeed(need);
        assertEquals(need, removedNeed);
        assertEquals(0, user.getBasketSize());
    }

    @Test
    void testRemoveNeed_NotFound() {
        Need removedNeed = user.removeNeed(need);
        assertNull(removedNeed);
    }

    // Test checkout()
    @Test
    void testCheckout() {
        user.addNeed(need);
        user.checkout();
        assertEquals(0, user.getBasketSize());
    }

    // Test getBasketSize()
    @Test
    void testGetBasketSize() {
        user.addNeed(need);
        assertEquals(1, user.getBasketSize());
    }

    // Test getBasket()
    @Test
    void testGetBasket() {
        user.addNeed(need);
        Need[] basket = user.getBasket();
        assertEquals(1, basket.length);
        assertEquals(need, basket[0]);
    }

    // Test toString()
    @Test
    void testToString() {
        String expectedString = "User [username=user1, role=USER]";
        assertEquals(expectedString, user.toString());
    }

    // Test getTotalCost()
    @Test
    void testGetTotalCost() {
        Need blanket = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        Need pillow = new Need("Pillow", 5.99f, 1, 5, "Clothing");

        user.addNeed(blanket);
        user.addNeed(pillow);

        // Calculate the expected total cost: (15.99 * 10) + (5.99 * 5)
        float expectedTotalCost = (15.99f * 10) + (5.99f * 5);
        
        // Round to two decimal places using BigDecimal
        BigDecimal roundedTotalCost = new BigDecimal(expectedTotalCost).setScale(2, RoundingMode.HALF_UP);
        
        // Convert back to float for the comparison
        float roundedTotalCostFloat = roundedTotalCost.floatValue();

        assertEquals(roundedTotalCostFloat, user.getTotalCost(), 0.01);
    }

}