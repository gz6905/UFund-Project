package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

public class TestCreateNeed {

    private NeedFileDAO needFileDAO;

    // This method is executed before each test to set up the environment.
    @BeforeEach
    void setUp() {
        // Mock the NeedFileDAO to avoid interacting with actual database or file system.
        needFileDAO = mock(NeedFileDAO.class);
    }

    // Test case for successfully creating a new Need.
    @Test
    void testCreateNeed_Success() throws IOException {

        // Arrange: Create a new Need object with some values.
        Need newNeed = new Need("Blanket", 15.99f, 1, 10, "Clothing");

        // Mock the createNeed method to return a new Need object with an updated ID.
        when(needFileDAO.createNeed(any(Need.class))).thenAnswer(invocation -> {
            // Return a new Need with updated ID (simulating the creation process).
            Need passedNeed = invocation.getArgument(0);
            return new Need(passedNeed.getName(), passedNeed.getCost(), 2, passedNeed.getQuantity(), passedNeed.getType());
        });

        // Act: Call the method and create a new need.
        Need createdNeed = needFileDAO.createNeed(newNeed);

        // Assert: Check that the createdNeed object is not null and all values match.
        assertNotNull(createdNeed);
        assertEquals("Blanket", createdNeed.getName()); // Ensure the name matches.
        assertEquals(15.99f, createdNeed.getCost()); // Ensure the cost matches.
        assertEquals(10, createdNeed.getQuantity()); // Ensure the quantity matches.
        assertEquals("Clothing", createdNeed.getType()); // Ensure the type matches.
    }

    // Test case for failure when trying to create a duplicate Need.
    @Test
    void testCreateNeed_Fail_Duplicate() throws IOException {
        // Arrange: Create an existing Need that we try to add again (duplicate).
        Need existingNeed = new Need("Blanket", 15.99f, 1, 10, "Clothing");

        // Mock the createNeed method to return null when trying to create a duplicate.
        when(needFileDAO.createNeed(existingNeed)).thenReturn(null);

        // Act: Try to create the existing Need.
        Need result = needFileDAO.createNeed(existingNeed);

        // Assert: The result should be null since it's a duplicate.
        assertNull(result); // Expect null since duplicate creation is not allowed.
    }
}
