/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author micha
 */import java.time.LocalTime;
import java.util.Map;

public class Shift {

    private final Integer id;
    private final String description;
    private final LocalTime shiftstart;
    private final LocalTime shiftstop;
    private final Integer roundinterval;
    private final Integer graceperiod;
    private final Integer dockpenalty;
    private final LocalTime lunchstart;
    private final LocalTime lunchstop;
    private final Integer lunchthreshold;
    private final Integer lunchduration;
    private final Integer shiftduration;

    public Shift(Map<String, String> data) {

        this.id = Integer.valueOf(data.get("id"));
        this.description = data.get("description");

        this.shiftstart = LocalTime.parse(data.get("shiftstart"));
        this.shiftstop = LocalTime.parse(data.get("shiftstop"));

        this.roundinterval = Integer.valueOf(data.get("roundinterval"));
        this.graceperiod = Integer.valueOf(data.get("graceperiod"));
        this.dockpenalty = Integer.valueOf(data.get("dockpenalty"));

        this.lunchstart = LocalTime.parse(data.get("lunchstart"));
        this.lunchstop = LocalTime.parse(data.get("lunchstop"));

        this.lunchthreshold = Integer.valueOf(data.get("lunchthreshold"));

       this.lunchduration =
        (int) java.time.Duration.between(lunchstart, lunchstop).toMinutes();

        int duration =
                (int) java.time.Duration.between(shiftstart, shiftstop).toMinutes();

        if (duration < 0) {
            duration += 24 * 60;
        }

        this.shiftduration = duration; }
            public Integer getId() {
            return id;}

    public String getDescription() {
        return description;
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

        s.append(description).append(": ");
        s.append(shiftstart).append(" - ").append(shiftstop);
        s.append(" (").append(shiftduration).append(" minutes); ");
        s.append("Lunch: ");
        s.append(lunchstart).append(" - ").append(lunchstop);
        s.append(" (").append(lunchduration).append(" minutes)");

        return s.toString();

    }

}