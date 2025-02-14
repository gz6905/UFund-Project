package swen.e.persistence;

import java.io.IOException;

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
}
