package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonKey;

public enum EmployeeType implements JsonKey {

    PART_TIME("Temporary / Part-Time"),
    FULL_TIME("Full-Time");
    private final String description;

    private EmployeeType(String d) {
        description = d;
    }

    @Override
    public String toString() {
        return description;
    }
        @Override
    public String getKey() {
        return this.name().toLowerCase();
    }

    @Override
    public Object getValue() {
        return this.description;
    }
    
    // Object Serialization completed- Author: Braden Pierce
    
}
