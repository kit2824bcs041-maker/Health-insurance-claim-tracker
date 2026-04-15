package service;

import dao.ClaimDAO;
import db.DBConnection;
import model.Claim;

import java.sql.Connection;
import java.sql.SQLException;

public class ClaimService {
    
    private final ClaimDAO claimDAO;

    public ClaimService() {
        this.claimDAO = new ClaimDAO();
    }

    /**
     * Processes a new claim using a database transaction.
     * Demonstrates DBMS concept of Transactions (Commit/Rollback).
     */
    public boolean processNewClaim(Claim claim) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            // Start transaction
            conn.setAutoCommit(false); 

            // Execute the claim submission logic
            boolean isSubmitted = claimDAO.submitClaim(conn, claim);

            if (isSubmitted) {
                // If everything is fine, commit the transaction
                conn.commit();
                return true;
            } else {
                // If submission failed logically without exception, rollback just in case
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Transaction Failed. Rolling back changes. Error: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    // Reset auto-commit to default
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
