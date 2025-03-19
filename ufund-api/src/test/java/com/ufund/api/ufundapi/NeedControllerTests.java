package com.ufund.api.ufundapi;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;

public class NeedControllerTests {

    private NeedFileDAO needFileDAO;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        needFileDAO = mock(NeedFileDAO.class);
        cupboardController = new CupboardController(needFileDAO);
    }

    // TestCreateNeed
    @Test
    void testCreateNeed_Success() throws IOException {
        Need newNeed = new Need("Blanket", 15.99f, 0, 10, "Clothing");
        Need createdNeed = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.createNeed(any(Need.class))).thenReturn(createdNeed);

        ResponseEntity<Need> response = cupboardController.createNeed(newNeed);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(createdNeed, response.getBody());
    }

    @Test
    void testCreateNeed_Fail_Duplicate() throws IOException {
        Need existingNeed = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.createNeed(existingNeed)).thenReturn(null);

        ResponseEntity<Need> response = cupboardController.createNeed(existingNeed);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void testCreateNeed_InternalServerError() throws IOException {
        Need newNeed = new Need("Blanket", 15.99f, 0, 10, "Clothing");
        when(needFileDAO.createNeed(any(Need.class))).thenThrow(new IOException());

        ResponseEntity<Need> response = cupboardController.createNeed(newNeed);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    // TestDeleteNeed
    @Test
    void testDeleteNeed_Success() throws IOException {
        Need needToDelete = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.getNeed(1)).thenReturn(needToDelete);
        when(needFileDAO.deleteNeed(1)).thenReturn(true);

        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(needFileDAO).deleteNeed(1);
    }

    @Test
    void testDeleteNeed_NotFound() throws IOException {
        when(needFileDAO.getNeed(1)).thenReturn(null);

        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteNeed_InternalServerError() throws IOException {
        when(needFileDAO.getNeed(1)).thenReturn(new Need("Blanket", 15.99f, 1, 10, "Clothing"));
        when(needFileDAO.deleteNeed(1)).thenThrow(new IOException("Database error"));

        ResponseEntity<Need> response = cupboardController.deleteNeed(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestGetNeeds
    @Test
    void testGetNeeds_Success() throws IOException {
        Need[] mockNeeds = {
            new Need("Blanket", 15.99f, 1, 10, "Clothing"),
            new Need("Pillow", 10.99f, 1, 7, "Bedding")
        };
        when(needFileDAO.getNeeds()).thenReturn(mockNeeds);

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().length);
        assertEquals("Blanket", response.getBody()[0].getName());
    }

    @Test
    void testGetNeeds_EmptyList() throws IOException {
        when(needFileDAO.getNeeds()).thenReturn(new Need[0]);

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().length);
    }

    @Test
    void testGetNeeds_InternalServerError() throws IOException {
        when(needFileDAO.getNeeds()).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestRetrieveNeed
    @Test
    void testGetNeed_Success() throws IOException {
        Need needToRetrieve = new Need("Blanket", 15.99f, 1, 10, "Clothing");
        when(needFileDAO.getNeed(1)).thenReturn(needToRetrieve);

        ResponseEntity<Need> response = cupboardController.getNeed(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needToRetrieve, response.getBody());
    }

    @Test
    void testGetNeed_NotFound() throws IOException {
        when(needFileDAO.getNeed(1)).thenReturn(null);

        ResponseEntity<Need> response = cupboardController.getNeed(1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetNeed_InternalServerError() throws IOException {
        when(needFileDAO.getNeed(1)).thenThrow(new IOException("Database error"));

        ResponseEntity<Need> response = cupboardController.getNeed(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestSearchNeed
    @Test
    void testSearchNeeds_Success() throws IOException {
        Need[] mockNeeds = {
            new Need("Blanket", 15.99f, 1, 10, "Clothing"),
            new Need("Blanket Cover", 20.99f, 1, 5, "Bedding")
        };
        when(needFileDAO.findNeeds("Blanket")).thenReturn(mockNeeds);

        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Blanket");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().length);
        assertEquals("Blanket", response.getBody()[0].getName());
    }

    @Test
    void testSearchNeeds_NotFound() throws IOException {
        when(needFileDAO.findNeeds("Nonexistent")).thenReturn(new Need[0]);

        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Nonexistent");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().length);
    }

    @Test
    void testSearchNeeds_InternalServerError() throws IOException {
        when(needFileDAO.findNeeds("Blanket")).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Blanket");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // TestUpdateNeed
    @Test
    void testUpdateNeed_Success() throws IOException {
        Need existingNeed = new Need("Cereal", 2.99f, 10, 5, "Food");
        Need updatedNeed = new Need("Cereal", 3.49f, 10, 10, "Food");

        when(needFileDAO.getNeed(1)).thenReturn(existingNeed);
        when(needFileDAO.updateNeed(any(Need.class))).thenReturn(updatedNeed);

        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedNeed.getName(), response.getBody().getName());
        assertEquals(updatedNeed.getQuantity(), response.getBody().getQuantity());
        assertEquals(updatedNeed.getCost(), response.getBody().getCost());
    }

    @Test
    void testUpdateNeed_NotFound() throws IOException {
        Need updatedNeed = new Need("Cereal", 3.49f, 15, 5, "Food");

        when(needFileDAO.getNeed(1)).thenReturn(null);

        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testUpdateNeed_InternalServerError() throws IOException {
        Need updatedNeed = new Need("Cereal", 3.49f, 15, 5, "Food");

        when(needFileDAO.getNeed(1)).thenReturn(updatedNeed);
        when(needFileDAO.updateNeed(any(Need.class))).thenThrow(new IOException("Database error"));

        ResponseEntity<Need> response = cupboardController.updateNeed(updatedNeed);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}