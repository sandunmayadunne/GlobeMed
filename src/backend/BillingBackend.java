package backend;

import globemed.database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


public class BillingBackend {

    // Handler interface
    public interface ClaimHandler {

        void setNextHandler(ClaimHandler nextHandler);

        boolean handleClaim(Claim claim);
    }

    // Abstract handler
    public abstract class AbstractClaimHandler implements ClaimHandler {

        protected ClaimHandler nextHandler;

        @Override
        public void setNextHandler(ClaimHandler nextHandler) {
            this.nextHandler = nextHandler;
        }

        protected boolean passToNextHandler(Claim claim) {
            if (nextHandler != null) {
                return nextHandler.handleClaim(claim);
            }
            return true; 
        }
    }

    // Concrete handlers
    public class ValidationHandler extends AbstractClaimHandler {

        @Override
        public boolean handleClaim(Claim claim) {
            // Validate claim data
            if (claim.getPatientId() == null || claim.getPatientId().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Patient ID is required");
                return false;
            }
            if (claim.getAmount() <= 0) {
                JOptionPane.showMessageDialog(null, "Amount must be greater than 0");
                return false;
            }
            if (claim.getServiceId() == 0) {
                JOptionPane.showMessageDialog(null, "Service is required");
                return false;
            }
            if (!claim.isDirectBilling() && claim.getInsuranceProviderId() == 0) {
                JOptionPane.showMessageDialog(null, "Insurance provider is required for non-direct billing");
                return false;
            }

            return passToNextHandler(claim);
        }
    }

    public class PatientValidationHandler extends AbstractClaimHandler {

        @Override
        public boolean handleClaim(Claim claim) {
            if (!patientExists(claim.getPatientId())) {
                JOptionPane.showMessageDialog(null, "Patient does not exist");
                return false;
            }

            return passToNextHandler(claim);
        }
    }

    public class ClaimProcessingHandler extends AbstractClaimHandler {

        @Override
        public boolean handleClaim(Claim claim) {
            if (claim.isDirectBilling()) {
                claim.setStatus("Paid");
            } else {
                claim.setStatus("Pending");
            }

            return passToNextHandler(claim);
        }
    }

    public class DatabaseHandler extends AbstractClaimHandler {

        @Override
        public boolean handleClaim(Claim claim) {
            String sql = "INSERT INTO claims (claim_id, patients_id, amount, status, notes, "
                    + "submission_date, is_direct_billing, services_service_id, insurance_providers_provider_id) "
                    + "VALUES (?, ?, ?, ?, ?, CURDATE(), ?, ?, ?)";

            try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, generateClaimId());
                stmt.setString(2, claim.getPatientId());
                stmt.setDouble(3, claim.getAmount());
                stmt.setString(4, claim.getStatus());
                stmt.setString(5, claim.getNotes());
                stmt.setBoolean(6, claim.isDirectBilling());
                stmt.setInt(7, claim.getServiceId());

                int providerId = claim.isDirectBilling() ? 1 : claim.getInsuranceProviderId();
                stmt.setInt(8, providerId);

                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error submitting claim: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
    }

    private ClaimHandler claimHandlerChain;

    public BillingBackend() {
        // Build the chain of responsibility
        claimHandlerChain = new ValidationHandler();
        ClaimHandler patientValidation = new PatientValidationHandler();
        ClaimHandler claimProcessing = new ClaimProcessingHandler();
        ClaimHandler databaseHandler = new DatabaseHandler();

        claimHandlerChain.setNextHandler(patientValidation);
        patientValidation.setNextHandler(claimProcessing);
        claimProcessing.setNextHandler(databaseHandler);
    }

    // Claim class with setters
    public static class Claim {

        private String claimId;
        private String patientId;
        private double amount;
        private String status;
        private String notes;
        private Date submissionDate;
        private boolean isDirectBilling;
        private int serviceId;
        private int insuranceProviderId;

        public Claim(String claimId, String patientId, double amount, String status,
                String notes, Date submissionDate, boolean isDirectBilling,
                int serviceId, int insuranceProviderId) {
            this.claimId = claimId;
            this.patientId = patientId;
            this.amount = amount;
            this.status = status;
            this.notes = notes;
            this.submissionDate = submissionDate;
            this.isDirectBilling = isDirectBilling;
            this.serviceId = serviceId;
            this.insuranceProviderId = insuranceProviderId;
        }

        // Getters and setters
        public String getClaimId() {
            return claimId;
        }

        public void setClaimId(String claimId) {
            this.claimId = claimId;
        }

        public String getPatientId() {
            return patientId;
        }

        public void setPatientId(String patientId) {
            this.patientId = patientId;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public Date getSubmissionDate() {
            return submissionDate;
        }

        public void setSubmissionDate(Date submissionDate) {
            this.submissionDate = submissionDate;
        }

        public boolean isDirectBilling() {
            return isDirectBilling;
        }

        public void setDirectBilling(boolean directBilling) {
            isDirectBilling = directBilling;
        }

        public int getServiceId() {
            return serviceId;
        }

        public void setServiceId(int serviceId) {
            this.serviceId = serviceId;
        }

        public int getInsuranceProviderId() {
            return insuranceProviderId;
        }

        public void setInsuranceProviderId(int insuranceProviderId) {
            this.insuranceProviderId = insuranceProviderId;
        }
    }

