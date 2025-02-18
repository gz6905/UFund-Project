package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import java.util.Map;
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
        //load();
    }
    
    private synchronized static int nextId(){
        int id = nextId;
        ++nextId;
        return id;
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
}