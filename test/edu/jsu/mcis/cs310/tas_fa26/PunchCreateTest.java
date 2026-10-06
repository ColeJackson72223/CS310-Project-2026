package edu.jsu.mcis.cs310.tas_fa26;


import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.*;
import static org.junit.Assert.*;

public class PunchCreateTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }

    @Test
    public void testCreatePunch1() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        /* Create New Punch Object */
        
        Punch p1 = new Punch(103, badgeDAO.find("021890C0"), EventType.CLOCK_IN);

        /* Create Timestamp Objects */
        
        LocalDateTime ots, rts;

        /* Get Punch Properties */
        
        String badgeid = p1.getBadge().getId();
        ots = p1.getOriginaltimestamp();
        int terminalid = p1.getTerminalid();
        EventType punchtype = p1.getPunchtype();

        /* Insert Punch Into Database */
        
        int punchid = punchDAO.create(p1);

        /* Retrieve New Punch */
        
        Punch p2 = punchDAO.find(punchid);

        /* Compare Punches */
        
        assertEquals(badgeid, p2.getBadge().getId());

        rts = p2.getOriginaltimestamp();

        assertEquals(Integer.valueOf(terminalid), p2.getTerminalid());
        assertEquals(punchtype, p2.getPunchtype());
        assertEquals(ots.format(dtf), rts.format(dtf));

    }
    
     @Test
    public void testCreateAuthorized() {
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        Punch p1 = new Punch(
            103,
            badgeDAO.find("021890C0"),
            EventType.CLOCK_IN
        );
        int punchid = punchDAO.create(p1);
        assertTrue(punchid > 0);
        Punch p2 = punchDAO.find(punchid);
        assertNotNull(p2);
        assertEquals("021890C0", p2.getBadge().getId());
        assertEquals(Integer.valueOf(103), p2.getTerminalid());
        assertEquals(EventType.CLOCK_IN, p2.getPunchtype());
    }
        @Test
    public void testCreateUnauthorized() {
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        Punch p1 = new Punch(
            999,
            badgeDAO.find("021890C0"),
            EventType.CLOCK_IN
        );
        int punchid = punchDAO.create(p1);
        assertEquals(0, punchid);
    }
    @Test
    public void testCreateAdmin() {
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        Punch p1 = new Punch(
            0,
            badgeDAO.find("021890C0"),
            EventType.CLOCK_IN
        );
        int punchid = punchDAO.create(p1);
        assertTrue(punchid > 0);
        Punch p2 = punchDAO.find(punchid);
        assertNotNull(p2);
        assertEquals("021890C0", p2.getBadge().getId());
        assertEquals(Integer.valueOf(0), p2.getTerminalid());
        assertEquals(EventType.CLOCK_IN, p2.getPunchtype());
    }
    @Test
    public void testCreateClockOutPunch() {
        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        Punch p1 = new Punch(
            103,
            badgeDAO.find("021890C0"),
            EventType.CLOCK_OUT
        );
        int punchid = punchDAO.create(p1);
        assertTrue(punchid > 0);
        Punch p2 = punchDAO.find(punchid);
        assertNotNull(p2);
        assertEquals("021890C0", p2.getBadge().getId());
        assertEquals(Integer.valueOf(103), p2.getTerminalid());
        assertEquals(EventType.CLOCK_OUT, p2.getPunchtype());
    }



}
