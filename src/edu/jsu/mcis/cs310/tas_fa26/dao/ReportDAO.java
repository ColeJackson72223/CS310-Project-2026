package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.*;
import java.sql.*;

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

}

