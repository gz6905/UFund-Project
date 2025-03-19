package com.ufund.api.ufundapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.Need;

public class NeedModelTests {

    private Need need;

    @BeforeEach
    void setUp() {
        // Initialize a Need object before each test
        need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
    }

    // Test Constructor
    @Test
    void testNeedConstructor() {
        // Verify that the constructor sets the fields correctly
        assertEquals("Blanket", need.getName());
        assertEquals(15.99f, need.getCost());
        assertEquals(1, need.getId());
        assertEquals(10, need.getQuantity());
        assertEquals("Clothing", need.getType());
    }

    // Test getId()
    @Test
    void testGetId() {
        assertEquals(1, need.getId());
    }

    // Test getCost()
    @Test
    void testGetCost() {
        assertEquals(15.99f, need.getCost());
    }

    // Test setCost(float)
    @Test
    void testSetCost() {
        need.setCost(20.99f);
        assertEquals(20.99f, need.getCost());
    }

    // Test getQuantity()
    @Test
    void testGetQuantity() {
        assertEquals(10, need.getQuantity());
    }

    // Test setQuantity(int)
    @Test
    void testSetQuantity() {
        need.setQuantity(15);
        assertEquals(15, need.getQuantity());
    }

    // Test getType()
    @Test
    void testGetType() {
        assertEquals("Clothing", need.getType());
    }

    // Test setType(String)
    @Test
    void testSetType() {
        need.setType("Bedding");
        assertEquals("Bedding", need.getType());
    }

    // Test getName()
    @Test
    void testGetName() {
        assertEquals("Blanket", need.getName());
    }

    // Test setName(String)
    @Test
    void testSetName() {
        need.setName("Pillow");
        assertEquals("Pillow", need.getName());
    }

    // Test toString()
    @Test
    void testToString() {
        String expectedString = "Need [name=Blanket, cost=15.990000, quanity=10, id=1]";
        assertEquals(expectedString, need.toString());
    }
}