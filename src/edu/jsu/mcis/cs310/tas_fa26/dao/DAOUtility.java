package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.*;
import java.util.*;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.PunchAdjustmentType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.TemporalAdjusters;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.EventType;


/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {

    private DAOUtility() {
        // Prevent instantiation
    }
/**
 * Converts a list of employee punches into a JSON-formatted string.
 * Includes punch IDs, terminal IDs, badge IDs, timestamps,
 * punch types, and adjustment information.
 *
 * @param punchList The list of punches to serialize.
 * @return A JSON string containing the punch records.
 */
    public static String getPunchListAsJSON(ArrayList<Punch> punchList) {

        JsonArray jsonArray = new JsonArray();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.US
                );

        for (Punch punch : punchList) {

            JsonObject jsonPunch = new JsonObject();

            jsonPunch.put("id",
                    String.valueOf(punch.getID()));

            jsonPunch.put("terminalid",
                    String.valueOf(punch.getTerminalid()));

            jsonPunch.put("badgeid",
                    punch.getBadge().getId());

            jsonPunch.put("originaltimestamp",
                    punch.getOriginaltimestamp()
                            .format(formatter)
                            .toUpperCase(Locale.US));

            jsonPunch.put("adjustedtimestamp",
                    punch.getAdjustedtimestamp() == null
                            ? ""
                            : punch.getAdjustedtimestamp()
                                    .format(formatter)
                                    .toUpperCase(Locale.US));

            jsonPunch.put("adjustmenttype",
                    punch.getAdjustmenttype() == null
                            ? "None"
                            : punch.getAdjustmenttype().toString());

            jsonPunch.put("punchtype",
                    punch.getPunchtype().toString());

            jsonArray.add(jsonPunch);
        }

        return Jsoner.serialize(jsonArray);
    }
    /**
 * Converts a list of punches into a JSON string that includes
 * the punch records, total minutes worked, and absenteeism percentage
 * for the weekly pay period.
 *
 * @param punchlist The list of punches to serialize.
 * @param shift The employee's shift containing the daily schedules.
 * @return A JSON string containing the punches, total worked
 *         minutes, and absenteeism percentage.
 * @throws IllegalStateException If the punch JSON cannot be parsed.
 */
public static String getPunchListPlusTotalsAsJSON(
        ArrayList<Punch> punchlist, Shift shift) {

    JsonObject json = new JsonObject();

    // Reuse the existing, correctly formatted punch JSON
    String punchJSON = getPunchListAsJSON(punchlist);
    JsonArray punches;

try {
    punches = (JsonArray) Jsoner.deserialize(punchJSON);
}
catch (JsonException e) {
    throw new IllegalStateException("Unable to parse punch JSON", e);
}

    // Calculate total worked minutes for each day separately
    int totalMinutes = 0;

    if (!punchlist.isEmpty()) {

        LocalDate firstDate = punchlist.get(0)
                .getOriginaltimestamp().toLocalDate();

        LocalDate periodStart = firstDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        for (LocalDate day = periodStart;
                day.isBefore(periodStart.plusDays(7));
                day = day.plusDays(1)) {

            ArrayList<Punch> dailyPunches = new ArrayList<>();

            for (Punch punch : punchlist) {
                if (punch.getOriginaltimestamp()
                        .toLocalDate().equals(day)) {
                    dailyPunches.add(punch);
                }
            }

            if (!dailyPunches.isEmpty()) {
                totalMinutes += calculateTotalMinutes(
                        dailyPunches, shift);
            }
        }
    }

    BigDecimal absenteeism =
            calculateAbsenteeism(punchlist, shift);

    json.put("absenteeism", absenteeism.toPlainString() + "%");
    json.put("totalminutes", totalMinutes);
    json.put("punchlist", punches);

    return Jsoner.serialize(json);
}
/**
 * Calculates the total minutes worked by an employee during
 * a single day using adjusted punch timestamps.
 * Applies lunch deductions according to the daily shift schedule.
 *
 * @param dailypunchlist The employee's punches for a single day.
 * @param shift The employee's shift containing the daily schedule.
 * @return The total number of minutes worked during the day.
 */
