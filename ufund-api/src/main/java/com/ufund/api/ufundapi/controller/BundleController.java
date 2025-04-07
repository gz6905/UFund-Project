package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Logger;

import com.ufund.api.ufundapi.model.Bundle;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.BundleDAO;

@RestController
@RequestMapping("/bundles")
public class BundleController {
    private static final Logger LOG = Logger.getLogger(BundleController.class.getName());
    private NeedDAO needDAO;
    private BundleDAO bundleDAO;

    public BundleController(NeedDAO needDAO, BundleDAO bundleDAO) {
        this.needDAO = needDAO;
        this.bundleDAO = bundleDAO;
    }
 
    @GetMapping("/{name}")
    public ResponseEntity<Bundle> getBundle(@PathVariable String name) throws IOException {
        LOG.info("GET " + name);
        try{
            Bundle bundle = bundleDAO.getBundle(name);
            return new ResponseEntity<Bundle>(bundle, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<Bundle[]> getBundles() throws IOException{
        LOG.info("GET ALL");
        try {
            Bundle[] bundles = bundleDAO.getBundles();
            return new ResponseEntity<Bundle[]>(bundles, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{name}")
    public ResponseEntity<Bundle> createBundle(@PathVariable String name) throws IOException {
        LOG.info("POST " + name);
        try{
            Bundle bundle = bundleDAO.createBundle(name);
            return new ResponseEntity<Bundle>(bundle, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PutMapping("/{name}/{number}")
    public ResponseEntity<Need> addNeed(@PathVariable String name, @RequestBody Need need, @PathVariable int number) {
        LOG.info("PUT " + name);
        try{
            Need[] foundNeeds = needDAO.findNeeds(need.getName());
            if(foundNeeds == null || foundNeeds.length == 0){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            Need temp = foundNeeds[0];
            Need newNeed = new Need(temp.getName(), temp.getCost(), temp.getId(), number, temp.getType());
            if(temp != null){
                Need addNeed = bundleDAO.addToBundle(name, newNeed, number);
                return new ResponseEntity<Need>(addNeed, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }catch(Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{name}/remove")
    public ResponseEntity<Need> removeNeed(@PathVariable String name, @RequestBody Need need) {
        LOG.info("REMOVE NEED" + name);
        try{
            Need[] foundNeeds = needDAO.findNeeds(need.getName());
            if(foundNeeds == null || foundNeeds.length == 0){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            Need temp = foundNeeds[0];
            if(temp != null){
                bundleDAO.removeFromBundle(name, temp);
                return new ResponseEntity<Need>(temp, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Bundle> deleteBundle(@PathVariable String name) {
        LOG.info("DELETE " + name);
        try {
            Bundle bundle = bundleDAO.getBundle(name);
            if(bundle != null){
                bundleDAO.destroyBundle(name);
                return new ResponseEntity<Bundle>(bundle, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
