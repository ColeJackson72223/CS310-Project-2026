package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

public class BadgeDAO {

    /**
     * <p>Strings that hold sql queries to be called in the class' methods</p>
     */
    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String CREATE = "INSERT INTO badge (id, description) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE badge SET description = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM badge WHERE id = ?";

    private final DAOFactory daoFactory;

    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public Badge find(String id) {

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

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

        return badge;

    }
    
    /**
     * <p>This method accepts a badge object and adds its information to the 
     * database. Returns true if insertion was successful.</p>
     * 
     * @author
     * @param badge
     * @return boolean result
     */
    public boolean create(Badge badge) {
        
        boolean result = false;
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                String description = badge.getDescription();
                String id = badge.getId();
                
                ps = conn.prepareStatement(CREATE);
                ps.setString(1, id);
                ps.setString(2, description);
                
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
     * <p>This method accepts a badge object and updates the information in
     * the database at the corresponding badgeid. Returns true if update was
     * successful.</p>
     * 
     * @author
     * @param badge
     * @return boolean result
     */
    public boolean update(Badge badge) {
        
        boolean result = false;
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                String description = badge.getDescription();
                String id = badge.getId();
                
                ps = conn.prepareStatement(UPDATE);
                ps.setString(1, description);
                ps.setString(2, id);
                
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
     * <p>This method accepts a string as an argument and deletes the badge in
     * the database with the corresponding badgeid. Returns true if delete was
     * successful.</p>
     * 
     * @author Isaac Schuler
     * @param id
     * @return boolean result
     */
    public boolean delete(String id) {
        
        boolean result = false;
        PreparedStatement ps = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(DELETE);
                ps.setString(1, id);
                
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
