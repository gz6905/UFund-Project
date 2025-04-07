package com.ufund.api.ufundapi;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;

public class BundleModelTests {

    private Bundle bundle;

    @BeforeEach
    void setUp() {
        bundle = new Bundle("Emergency Kit");
    }

    @Test
    void testConstructorAndGetName() {
        assertEquals("Emergency Kit", bundle.getName());
    }

    @Test
    void testSetName() {
        bundle.setName("First Aid");
        assertEquals("First Aid", bundle.getName());
    }

    @Test
    void testGetNeedsInitiallyEmpty() {
        List<Need> needs = bundle.getNeeds();
        assertNotNull(needs);
        assertTrue(needs.isEmpty());
    }

    @Test
    void testAddNeed_NewNeed() {
        Need water = new Need("Water", 5.0f, 1, 5, "Essential");
        bundle.addNeed(water, 5);
        List<Need> needs = bundle.getNeeds();

        assertEquals(1, needs.size());
        assertEquals("Water", needs.get(0).getName());
        assertEquals(5, needs.get(0).getQuantity());
    }

    @Test
    void testAddNeed_ExistingNeedIncreasesQuantity() {
        Need water = new Need("Water", 5.0f, 1, 5, "Essential");
        bundle.addNeed(water, 5);
        bundle.addNeed(new Need("Water", 5.0f, 1, 3, "Essential"), 3);

        List<Need> needs = bundle.getNeeds();
        assertEquals(1, needs.size());
        assertEquals("Water", needs.get(0).getName());
        assertEquals(8, needs.get(0).getQuantity());
    }

    @Test
    void testRemoveNeed_Existing() {
        Need food = new Need("Food", 10.0f, 2, 2, "Essential");
        bundle.addNeed(food, 2);
        bundle.removeNeed(new Need("Food", 10.0f, 2, 0, "Essential"));

        List<Need> needs = bundle.getNeeds();
        assertTrue(needs.isEmpty());
    }

    @Test
    void testRemoveNeed_NotInListDoesNothing() {
        Need item1 = new Need("Blanket", 15.0f, 3, 1, "Essential");
        bundle.addNeed(item1, 1);

        bundle.removeNeed(new Need("Shoes", 20.0f, 4, 0, "Non-Essential")); // Not added
        List<Need> needs = bundle.getNeeds();

        assertEquals(1, needs.size());
        assertEquals("Blanket", needs.get(0).getName());
    }
}
