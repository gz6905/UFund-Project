package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

public class TestUpdateNeed {

    private NeedFileDAO needFileDAO;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        // Mock the NeedFileDAO and initialize the controller.
        needFileDAO = mock(NeedFileDAO.class);
        cupboardController = new CupboardController(needFileDAO);
    }


    @Test
    void testUpdateNeed_Success() throws IOException {
        // Mock the getNeed and updateNeed methods to simulate a successful update.
        Need existingNeed = new Need("Cereal", 2.99f, 10, 5, "Food");
        Need updatedNeed = new Need("Cereal", 3.49f, 10, 10, "Food");
    
        // Mock the getNeed method to return the existing need (ID should match).
        when(needFileDAO.getNeed(1)).thenReturn(existingNeed);
    
        // Mock the updateNeed method to return the updated need (ID should match).
        when(needFileDAO.updateNeed(any(Need.class))).thenReturn(updatedNeed);
    
        // Call the updateNeed method with the updated need.
        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);
    
        // Log the response for debugging.
        System.out.println("Response status: " + response.getStatusCode());
        System.out.println("Response body: " + response.getBody());
    
        // Assert: Verify that the response is OK (status code 200) and the response body matches the updated need.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedNeed.getName(), response.getBody().getName());
        assertEquals(updatedNeed.getQuantity(), response.getBody().getQuantity());
        assertEquals(updatedNeed.getCost(), response.getBody().getCost());
    }
        


    @Test
    void testUpdateNeed_NotFound() throws IOException {
        // Mock the getNeed method to return null (no need found for the given ID).
        Need updatedNeed = new Need("Cereal", 3.49f, 15, 5, "Food");

        when(needFileDAO.getNeed(1)).thenReturn(null); // No need exists with ID 1.

        // Call the updateNeed method with a need that doesn't exist.
        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);

        // Verify that the response is NOT FOUND (status code 404).
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testUpdateNeed_InternalServerError() throws IOException {
        // Simulate an IOException when trying to update the need.
        Need updatedNeed = new Need("Cereal", 3.49f, 15, 5, "Food");

        when(needFileDAO.getNeed(1)).thenReturn(updatedNeed);
        when(needFileDAO.updateNeed(any(Need.class))).thenThrow(new IOException("Database error"));

        // Call the updateNeed method, expecting an exception.
        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);

        // Verify that the response is INTERNAL SERVER ERROR (status code 500).
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
