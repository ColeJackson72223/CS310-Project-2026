
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import static edu.jsu.mcis.cs310.tas_fa26.EventType.CLOCK_IN;
import static edu.jsu.mcis.cs310.tas_fa26.EventType.CLOCK_OUT;
import static edu.jsu.mcis.cs310.tas_fa26.EventType.TIME_OUT;
import edu.jsu.mcis.cs310.tas_fa26.PunchAdjustmentType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.TemporalAdjusters;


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
  
public static String getPunchListPlusTotalsAsJSON(ArrayList<Punch> punchlist, Shift shift) {

    ArrayList<HashMap<String, String>> jsonData = new ArrayList<>();


//code above by Brayden H.
// down here is Mike
    public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {
        int totalMinutes = 0;
        LocalDateTime clockInTime = null;
        boolean hasLunchStart = false;
        boolean hasLunchStop = false;

        for (Punch punch : dailypunchlist) {
            LocalDateTime timestamp = punch.getAdjustedtimestamp();
            if (timestamp == null) {
                timestamp = punch.getOriginaltimestamp();
            }
            switch (punch.getPunchtype()) {

    
    for (Punch p : punchlist) {

        HashMap<String, String> punchData = new HashMap<>();

        punchData.put("id", String.valueOf(p.getID()));
        punchData.put("badgeid", String.valueOf(p.getBadge().getId()));
        punchData.put("terminalid", String.valueOf(p.getTerminalid()));
        punchData.put("punchtype", String.valueOf(p.getPunchtype()));
        punchData.put("adjustmenttype", String.valueOf(p.getAdjustmenttype()));
        punchData.put("originaltimestamp", String.valueOf(p.printOriginal()));
        punchData.put("adjustedtimestamp", String.valueOf(p.printAdjusted()));

        jsonData.add(punchData);
    }

    
    int totalMinutes = calculateTotalMinutes(punchlist, shift);
    BigDecimal absenteeism = calculateAbsenteeism(punchlist, shift);

    
    HashMap<String, Object> json = new HashMap<>();

    json.put("absenteeism", String.format("%.2f%%", absenteeism));
    json.put("totalminutes", String.valueOf(totalMinutes));
    json.put("punchlist", jsonData);

    return Jsoner.serialize(json);
}
   
public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {


                case CLOCK_IN:
                    clockInTime = timestamp;

                    if (punch.getAdjustmenttype() == PunchAdjustmentType.LUNCH_STOP) {
                        hasLunchStop = true;
                    }

                    break;

                case CLOCK_OUT:
                    if (clockInTime != null) {
                        totalMinutes += (int) Duration.between(clockInTime, timestamp).toMinutes();
                        clockInTime = null;
                    }
                    if (punch.getAdjustmenttype() == PunchAdjustmentType.LUNCH_START) {
                        hasLunchStart = true; }
                    break;
                case TIME_OUT:
                    clockInTime = null;

                    break;
            }
        }
        if (totalMinutes > shift.getLunchthreshold()&& !(hasLunchStart && hasLunchStop))
        {totalMinutes -= shift.getLunchduration();  }
        return Math.max(totalMinutes, 0);

                }

                if (punch.getAdjustmenttype() == PunchAdjustmentType.LUNCH_START) {
                    hasLunchStart = true;
                }

                break;

            case TIME_OUT:
                
                clockInTime = null;
                break;
        }
    }

if (totalMinutes > shift.getLunchthreshold()
        && !(hasLunchStart && hasLunchStop)
        && dailypunchlist.size() >= 2) {

    LocalDate date = dailypunchlist.get(0)
            .getOriginaltimestamp().toLocalDate();

    LocalDateTime lunchStart =
            date.atTime(shift.getLunchstart());

    LocalDateTime lunchStop =
            date.atTime(shift.getLunchstop());

    LocalDateTime first = dailypunchlist.get(0)
            .getAdjustedtimestamp();

    LocalDateTime last = dailypunchlist
            .get(dailypunchlist.size() - 1)
            .getAdjustedtimestamp();
}
    if (first != null && last != null
            && first.isBefore(lunchStop)
            && last.isAfter(lunchStart)) {

        totalMinutes -= shift.getLunchduration();

    }



}

    return Math.max(totalMinutes, 0);
    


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
    int dailyMinutes = shift.getShiftduration()
            - shift.getLunchduration();

    // Preliminary assumption: five scheduled workdays
    int scheduledMinutes = dailyMinutes * 5;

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




//code above by Brayden H. and Jeremiah Brand


