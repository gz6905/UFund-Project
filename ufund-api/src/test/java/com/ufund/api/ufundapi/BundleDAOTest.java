package com.ufund.api.ufundapi;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.context.SpringBootTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BundleDAO;

@SpringBootTest
public class BundleDAOTest {
    private BundleDAO bundleDAO;
    private ObjectMapper mockObjectMapper;
    private final String TEST_FILENAME = "test-bundles.json";

    @BeforeEach
    public void setUp() throws IOException {
        // Create mock ObjectMapper
        mockObjectMapper = mock(ObjectMapper.class);
        
        File file = new File(TEST_FILENAME);
        if(file.exists()){
            file.delete();
        }
        
        // Create the DAO with mocked dependencies
        bundleDAO = new BundleDAO(TEST_FILENAME, mockObjectMapper);
        
        // Use reflection to inject a fresh TreeMap for each test
        try {
            java.lang.reflect.Field field = BundleDAO.class.getDeclaredField("bundles");
            field.setAccessible(true);
            field.set(bundleDAO, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        } catch (Exception e) {
            fail("Failed to inject mock bundles map", e);
        }
    }

    @Test
    public void testCreateBundle() throws IOException {
        // Invoke
        Bundle result = bundleDAO.createBundle("Test Bundle");
        
        // Verify
        assertNotNull(result);
        assertEquals("Test Bundle", result.getName());
        verify(mockObjectMapper).writeValue(any(File.class), any());
    }

    @Test
    public void testCreateBundleOverwritesExisting() throws IOException {
        // Setup - add a bundle first
        bundleDAO.createBundle("Test Bundle");
        
        // Invoke - create same bundle again
        Bundle result = bundleDAO.createBundle("Test Bundle");
        
        // Verify - should overwrite without exception
        assertNotNull(result);
        assertEquals("Test Bundle", result.getName());
        verify(mockObjectMapper, times(2)).writeValue(any(File.class), any());
    }

    @Test
    public void testGetBundleExists() throws IOException {
        // Setup
        bundleDAO.createBundle("Test Bundle");
        
        // Invoke
        Bundle result = bundleDAO.getBundle("Test Bundle");
        
        // Verify
        assertNotNull(result);
        assertEquals("Test Bundle", result.getName());
    }

    @Test
    public void testGetBundleNotExists() throws IOException {
        // Invoke
        Bundle result = bundleDAO.getBundle("Nonexistent Bundle");
        
        // Verify
        assertNull(result);
    }

    @Test
    public void testGetBundleCaseInsensitive() throws IOException {
        // Setup
        bundleDAO.createBundle("Test Bundle");
        
        // Invoke with different case
        Bundle result = bundleDAO.getBundle("TEST BUNDLE");
        
        // Verify
        assertNotNull(result);
        assertEquals("Test Bundle", result.getName());
    }

    @Test
    public void testGetBundlesEmpty() throws IOException {
        // Invoke
        Bundle[] result = bundleDAO.getBundles();
        
        // Verify
        assertEquals(0, result.length);
    }

    @Test
    public void testGetBundlesPopulated() throws IOException {
        // Setup
        bundleDAO.createBundle("Bundle 1");
        bundleDAO.createBundle("Bundle 2");
        
        // Invoke
        Bundle[] result = bundleDAO.getBundles();
        
        // Verify
        assertEquals(2, result.length);
    }

    @Test
    public void testDestroyBundleExists() throws IOException {
        // Setup
        bundleDAO.createBundle("Test Bundle");
        
        // Invoke
        bundleDAO.destroyBundle("Test Bundle");
        
        // Verify
        assertNull(bundleDAO.getBundle("Test Bundle"));
        verify(mockObjectMapper, times(2)).writeValue(any(File.class), any());
    }

    @Test
    public void testDestroyBundleNotExists() throws IOException {
        // Invoke
        bundleDAO.destroyBundle("Nonexistent Bundle");
        
        // Verify - should not throw, just do nothing
        verify(mockObjectMapper, never()).writeValue(any(File.class), any());
    }

    @Test
    public void testAddToBundle() throws IOException {
        // Setup
        bundleDAO.createBundle("Test Bundle");
        Need testNeed = new Need("Test Need", 10.0f, 1, 5, "Test Category");
        
        // Invoke
        Need result = bundleDAO.addToBundle("Test Bundle", testNeed, 3);
        
        // Verify
        assertNotNull(result);
        assertEquals("Test Need", result.getName());
        verify(mockObjectMapper, times(2)).writeValue(any(File.class), any());
    }

    @Test
    public void testAddToBundleNotExists() {
        // Setup
        Need testNeed = new Need("Test Need", 10.0f, 1, 5, "Test Category");
        
        // Verify - should throw NullPointerException when bundle doesn't exist
        assertThrows(NullPointerException.class, () -> {
            bundleDAO.addToBundle("Nonexistent Bundle", testNeed, 3);
        });
    }

    @Test
    public void testRemoveFromBundle() throws IOException {
        // Setup
        bundleDAO.createBundle("Test Bundle");
        Need testNeed = new Need("Test Need", 10.0f, 1, 5, "Test Category");
        bundleDAO.addToBundle("Test Bundle", testNeed, 3);
        
        // Invoke
        bundleDAO.removeFromBundle("Test Bundle", testNeed);
        
        // Verify
        verify(mockObjectMapper, times(3)).writeValue(any(File.class), any());
    }

    @Test
    public void testRemoveFromBundleNotExists() {
        // Setup
        Need testNeed = new Need("Test Need", 10.0f, 1, 5, "Test Category");
        
        // Verify - should throw NullPointerException when bundle doesn't exist
        assertThrows(NullPointerException.class, () -> {
            bundleDAO.removeFromBundle("Nonexistent Bundle", testNeed);
        });
    }

    @Test
    public void testLoadIOException() throws IOException {
        // Create a temporary file with some content to force load() to attempt reading
        File file = new File(TEST_FILENAME);
        if (!file.exists()) {
            file.createNewFile();
        }
        try (FileWriter fw = new FileWriter(file)) {
            fw.write("dummy");
        }
        
        // Setup: When readValue is called, throw an IOException
        when(mockObjectMapper.readValue(any(File.class), eq(Bundle[].class)))
            .thenThrow(new IOException("Test IO Exception"));
        
        // Verify that constructing a new BundleDAO throws an IOException
        assertThrows(IOException.class, () -> {
            new BundleDAO(TEST_FILENAME, mockObjectMapper);
        });
        
        // Clean up the temporary file
        file.delete();
    }

    @Test
    public void testSaveIOException() throws IOException {
        // Setup
        doThrow(new IOException("Test IO Exception"))
            .when(mockObjectMapper).writeValue(any(File.class), any());
        
        // Verify
        assertThrows(IOException.class, () -> {
            bundleDAO.createBundle("Test Bundle");
        });
    }
}
