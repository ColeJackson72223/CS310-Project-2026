package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 *
 * @author Jeremiah Brand
 */
public class DailySchedule implements Cloneable {

    private LocalTime shiftstart;
    private LocalTime shiftstop;
    private LocalTime lunchstart;
    private LocalTime lunchstop;
    
    private Integer roundinterval;
    private Integer graceperiod;
    private Integer dockpenalty;
    private Integer lunchthreshold;
    
    private Integer lunchduration, shiftduration;
    
    private static final int MINUTES_PER_DAY = 1440;

    public DailySchedule(Map<String, Object> parameters) {

        this.shiftstart = LocalTime.parse(parameters.get("shiftstart").toString());
        this.shiftstop = LocalTime.parse(parameters.get("shiftstop").toString());

        this.roundinterval = Integer.valueOf(parameters.get("roundinterval").toString());
        this.graceperiod = Integer.valueOf(parameters.get("graceperiod").toString());
        this.dockpenalty = Integer.valueOf(parameters.get("dockpenalty").toString());

        this.lunchstart = LocalTime.parse(parameters.get("lunchstart").toString());
        this.lunchstop = LocalTime.parse(parameters.get("lunchstop").toString());

        this.lunchthreshold = Integer.valueOf(parameters.get("lunchthreshold").toString());
        
        if (shiftstart.isBefore(shiftstop)) {
            this.shiftduration = (int) (ChronoUnit.MINUTES.between(shiftstart, shiftstop));
        }
        else {
            this.shiftduration = (int) (MINUTES_PER_DAY - (ChronoUnit.MINUTES.between(shiftstop, shiftstart)));
        }
        
        this.lunchduration = (int) (ChronoUnit.MINUTES.between(lunchstart, lunchstop));
        
    }

    public LocalTime getShiftstart() {
        return shiftstart;
    }

    public LocalTime getShiftstop() {
        return shiftstop;
    }

    public Integer getRoundinterval() {
        return roundinterval;
    }

    public Integer getGraceperiod() {
        return graceperiod;
    }

    public Integer getDockpenalty() {
        return dockpenalty;
    }

    public LocalTime getLunchstart() {
        return lunchstart;
    }

    public LocalTime getLunchstop() {
        return lunchstop;
    }

    public Integer getLunchthreshold() {
        return lunchthreshold;
    }

    public Integer getLunchduration() {
        return lunchduration;
    }

    public Integer getShiftduration() {
        return shiftduration;
    }
    
    @Override
    public Object clone() throws CloneNotSupportedException {
        
        DailySchedule d = (DailySchedule)super.clone();
        
        d.roundinterval = roundinterval;
        d.graceperiod = graceperiod;
        d.dockpenalty = dockpenalty;
        d.lunchthreshold = lunchthreshold;
        
        d.lunchstart = lunchstart;
        d.lunchstop = lunchstop;
        d.shiftstart = shiftstart;
        d.shiftstop = shiftstop;

        return d;
        
    }

}