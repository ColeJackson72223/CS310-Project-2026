package edu.jsu.mcis.cs310.tas_fa26;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;
import java.io.IOException;
import java.io.Writer;

public class Punch implements Jsonable {
    private final Integer id;
    private final Integer terminalid;
    private final Badge badge;
    private final LocalDateTime originaltimestamp;
    private final EventType punchtype;
    
    private LocalDateTime adjustedtimestamp;
    private PunchAdjustmentType adjustmenttype;
    
    
    public Punch(int id, int terminalid, Badge badge,
             LocalDateTime originaltimestamp, EventType punchtype) {

    this.id = id;
    this.terminalid = terminalid;
    this.badge = badge;
    this.originaltimestamp = originaltimestamp;
    this.punchtype = punchtype;
    this.adjustedtimestamp = null;
    this.adjustmenttype = null;
}
    
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;

    }
    
    
    public Integer getID () {
        return id;
    }
    
    public Integer getTerminalid () {
        return terminalid;
    }
    
    public Badge getBadge () {
        return badge;
    }
    
    public LocalDateTime getOriginaltimestamp () {
        return originaltimestamp;
    }
    
    public EventType getPunchtype () {
        return punchtype;
    }
    
    public LocalDateTime getAdjustedtimestamp () {
        return adjustedtimestamp;
    }
    
    public PunchAdjustmentType getAdjustmenttype () {
        return adjustmenttype;
    }
    
    public String printOriginal() {
        
        DateTimeFormatter formatter = 
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss");
        StringBuilder s = new StringBuilder();
        
        s.append('#').append(badge.getId()).append(' ');
        s.append(punchtype).append(": ");
        s.append(originaltimestamp.format(formatter).toUpperCase());
        
        return s.toString();
        
    }
    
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

        

    
    @Override
    public String toString() {
        
        return printOriginal();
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