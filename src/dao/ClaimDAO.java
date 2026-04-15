package dao;

import db.DBConnection;
import model.Claim;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {
    
    // Submitting a claim needs a database connection so it can be handled within a transaction
    // in the ClaimService class. So we pass the Connection explicitly.
    public boolean submitClaim(Connection conn, Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (user_id, policy_id, amount, claim_date, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, claim.getUserId());
            pstmt.setInt(2, claim.getPolicyId());
            pstmt.setDouble(3, claim.getAmount());
            pstmt.setDate(4, claim.getClaimDate());
            pstmt.setString(5, claim.getStatus());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public List<Claim> getClaimsByUserId(int userId) {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT * FROM claims WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while(rs.next()) {
                claims.add(new Claim(
                        rs.getInt("claim_id"),
                        rs.getInt("user_id"),
                        rs.getInt("policy_id"),
                        rs.getDouble("amount"),
                        rs.getDate("claim_date"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return claims;
    }
    
    public String getClaimStatus(int claimId) {
        String sql = "SELECT status FROM claims WHERE claim_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, claimId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }
}
