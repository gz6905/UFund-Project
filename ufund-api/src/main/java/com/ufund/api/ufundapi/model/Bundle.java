package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Bundle {

    @JsonProperty("name") 
    private String name;

    @JsonProperty("needs") 
    private List<Need> needs;

    /**
     * Constructs a Bundle with a given name and initializes an empty list of needs.
     * 
     * @param name The name of the bundle.
     */
    public Bundle(@JsonProperty("name") String name) {
        this.name = name;
        this.needs = new ArrayList<>();
    }

    /**
     * Gets the name of the bundle.
     * 
     * @return The bundle's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the bundle.
     * 
     * @param name The new name for the bundle.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the list of needs in the bundle.
     * 
     * @return A list of Need objects.
     */
    public List<Need> getNeeds() {
        return needs;
    }

    /**
     * Adds a need to the bundle. If a need with the same name already exists, it increments its quantity.
     * 
     * @param need The Need object to be added.
     * @param number The quantity to add to the need.
     * @return The updated or newly added Need.
     */
    public Need addNeed(Need need, int number) {
        for (int i = 0; i < needs.size(); i++) {
            if (needs.get(i).getName().equals(need.getName())) {
                needs.get(i).setQuantity(needs.get(i).getQuantity() + number);
                return needs.get(i);
            }
        }
        needs.add(need);
        return need;
    }

    /**
     * Removes a need from the bundle based on its name.
     * 
     * @param need The Need object to be removed.
     * @return The removed Need object.
     */
    public Need removeNeed(Need need) {
        int i = 0;
        for (int j = 0; j < needs.size(); j++) {
            if (needs.get(i).getName().equals(need.getName())) {
                needs.remove(i);
            }
        }
        return need;
    }
}
