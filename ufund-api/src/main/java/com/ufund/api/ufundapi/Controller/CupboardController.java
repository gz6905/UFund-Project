package com.ufund.api.ufundapi.Controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

@RestController
@RequestMapping("/needs") 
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
     * Responds to the GET request for a {@linkplain need need} for the given id
     * 
     * @param id The id used to locate the {@link need need}
     * 
     * @return ResponseEntity with {@link need need} object and HTTP status of OK if found<br>
     * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<Need> getNeed(@PathVariable int id) {
        LOG.info("GET /needs/" + id);
        try {
            Need need = needDao.getNeed(id);
            if (need != null)
                return new ResponseEntity<Need>(need,HttpStatus.OK);
            else
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        catch(IOException e) {
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Responds to the GET request for all {@linkplain Hero heroes}
     * 
     * @return ResponseEntity with array of {@link Hero hero} objects (may be empty) and
     * HTTP status of OK<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @GetMapping("/needs")
    public ResponseEntity<Need[]> getNeeds() {
        LOG.info("GET /needs");

        try {
            Need[] needs = needDao.getNeeds();
            return new ResponseEntity<>(needs, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE,"Error fetching needs", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        
    }


    /**
     * Responds to the GET request for all needs whose name contains the text in name
     * 
     * @param name the name which contains the text used to find the {neds
     * @return ResponseEntity with array of need objects (may be empty) and HTTP status of OK
     *         ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     * 
     * Example: Find all needs that contain the text "ma"
     *          "GET http://localhost:8080/needs/?name=ma"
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
            LOG.log(Level.SEVERE, "Error searching needs" , e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Creates a {@linkplain need need} with the provided need object
     * 
     * @param need - The {@link need need} to create
     * 
     * @return ResponseEntity with created {@link need need} object and HTTP status of CREATED<br>
     * ResponseEntity with HTTP status of CONFLICT if {@link need need} object already exists<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @PostMapping("")
    public ResponseEntity<Need> createNeed(@RequestBody Need need) {
        LOG.info("POST /needs " + need.getName());

        try {
            Need oldNeed = needDao.getNeed(need.getId()); //searching to see if the need already exists
            if(oldNeed != null){ //if it exists, exit
                return new ResponseEntity<>(HttpStatus.CONFLICT);
            }

            Need newNeed = needDao.createNeed(need);

            return new ResponseEntity<>(newNeed, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error creating need",e);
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
            Need exists = needDao.getNeed(need.getId()); 
            if (exists == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            
            Need updatedNeed = needDao.updateNeed(need);
            return new ResponseEntity<>(updatedNeed, HttpStatus.OK);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error updating hero", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a {@linkplain Need Need} with the given id
     * 
     * @param id The id of the {@link Need Need} to deleted
     * 
     * @return ResponseEntity HTTP status of OK if deleted<br>
     * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
     * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Need> deleteNeed(@PathVariable int id) {
        LOG.info("DELETE /needs/" + id);

        try {
            Need need = needDao.getNeed(id); //need to delete
            if(need == null){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            needDao.deleteNeed(id);

            return new ResponseEntity<>(HttpStatus.OK);

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error deleting need",e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}