    // ---------------- SERVICE CLASS ----------------
    public static class Service {

        private int serviceId;
        private String name;
        private double defaultCost;

        public Service(int serviceId, String name, double defaultCost) {
            this.serviceId = serviceId;
            this.name = name;
            this.defaultCost = defaultCost;
        }

        public int getServiceId() {
            return serviceId;
        }

        public String getName() {
            return name;
        }

        public double getDefaultCost() {
            return defaultCost;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class InsuranceProvider {

        private int providerId;
        private String name;

        public InsuranceProvider(int providerId, String name) {
            this.providerId = providerId;
            this.name = name;
        }

        public int getProviderId() {
            return providerId;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public List<Service> loadServices() {
        List<Service> services = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM services")) {
            while (rs.next()) {
                services.add(new Service(
                        rs.getInt("service_id"),
                        rs.getString("name"),
                        rs.getDouble("default_cost")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading services: " + e.getMessage());
            e.printStackTrace();
        }
        return services;
    }

    public List<InsuranceProvider> loadInsuranceProviders() {
        List<InsuranceProvider> providers = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM insurance_providers")) {
            while (rs.next()) {
                providers.add(new InsuranceProvider(
                        rs.getInt("provider_id"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading insurance providers: " + e.getMessage());
            e.printStackTrace();
        }
        return providers;
    }

    public boolean patientExists(String patientId) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error checking patient: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public String generateClaimId() {
        String prefix = "CL";
        String sql = "SELECT claim_id FROM claims WHERE claim_id LIKE '" + prefix + "%' ORDER BY claim_id";

        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            int nextNumber = 1;
            
            while (rs.next()) {
                String existingId = rs.getString("claim_id");
                if (existingId.startsWith(prefix)) {
                    try {
                        int existingNumber = Integer.parseInt(existingId.substring(prefix.length()));
                        if (existingNumber >= nextNumber) {
                            nextNumber = existingNumber + 1;
                        }
                    } catch (NumberFormatException e) {
                        // Skip if the number part can't be parsed
                        continue;
                    }
                }
            }

            return prefix + String.format("%04d", nextNumber);

        } catch (SQLException e) {
            e.printStackTrace();
            return prefix + "0001"; 
        }
    }

    public boolean submitClaim(Claim claim) {
        return claimHandlerChain.handleClaim(claim);
    }

    public DefaultTableModel loadAllClaims() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Claim ID", "Patient ID", "Amount", "Status", "Service", "Submission Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT c.claim_id, c.patients_id, c.amount, c.status, s.name as service_name, c.submission_date "
                + "FROM claims c "
                + "JOIN services s ON c.services_service_id = s.service_id "
                + "ORDER BY c.submission_date DESC";

        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("claim_id"),
                    rs.getString("patients_id"),
                    rs.getDouble("amount"),
                    rs.getString("status"),
                    rs.getString("service_name"),
                    rs.getDate("submission_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading claims: " + e.getMessage());
            e.printStackTrace();
        }
        return model;
    }

    public Claim getClaimDetails(String claimId) {
        String sql = "SELECT * FROM claims WHERE claim_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, claimId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Claim(
                            rs.getString("claim_id"),
                            rs.getString("patients_id"),
                            rs.getDouble("amount"),
                            rs.getString("status"),
                            rs.getString("notes"),
                            rs.getDate("submission_date"),
                            rs.getBoolean("is_direct_billing"),
                            rs.getInt("services_service_id"),
                            rs.getInt("insurance_providers_provider_id")
                    );
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error getting claim details: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean deleteClaim(String claimId) {
        String sql = "DELETE FROM claims WHERE claim_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, claimId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting claim: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public DefaultTableModel searchClaims(String query) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Claim ID", "Patient ID", "Amount", "Status", "Service", "Submission Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT c.claim_id, c.patients_id, c.amount, c.status, s.name as service_name, c.submission_date "
                + "FROM claims c "
                + "JOIN services s ON c.services_service_id = s.service_id "
                + "WHERE c.claim_id LIKE ? OR c.patients_id LIKE ? OR c.status LIKE ? OR s.name LIKE ? OR c.submission_date LIKE ? "
                + "ORDER BY c.submission_date DESC";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            String searchParam = "%" + query + "%";
            stmt.setString(1, searchParam);
            stmt.setString(2, searchParam);
            stmt.setString(3, searchParam);
            stmt.setString(4, searchParam);
            stmt.setString(5, searchParam);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("claim_id"),
                        rs.getString("patients_id"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getString("service_name"),
                        rs.getDate("submission_date")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error searching claims: " + e.getMessage());
            e.printStackTrace();
        }
        return model;
    }
    
    public boolean updateClaimStatus(String claimId, String newStatus) {
    String sql = "UPDATE claims SET status = ? WHERE claim_id = ?";
    try (Connection conn = DBConnection.getConnection(); 
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, newStatus);
        stmt.setString(2, claimId);
        
        return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Error updating claim: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
    
}
