package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;

public class Shift implements Jsonable {

    private Integer id;
    private String description;

    private DailySchedule defaultschedule;
    private HashMap<String, DailySchedule> dailyschedule;

    public Shift(Map<String, Object> parameters) {

        this.id = Integer.valueOf(parameters.get("id").toString());
        this.description = parameters.get("description").toString();
        
        // Initialize Default Daily Schedules
        defaultschedule = new DailySchedule(parameters);

        dailyschedule = new HashMap<>();

        try {
            dailyschedule.put(String.valueOf(DayOfWeek.MONDAY), (DailySchedule)defaultschedule.clone());
            dailyschedule.put(String.valueOf(DayOfWeek.TUESDAY), (DailySchedule)defaultschedule.clone());
            dailyschedule.put(String.valueOf(DayOfWeek.WEDNESDAY), (DailySchedule)defaultschedule.clone());
            dailyschedule.put(String.valueOf(DayOfWeek.THURSDAY), (DailySchedule)defaultschedule.clone());
            dailyschedule.put(String.valueOf(DayOfWeek.FRIDAY), (DailySchedule)defaultschedule.clone());
                       
        }
        catch (Exception e) { e.printStackTrace(); }

    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    
    public void setDefaultschedule(DailySchedule defaultschedule) {
        this.defaultschedule = defaultschedule;
    }
    
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }

    /* Schedule in effect for a day of the current pay period, after overrides. */
    public DailySchedule getDailySchedule(DayOfWeek day) {
    DailySchedule schedule = dailyschedule.get(String.valueOf(day));

    if (schedule == null) {
        return defaultschedule;
    }

    return schedule;
}

    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailyschedule.put(String.valueOf(day), schedule);
    }

    @Override
    public String toString() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");
        
        LocalTime shiftstart = defaultschedule.getShiftstart();
        LocalTime shiftstop = defaultschedule.getShiftstop();
        LocalTime lunchstart = defaultschedule.getLunchstart();
        LocalTime lunchstop = defaultschedule.getLunchstop();

        StringBuilder s = new StringBuilder();

        s.append(description).append(": ");
        s.append(dtf.format(shiftstart)).append(" - ").append(dtf.format(shiftstop));
        s.append(" (").append(defaultschedule.getShiftduration()).append(" minutes); ");
        s.append("Lunch: ");
        s.append(lunchstart).append(" - ").append(lunchstop);
        s.append(" (").append(defaultschedule.getLunchduration()).append(" minutes)");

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
        json.put("defaultschedule", Jsoner.deserialize(this.defaultschedule.toJson(), new JsonObject()));

        JsonObject schedule = new JsonObject();

        for (DayOfWeek day : DayOfWeek.values()) {
            if (day.getValue() <= 5) {
                schedule.put(String.valueOf(day.getValue()),
                        Jsoner.deserialize(getDailySchedule(day).toJson(), new JsonObject()));
            }
        }

        json.put("schedule", schedule);

        return json;
    }
}
