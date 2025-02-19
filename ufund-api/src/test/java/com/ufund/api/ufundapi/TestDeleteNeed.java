package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

public class TestDeleteNeed {

    private NeedFileDAO needFileDAO;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        // Mock the NeedFileDAO and initialize the controller.
        needFileDAO = mock(NeedFileDAO.class);
        cupboardController = new CupboardController(needFileDAO);
    }

    @Test
    void testDeleteNeed_Success() throws IOException {
        // Arrange: Create a Need object to delete.
        Need needToDelete = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.getNeed(1)).thenReturn(needToDelete);  // Mock retrieving the need.
        when(needFileDAO.deleteNeed(1)).thenReturn(true);  // Mock successful deletion.

        // Act: Call the deleteNeed method of the controller with a valid id.
        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        // Assert: Verify that the response is OK (status code 200).
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(needFileDAO).deleteNeed(1);  // Verify that the deleteNeed method was called on the DAO.
    }

    @Test
    void testDeleteNeed_NotFound() throws IOException {
        // Arrange: Mock the scenario where the need is not found.
        when(needFileDAO.getNeed(1)).thenReturn(null);  // Mock that no need is found with id 1.

        // Act: Call the deleteNeed method with an invalid id.
        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        // Assert: Verify that the response is NOT FOUND (status code 404).
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteNeed_InternalServerError() throws IOException {
        // Arrange: Simulate an IOException when trying to delete a need.
        when(needFileDAO.getNeed(1)).thenReturn(new Need("Blanket", 15.99f, 1, 10, "Clothing"));
        when(needFileDAO.deleteNeed(1)).thenThrow(new IOException("Database error"));

        // Act: Call the deleteNeed method.
        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        // Assert: Verify that the response is INTERNAL SERVER ERROR (status code 500).
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
