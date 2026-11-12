/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;


import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;

import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Data access object for storing and retrieving employee
 * absenteeism records from the database.
 *
 * @author Brayden H.
 */
public class AbsenteeismDAO {
/**
 * The DAO factory used to obtain database connections
 * for storing and retrieving absenteeism records.
 */
    private final DAOFactory daoFactory;
/**
 * Creates an absenteeism DAO using the specified DAO factory.
 *
 * @param daoFactory The factory used to obtain database connections.
 */
    AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
/**
 * Creates a new absenteeism record in the database.
 * If a record already exists for the same employee and
 * pay period, its percentage is updated.
 *
 * @param absenteeism The absenteeism record to save.
 * @throws DAOException If a database error occurs.
 */
    public void create(Absenteeism absenteeism) {

        String sql =
                "INSERT INTO absenteeism " +
                "(employeeid, payperiod, percentage) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "percentage = VALUES(percentage)";

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setInt(1,
                        absenteeism.getEmployee().getId());

                ps.setDate(2,
                        Date.valueOf(absenteeism.getPayperiod()));

                ps.setBigDecimal(3,
                        absenteeism.getPercentage());

                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }
/**
 * Retrieves an employee's absenteeism record for the
 * weekly pay period containing the specified date.
 *
 * @param employee The employee whose record is being retrieved.
 * @param date A date within the requested pay period.
 * @return The absenteeism record, or null if no record exists.
 * @throws DAOException If a database error occurs.
 */
    public Absenteeism find(Employee employee, LocalDate date) {

        String sql =
                "SELECT percentage FROM absenteeism " +
                "WHERE employeeid = ? AND payperiod = ?";

        LocalDate payperiod = date.with(
                java.time.temporal.TemporalAdjusters
                        .previousOrSame(java.time.DayOfWeek.SUNDAY));

        try {
            Connection conn = daoFactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setInt(1, employee.getId());
                ps.setDate(2, Date.valueOf(payperiod));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        BigDecimal percentage =
                                rs.getBigDecimal("percentage");

                        return new Absenteeism(
                                employee, payperiod, percentage);
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }
}

//Made by Brayden H.