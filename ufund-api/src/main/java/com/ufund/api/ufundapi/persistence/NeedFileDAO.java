package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;

@Component
public class NeedFileDAO implements NeedDAO {
    private static final Logger LOG = Logger.getLogger(NeedFileDAO.class.getName());
    Map<Integer, Need> needs; //Working cache of needs
    
    private ObjectMapper mapper; //converts JSON strings into objects and vice versa
    private static int nextId; //the next unique Id to assign to a need
    private String filename; //file that stores the JSON objects
    
    
    /**
     * Creates a new Cupboard to keep track of available needs
     * @param filename filename to read/write
     * @param mapper maps JSON objects to java objects
     * @throws IOException
     */
    public NeedFileDAO(@Value("${cupboard.file}") String filename, ObjectMapper mapper) throws IOException{
        this.filename = filename;
        this.mapper = mapper;

        this.mapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
        
        load();
    }


    /**
     * Generates the next id for a new need.

     * @return The next id
     */
    private synchronized static int nextId(){
        int id = nextId;
        ++nextId;
        return id;
    }


    /**
     * Generates an array of needs from the tree map.
     * 
     * @return the array of needs (can be empty)
     */
    private Need[] getNeedsArray() {
        return getNeedsArray(null);
    }


    /**
     * Generates an array of needs from the tree map for any neesd that contains 
     * the text specified by containsText. If containsText is null, the array contains 
     * all of the needs in the tree map.
     * 
     * @return the array of needs (may be empty)
     */
    private Need[] getNeedsArray(String containsText) {
        ArrayList<Need> needArrayList = new ArrayList<>();
        for (Need need : needs.values()) {
            if (containsText == null || need.getName().toLowerCase().contains(containsText.toLowerCase())) {
                needArrayList.add(need);
            }
        }
        Need[] needArray = new Need[needArrayList.size()];
        needArrayList.toArray(needArray);
        return needArray;
    }


    /**
     * Loads needs from the JSON file into the map and sets next id to 
     * one more than the greatest id found in the file.
     * 
     * @return true if the file was read successfully
     * @throws IOException when file cannot be accessed or read from
     */
    private boolean load() throws IOException {
        needs = new TreeMap<>();
        nextId = 0;
        Need[] needArray = mapper.readValue(new File(filename), Need[].class);
        for (Need need : needArray) {
            needs.put(need.getId(), need);
            if (need.getId() > nextId)
                nextId = need.getId();
        }
        ++nextId;
        return true;
    }


    /**
     * Saves the needs from the map into the file as an array of JSON objects
     * 
     * @return true if the needs were written successfully
     * @throws IOException when file cannot be accessed or written to
     */
    private boolean save() throws IOException {
        Need[] needArray = getNeedsArray();

        // Serializes the Java Objects to JSON objects into the file
        // writeValue will thrown an IOException if there is an issue
        // with the file or reading from the file
        mapper.writeValue(new File(filename), needArray);
        return true;
    }

    
    /**
    ** {@inheritDoc}
     */
    @Override
    public Need getNeed(int id) {
        synchronized(needs) {
            if (needs.containsKey(id))
                return needs.get(id);
            else
                return null;
        }
    }

    /**
     * Updates and saves a Need object.
     * 
     * @param need the Need object to be updated.
     * @return updated Need if successful, null if target not found
     * @throws IOException if underlying storage cannot be accessed
     */
    @Override
    public Need updateNeed(Need need) throws IOException {
        synchronized(needs) {
            if (needs.containsKey(need.getId()) == false) {
                return null;
            }

            needs.put(need.getId(), need);
            save();
            return need;
        }
    }

    @Override
    public Need[] getNeeds() throws IOException {
        synchronized(needs){
            return getNeedsArray();
        }
    }

    @Override
    public Need[] findNeeds(String contains) throws IOException {
        synchronized(needs){
            return getNeedsArray(contains);
        }
    }

    @Override
    public Need createNeed(Need need) throws IOException {
        synchronized(needs){
            String newName = need.getName();
            Need[] needArrayList = getNeedsArray();
            for(Need existingNeed: needArrayList){
                if(existingNeed.getName().equalsIgnoreCase(need.getName())){
                    return null;
                }
            }

            Need newNeed = new Need(newName, need.getCost(), nextId(), need.getQuantity(), need.getType());
            needs.put(newNeed.getId(), newNeed);
            save();
            return newNeed;
        }
    }

    @Override
    public boolean deleteNeed(int id) throws IOException {
        synchronized(needs){
            if (needs.containsKey(id)) {
                needs.remove(id);
                return save();
            }
            else
                return false;
        }
        
    }
}