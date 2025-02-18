package com.ufund.api.ufundapi.Controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.ufund.api.ufundapi.model.Cupboard;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.CupboardDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;


public class CupboardController {
    private static final Logger LOG = Logger.getLogger(CupboardController.class.getName());
    private NeedDAO needDao;


    /**
     * Creates a REST API controller to reponds to requests
     * @param needDao the NeedDAO data access object necessary to perform CRUD operations.
     */
    public CupboardController(NeedDAO needDao) {
        this.needDao = needDao;
    }


    /**
     * Responds to the GET request for all needs whose name contains the text in name
     * 
     * @param name the name which contains the text used to find the {neds
     * @return ResponseEntity with array of need objects (may be empty) and HTTP status of OK
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     * 
     * Example: Find all heroes that contain the text "ma"
     *          "GET http://localhost:8080/heroes/?name=ma"
     */
    @GetMapping("/")
    public ResponseEntity<Need[]> searchNeeds(@RequestParam String name) {
        LOG.info("GET /needs/?name="+name);

        try {
            Need[] needs = needDao.findNeeds(name);
            if (needs != null)
                return new ResponseEntity<>(needs, HttpStatus.OK);
            else
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Updates the Need with a new Need object with new information.
     * 
     * @param need the Need to update
     * @return ResponseEntity with updated Need object and HTTP status of OK if updated
     *         ResponseEntity with HTTP status of NOT_FOUND if target Need not found
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @PutMapping("")
    public ResponseEntity<Need> updateNeed(@RequestBody Need need) {
        LOG.info("PUT /needs " + need);
        try {
            Need exists = NeedDAO.getNeed(need.getId()); 
            if (exists == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            
            Need updatedNeed = NeedDAO.updateNeed(need);
            return new ResponseEntity<>(updatedHero, HttpStatus.OK);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}