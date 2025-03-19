package com.ufund.api.ufundapi;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedFileDAO;


@Tag("Persistence-tier")
public class NeedFileDAOTests {
    NeedFileDAO needFileDAO;
    Need[] testNeeds;
    ObjectMapper mockObjectMapper;


    @BeforeEach
    public void setupNeedFileDAO() throws IOException {
        mockObjectMapper = mock(ObjectMapper.class);
        testNeeds = new Need[3];
        testNeeds[0] = new Need("Water Bottle", 50, 99, 10, "Water");
        testNeeds[1] = new Need("Canned Food", 200, 100, 5, "Food");
        testNeeds[2] = new Need("Coat", 800, 101, 3, "Clothes");


        when(mockObjectMapper
            .readValue(new File("doesnt_matter.txt"), Need[].class))
                .thenReturn(testNeeds);
        needFileDAO = new NeedFileDAO("doesnt_matter.txt", mockObjectMapper);
    }

    @Test
    public void testGetNeeds() throws IOException {
        // Invoke
        Need[] needs = needFileDAO.getNeeds();

        // Analyze
        assertEquals(needs.length, testNeeds.length);
        for (int i = 0; i < testNeeds.length; ++i)
            assertEquals(needs[i], testNeeds[i]);
    }

    @Test
    public void testFindNeeds() throws IOException {
        // Invoke
        Need[] needs = needFileDAO.findNeeds("Food");
    
        // Analyze
        assertEquals(needs.length, 1); 
        assertEquals(needs[0], testNeeds[1]); 
    }
    

    @Test
    public void testGetNeed() {
        // Invoke
        Need need = needFileDAO.getNeed(99);

        // Analyze
        assertEquals(need, testNeeds[0]);
    }

    @Test
    public void testCreateNeed() throws IOException {
        // Setup
        Need newNeed = new Need("New Need", 150, 102, 10, "General");

        // Invoke
        Need result = assertDoesNotThrow(() -> needFileDAO.createNeed(newNeed),
                                "Unexpected exception thrown");

        // Analyze
        assertNotNull(result);
        Need actual = needFileDAO.getNeed(result.getId());
        assertEquals(actual.getId(), result.getId());
        assertEquals(actual.getName(), result.getName());
    }

    @Test
    public void testUpdateNeed() throws IOException {
        // Setup
        Need updatedNeed = new Need("Water Jug", 100, 99, 5, "Water");
    
        // Invoke
        Need result = needFileDAO.updateNeed(updatedNeed);
    
        // Analyze
        assertNotNull(result, "Updated need should not be null");
        assertEquals(result.getName(), updatedNeed.getName());
        assertEquals(result.getCost(), updatedNeed.getCost());
        assertEquals(result.getQuantity(), updatedNeed.getQuantity());
        assertEquals(result.getType(), updatedNeed.getType());
    }
    

    @Test
    public void testSaveException() throws IOException {
        doThrow(new IOException())
            .when(mockObjectMapper)
                .writeValue(any(File.class), any(Need[].class));

                Need newNeed = new Need("Random Item", 100, 103, 5, "Miscellaneous");

        assertThrows(IOException.class,
                        () -> needFileDAO.createNeed(newNeed),
                        "IOException not thrown");
    }

    @Test
    public void testGetNeedNotFound() {
        // Invoke
        Need need = needFileDAO.getNeed(98);

        // Analyze
        assertEquals(need, null);
    }


    @Test
    public void testUpdateNeedNotFound() throws IOException {
        // Setup
        Need need = new Need("Nonexistent Need", 100, 98, 5, "Miscellaneous");


        // Invoke
        Need result = assertDoesNotThrow(() -> needFileDAO.updateNeed(need),
                                                "Unexpected exception thrown");

        // Analyze
        assertNull(result);
    }

    @Test
    public void testConstructorException() throws IOException {
        ObjectMapper mockObjectMapper = mock(ObjectMapper.class);
        doThrow(new IOException())
            .when(mockObjectMapper)
                .readValue(new File("doesnt_matter.txt"), Need[].class);

        // Invoke & Analyze
        assertThrows(IOException.class,
                        () -> new NeedFileDAO("doesnt_matter.txt", mockObjectMapper),
                        "IOException not thrown");
    }
}