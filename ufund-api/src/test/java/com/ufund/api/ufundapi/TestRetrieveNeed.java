package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

public class TestRetrieveNeed {

    private NeedFileDAO needFileDAO;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        // Mock the NeedFileDAO and initialize the controller.
        needFileDAO = mock(NeedFileDAO.class);
        cupboardController = new CupboardController(needFileDAO);
    }

    @Test
    void testGetNeed_Success() throws IOException {
        // Create a Need object to retrieve.
        Need needToRetrieve = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.getNeed(1)).thenReturn(needToRetrieve);  // Mock retrieving the need.

        // Call the getNeed method of the controller with a valid id.
        ResponseEntity<Need> response = cupboardController.getNeed(1);

        // Verify that the response is OK (status code 200) and contains the correct need.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needToRetrieve, response.getBody());
    }

    @Test
    void testGetNeed_NotFound() throws IOException {
        // Mock the scenario where the need is not found.
        when(needFileDAO.getNeed(1)).thenReturn(null);  // Mock that no need is found with id 1.

        // Call the getNeed method with an invalid id.
        ResponseEntity<Need> response = cupboardController.getNeed(1);

        // Verify that the response is NOT FOUND (status code 404).
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetNeed_InternalServerError() throws IOException {
        // Simulate an IOException when trying to retrieve a need.
        when(needFileDAO.getNeed(1)).thenThrow(new IOException("Database error"));

        // Call the getNeed method.
        ResponseEntity<Need> response = cupboardController.getNeed(1);

        // Verify that the response is INTERNAL SERVER ERROR (status code 500).
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
