package com.ufund.api.ufundapi.model;

import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Need {
    private static final Logger LOG = Logger.getLogger(Need.class.getName());
    static final String STRING_FORMAT = "Need [name=%s, cost=%f, quanity=%d, id=%d]";

    @JsonProperty("name") String name;
    @JsonProperty("cost") float cost;
    @JsonProperty("quantity") int quanity;
    @JsonProperty("id") int id;


    /**
     * Creates a need of the given name
     * @param name name of the need
     * @param cost cost of the need
     * @param id id of the need
     */
    public Need (@JsonProperty("name") String name, @JsonProperty("cost") float cost, @JsonProperty("id") int id){
        this.name = name;
        this.cost = cost;
        this.id = id;
    }

    /**
     * Retrieves the id of the need
     * @return The id of the need
     */
    public int getId() {return id;}

    /**
     * Sets the name of the need - necessary for JSON object to Java object deserialization
     * @param name The name of the need
     */
    public void setName(String name) {this.name = name;}

    /**
     * Retrieves the name of the need
     * @return The name of the need
     */
    public String getName() {return name;}

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT,name, cost, quanity, id);
    }
}
