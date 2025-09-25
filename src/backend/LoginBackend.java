package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import globemed.database.DBConnection;

public class LoginBackend {
    public static String authenticate(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String role = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT mst.type_name as role " +
                         "FROM medicalstaff ms " +
                         "JOIN medicalstaff_type mst ON ms.medicalstaff_type_id = mst.id " +
                         "WHERE ms.username = ? AND ms.password = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                role = rs.getString("role");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return role;
    }
    
    // Get staff full name for display
    public static String getStaffFullName(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String fullName = "";
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT full_name FROM medicalstaff WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                fullName = rs.getString("full_name");
            }
        } catch (SQLException e) { 
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return fullName;
    }
}