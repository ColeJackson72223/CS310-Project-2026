
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.*;
import java.util.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import com.github.cliftonlabs.json_simple.*;


/**
 * 
 * Utility class for DAOs.  This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 * 
 */
public final class DAOUtility {

    private DAOUtility() {
        // Prevent instantiation
    }

    public static String getPunchListAsJSON(ArrayList<Punch> punchList) {

        JsonArray jsonArray = new JsonArray();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE MM/dd/yyyy HH:mm:ss",
                        Locale.US
                );

        for (Punch punch : punchList) {

            JsonObject jsonPunch = new JsonObject();

            jsonPunch.put("id",
                    String.valueOf(punch.getID()));

            jsonPunch.put("terminalid",
                    String.valueOf(punch.getTerminalid()));

            jsonPunch.put("badgeid",
                    punch.getBadge().getId());

            jsonPunch.put("originaltimestamp",
                    punch.getOriginaltimestamp()
                            .format(formatter)
                            .toUpperCase(Locale.US));

            jsonPunch.put("adjustedtimestamp",
                    punch.getAdjustedtimestamp() == null
                            ? ""
                            : punch.getAdjustedtimestamp()
                                    .format(formatter)
                                    .toUpperCase(Locale.US));

            jsonPunch.put("adjustmenttype",
                    punch.getAdjustmenttype() == null
                            ? "None"
                            : punch.getAdjustmenttype().toString());

            jsonPunch.put("punchtype",
                    punch.getPunchtype().toString());

            jsonArray.add(jsonPunch);
        }

        return Jsoner.serialize(jsonArray);
    }
}

//code above by Brayden H.