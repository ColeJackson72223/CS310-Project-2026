package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

public class Shift {

    private final Integer id;
    private final String description;
    private final DailySchedule defaultschedule;
    private final Map<DayOfWeek, DailySchedule> dailyschedule = new EnumMap<>(DayOfWeek.class);

    public Shift(Integer id, String description, DailySchedule defaultschedule) {
        this.id = id;
        this.description = description;
        this.defaultschedule = defaultschedule;
    }
    
    public Integer setId() {
        return id;
    }
    
    public Integer getId() {
        return id;
    }
    
    public String setDescription() {
        return description;
    }
    
    public String getDescription() {
        return description;
    }
    
    
    public DailySchedule setDefaultschedule() {
        return defaultschedule;
    }
    
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }

    /* Schedule in effect for a day of the current pay period, after overrides. */
    public DailySchedule getDailySchedule(DayOfWeek day) {
        return dailyschedule.getOrDefault(day, defaultschedule);
    }

    public void setDailySchedule(DayOfWeek day, DailySchedule schedule) {
        dailyschedule.put(day, schedule);
    }

    @Override
    public String toString() {
        return description + ": " + defaultschedule;
    }

}