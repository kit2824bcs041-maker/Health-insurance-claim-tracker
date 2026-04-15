package dao;

import db.DBConnection;
import model.Policy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PolicyDAO {

    public List<Policy> getPoliciesByUserId(int userId) {
        List<Policy> policies = new ArrayList<>();
        String sql = "SELECT * FROM policies WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Policy policy = new Policy(
                        rs.getInt("policy_id"),
                        rs.getInt("user_id"),
                        rs.getString("policy_name"),
                        rs.getDouble("coverage_amount"),
                        rs.getDouble("premium_amount")
                );
                policies.add(policy);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return policies;
    }
    
    public Policy getPolicyById(int policyId) {
        String sql = "SELECT * FROM policies WHERE policy_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, policyId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Policy(
                        rs.getInt("policy_id"),
                        rs.getInt("user_id"),
                        rs.getString("policy_name"),
                        rs.getDouble("coverage_amount"),
                        rs.getDouble("premium_amount")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
