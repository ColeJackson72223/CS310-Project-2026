package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Map;

public class ShiftDAO {

    private static final String QUERY_FIND
            = "SELECT description, dailyschedule.roundinterval, dailyschedule.graceperiod, dailyschedule.dockpenalty, dailyschedule.lunchthreshold, dailyschedule.shiftstart AS shiftstart, dailyschedule.shiftstop AS shiftstop, dailyschedule.lunchstart AS lunchstart, dailyschedule.lunchstop AS lunchstop FROM (shift JOIN dailyschedule ON shift.dailyscheduleid = dailyschedule.id) WHERE shift.id = ?";

    private static final String QUERY_FIND_BY_BADGE
            = "SELECT shiftid FROM employee WHERE badgeid = ?";

    private static final String QUERY_FIND_DAILYSCHEDULE
            = "SELECT * FROM dailyschedule WHERE id = ?";

    // recurring = "end" is null; temporary = "end" is not null; badgeid null = all employees
    private static final String QUERY_RECURRING_ALL
            = "SELECT * FROM scheduleoverride WHERE `end` IS NULL AND badgeid IS NULL ORDER BY `start`";

    private static final String QUERY_RECURRING_BADGE
            = "SELECT * FROM scheduleoverride WHERE `end` IS NULL AND badgeid = ? ORDER BY `start`";

    private static final String QUERY_TEMPORARY_ALL
            = "SELECT * FROM scheduleoverride WHERE `end` IS NOT NULL AND badgeid IS NULL ORDER BY `start`";

    private static final String QUERY_TEMPORARY_BADGE
            = "SELECT * FROM scheduleoverride WHERE `end` IS NOT NULL AND badgeid = ? ORDER BY `start`";

    private final DAOFactory daoFactory;

    ShiftDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /* Finds a shift by ID; default schedule only (no overrides). */
    public Shift find(int id) {

        Shift shift = null;

        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            
            Connection conn = daoFactory.getConnection();
            
            PreparedStatement pstmt = conn.prepareStatement(QUERY_FIND);
            pstmt.setInt(1, id);
            
            boolean hasresults = pstmt.execute();
            
            if ( hasresults ) {
                
                ResultSet resultset = pstmt.getResultSet();
                
                if (resultset.next()) {
                    
                    HashMap<String, Object> p = new HashMap<>();
                    
                    p.put("id", id);

                    p.put("description", resultset.getString("description"));
                    p.put("roundinterval", resultset.getInt("roundinterval"));
                    p.put("graceperiod", resultset.getInt("graceperiod"));
                    p.put("dockpenalty", resultset.getInt("dockpenalty"));
                    p.put("lunchthreshold", resultset.getInt("lunchthreshold"));

                    p.put("shiftstart", resultset.getTime("shiftstart").toLocalTime());
                    p.put("shiftstop", resultset.getTime("shiftstop").toLocalTime());
                    p.put("lunchstart", resultset.getTime("lunchstart").toLocalTime());
                    p.put("lunchstop", resultset.getTime("lunchstop").toLocalTime());
                    
                    shift = new Shift(p);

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

        return shift;

    }

    /* Finds an employee's shift with overrides applied for the pay period containing the given date. */
    public Shift find(Badge badge, LocalDate payperiod) {

        Shift shift = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
                ps.setString(1, badge.getId());
                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        // Layer 1: default schedule
                        shift = find(rs.getInt("shiftid"));

                        if (shift != null) {

                            // Pay period runs Sunday-Saturday
                            LocalDate periodStart = payperiod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

                            // Layers 2-5, lowest priority first so later layers overwrite earlier ones
                            applyOverrides(shift, QUERY_RECURRING_ALL, null, periodStart);
                            applyOverrides(shift, QUERY_RECURRING_BADGE, badge.getId(), periodStart);
                            applyOverrides(shift, QUERY_TEMPORARY_ALL, null, periodStart);
                            applyOverrides(shift, QUERY_TEMPORARY_BADGE, badge.getId(), periodStart);
                        }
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

        return shift;
    }

    /* Uses the pay period containing today's date. */
    public Shift find(Badge badge) {
        return find(badge, LocalDate.now());
    }

    private void applyOverrides(Shift shift, String query, String badgeid, LocalDate periodStart) {

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(query);

                if (badgeid != null) {
                    ps.setString(1, badgeid);
                }

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        DayOfWeek day = DayOfWeek.of(rs.getInt("day"));

                        // Actual calendar date of this weekday within the pay period
                        LocalDate date = periodStart.plusDays(day.getValue() % 7);

                        LocalDate start = rs.getTimestamp("start").toLocalDateTime().toLocalDate();
                        Timestamp end = rs.getTimestamp("end");

                        boolean applies = !date.isBefore(start);

                        if (end != null) {
                            applies = applies && !date.isAfter(end.toLocalDateTime().toLocalDate());
                        }

                        if (applies) {
                            shift.setDailySchedule(day, findDailySchedule(rs.getInt("dailyscheduleid")));
                        }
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
    }

    private DailySchedule findDailySchedule(int id) {

        DailySchedule schedule = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_DAILYSCHEDULE);
                ps.setInt(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        Map<String, Object> data = new HashMap<>();

                        data.put("shiftstart", rs.getString("shiftstart"));
                        data.put("shiftstop", rs.getString("shiftstop"));
                        data.put("roundinterval", rs.getString("roundinterval"));
                        data.put("graceperiod", rs.getString("graceperiod"));
                        data.put("dockpenalty", rs.getString("dockpenalty"));
                        data.put("lunchstart", rs.getString("lunchstart"));
                        data.put("lunchstop", rs.getString("lunchstop"));
                        data.put("lunchthreshold", rs.getString("lunchthreshold"));

                        schedule = new DailySchedule(data);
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

        return schedule;
    }
}