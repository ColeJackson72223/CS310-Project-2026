package edu.jsu.mcis.cs310.tas_fa26;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Punch {
    private final Integer id;
    private final Integer terminalid;
    private final Badge badge;
    private final LocalDateTime originaltimestamp;
    private final EventType punchtype;
    
    private LocalDateTime adjustedtimestamp;
    private PunchAdjustmentType adjustmenttype;
    
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = null;

    }
    
    public Punch(int id, int terminalid, Badge badge, LocalDateTime originaltimestamp, EventType punchtype) {
        
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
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
        
    }
    
    @Override
    public String toString() {
        
        return printOriginal();
    }
      
}

