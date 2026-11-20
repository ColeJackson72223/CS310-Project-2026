/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

/**
 * <p>This class holds instance fields that represent a department from the
 * database.</p>
 * @author Isaac Schuler
 */
public class Department implements Jsonable {
    
    private final int id;
    private final String description, terminalid;
    
    public Department(int id, String description, String terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }
    
    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
    
    public String getTerminalid() {
        return terminalid;
    }
    
    /**
     * <p>Uses information from Department to create a string for output.</p>
     * 
     * @author
     * @return Stringbuilder string
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');
        s.append(", Terminal ID: ").append(terminalid);

        return s.toString();

    }
        @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }

    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }

    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        json.put("id", this.id);
        json.put("description", this.description);
        json.put("terminalid", Integer.valueOf(this.terminalid));
        return json;
    }
    // Object Serialization completed- Author: Braden Pierce
}
