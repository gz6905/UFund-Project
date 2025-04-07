package com.ufund.api.ufundapi;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import org.mockito.Mockito;
import static org.mockito.Mockito.doNothing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BundleDAO;

public class BundleDAOTests {

    private ObjectMapper objectMapper;
    private BundleDAO bundleDAO;
    private String testFilename = "test_bundles.json";

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = Mockito.mock(ObjectMapper.class);

        // Stub writeValue to avoid ambiguous reference
        doNothing().when(objectMapper).writeValue(any(File.class), anyCollection());

        bundleDAO = new BundleDAO(testFilename, objectMapper);
    }

    @Test
    void testCreateAndGetBundle() throws IOException {
        String bundleName = "Food";

        Bundle created = bundleDAO.createBundle(bundleName);
        Bundle retrieved = bundleDAO.getBundle(bundleName);

        assertNotNull(created);
        assertEquals(bundleName, created.getName());
        assertEquals(created, retrieved);
    }

    @Test
    void testGetBundles() throws IOException {
        bundleDAO.createBundle("School");
        bundleDAO.createBundle("Health");

        Bundle[] bundles = bundleDAO.getBundles();

        assertEquals(2, bundles.length);
    }

    @Test
    void testDestroyBundle() throws IOException {
        String bundleName = "Toys";
        bundleDAO.createBundle(bundleName);

        assertNotNull(bundleDAO.getBundle(bundleName));

        bundleDAO.destroyBundle(bundleName);

        assertNull(bundleDAO.getBundle(bundleName));
    }

    @Test
    void testAddToBundle() throws IOException {
        String bundleName = "Clothing";
        bundleDAO.createBundle(bundleName);

        Need need = new Need("Jacket", 50.0f, 1, 1, "Item");
        Need added = bundleDAO.addToBundle(bundleName, need, 2);

        assertEquals("Jacket", added.getName());
        assertEquals(3, added.getQuantity());  // 1 initial + 2 added
    }

    @Test
    void testRemoveFromBundle() throws IOException {
        String bundleName = "Hygiene";
        bundleDAO.createBundle(bundleName);

        Need need = new Need("Toothbrush", 5.0f, 2, 1, "Item");
        bundleDAO.addToBundle(bundleName, need, 1);

        bundleDAO.removeFromBundle(bundleName, need);

        Bundle bundle = bundleDAO.getBundle(bundleName);
        assertTrue(bundle.getNeeds().isEmpty());
    }
}
