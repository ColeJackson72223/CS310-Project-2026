package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.*;
import java.time.LocalDateTime;

public class PunchDAO {
    
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";
    
    private final DAOFactory daoFactory;
    
    PunchDAO(DAOFactory daoFactory) {
        
        this.daoFactory = daoFactory;
        
    }
    
    public Punch find(int id) {
        
        Punch punch = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);
                
                boolean hasresults = ps.execute();
                if(hasresults) {
                    
                    rs = ps.getResultSet();
                    
                    while (rs.next()) {
                        
                        int terminalid = rs.getInt("terminalid");
                        String badgeid = rs.getString("badgeid");
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        int eventtypeid = rs.getInt("eventtypeid");
                        
                        Badge badge = daoFactory.getBadgeDAO().find(badgeid);
                        
                        EventType punchtype;
                        
                        if (eventtypeid == 0) {
                            punchtype = EventType.CLOCK_OUT;
                        } else if (eventtypeid == 1) {
                            punchtype = EventType.CLOCK_IN;
                        } else {
                            punchtype = EventType.TIME_OUT;
                        }
                        
                        LocalDateTime originaltimestamp = 
                                timestamp.toLocalDateTime();
                        
                        punch = new Punch(
                                id,
                                terminalid,
                                badge,
                                originaltimestamp,
                                punchtype
                        );
                        
                        
                    }
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
            
        } finally {
            
            if(rs!= null) {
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
        
        return punch;
    }
}


