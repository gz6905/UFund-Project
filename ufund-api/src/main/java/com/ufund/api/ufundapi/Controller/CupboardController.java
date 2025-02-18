package com.ufund.api.ufundapi.Controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ufund.api.ufundapi.model.Cupboard;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.CupboardDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;


public class CupboardController {
    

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
