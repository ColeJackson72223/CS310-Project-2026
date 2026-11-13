package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;
/**
 * Provides database connections and creates Data Access
 * Objects (DAOs) for the Time and Attendance System.
 * Loads database connection settings from DAOProperties
 * and provides access to the various DAO classes.
 */
public final class DAOFactory {

    /**
 * Property key for the database connection URL.
 */
private static final String PROPERTY_URL = "url";

/**
 * Property key for the database username.
 */
private static final String PROPERTY_USERNAME = "username";

/**
 * Property key for the database password.
 */
private static final String PROPERTY_PASSWORD = "password";

/**
 * Database connection URL, username, and password.
 */
private final String url, username, password;

/**
 * Database connection shared by the DAO objects.
 */
private Connection conn = null;
/**
 * Creates a DAOFactory using the specified database
 * configuration prefix. Loads the database connection
 * properties and establishes a connection to the database.
 *
 * @param prefix The prefix used to locate the database
 *               configuration properties.
 * @throws DAOException If the database connection fails.
 */
    public DAOFactory(String prefix) {

        DAOProperties properties = new DAOProperties(prefix);

        this.url = properties.getProperty(PROPERTY_URL);
        this.username = properties.getProperty(PROPERTY_USERNAME);
        this.password = properties.getProperty(PROPERTY_PASSWORD);

        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

    }
/**
 * Returns the database connection used by the DAO objects.
 *
 * @return The database connection.
 */
    Connection getConnection() {
        return conn;
    }
/**
 * Creates and returns a BadgeDAO for accessing
 * employee badge records in the database.
 *
 * @return A new BadgeDAO instance.
 */
    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }
  /**
 * Creates and returns a DepartmentDAO for accessing
 * department records in the database.
 *
 * @return A new DepartmentDAO instance.
 */  
    public DepartmentDAO getDepartmentDAO() {
        return new DepartmentDAO(this);
    }
  /**
 * Creates and returns a ShiftDAO for accessing
 * employee shift records in the database.
 *
 * @return A new ShiftDAO instance.
 */  
    public ShiftDAO getShiftDAO() {
        return new ShiftDAO(this);
    }
 /**
 * Creates and returns a PunchDAO for accessing
 * employee punch records in the database.
 *
 * @return A new PunchDAO instance.
 */   
    public PunchDAO getPunchDAO() {
        return new PunchDAO(this);
    }
 /**
 * Creates and returns an EmployeeDAO for accessing
 * employee records in the database.
 *
 * @return A new EmployeeDAO instance.
 */   
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
   /**
 * Creates and returns an AbsenteeismDAO for accessing
 * employee absenteeism records in the database.
 *
 * @return A new AbsenteeismDAO instance.
 */ 
    public AbsenteeismDAO getAbsenteeismDAO() {
        return new AbsenteeismDAO(this);
}
    /**
 * Creates and returns a ReportDAO for accessing
 * report records in the database.
 *
 * @return A new ReportDAO instance.
 */
     public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }
}
