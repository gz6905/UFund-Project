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

public class TestSearchNeed {

    private NeedFileDAO needFileDAO;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        // Mock the NeedFileDAO and initialize the controller.
        needFileDAO = mock(NeedFileDAO.class);
        cupboardController = new CupboardController(needFileDAO);
    }

    @Test
    void testSearchNeeds_Success() throws IOException {
        // Mock the findNeeds method to return a list of needs containing the search term "Blanket".
        Need[] mockNeeds = {
            new Need("Blanket", 15.99f, 1, 10, "Clothing"),
            new Need("Blanket Cover", 20.99f, 1, 5, "Bedding")
        };
        when(needFileDAO.findNeeds("Blanket")).thenReturn(mockNeeds);

        // Call the searchNeeds method with the partial name "Blanket".
        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Blanket");

        // Verify that the response is OK (status code 200) and that the response body matches the mock needs.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().length);
        assertEquals("Blanket", response.getBody()[0].getName());
    }

    @Test
    void testSearchNeeds_NotFound() throws IOException {
        // Mock the findNeeds method to return an empty array (no needs found).
        when(needFileDAO.findNeeds("Nonexistent")).thenReturn(new Need[0]);

        // Call the searchNeeds method with a name that doesn't match any needs.
        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Nonexistent");

        // Verify that the response is NOT FOUND (status code 404).
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testSearchNeeds_InternalServerError() throws IOException {
        // Simulate an IOException when trying to search needs.
        when(needFileDAO.findNeeds("Blanket")).thenThrow(new IOException("Database error"));

        // Call the searchNeeds method.
        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Blanket");

        // Verify that the response is INTERNAL SERVER ERROR (status code 500).
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
