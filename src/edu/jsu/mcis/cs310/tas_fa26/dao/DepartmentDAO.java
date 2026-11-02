/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Department;
import java.sql.*;
/**
 * <p>This DAO (Data Access Object) class is focused on the "find()" method.
 * This method takes in an int as a parameter and then uses that int to fill in
 * a space for our prepared statement so that the method can find the needed
 * department based on the input given. The method then returns the department
 * as a department object.</p>
 * @author Isaac Schuler
 */
public class DepartmentDAO {
    
    private static final String FIND = "SELECT * FROM department WHERE id = ?";

    private final DAOFactory daoFactory;

    DepartmentDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }
    
    public Department find(int id){
        
        Department department = null;

        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(FIND);
                ps.setString(1, String.valueOf(id));

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        String terminalid = rs.getString("terminalid");
                        department = new Department(id, description, terminalid);

                    }

                }

            }
            
        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }
        
        return department;
    }
}
