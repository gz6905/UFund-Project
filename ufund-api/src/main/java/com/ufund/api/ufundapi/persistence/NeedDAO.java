package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Need;

public interface NeedDAO {

    /**
     * 
     * @return a list of all needs
     * @throws IOException
     */
    Need[] getNeeds() throws IOException;

    /**
     * 
     * @param contains the string to match
     * @return an array of all needs that contains the contains string in the name
     * @throws IOException
     */
    Need[] findNeeds(String contains) throws IOException;

    /**
     * 
     * @param id id to find
     * @return the Need with the matching id
     * @throws IOException
     */
    Need getNeed(int id) throws IOException;

    /**
     * 
     * @param need the need to be created. Id is ignored and a unique id is assigned
     * @return the created need if no errors occur, else null
     * @throws IOException
     */
    Need createNeed(Need need) throws IOException;

    /**
     * Deletes a need with the given id, 
     * @param id
     * @return
     * @throws IOException
     */
    boolean deleteNeed(int id) throws IOException;
    
    /**
     * Updates and saves a Need object.
     * 
     * @param need the Need object to be updated.
     * @return updated Need if successful, null if target not found
     * @throws IOException if underlying storage cannot be accessed
     */
    Need updateNeed(Need need) throws IOException;
}
