package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Jeremiah Brand
 */
public class EmployeeDAO {

    /**
     * <p>Strings holding sql queries to be called in the class' methods</p>
     */
    private static final String QUERY_FIND_ID = "SELECT * FROM employee WHERE id = ?";
    private static final String QUERY_FIND_BADGE = "SELECT id FROM employee WHERE badgeid = ?";
    private static final String CREATE = "INSERT INTO employee (firstname, "
            + "middlename, lastname, active, badgeid, departmentid, shiftid, "
            + "employeetypeid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String DELETE = "DELETE FROM employee WHERE id = ?";
    private static final String UPDATE = "UPDATE employee SET firstname = ?,"
            + "middlename = ?, lastname = ?, active = ?, inactive = ?, badgeid = ?, "
            + "departmentid = ?, shiftid = ?, employeetypeid = ? WHERE id = ?";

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
                        
                       Timestamp its = rs.getTimestamp("inactive");
                       LocalDateTime inactive = (its != null) ? its.toLocalDateTime() : null;

                        Badge badge = daoFactory.getBadgeDAO().find(rs.getString("badgeid"));
                        Department department = daoFactory.getDepartmentDAO().find(rs.getInt("departmentid"));
                        Shift shift = daoFactory.getShiftDAO().find(rs.getInt("shiftid"));

                        /* 1 = full-time, anything else = part-time */

                        EmployeeType type = (rs.getInt("employeetypeid") == 1)
                                ? EmployeeType.FULL_TIME
                                : EmployeeType.PART_TIME;

                        employee = new Employee(id, firstname, middlename, lastname,
                                active, badge, department, shift, type);
                        employee.setInactive(inactive);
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
    
    /**
     * <p>This method receives an Employee object and adds its information
     * to the database.</p>
     * 
     * @author Isaac Schuler
     * @param employee
     * @return Integer id
     */
    public Integer create(Employee employee) {
        
        Integer id = null;
        PreparedStatement ps = null;
        ResultSet newKey = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                String first = employee.getFirstname();
                String middle = employee.getMiddlename();
                String last = employee.getLastname();
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime active = employee.getActive();
                String activeString = active.format(formatter);
                
                Badge badge = employee.getBadge();
                Department department = employee.getDepartment();
                Shift shift = employee.getShift();
                EmployeeType employeetype = employee.getEmployeeType();
                
                
                ps = conn.prepareStatement(CREATE, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, first);
                ps.setString(2, middle);
                ps.setString(3, last);
                ps.setString(4, activeString);
                ps.setString(5, badge.getId());
                ps.setInt(6, department.getId());
                ps.setInt(7, shift.getId());
                ps.setInt(8, employeetype.ordinal());
                
                
                int updateCount = ps.executeUpdate();
                
                if (updateCount > 0) {
                    
                    newKey = ps.getGeneratedKeys();
                    if (newKey.next()) {

                    id = newKey.getInt(1);
                    
                    }
                }
            }
            
        }
        
        catch (Exception e) { e.printStackTrace(); }
        
        finally {
            
            if (ps != null) { try { ps.close(); } catch (Exception e) { e.printStackTrace(); } }
            
        }
        
        return id;
    }
    
    /**
     * <p>This method receives an integer as an argument, finds the 
     * corresponding employeeid in the database, and removes that employee 
     * from the database. If removal is successful, the method returns true.</p>
     * 
     * @author Isaac Schuler
     * @param id
     * @return boolean result
     */
    public boolean delete(int id) {
        
        boolean result = false;
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(DELETE);
                ps.setInt(1, id);
                
                int updateCount = ps.executeUpdate();
                
                if (updateCount > 0) {
                    
                    result = true;
   
                }
            }
            
        }
        
        catch (Exception e) { e.printStackTrace(); }
        
        finally {
            
            if (ps != null) { try { ps.close(); } catch (Exception e) { e.printStackTrace(); } }
            
        }
        
        return result;
    }
    
    /**
     * <p>This method receives and employee object and updates the information
     * in the database at the corresponding id. If the data is changed 
     * successfully, the method returns true.</p>
     * 
     * @author Isaac Schuler
     * @param employee
     * @return boolean result
     */
    public boolean update(Employee employee) {
        
        boolean result = false;
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                String first = employee.getFirstname();
                String middle = employee.getMiddlename();
                String last = employee.getLastname();
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime active = employee.getActive();
                String activeString = active.format(formatter);
                
                LocalDateTime inactive = employee.getInactive();
                String inactiveString = inactive.format(formatter);
                
                Badge badge = employee.getBadge();
                Department department = employee.getDepartment();
                Shift shift = employee.getShift();
                EmployeeType employeetype = employee.getEmployeeType();
                
                int id = employee.getId();
                
                ps = conn.prepareStatement(UPDATE);
                ps.setString(1, first);
                ps.setString(2, middle);
                ps.setString(3, last);
                ps.setString(4, activeString);
                ps.setString(5, inactiveString);
                ps.setString(6, badge.getId());
                ps.setInt(7, department.getId());
                ps.setInt(8, shift.getId());
                ps.setInt(9, employeetype.ordinal());
                ps.setInt(10, id);
                
                int updateCount = ps.executeUpdate();
                
                if (updateCount > 0) {
                    
                    result = true;
   
                }
            }
            
        }
        
        catch (Exception e) { e.printStackTrace(); }
        
        finally {
            
            if (ps != null) { try { ps.close(); } catch (Exception e) { e.printStackTrace(); } }
            
        }
        
        return result;
    }
}
