package edu.jsu.mcis.cs310.tas_fa26;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 *
 * @author Jeremiah Brand
 */
public class DailySchedule {

    private final LocalTime shiftstart;
    private final LocalTime shiftstop;
    private final LocalTime lunchstart;
    private final LocalTime lunchstop;
    private final Integer roundinterval;
    private final Integer graceperiod;
    private final Integer dockpenalty;
    private final Integer lunchthreshold;
    private final Integer lunchduration;
    private final Integer shiftduration;

    public DailySchedule(LocalTime shiftstart, LocalTime shiftstop,
                         LocalTime lunchstart, LocalTime lunchstop,
                         Integer roundinterval, Integer graceperiod,
                         Integer dockpenalty, Integer lunchthreshold) {

        this.shiftstart = shiftstart;
        this.shiftstop = shiftstop;
        this.lunchstart = lunchstart;
        this.lunchstop = lunchstop;
        this.roundinterval = roundinterval;
        this.graceperiod = graceperiod;
        this.dockpenalty = dockpenalty;
        this.lunchthreshold = lunchthreshold;

        this.lunchduration = (int) Duration.between(lunchstart, lunchstop).toMinutes();

        int duration = (int) Duration.between(shiftstart, shiftstop).toMinutes();

        if (duration < 0) {
            duration += 24 * 60;
        }

        this.shiftduration = duration;
    }

    public DailySchedule(Map<String, String> data) {
        this(LocalTime.parse(data.get("shiftstart")),
             LocalTime.parse(data.get("shiftstop")),
             LocalTime.parse(data.get("lunchstart")),
             LocalTime.parse(data.get("lunchstop")),
             Integer.valueOf(data.get("roundinterval")),
             Integer.valueOf(data.get("graceperiod")),
             Integer.valueOf(data.get("dockpenalty")),
             Integer.valueOf(data.get("lunchthreshold")));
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
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append(shiftstart).append(" - ").append(shiftstop);
        s.append(" (").append(shiftduration).append(" minutes); ");
        s.append("Lunch: ");
        s.append(lunchstart).append(" - ").append(lunchstop);
        s.append(" (").append(lunchduration).append(" minutes)");

        return s.toString();
    }

}