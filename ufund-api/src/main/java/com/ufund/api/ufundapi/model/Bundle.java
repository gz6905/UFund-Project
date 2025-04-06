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

    public Need addNeed(Need need, int number){
        for(int i = 0; i < needs.size(); i++){
            if(needs.get(i).getName().equals(need.getName())){
                needs.get(i).setQuantity(needs.get(i).getQuantity() + number);
                return needs.get(i);
            }
        }
        needs.add(need);
        return need;
    }

    public Need removeNeed(Need need){
        int i = 0;
        for(int j = 0; j < needs.size(); j++){
            if(needs.get(i).getName().equals(need.getName())){
                needs.remove(i);
            }
        }
        return need;
    }
}
