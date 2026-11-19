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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * An employee's record of absenteeism for a week pay periods.
 * Stores employee, pay period start date and computed absenteeism percentage.
 * @author Brayden H.
 */




public class Absenteeism implements Jsonable {

    /**
 * The employee associated with this absenteeism record.
 */
private final Employee employee;

/**
 * The Sunday starting the employee's weekly pay period.
 */
private final LocalDate payperiod;

/**
 * The employee's calculated absenteeism percentage.
 */
private final BigDecimal percentage;


/**
 * Creates an absenteeism record for an employee.
 * The pay period starts on the Sunday of the given week.
 *
 * @param employee The employee associated with the record.
 * @param date A date within the employee's pay period.
 * @param percentage The calculated absenteeism percentage.
 */

    public Absenteeism(Employee employee,
                       LocalDate date,
                       BigDecimal percentage) {

        this.employee = employee;

        this.payperiod = date.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.SUNDAY));

        this.percentage = percentage;
    }

    /**
 * Returns the employee associated with this absenteeism record.
 *
 * @return The employee associated with the record.
 */
    
    
    
    public Employee getEmployee() {
        return employee;
    }

 /**
 * Returns the starting date of the weekly pay period.
 *
 * @return The Sunday on which the pay period begins.
 */   
    
    public LocalDate getPayperiod() {
        return payperiod;
    }

 /**
 * Returns the calculated absenteeism percentage.
 *
 * @return The employee's absenteeism percentage.
 */   
     
    
    public BigDecimal getPercentage() {
        return percentage;
    }

  /**
 * Returns a formatted description of the absenteeism record,
 * including the employee's badge ID, pay period start date,
 * and absenteeism percentage.
 *
 * @return A formatted string representing the absenteeism record.
 */  
       
    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "MM-dd-yyyy", Locale.US);

        return String.format(
                Locale.US,
                "#%s (Pay Period Starting %s): %.2f%%",
                employee.getBadge().getId(),
                payperiod.format(formatter),
                percentage);
    }
    
   /**
 * Converts this absenteeism record into a JSON string.
 * The JSON includes the employee, pay period, and
 * absenteeism percentage formatted to four decimal places.
 *
 * @return The JSON representation of this record.
 * Author: Braden Pierce
 */ 
    
    
    
    
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }

    /**
 * Writes this absenteeism record in JSON format
 * to the specified Writer.
 *
 * @param writable The Writer that receives the JSON output.
 * @throws IOException If an error occurs while writing the JSON.
 */
    
    @Override
    public void toJson(final Writer writable) throws IOException {
        final JsonObject json = toJsonObject();
        json.toJson(writable);
    }

    /**
 * Creates a JSON object containing the employee information,
 * pay period start date, and absenteeism percentage.
 * The percentage is formatted to four decimal places.
 *
 * @return A JsonObject representing this absenteeism record.
 */
    
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        json.put("payperiod", payperiod.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        json.put("percentage", percentage.setScale(4, java.math.RoundingMode.HALF_UP));
        json.put("employee", Jsoner.deserialize(employee.toJson(), new JsonObject()));
        return json;
    }
    // Object Serialization completed- Author: Braden Pierce
}

//Made by Brayden H.