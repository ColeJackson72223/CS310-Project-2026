package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class PunchDAO {
    
    private static final String QUERY_FIND =
            "SELECT * FROM event WHERE id = ?";
    
    private static final String QUERY_LIST =   
            "SELECT * FROM event WHERE badgeid = ? " +
            "AND timestamp >= ? AND timestamp < ? " +
            "ORDER BY timestamp ASC";
    
    private static final String QUERY_NEXT = 
            "SELECT * FROM event WHERE badgeid = ? " +
            "AND timestamp >= ? AND timestamp < ? " +
            "AND eventtypeid IN (0, 2) " +
            "ORDER BY timestamp ASC LIMIT 1";
    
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
    
    public ArrayList <Punch> list(Badge badge, LocalDate date) {
        
        ArrayList<Punch> punches = new ArrayList<>();
        
        LocalDate nextdate = date.plusDays(1);
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
               
                ps = conn.prepareStatement(
                        "SELECT * FROM event "
                        + "WHERE badgeid = ? "
                        + "AND timestamp >= ? "
                        + "AND timestamp < ? "
                        + "ORDER BY timestamp ASC"
                );
                
                
                ps.setString(1, badge.getId());
                ps.setTimestamp(2, Timestamp.valueOf(date.atStartOfDay()));
                ps.setTimestamp(3, Timestamp.valueOf(nextdate.atStartOfDay()));
                
                boolean hasresults = ps.execute();
                
                if (hasresults) {
                    
                    rs = ps.getResultSet();
                    
                    while(rs.next()) {
                        
                        int id = rs.getInt("id");
                        int terminalid = rs.getInt("terminalid");
                        String badgeid = rs.getString("badgeid");
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        int eventtypeid = rs.getInt("eventtypeid");
                        
                        Badge b = daoFactory.getBadgeDAO().find(badgeid);
                        
                        EventType punchtype;
                        
                        if(eventtypeid == 0) {
                            punchtype = EventType.CLOCK_OUT;
                        } else if (eventtypeid == 1) {
                            punchtype = EventType.CLOCK_IN;
                        } else {
                            punchtype = EventType.TIME_OUT;
                        }
                        
                        LocalDateTime originaltimestamp =
                                timestamp.toLocalDateTime();
                        Punch punch = new Punch(
                                id,
                                terminalid,
                                b,
                                originaltimestamp,
                                punchtype
                        );
                        
                        punches.add(punch);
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
        
        return punches;
    }
}


