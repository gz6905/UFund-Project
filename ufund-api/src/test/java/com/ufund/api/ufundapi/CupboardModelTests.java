package com.ufund.api.ufundapi;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.Cupboard;
import com.ufund.api.ufundapi.model.Need;

public class CupboardModelTests {

    private Cupboard cupboard;
    private Need need;

    @BeforeEach
    void setUp() {
        cupboard = new Cupboard();
        need = new Need("Blanket", 15.99f, 1, 10, "Clothing");
    }

    // Test Constructor
    @Test
    void testCupboardConstructor() {
        assertEquals(0, cupboard.getNeeds().size());
    }

    // Test addNeed(Need)
    @Test
    void testAddNeed() {
        cupboard.addNeed(need);
        List<Need> needs = cupboard.getNeeds();
        assertEquals(1, needs.size());
        assertEquals(need, needs.get(0));
    }

    // Test removeNeed(int)
    @Test
    void testRemoveNeed_Success() {
        cupboard.addNeed(need);
        boolean result = cupboard.removeNeed(1);
        assertTrue(result);
        assertEquals(0, cupboard.getNeeds().size());
    }

    @Test
    void testRemoveNeed_NotFound() {
        boolean result = cupboard.removeNeed(1);
        assertFalse(result);
    }

    // Test editNeed(int, String, float, int, String)
    @Test
    void testEditNeed_Success() {
        cupboard.addNeed(need);
        boolean result = cupboard.editNeed(1, "Pillow", 20.99f, 5, "Bedding");
        assertTrue(result);

        Need editedNeed = cupboard.getNeeds().get(0);
        assertEquals("Pillow", editedNeed.getName());
        assertEquals(20.99f, editedNeed.getCost());
        assertEquals(5, editedNeed.getQuantity());
        assertEquals("Bedding", editedNeed.getType());
    }

    @Test
    void testEditNeed_NotFound() {
        boolean result = cupboard.editNeed(1, "Pillow", 20.99f, 5, "Bedding");
        assertFalse(result);
    }

    // Test getNeeds()
    @Test
    void testGetNeeds() {
        cupboard.addNeed(need);
        List<Need> needs = cupboard.getNeeds();
        assertEquals(1, needs.size());
        assertEquals(need, needs.get(0));
    }

    // Test printNeeds()
    @Test
    void testPrintNeeds() {
        cupboard.addNeed(need);
        // This test is primarily for coverage, as printNeeds() writes to the console.
        cupboard.printNeeds();
    }
}