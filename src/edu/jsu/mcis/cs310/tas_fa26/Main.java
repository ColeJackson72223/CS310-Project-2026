package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

// Hello is this thing on? Jeremiah Brand speaking! Try again!
//Isaac was able to set up properly.
//Brayden - respository access test
public class Main {

    public static void main(String[] args) {
        
        // Test Database Connectivity.  First, get DAO objects ...

        DAOFactory daoFactory = new DAOFactory("tas.jdbc");
        
        LocalTime start = LocalTime.parse("22:30:00");
        LocalTime stop = LocalTime.parse("07:00:00");
        
        int duration = (int) (ChronoUnit.MINUTES.between(stop, start));
        
        System.out.println("Duration: " + duration);
        
        /*
        ShiftDAO dao = daoFactory.getShiftDAO();
        
        Shift s = dao.find(1);
        
        System.out.println(s);
        
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        
        // ... then, attempt to find a badge ...

        Badge b = badgeDAO.find("C4F37EFF");
        
        // Output should be: "Test Badge: #C4F37EFF (Welch, Travis C)"
        
        System.err.println("Test Badge: " + b.toString());

        */

    }

}
