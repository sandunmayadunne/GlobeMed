package backend;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.sql.*;
import javax.swing.DefaultComboBoxModel;
import globemed.database.DBConnection;

public class SecurityManagerBackend {
    private static final String ALGORITHM = "AES";
    private static final String SECRET_KEY_BASE64 = "R2xvYmVNZWRTZWN1cmUxNg=="; 
    
    private static final Map<String, String[]> ROLE_ACCESS = new HashMap<>();
    static {
        ROLE_ACCESS.put("Admin", new String[]{"Claims"});
        ROLE_ACCESS.put("Doctor", new String[]{"Patients"});
        ROLE_ACCESS.put("Nurse", new String[]{"Patients"});
        ROLE_ACCESS.put("Pharmacist", new String[]{"Claims"});
    }
    
    public static boolean hasAccess(String role, String resourceType) {
        // Chain of Responsibility implementation
        AccessHandler adminHandler = new AdminHandler();
        AccessHandler doctorHandler = new DoctorHandler();
        AccessHandler nurseHandler = new NurseHandler();
        AccessHandler pharmacistHandler = new PharmacistHandler();
        
        adminHandler.setNextHandler(doctorHandler);
        doctorHandler.setNextHandler(nurseHandler);
        nurseHandler.setNextHandler(pharmacistHandler);
        
        return adminHandler.handleRequest(role, resourceType);
    }
    
    private static abstract class AccessHandler {
        protected AccessHandler nextHandler;
        
        public void setNextHandler(AccessHandler nextHandler) {
            this.nextHandler = nextHandler;
        }
        
        public abstract boolean handleRequest(String role, String resourceType);
        
        protected boolean passToNext(String role, String resourceType) {
            if (nextHandler != null) {
                return nextHandler.handleRequest(role, resourceType);
            }
            return false;
        }
    }
    
    // Concrete handlers
    private static class AdminHandler extends AccessHandler {
        @Override
        public boolean handleRequest(String role, String resourceType) {
            if ("Admin".equals(role)) {
                return "Claims".equals(resourceType);
            }
            return passToNext(role, resourceType);
        }
    }
    
    private static class DoctorHandler extends AccessHandler {
        @Override
        public boolean handleRequest(String role, String resourceType) {
            if ("Doctor".equals(role)) {
                return "Patients".equals(resourceType);
            }
            return passToNext(role, resourceType);
        }
    }
    
    private static class NurseHandler extends AccessHandler {
        @Override
        public boolean handleRequest(String role, String resourceType) {
            if ("Nurse".equals(role)) {
                return "Patients".equals(resourceType);
            }
            return passToNext(role, resourceType);
        }
    }
    
    private static class PharmacistHandler extends AccessHandler {
        @Override
        public boolean handleRequest(String role, String resourceType) {
            if ("Pharmacist".equals(role)) {
                return "Claims".equals(resourceType);
            }
            return false; // End of chain
        }
    }
    
    public interface DataComponent {
        String processData(String data) throws Exception;
    }
    
    public static class PlainData implements DataComponent {
        @Override
        public String processData(String data) {
            return data;
        }
    }
    
    public static abstract class DataDecorator implements DataComponent {
        protected DataComponent dataComponent;
        
        public DataDecorator(DataComponent dataComponent) {
            this.dataComponent = dataComponent;
        }
        
        @Override
        public String processData(String data) throws Exception {
            return dataComponent.processData(data);
        }
    }
    
    public static class EncryptionDecorator extends DataDecorator {
        public EncryptionDecorator(DataComponent dataComponent) {
            super(dataComponent);
        }
        
        @Override
        public String processData(String data) throws Exception {
            String processedData = super.processData(data);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, generateKey());
            byte[] encryptedBytes = cipher.doFinal(processedData.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        }
    }
    
    public static class DecryptionDecorator extends DataDecorator {
        public DecryptionDecorator(DataComponent dataComponent) {
            super(dataComponent);
        }
        
