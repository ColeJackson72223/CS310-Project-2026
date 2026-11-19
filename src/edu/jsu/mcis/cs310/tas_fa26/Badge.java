package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.util.zip.CRC32;

public class Badge implements Jsonable {

    private String id, description;

    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }
    
    public Badge(String description) {
        this.description = description;
        
        CRC32 crc = new CRC32();
        crc.update(description.getBytes());
        
        this.id = String.format("%08X", crc.getValue());
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');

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
        return json;
    }
    // Object Serialization completed- Author: Braden Pierce

}
