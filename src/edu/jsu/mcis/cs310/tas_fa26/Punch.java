package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;
/**
 * Represents an employee time clock punch, including its
 * original timestamp, adjusted timestamp, event type,
 * and associated badge and terminal information.
 * Provides methods for adjusting punches according to
 * employee shift schedules and converting punches to JSON.
 *
 * @author Brayden H.
 */
public class Punch implements Jsonable {
    /**
 * The unique database ID of the punch.
 */
private final Integer id;

/**
 * The ID of the terminal where the punch was recorded.
 */
private final Integer terminalid;

/**
 * The employee badge associated with the punch.
 */
private final Badge badge;

/**
 * The original date and time when the punch occurred.
 */
private final LocalDateTime originaltimestamp;

/**
 * The type of punch, such as clock in, clock out, or time out.
 */
private final EventType punchtype;

/**
 * The date and time after applying shift adjustment rules.
 */
private LocalDateTime adjustedtimestamp;

/**
 * The type of adjustment applied to the punch.
 */
private PunchAdjustmentType adjustmenttype;
    
   /**
 * Creates a punch using an existing database record.
 *
 * @param id The unique database ID of the punch.
 * @param terminalid The ID of the terminal recording the punch.
 * @param badge The employee badge associated with the punch.
 * @param originaltimestamp The original date and time of the punch.
 * @param punchtype The type of punch recorded.
 */ 
    public Punch(int id, int terminalid, Badge badge,
             LocalDateTime originaltimestamp, EventType punchtype) {

    this.id = id;
    this.terminalid = terminalid;
    this.badge = badge;
    this.originaltimestamp =  LocalDateTime.now().withNano(0);
    this.punchtype = punchtype;
    this.adjustedtimestamp = null;
    this.adjustmenttype = null;
}
   /**
 * Creates a new punch using the current date and time.
 * The punch ID remains null until assigned by the database.
 *
 * @param terminalid The ID of the terminal recording the punch.
 * @param badge The employee badge associated with the punch.
 * @param punchtype The type of punch recorded.
 */ 
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;

    }
    
    /**
 * Returns the unique database ID of the punch.
 *
 * @return The punch ID, or null if not yet assigned.
 */
    public Integer getID () {
        return id;
    }
   /**
 * Returns the terminal where the punch was recorded.
 *
 * @return The terminal ID.
 */ 
    public Integer getTerminalid () {
        return terminalid;
    }
  /**
 * Returns the employee badge associated with the punch.
 *
 * @return The employee badge.
 */  
    public Badge getBadge () {
        return badge;
    }
  /**
 * Returns the original date and time of the punch.
 *
 * @return The original punch timestamp.
 */  
    public LocalDateTime getOriginaltimestamp () {
        return originaltimestamp;
    }
  /**
 * Returns the type of punch recorded.
 *
 * @return The punch event type.
 */  
    public EventType getPunchtype () {
        return punchtype;
    }
   /**
 * Returns the timestamp after shift adjustment rules are applied.
 *
 * @return The adjusted timestamp, or null if not yet adjusted.
 */ 
    public LocalDateTime getAdjustedtimestamp () {
        return adjustedtimestamp;
    }
  /**
 * Returns the type of adjustment applied to the punch.
 *
 * @return The adjustment type, or null if not yet adjusted.
 */  
    public PunchAdjustmentType getAdjustmenttype () {
        return adjustmenttype;
    }
  /**
 * Returns the punch information using its original timestamp.
 * Includes the employee's badge ID, punch type, and date and time.
 *
 * @return A formatted string containing the original punch details.
 */  
    public String printOriginal() {
        
        DateTimeFormatter formatter = 
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        StringBuilder s = new StringBuilder();
        
        s.append('#').append(badge.getId()).append(' ');
        s.append(punchtype).append(": ");
        s.append(originaltimestamp.format(formatter).toUpperCase());
        
        return s.toString();
        
    }
 /**
 * Adjusts the punch timestamp according to the employee's
 * daily shift schedule. Applies shift start and stop rules,
 * grace periods, dock penalties, lunch adjustments, and
 * interval rounding.
 *
 * @param s The shift containing the daily adjustment rules.
 */   
    public void adjust(Shift s){
        LocalDateTime old = originaltimestamp;
        LocalDateTime adjusted = old;

        DayOfWeek day = old.getDayOfWeek();

        DailySchedule ds = s.getDailySchedule(day);

        LocalDateTime shiftStart = old.with(ds.getShiftstart().withSecond(0).withNano(0));
        LocalDateTime shiftStop = old.with(ds.getShiftstop().withSecond(0).withNano(0));
        LocalDateTime lunchStart = old.with(ds.getLunchstart().withSecond(0).withNano(0));
        LocalDateTime lunchStop = old.with(ds.getLunchstop().withSecond(0).withNano(0));

        int roundInterval = ds.getRoundinterval();
        int gracePeriod = ds.getGraceperiod();
        int dockPenalty = ds.getDockpenalty();

        
        if (punchtype == EventType.TIME_OUT){
            
            adjustedtimestamp = old;
            adjustmenttype = PunchAdjustmentType.NONE;
            return;
        }
        
        boolean weekend =
                day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY;
        
                if (!weekend) {
        
        if (punchtype == EventType.CLOCK_IN){
            
           if(old.isBefore(shiftStart)
                   &&old.isAfter(
                          shiftStart.minusMinutes(roundInterval))) {
              adjusted = shiftStart;
              adjustmenttype = PunchAdjustmentType.SHIFT_START;
              
           }
           
        else if (old.isAfter(lunchStart)
                && old.isBefore(lunchStop)) {
            
            adjusted = lunchStop;
            adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
        }
        
        else if (old.isAfter(shiftStart)
                && old.isBefore(
                        shiftStart.plusMinutes(gracePeriod)))  {
        
            adjusted = shiftStart;
            adjustmenttype = PunchAdjustmentType.SHIFT_START;
        }
 
         else if (old.isAfter(
                         shiftStart.plusMinutes(gracePeriod))
                && (old.isBefore(
                        shiftStart.plusMinutes(roundInterval)))  
                    || old.isEqual(shiftStop.minusMinutes(roundInterval))){
        
            adjusted = shiftStart.plusMinutes(dockPenalty);
            adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
        }
        
         else {
             adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
         }
        }
        
        
         else if (punchtype == EventType.CLOCK_OUT){
            
             
             if (old.isAfter(shiftStop)
                     && old.isBefore(
                             shiftStop.plusMinutes(roundInterval))) {
                 
                 adjusted = shiftStop;
                 adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                    
                }
             
             else if (old.isAfter(lunchStart)
                     && old.isBefore(lunchStop)) {
                 
                 adjusted = lunchStart;
                 adjustmenttype = PunchAdjustmentType.LUNCH_START;
                    
                }
             
              else if (old.isBefore(shiftStop)
                     && old.isAfter(
                             shiftStop.minusMinutes(gracePeriod))) {
                 
                 adjusted = shiftStop;
                 adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                    
                }
             
              else if (old.isBefore(shiftStop.minusMinutes(gracePeriod))
                      && (old.isAfter(shiftStop.minusMinutes(roundInterval))
                      || old.isEqual(shiftStop.minusMinutes(roundInterval)))) {
                 
                 adjusted = shiftStop.minusMinutes(dockPenalty);
                 adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                    
                }
             
              else {
                  adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
              }
            }
        }
        
        if (weekend ||
                adjustmenttype == PunchAdjustmentType.INTERVAL_ROUND) {
            
            long intervalSeconds = roundInterval * 60L;
            
            long secondsOfDay =
                    old.toLocalTime().toSecondOfDay();
            
            long roundedSeconds =
                    Math.round((double) secondsOfDay / intervalSeconds)
                    * intervalSeconds;
            
            adjusted = old.toLocalDate()
                    .atStartOfDay()
                    .plusSeconds(roundedSeconds);
            
            if (adjusted.equals(old.withSecond(0).withNano(0))) {
                adjustmenttype = PunchAdjustmentType.NONE;
            }
            else {
                adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
            }
            }
        
        adjustedtimestamp = adjusted.withSecond(0).withNano(0);
            }
    
    /**
 * Returns the punch information using its adjusted timestamp.
 * Includes the employee's badge ID, punch type, and date and time.
 * If the punch has been adjusted, the adjustment type is also shown.
 * Otherwise, the original timestamp is used.
 *
 * @return A formatted string containing the punch details.
 */
        public String printAdjusted() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");

        StringBuilder s = new StringBuilder();

        s.append('#').append(badge.getId()).append(' ');
        s.append(punchtype).append(": ");

        if (adjustedtimestamp == null) {
            s.append(originaltimestamp.format(formatter).toUpperCase());
        } else {
            s.append(adjustedtimestamp.format(formatter).toUpperCase());
            s.append(" (").append(adjustmenttype).append(')');
        }

        return s.toString();
}

        
/**
 * Returns a string representation of the punch
 * using its original timestamp.
 *
 * @return A formatted string containing the original punch details.
 */
    
    @Override
    public String toString() {
        
        return printOriginal();
    }
    /**
 * Converts this punch into a JSON-formatted string.
 * Includes the punch ID, terminal ID, badge information,
 * timestamps, event type, and adjustment type.
 *
 * @return A JSON string representing this punch.
 */  
        @Override
    public String toJson() {
        final JsonObject json = toJsonObject();
        return Jsoner.serialize(json);
    }
/**
 * Writes the punch information in JSON format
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
 * Creates a JSON object containing the punch ID, terminal ID,
 * badge information, original and adjusted timestamps,
 * event type, and adjustment type.
 *
 * @return A JsonObject representing this punch.
 */
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEE MM/dd/yyyy HH:mm:ss", java.util.Locale.US);

        json.put("id", this.id);
        json.put("terminalid", this.terminalid);
        json.put("eventtype", this.punchtype.toString());
        json.put("badge", Jsoner.deserialize(this.badge.toJson(), new JsonObject()));
        json.put("originaltimestamp", this.originaltimestamp.format(formatter));
        json.put("adjustedtimestamp",
                this.adjustedtimestamp == null ? null : this.adjustedtimestamp.format(formatter));
        json.put("adjustmenttype",
                this.adjustmenttype == null ? null : this.adjustmenttype.toString());

        return json;
    }


}