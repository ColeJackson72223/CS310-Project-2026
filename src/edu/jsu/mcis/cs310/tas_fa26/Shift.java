package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;
/**
 * Represents an employee work shift, including its default
 * daily schedule and any daily schedule overrides.
 * Provides methods for retrieving shift information,
 * managing daily schedules, and converting shift data to JSON.
 *
 * @author Jeremiah Brand
 * @author Brayden H.
 */
public class Shift implements Jsonable {

    /**
 * The unique database ID of the shift.
 */
private final Integer id;

/**
 * The name or description of the shift.
 */
private final String description;

/**
 * The default daily schedule containing the shift's
 * working hours, lunch period, and adjustment rules.
 */
private DailySchedule defaultschedule;

/**
 * The daily schedules for each day of the workweek,
 * including any schedule overrides.
 */
private HashMap<String, DailySchedule> dailyschedule;
/**
 * Creates a shift using parameters retrieved from the database.
 * Initializes the default daily schedule and creates separate
 * schedule entries for Monday through Friday.
 *
 * @param parameters A map containing the shift information
 *                   and default daily schedule settings.
 */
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
    /**
 * Returns the shift's database ID.
 *
 * @return The unique shift ID.
 */
    public Integer setId() {
        return id;
    }
    /**
 * Returns the shift's database ID.
 *
 * @return The unique shift ID.
 */
    public Integer getId() {
        return id;
    }
   /**
 * Returns the shift description.
 *
 * @return The shift description.
 */ 
    public String setDescription() {
        return description;
    }
  /**
 * Returns the shift description.
 *
 * @return The shift description.
 */  
    public String getDescription() {
        return description;
    }
    
   /**
 * Returns the default daily schedule for this shift.
 *
 * @return The default daily schedule.
 */ 
    public DailySchedule setDefaultschedule() {
        return defaultschedule;
    }
  /**
 * Returns the default daily schedule for this shift.
 *
 * @return The default daily schedule.
 */  
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }
/**
 * Returns the daily schedule for the specified day of the week.
 * If no schedule exists for that day, the default daily
 * schedule is returned instead.
 *
 * @param day The day of the week for which to retrieve the schedule.
 * @return The daily schedule for the specified day,
 *         or the default schedule if no override exists.
 */
    /* Schedule in effect for a day of the current pay period, after overrides. */
    public DailySchedule getDailySchedule(DayOfWeek day) {
    DailySchedule schedule = dailyschedule.get(String.valueOf(day));

    if (schedule == null) {
        return defaultschedule;
    }

    return schedule;
}
/**
 * Sets or replaces the daily schedule for the specified
 * day of the week.
 *
 * @param day The day of the week to update.
 * @param schedule The daily schedule to assign to that day.
 */
    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailyschedule.put(String.valueOf(day), schedule);
    }
/**
 * Returns a formatted string describing the shift.
 * Includes the shift description, default start and stop
 * times, shift duration, lunch times, and lunch duration.
 *
 * @return A formatted string containing the shift details.
 */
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
/**
 * Converts the shift information into a JSON-formatted string.
 * Includes the shift ID, description, default daily schedule,
 * and individual weekday schedules.
 *
 * @return A JSON string representing this shift.
 */
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
/**
 * Writes the shift information in JSON format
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
 * Creates a JSON object containing the shift ID, description,
 * default daily schedule, and schedules for Monday through Friday.
 *
 * @return A JsonObject representing the shift information.
 */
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
