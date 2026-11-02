/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>This is the Department class, a simple where its instance fields help
 * represent a department from the database. Also features a toString() method
 * for information visualization via text.</p>
 * @author Isaac Schuler
 */
public class Department {
    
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
    
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');
        s.append(", Terminal ID: ").append(terminalid);

        return s.toString();

    }
}
