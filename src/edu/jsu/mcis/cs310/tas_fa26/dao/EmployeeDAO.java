package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.time.LocalDateTime;

/**
 *
 * @author Jeremiah Brand
 */
public class EmployeeDAO {

    private static final String QUERY_FIND_ID = "SELECT * FROM employee WHERE id = ?";
    private static final String QUERY_FIND_BADGE = "SELECT id FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    EmployeeDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Employee find(int id) {

        Employee employee = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_ID);
                ps.setInt(1, id);

                if (ps.execute()) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        String firstname = rs.getString("firstname");
                        String middlename = rs.getString("middlename");
                        String lastname = rs.getString("lastname");

                        Timestamp ts = rs.getTimestamp("active");
                        LocalDateTime active = (ts != null) ? ts.toLocalDateTime() : null;

                        Badge badge = daoFactory.getBadgeDAO().find(rs.getString("badgeid"));
                        Department department = daoFactory.getDepartmentDAO().find(rs.getInt("departmentid"));
                        Shift shift = daoFactory.getShiftDAO().find(rs.getInt("shiftid"));

                        /* 1 = full-time, anything else = part-time */

                        EmployeeType type = (rs.getInt("employeetypeid") == 1)
                                ? EmployeeType.FULL_TIME
                                : EmployeeType.PART_TIME;

                        employee = new Employee(id, firstname, middlename, lastname,
                                active, badge, department, shift, type);
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        } finally {
            if (rs != null) {
                try { rs.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
            if (ps != null) {
                try { ps.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
        }

        return employee;
    }

    public Employee find(Badge badge) {

        Employee employee = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BADGE);
                ps.setString(1, badge.getId());

                if (ps.execute()) {

                    rs = ps.getResultSet();

                    if (rs.next()) {
                        employee = find(rs.getInt("id"));
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        } finally {
            if (rs != null) {
                try { rs.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
            if (ps != null) {
                try { ps.close(); } catch (SQLException e) { throw new DAOException(e.getMessage()); }
            }
        }

        return employee;
    }
}
