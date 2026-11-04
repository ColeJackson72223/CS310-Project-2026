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


public class Absenteeism implements Jsonable {

    private final Employee employee;
    private final LocalDate payperiod;
    private final BigDecimal percentage;

    public Absenteeism(Employee employee,
                       LocalDate date,
                       BigDecimal percentage) {

        this.employee = employee;

        this.payperiod = date.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.SUNDAY));

        this.percentage = percentage;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getPayperiod() {
        return payperiod;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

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
        json.put("payperiod", payperiod.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        json.put("percentage", percentage.setScale(4, java.math.RoundingMode.HALF_UP));
        json.put("employee", Jsoner.deserialize(employee.toJson(), new JsonObject()));
        return json;
    }
}

//Made by Brayden H.