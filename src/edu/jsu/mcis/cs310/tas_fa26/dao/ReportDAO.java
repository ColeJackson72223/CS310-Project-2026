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
}

