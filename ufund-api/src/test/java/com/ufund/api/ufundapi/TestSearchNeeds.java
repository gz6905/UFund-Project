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
public class TestSearchNeeds {

    @MockBean
    private NeedDAO needDao;

    @Autowired
    private CupboardController cupboardController;

    @BeforeEach
    public void setup() {
    }

    // Test when needs are found
    @Test
    public void testSearchNeeds_Found() throws Exception {
        Need[] mockNeeds = new Need[]{
            new Need("Need 1", 10, 1, 1, "Miscellaneous"),
            new Need("Need 2", 20, 2, 1, "Miscellaneous")
        };

        when(needDao.findNeeds("Need")).thenReturn(mockNeeds);
        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Need");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().length);
    }

    // Tests when there aren't any needs
    @Test
    public void testSearchNeeds_NotFound() throws Exception {
        Need[] mockNeeds = new Need[0];

        when(needDao.findNeeds("NonExistent")).thenReturn(mockNeeds);

        ResponseEntity<Need[]> response = cupboardController.searchNeeds("NonExistent");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }


    // Tests when there is an issue with the database
    @Test
    public void testSearchNeeds_InternalServerError() throws Exception {
        when(needDao.findNeeds("Need")).thenThrow(new IOException("Database error"));

        ResponseEntity<Need[]> response = cupboardController.searchNeeds("Need");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
