package com.ufund.api.ufundapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BundleDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class BundleControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private BundleDAO bundleDAO;
    
    @MockBean
    private NeedDAO needDAO;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Bundle testBundle;
    private Need testNeed;
    
    @BeforeEach
    public void setUp() {
        testBundle = new Bundle("Test Bundle");
        // Using the Need constructor signature: (String, float, int, int, String)
        testNeed = new Need("Test Need", 10.0f, 1, 5, "Test Category");
    }
    
    @Test
    public void testGetBundleSuccess() throws Exception {
        when(bundleDAO.getBundle("Test Bundle")).thenReturn(testBundle);
        
        mockMvc.perform(get("/bundles/Test Bundle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test Bundle"));
    }
    
    @Test
    public void testGetBundleInternalServerError() throws Exception {
        when(bundleDAO.getBundle("Test Bundle")).thenThrow(new IOException("error"));
        
        mockMvc.perform(get("/bundles/Test Bundle"))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testGetBundlesSuccess() throws Exception {
        Bundle[] bundles = new Bundle[]{ testBundle };
        when(bundleDAO.getBundles()).thenReturn(bundles);
        
        mockMvc.perform(get("/bundles/all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Test Bundle"));
    }
    
    @Test
    public void testGetBundlesInternalServerError() throws Exception {
        when(bundleDAO.getBundles()).thenThrow(new IOException("error"));
        
        mockMvc.perform(get("/bundles/all"))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testCreateBundleSuccess() throws Exception {
        when(bundleDAO.createBundle("Test Bundle")).thenReturn(testBundle);
        
        mockMvc.perform(post("/bundles/Test Bundle"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Test Bundle"));
    }
    
    @Test
    public void testCreateBundleInternalServerError() throws Exception {
        when(bundleDAO.createBundle("Test Bundle")).thenThrow(new IOException("error"));
        
        mockMvc.perform(post("/bundles/Test Bundle"))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testAddNeedSuccess() throws Exception {
        // Simulate need lookup in needDAO
        when(needDAO.findNeeds("Test Need")).thenReturn(new Need[]{ testNeed });
        // When adding need to bundle, return the testNeed
        when(bundleDAO.addToBundle(eq("Test Bundle"), any(Need.class), eq(3))).thenReturn(testNeed);
        
        mockMvc.perform(put("/bundles/Test Bundle/3")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test Need"));
    }
    
    @Test
    public void testAddNeedNotFound() throws Exception {
        // Simulate not finding the need in needDAO
        when(needDAO.findNeeds("Test Need")).thenReturn(new Need[]{});
        
        mockMvc.perform(put("/bundles/Test Bundle/3")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isNotFound());
    }
    
    @Test
    public void testAddNeedInternalServerError() throws Exception {
        when(needDAO.findNeeds("Test Need")).thenThrow(new RuntimeException("error"));
        
        mockMvc.perform(put("/bundles/Test Bundle/3")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testRemoveNeedSuccess() throws Exception {
        when(needDAO.findNeeds("Test Need")).thenReturn(new Need[]{ testNeed });
        
        mockMvc.perform(delete("/bundles/Test Bundle/remove")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test Need"));
        
        // Verify that the bundleDAO.removeFromBundle method was called
        verify(bundleDAO).removeFromBundle("Test Bundle", testNeed);
    }
    
    @Test
    public void testRemoveNeedNotFound() throws Exception {
        when(needDAO.findNeeds("Test Need")).thenReturn(new Need[]{});
        
        mockMvc.perform(delete("/bundles/Test Bundle/remove")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isNotFound());
    }
    
    @Test
    public void testRemoveNeedInternalServerError() throws Exception {
        when(needDAO.findNeeds("Test Need")).thenThrow(new RuntimeException("error"));
        
        mockMvc.perform(delete("/bundles/Test Bundle/remove")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testNeed)))
            .andExpect(status().isInternalServerError());
    }
    
    @Test
    public void testDeleteBundleSuccess() throws Exception {
        when(bundleDAO.getBundle("Test Bundle")).thenReturn(testBundle);
        
        mockMvc.perform(delete("/bundles/Test Bundle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test Bundle"));
    }
    
    @Test
    public void testDeleteBundleNotFound() throws Exception {
        when(bundleDAO.getBundle("Test Bundle")).thenReturn(null);
        
        mockMvc.perform(delete("/bundles/Test Bundle"))
            .andExpect(status().isNotFound());
    }
    
    @Test
    public void testDeleteBundleInternalServerError() throws Exception {
        when(bundleDAO.getBundle("Test Bundle")).thenThrow(new IOException("error"));
        
        mockMvc.perform(delete("/bundles/Test Bundle"))
            .andExpect(status().isInternalServerError());
    }
}
