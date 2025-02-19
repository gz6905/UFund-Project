package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;
//import java.util.logging.Logger;

public class Cupboard {
    //private static final Logger LOG = Logger.getLogger(Cupboard.class.getName());

    // List of needs.
    private List<Need> needs;

    /**
     * Creates an empty cupboard.
     */
    public Cupboard() {
        this.needs = new ArrayList<>();
    }

    /**
     * Adds a need to the cupboard.
     *
     * @param need The need to add
     */
    public void addNeed(Need need) {
        needs.add(need);
    }

    /**
     * Removes a need from the cupboard by ID.
     *
     * @param id The ID of the need to remove
     * @return True if the need was removed, otherwise false
     */
    public boolean removeNeed(int id) {
        for (Need need : needs) {
            if (need.getId() == id) {
                needs.remove(need);
                return true;
            }
        }
        return false;
    }

    /**
     * Edits a need's details in the cupboard.
     *
     * @param id The ID of the need to edit
     * @param newName The new name of the need
     * @param newCost The new cost of the need
     * @param newQuantity The new quantity of the need
     * @return True if the need was successfully updated, otherwise false
     */
    public boolean editNeed(int id, String newName, float newCost, int newQuantity, String type) {
        for (Need need : needs) {
            if (need.getId() == id) {
                need.setName(newName);
                need.setCost(newCost);
                need.setQuantity(newQuantity);
                need.setType(type);
                return true;
            }
        }
        return false;
    }

    /**
     * Retrieves the list of all needs in the cupboard.
     *
     * @return The list of needs
     */
    public List<Need> getNeeds() {
        return needs;
    }

    /**
     * Prints out all the needs in the cupboard.
     */
    public void printNeeds() {
        for (Need need : needs) {
            System.out.println(need);
        }
    }
}
