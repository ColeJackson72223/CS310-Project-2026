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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 *
 * @author Jeremiah Brand
 */
public class Employee implements Jsonable {

    private Integer id;
    private String firstname, middlename, lastname;
    private LocalDateTime active;
    private LocalDateTime inactive;
    private Badge badge;
    private Department department;
    private Shift shift;
    private EmployeeType employeeType;

    public Employee(Integer id, String firstname, String middlename, String lastname,
                    LocalDateTime active, Badge badge, Department department,
                    Shift shift, EmployeeType employeeType) {
        this.id = id;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.employeeType = employeeType;
    }
    
    public Employee(Map<String, Object> parameters) {
        
        if (parameters.get("id") == null) {
            this.id = null;
        }
        else {
            this.id = Integer.valueOf(parameters.get("id").toString());
        }
        
        this.firstname = parameters.get("firstname").toString();
        this.middlename = parameters.get("middlename").toString();
        this.lastname = parameters.get("lastname").toString();
        this.active = (LocalDateTime) parameters.get("active");
        
        if (parameters.get("inactive") == null) {
            this.inactive = null;
        }
        else {
            this.inactive = (LocalDateTime) parameters.get("inactive");
        }
        
        this.badge = (Badge) parameters.get("badge");
        this.department = (Department) parameters.get("department");
        this.shift = (Shift) parameters.get("shift");
        this.employeeType = (EmployeeType) parameters.get("employeetype");
    }

    public int getId() { return id; }
    public String getFirstname() { return firstname; }
    public String getMiddlename() { return middlename; }
    public String getLastname() { return lastname; }
    public LocalDateTime getActive() { return active; }
    public LocalDateTime getInactive() { return inactive; }
    public Badge getBadge() { return badge; }
    public Department getDepartment() { return department; }
    public Shift getShift() { return shift; }
    public EmployeeType getEmployeeType() { return employeeType; }
    
    public void setId(Integer id){
        this.id = id;
    }
    
    public void setDepartment(Department department){
        this.department = department;
    }
    
    public void setShift(Shift shift){
        this.shift = shift;
    }
    
    public void setBadge(Badge badge) {
        this.badge = badge;
    }
    
    public void setEmployeetype(EmployeeType employeetype){
        this.employeeType = employeetype;
    }
    
    public void setActive(LocalDateTime active){
        this.active = active;
    }
    
    public void setInactive(LocalDateTime inactive){
        this.inactive = inactive;
    }
    
    public void setFirstname(String firstName){
        this.firstname = firstName;
    }
    
    public void setMiddlename(String middleName){
        this.middlename = middleName;
    }
    
    public void setLastname(String lastName){
        this.lastname = lastName;
    }
    
    

    @Override
    public String toString() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        StringBuilder s = new StringBuilder();
        s.append("ID #").append(id).append(": ");
        s.append(badge.getDescription());
        s.append(" (#").append(badge.getId()).append("), ");
        s.append("Type: ").append(employeeType).append(", ");
        s.append("Department: ").append(department.getDescription()).append(", ");
        s.append("Active: ").append(active.format(dtf));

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
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        
        json.put("id", this.id);
        json.put("firstname", this.firstname);
        json.put("middlename", this.middlename);
        json.put("lastname", this.lastname);
        json.put("employeetype", this.employeeType.toString());
        json.put("active", this.active.format(dtf));
        json.put("inactive", (null != this.inactive ? this.inactive.format (dtf) : null));
        json.put("badge", Jsoner.deserialize(this.badge.toJson(), new JsonObject()));
        json.put("department", Jsoner.deserialize(this.department.toJson(), new JsonObject()));
        json.put("shift", Jsoner.deserialize(this.shift.toJson(), new JsonObject()));
        return json;
    }
        // Object Serialization completed- Author: Braden Pierce
}