        @Override
        public String processData(String data) throws Exception {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, generateKey());
            byte[] decodedBytes = Base64.getDecoder().decode(data);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            String decryptedData = new String(decryptedBytes, "UTF-8");

            return super.processData(decryptedData);
        }
    }
    
    public static String encrypt(String data) {
        try {
            DataComponent encryptionComponent = new EncryptionDecorator(new PlainData());
            return encryptionComponent.processData(data);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
    
    public static String decrypt(String encryptedData) {
        try {
            DataComponent decryptionComponent = new DecryptionDecorator(new PlainData());
            return decryptionComponent.processData(encryptedData);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
    
    private static Key generateKey() {
        // Decode the Base64 key to get the exact byte array we need
        byte[] keyValue = Base64.getDecoder().decode(SECRET_KEY_BASE64);
        return new SecretKeySpec(keyValue, ALGORITHM);
    }
    
    public static class DataQueryBuilder {
        private String tableName;
        private String[] columns;
        private String whereClause;
        private String orderBy;
        
        public DataQueryBuilder setTable(String tableName) {
            this.tableName = tableName;
            return this;
        }
        
        public DataQueryBuilder setColumns(String... columns) {
            this.columns = columns;
            return this;
        }
        
        public DataQueryBuilder setWhereClause(String whereClause) {
            this.whereClause = whereClause;
            return this;
        }
        
        public DataQueryBuilder setOrderBy(String orderBy) {
            this.orderBy = orderBy;
            return this;
        }
        
        public String build() {
            StringBuilder sql = new StringBuilder("SELECT ");
            
            if (columns == null || columns.length == 0) {
                sql.append("*");
            } else {
                for (int i = 0; i < columns.length; i++) {
                    if (i > 0) sql.append(", ");
                    sql.append(columns[i]);
                }
            }
            
            sql.append(" FROM ").append(tableName);
            
            if (whereClause != null && !whereClause.isEmpty()) {
                sql.append(" WHERE ").append(whereClause);
            }
            
            if (orderBy != null && !orderBy.isEmpty()) {
                sql.append(" ORDER BY ").append(orderBy);
            }
            
            return sql.toString();
        }
    }
    
    public static DefaultComboBoxModel<String> loadPatientIDs() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Select Patient");
        try {
            Connection conn = DBConnection.getConnection();
            
            // Using Builder Pattern to create query
            String sql = new DataQueryBuilder()
                .setTable("patients")
                .setColumns("id")
                .setOrderBy("id")
                .build();
                
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                model.addElement(rs.getString("id"));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public static DefaultComboBoxModel<String> loadClaimIDs() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Select Claim");
        try {
            Connection conn = DBConnection.getConnection();
            
            // Using Builder Pattern to create query
            String sql = new DataQueryBuilder()
                .setTable("claims")
                .setColumns("claim_id")
                .setOrderBy("claim_id")
                .build();
                
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                model.addElement(rs.getString("claim_id"));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    public static String getPatientData(String patientId) {
        try {
            Connection conn = DBConnection.getConnection();
            
            // Using Builder Pattern to create query
            String sql = new DataQueryBuilder()
                .setTable("patients")
                .setWhereClause("id = ?")
                .build();
                
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return "ID: " + rs.getString("id") + 
                       ", Name: " + rs.getString("full_name") +
                       ", DOB: " + rs.getString("dob") +
                       ", Contact: " + rs.getString("contact_number");
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getClaimData(String claimId) {
        try {
            Connection conn = DBConnection.getConnection();
            
            // Using Builder Pattern to create query
            String sql = new DataQueryBuilder()
                .setTable("claims")
                .setWhereClause("claim_id = ?")
                .build();
                
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, claimId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return "Claim ID: " + rs.getString("claim_id") + 
                       ", Patient ID: " + rs.getString("patients_id") +
                       ", Amount: " + rs.getString("amount") +
                       ", Status: " + rs.getString("status");
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
