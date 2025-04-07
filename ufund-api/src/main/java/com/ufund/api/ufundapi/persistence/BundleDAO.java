package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;

@Component
public class BundleDAO {
    private Map<String, Bundle> bundles;
    private ObjectMapper objectMapper;
    private String filename;

    public BundleDAO(@Value("${bundles.file}") String filename, ObjectMapper mapper) throws IOException{
        this.filename = filename;
        this.objectMapper = mapper;
        load();
    }

    private void load() throws IOException {
        bundles = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        File file = new File(filename);
        if (file.exists() && file.length() > 0) {
            Bundle[] userArray = objectMapper.readValue(file, Bundle[].class);
            for (Bundle user : userArray) {
                bundles.put(user.getName(), user);
            }
        }
    }

    private void save() throws IOException {
        objectMapper.writeValue(new File(filename), bundles.values());
    }

    public Bundle createBundle(String name) throws IOException{
        Bundle bundle = new Bundle(name);
        bundles.put(name, bundle);
        save();
        return bundle;
    }

    public Bundle getBundle(String name) throws IOException{
        if(bundles.containsKey(name)){
            return bundles.get(name);
        }
        else{
            return null;
        }
    }

    public Bundle[] getBundles() throws IOException{
        Bundle[] bundleArray = new Bundle[bundles.size()];
        return bundles.values().toArray(bundleArray);
    }

    public void destroyBundle(String name) throws IOException{
        if(bundles.containsKey(name)){
            bundles.remove(name);
            save();
        }
    }

    public Need addToBundle(String name, Need need, int number) throws IOException{
        Bundle bundle = bundles.get(name);
        Need returnNeed = bundle.addNeed(need, number);
        save();
        return returnNeed;
    }

    public void removeFromBundle(String name, Need need) throws IOException{
        Bundle bundle = bundles.get(name);
        bundle.removeNeed(need);
        save();
    }
}
