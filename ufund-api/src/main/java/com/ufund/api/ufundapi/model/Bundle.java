package com.ufund.api.ufundapi.model;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Bundle {

    @JsonProperty("name") 
    private String name;

    @JsonProperty("needs") 
    private List<Need> needs;

    public Bundle(@JsonProperty("name") String name){
        this.name = name;
        this.needs = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Need> getNeeds() {
        return needs;
    }

    public void addNeed(Need need){
        needs.add(need);
    }

    public Need removeNeed(Need need){
        int i = needs.indexOf(need);
        needs.remove(i);
        return need;
    }
}