public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {
    if (dailypunchlist == null || dailypunchlist.isEmpty()) {
        return 0;
        }
    
    int totalMinutes = 0;
    LocalDateTime clockInTime = null;


    
    
    DayOfWeek day = dailypunchlist.get(0).getOriginaltimestamp().getDayOfWeek();
    DailySchedule schedule = shift.getDailySchedule(day);
    boolean weekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
    
            
    
    for (Punch punch : dailypunchlist) {

        LocalDateTime timestamp = punch.getAdjustedtimestamp();

        if (timestamp == null) {
            timestamp = punch.getOriginaltimestamp();
        }

        switch (punch.getPunchtype()) {

            case CLOCK_IN -> {
                if (clockInTime == null) {
                    clockInTime = timestamp;
                }         
            }
            case CLOCK_OUT -> {
                
                if (clockInTime != null) {
                    int intervalMinutes = (int) Duration.between(
                            clockInTime, timestamp).toMinutes();
                    
                    if (!weekend && intervalMinutes > schedule.getLunchthreshold()){
                        intervalMinutes -= schedule.getLunchduration();
                    }
                    
                    totalMinutes += intervalMinutes;
                    clockInTime = null;
                }
            }
            case TIME_OUT -> {// Do not count time-out intervals as worked time.
                
                clockInTime = null;
            }
        }
    }
    return Math.max(totalMinutes, 0);
}
/**
 * Calculates an employee's absenteeism percentage for a
 * weekly pay period based on scheduled and worked minutes.
 * Uses daily shift schedules and accounts for schedule overrides.
 *
 * @param punchlist The employee's punches for the pay period.
 * @param shift The employee's shift containing the daily schedules.
 * @return The absenteeism percentage rounded to two decimal places.
 */
    public static BigDecimal calculateAbsenteeism(
        ArrayList<Punch> punchlist, Shift shift) {

    if (punchlist == null || punchlist.isEmpty()) {
        return BigDecimal.ZERO.setScale(2);
    }

    // Determine the beginning of the pay period
    LocalDate firstDate = punchlist.get(0)
            .getOriginaltimestamp().toLocalDate();

    LocalDate periodStart = firstDate.with(
            TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

    // Calculate scheduled minutes per workday
    int scheduledMinutes = 0;

    for (int i = 1; i <= 5; i++) {   // Monday through Friday
        DailySchedule ds = shift.getDailySchedule(
                periodStart.plusDays(i).getDayOfWeek());

        if (!ds.getShiftstart().equals(ds.getShiftstop())) {
            scheduledMinutes += ds.getShiftduration() - ds.getLunchduration();
        }
    }

    if (scheduledMinutes <= 0) {
        return BigDecimal.ZERO.setScale(2);
    }

    // Sum time worked for each distinct date
    int workedMinutes = 0;

    for (LocalDate day = periodStart;
            day.isBefore(periodStart.plusDays(7));
            day = day.plusDays(1)) {

        ArrayList<Punch> dailyPunches = new ArrayList<>();

        for (Punch punch : punchlist) {
            if (punch.getOriginaltimestamp()
                    .toLocalDate().equals(day)) {
                dailyPunches.add(punch);
            }
        }
        
        if (!dailyPunches.isEmpty()) {
            workedMinutes += calculateTotalMinutes(
                    dailyPunches, shift);
        }
    }

    BigDecimal missedMinutes = BigDecimal.valueOf(
            scheduledMinutes - workedMinutes);
    
    
    return missedMinutes
            .multiply(BigDecimal.valueOf(100))
            .divide(
                    BigDecimal.valueOf(scheduledMinutes),
                    2, 
                    RoundingMode.HALF_UP);
    }
}

//code above by Brayden H., Jeremiah Brand, and Braden Pierce