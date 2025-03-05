package com.ufund.api.ufundapi;

import com.ufund.api.ufundapi.controller.CupboardController;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TestGetNeeds {

    @MockBean
    private NeedDAO needDao;

    @Autowired
    private CupboardController cupboardController;

    @BeforeEach
    public void setup() {
    }

    // Test when needs are found
    @Test
    public void testGetNeeds_Found() throws Exception {
        Need[] mockNeeds = new Need[]{
            new Need("Need 1", 10, 1, 1, "Miscellaneous"),
            new Need("Need 2", 20, 2, 1, "Miscellaneous")
        };

        when(needDao.getNeeds()).thenReturn(mockNeeds);  // Mocking a list of needs

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());  // Expect 200 OK
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().length);  // Expect 2 needs in the response
    }

    // Test when no needs are found (empty response)
    @Test
    public void testGetNeeds_NotFound() throws Exception {
        Need[] mockNeeds = new Need[0];

        when(needDao.getNeeds()).thenReturn(mockNeeds);  // Mocking an empty list of needs

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());  // Still expect 200 OK
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().length);  // Expect an empty array
    }

    // Test when there is an internal server error (IOException)
    @Test
    public void testGetNeeds_InternalServerError() throws Exception {
        when(needDao.getNeeds()).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = cupboardController.getNeeds();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());  // Expect 500 INTERNAL_SERVER_ERROR
    }
}
