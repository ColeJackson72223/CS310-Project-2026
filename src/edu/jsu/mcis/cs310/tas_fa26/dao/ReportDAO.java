package edu.jsu.mcis.cs310.tas_fa26.dao;


import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.util.ArrayList;
import java.util.Locale;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import com.github.cliftonlabs.json_simple.*;
import java.sql.*;
import java.time.LocalDate;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;

public class ReportDAO {
    private static final String QUERY_BADGE_SUMMARY =
            "SELECT " +
            "b.id AS badgeid, " +
            "b.description AS name, " +
            "d.description AS department, " +
            "CASE " +
            "WHEN e.employeetypeid = 1 THEN 'Full-Time Employee' " +
            "ELSE 'Temporary Employee' " +
            "END AS type " +
            "FROM employee e " +
            "INNER JOIN badge b ON e.badgeid = b.id " +
            "INNER JOIN department d ON e.departmentid = d.id " +
            "WHERE e.active IS NOT NULL " +
            "AND (? IS NULL OR e.departmentid = ?) " +
            "ORDER BY b.description ASC";

private static final String QUERY_WHOS_IN_WHOS_OUT =
        "SELECT " +
        "e.firstname, " +
        "e.lastname, " +
        "e.badgeid, " +
        "e.employeetypeid, " +
        "s.description AS shift, " +
        "latest.eventtypeid, " +
        "latest.timestamp AS arrivaltime " +
        "FROM employee e " +
        "INNER JOIN shift s ON e.shiftid = s.id " +
        "LEFT JOIN event latest ON latest.id = ( " +
        "    SELECT ev.id " +
        "    FROM event ev " +
        "    WHERE ev.badgeid = e.badgeid " +
        "    AND ev.timestamp <= ? " +
        "    ORDER BY ev.timestamp DESC, ev.id DESC " +
        "    LIMIT 1 " +
        ") " +
        "WHERE e.active IS NOT NULL " +
        "AND (? IS NULL OR e.departmentid = ?) " +
        "ORDER BY " +
        "CASE WHEN latest.eventtypeid = 1 THEN 0 ELSE 1 END ASC, " +
        "e.employeetypeid DESC, " +
        "e.lastname ASC, " +
        "e.firstname ASC";

    

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
    private static final String QUERY_HOURS_SUMMARY = 
            "SELECT " +
            "e.id, " +
            "e.firstname, " +
            "e.middlename, " +
            "e.lastname, " +
            "e.employeetypeid, " +
            "e.departmentid, " +
            "e.badgeid, " +
            "d.description AS department " +
            "FROM employee e " +
            "LEFT JOIN department d ON e.departmentid = d.id " +
            "WHERE (? IS NULL OR e.departmentid = ?) " + 
            "AND (? IS NULL OR e.employeetypeid = ?) " +
            "ORDER BY e.lastname, e.firstname, e.middlename";
            

    
    private static final String QUERY_EMPLOYEE_SUMMARY =
            "SELECT " +
            "e.firstname AS firstname, " +
            "e.middlename AS middlename, " +
            "e.lastname AS lastname, " +
            "b.id AS badgeid, " +
            "DATE_FORMAT(e.active, '%m/%d/%Y') AS active, " +
            "d.description AS department, " +
            "et.description AS employeetype, " +
            "s.description AS shift " +
            "FROM employee e " +
            "INNER JOIN badge b ON e.badgeid = b.id " +
            "INNER JOIN department d ON e.departmentid = d.id " +
            "INNER JOIN employeetype et ON e.employeetypeid = et.id " +
            "INNER JOIN shift s ON e.shiftid = s.id " +
            "WHERE e.active IS NOT NULL " +
            "AND (? IS NULL OR e.departmentid = ?) " +
            "ORDER BY d.description ASC, " +
            "e.firstname ASC, " +
            "e.lastname ASC, " +
            "e.middlename ASC";

        
        
        
        

    private final DAOFactory daoFactory;

    ReportDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    
    public String getHoursSummary(LocalDate date, Integer departmentID, EmployeeType employeeType){
        
        JsonArray results = new JsonArray();
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        ShiftDAO shiftDAO = daoFactory.getShiftDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        
        LocalDate timeStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate timeEnd = timeStart.plusDays(6);
        
        Integer employeeTypeId = null;
        
        if (employeeType != null) {
            employeeTypeId = (employeeType == EmployeeType.FULL_TIME) ? 1 : 0;
        }
        
        try {
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                try (PreparedStatement ps = conn.prepareStatement(QUERY_HOURS_SUMMARY)){
                    
                    ps.setObject(1, departmentID, Types.INTEGER);
                    ps.setObject(2, departmentID, Types.INTEGER);
                    ps.setObject(3, employeeTypeId, Types.INTEGER);
                    ps.setObject(4, employeeTypeId, Types.INTEGER);
                    
                    try (ResultSet rs = ps.executeQuery()) {
                        
                        while (rs.next()){
                            
                           
                            String firstname = rs.getString("firstname");
                            String middlename = rs.getString("middlename");
                            String lastname = rs.getString("lastname");
                            String badgeID = rs.getString("badgeid");
                            int employeeTypeID = rs.getInt("employeetypeid");
                            String department = rs.getString("department");
                            
                            
                            
                            // check this out maybe ?? 
                            Badge badge = badgeDAO.find(badgeID);
                            Shift shift = shiftDAO.find(badge, date);
                            
   
                            
                            ArrayList <Punch> punches = punchDAO.list(badge, timeStart, timeEnd);
                            

                         
                            
                            
                            int totalMinutesWorked = 0 ;
                            
                            for (LocalDate currentDate = timeStart; !currentDate.isAfter(timeEnd);
                                    currentDate = currentDate.plusDays(1)) {
                                
                                
                                Shift dailyShift = shiftDAO.find(badge, currentDate);
                                ArrayList<Punch> dailyPunches = new ArrayList<>();
                                
                                
                                for (Punch punch : punches) {
                                    if (punch.getOriginaltimestamp().toLocalDate().equals(currentDate)){
                                      punch.adjust(dailyShift);
                                        dailyPunches.add(punch);
                                    }
                                }

                                totalMinutesWorked += DAOUtility.calculateTotalMinutes(dailyPunches, dailyShift);
                            }
                            
                            
                            double hours = Math.min(totalMinutesWorked , 2400) / 60.0;   // check for rounding ??
                            double OTHours = Math.max(totalMinutesWorked - 2400, 0) / 60.0;
                             
                            
                            // DO JSON
                            if (hours > 0) {
                              JsonObject employee = new JsonObject();
                              
                              
                              String employeeTypeDescription;
                              if(employeeTypeID == 1) {
                                  employeeTypeDescription = "Full-Time Employee";
                                }else {
                                  employeeTypeDescription = "Temporary Employee";
                                }
                              employee.put("employeetype", employeeTypeDescription);
                              String name = lastname + ", " + firstname + " " + middlename;
                              employee.put("shift", shift.getDescription());
                              employee.put("name", name);
                              employee.put("middlename", middlename);
                              employee.put("overtime", String.format(Locale.US, "%.2f", OTHours));
                              employee.put("department", department);
                              employee.put("regular", String.format(Locale.US, "%.2f", hours));                        
                              employee.put("lastname", lastname);
                              
                                     
                              results.add(employee);
                              

                            }
                            //Initializes ReportDAO- Author: Braden Pierce
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        return Jsoner.serialize(results);
        
    }
    
    
    
    
    public String getBadgeSummary(Integer departmentID) {

        JsonArray results = new JsonArray();

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                try (PreparedStatement ps =
                        conn.prepareStatement(QUERY_BADGE_SUMMARY)) {

                    ps.setObject(1, departmentID, Types.INTEGER);
                    ps.setObject(2, departmentID, Types.INTEGER);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            JsonObject employee = new JsonObject();

                            employee.put("badgeid", rs.getString("badgeid"));
                            employee.put("name", rs.getString("name"));
                            employee.put("department", rs.getString("department"));
                            employee.put("type", rs.getString("type"));

                            results.add(employee);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return Jsoner.serialize(results);
    }
    
    
public String getEmployeeSummary(Integer departmentid) {

    JsonArray results = new JsonArray();

    try {

        Connection conn = daoFactory.getConnection();

        if (conn.isValid(0)) {

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_EMPLOYEE_SUMMARY)) {

                ps.setObject(1, departmentid, Types.INTEGER);
                ps.setObject(2, departmentid, Types.INTEGER);

                try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    JsonObject employee = new JsonObject();
                        
                        employee.put("firstname",
                        rs.getString("firstname"));

                        employee.put("middlename",
                        rs.getString("middlename"));

                        employee.put("lastname",
                        rs.getString("lastname"));

                        employee.put("badgeid",
                        rs.getString("badgeid"));

                        employee.put("active",
                        rs.getString("active"));

                        employee.put("department",
                        rs.getString("department"));

                        employee.put("employeetype",
                        rs.getString("employeetype"));

                        employee.put("shift",
                        rs.getString("shift"));

                        results.add(employee);
                    } } } }

    } catch (SQLException e) {
        throw new DAOException(e.getMessage());
    }

    return Jsoner.serialize(results);
}


public String getWhosInWhosOut(
        LocalDateTime datetime, Integer departmentid) {

    JsonArray results = new JsonArray();

    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss",
                    Locale.US
            );

    try {

        Connection conn = daoFactory.getConnection();

        if (conn.isValid(0)) {

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_WHOS_IN_WHOS_OUT)) {

                ps.setTimestamp(1, Timestamp.valueOf(datetime));

                ps.setObject(2, departmentid, Types.INTEGER);
                ps.setObject(3, departmentid, Types.INTEGER);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        JsonObject employee = new JsonObject();

                        employee.put(
                                "firstname",
                                rs.getString("firstname")
                        );

                        employee.put(
                                "lastname",
                                rs.getString("lastname")
                        );

                        employee.put(
                                "badgeid",
                                rs.getString("badgeid")
                        );

                        int employeetypeid =
                                rs.getInt("employeetypeid");

                        employee.put(
                                "employeetype",
                                employeetypeid == 1
                                    ? "Full-Time Employee"
                                    : "Temporary Employee"
                        );

                        employee.put(
                                "shift",
                                rs.getString("shift")
                        );

                        int eventtypeid =
                                rs.getInt("eventtypeid");

                        boolean hasEvent =
                                !rs.wasNull();

                        if (hasEvent && eventtypeid == 1) {

                            employee.put("status", "In");

                            Timestamp arrival =
                                    rs.getTimestamp("arrivaltime");

                            if (arrival != null) {
                                employee.put(
                                        "arrived",
                                        arrival.toLocalDateTime()
                                                .format(formatter)
                                                .toUpperCase(Locale.US)
                                );
                            }

                        } else {

                            employee.put("status", "Out");

                        }

                        results.add(employee);
                    }
                }
            }
        }

    } catch (SQLException e) {

        throw new DAOException(e.getMessage());

    }

    return Jsoner.serialize(results);
}
// Catches from SQL then returns the results- Author: Braden Pierce


}

