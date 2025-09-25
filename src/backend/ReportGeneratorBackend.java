package backend;

import globemed.database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportGeneratorBackend {
    private Connection connection;
    
    public ReportGeneratorBackend() {
        try {
            connection = DBConnection.getConnection();
            if (connection == null) {
                System.err.println("Failed to establish database connection");
            }
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public List<String> getPatientIds() {
        List<String> patientIds = new ArrayList<>();
        
        if (connection == null) {
            System.err.println("No database connection available");
            return patientIds;
        }
        
        String query = "SELECT id FROM patients ORDER BY id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                patientIds.add(rs.getString("id"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching patient IDs: " + e.getMessage());
        }
        
        return patientIds;
    }
    
    public String generateTreatmentReport(String patientId) {
        if (connection == null) {
            return "Error: No database connection available";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("TREATMENT REPORT\n");
        report.append("================\n\n");
        
        // Get patient details
        String patientQuery = "SELECT full_name, dob, age, contact_number, medical_history, insurance_number " +
                             "FROM patients WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(patientQuery)) {
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                report.append("Patient Details:\n");
                report.append("---------------\n");
                report.append("Name: ").append(rs.getString("full_name")).append("\n");
                report.append("DOB: ").append(rs.getString("dob")).append("\n");
                report.append("Age: ").append(rs.getString("age")).append("\n");
                report.append("Contact: ").append(rs.getString("contact_number")).append("\n");
                report.append("Insurance #: ").append(rs.getString("insurance_number")).append("\n");
                report.append("Medical History: ").append(rs.getString("medical_history")).append("\n\n");
            } else {
                return "Patient with ID " + patientId + " not found";
            }
        } catch (SQLException e) {
            return "Error fetching patient details: " + e.getMessage();
        }
        
        // Get appointments
        String appointmentQuery = "SELECT a.date, a.time, a.location, m.full_name as doctor_name, s.name as service_name " +
                                 "FROM appointment a " +
                                 "JOIN medicalstaff m ON a.medicalstaff_id = m.id " +
                                 "LEFT JOIN services s ON a.services_service_id = s.service_id " +
                                 "WHERE a.patients_id = ? ORDER BY a.date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(appointmentQuery)) {
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            report.append("Appointment History:\n");
            report.append("-------------------\n");
            
            int appointmentCount = 0;
            while (rs.next()) {
                appointmentCount++;
                report.append("Appointment #").append(appointmentCount).append(":\n");
                report.append("Date: ").append(rs.getString("date")).append("\n");
                report.append("Time: ").append(rs.getString("time")).append("\n");
                report.append("Location: ").append(rs.getString("location")).append("\n");
                report.append("Doctor: ").append(rs.getString("doctor_name")).append("\n");
                report.append("Service: ").append(rs.getString("service_name")).append("\n\n");
            }
            
            if (appointmentCount == 0) {
                report.append("No appointments found.\n\n");
            }
        } catch (SQLException e) {
            return "Error fetching appointment details: " + e.getMessage();
        }
        
        return report.toString();
    }
    
    public String generateFinancialReport(String patientId) {
        if (connection == null) {
            return "Error: No database connection available";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("FINANCIAL REPORT\n");
        report.append("================\n\n");
        
        // Get insurance claims
        String claimsQuery = "SELECT d.claim_id, d.amount, d.status, d.submission_date, d.processing_date, " +
                            "s.name as service_name, ip.name as provider_name " +
                            "FROM claims d " +
                            "LEFT JOIN services s ON d.services_service_id = s.service_id " +
                            "LEFT JOIN insurance_providers ip ON d.insurance_providers_provider_id = ip.provider_id " +
                            "WHERE d.patients_id = ? ORDER BY d.submission_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(claimsQuery)) {
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            report.append("Insurance Claims:\n");
            report.append("-----------------\n");
            
            int claimCount = 0;
            double totalAmount = 0;
            while (rs.next()) {
                claimCount++;
                report.append("Claim #").append(claimCount).append(":\n");
                report.append("Claim ID: ").append(rs.getString("claim_id")).append("\n");
                report.append("Service: ").append(rs.getString("service_name")).append("\n");
                report.append("Provider: ").append(rs.getString("provider_name")).append("\n");
                report.append("Amount: $").append(String.format("%.2f", rs.getDouble("amount"))).append("\n");
                report.append("Status: ").append(rs.getString("status")).append("\n");
                report.append("Submitted: ").append(rs.getString("submission_date")).append("\n");
                if (rs.getDate("processing_date") != null) {
                    report.append("Processed: ").append(rs.getString("processing_date")).append("\n");
                }
                report.append("\n");
                
                totalAmount += rs.getDouble("amount");
            }
            
            if (claimCount == 0) {
                report.append("No insurance claims found.\n\n");
            } else {
                report.append("Total Claims Amount: $").append(String.format("%.2f", totalAmount)).append("\n\n");
            }
        } catch (SQLException e) {
            return "Error fetching financial details: " + e.getMessage();
        }
        
        return report.toString();
    }
    
    public String generateDiagnosticReport(String patientId) {
        if (connection == null) {
            return "Error: No database connection available";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("DIAGNOSTIC REPORT\n");
        report.append("=================\n\n");
        
        // Get patient medical history
        String medicalQuery = "SELECT medical_history FROM patients WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(medicalQuery)) {
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String medicalHistory = rs.getString("medical_history");
                if (medicalHistory != null && !medicalHistory.trim().isEmpty()) {
                    report.append("Medical History:\n");
                    report.append("---------------\n");
                    report.append(medicalHistory).append("\n\n");
                } else {
                    report.append("No detailed medical history available.\n\n");
                }
            }
        } catch (SQLException e) {
            return "Error fetching medical history: " + e.getMessage();
        }
        
        // Get diagnostic notes from claims
        String notesQuery = "SELECT d.notes, s.name as service_name, d.submission_date " +
                           "FROM claims d " +
                           "LEFT JOIN services s ON d.services_service_id = s.service_id " +
                           "WHERE d.patients_id = ? AND d.notes IS NOT NULL AND d.notes != '' " +
                           "ORDER BY d.submission_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(notesQuery)) {
            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            report.append("Diagnostic Notes:\n");
            report.append("-----------------\n");
            
            int noteCount = 0;
            while (rs.next()) {
                noteCount++;
                report.append("Note from ").append(rs.getString("submission_date")).append(":\n");
                report.append("Service: ").append(rs.getString("service_name")).append("\n");
                report.append("Notes: ").append(rs.getString("notes")).append("\n\n");
            }
            
            if (noteCount == 0) {
                report.append("No diagnostic notes found.\n\n");
            }
        } catch (SQLException e) {
            return "Error fetching diagnostic notes: " + e.getMessage();
        }
        
        return report.toString();
    }
    
    public String generateComprehensiveReport(String patientId) {
        if (connection == null) {
            return "Error: No database connection available";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("COMPREHENSIVE MEDICAL REPORT\n");
        report.append("============================\n\n");
        
        // Include all sections
        String treatment = generateTreatmentReport(patientId);
        String financial = generateFinancialReport(patientId);
        String diagnostic = generateDiagnosticReport(patientId);
        
        // Check if any report failed
        if (treatment.startsWith("Error:") || financial.startsWith("Error:") || diagnostic.startsWith("Error:")) {
            return "Error generating comprehensive report. Please check individual reports for details.";
        }
        
        // Extract the main content from each report (skip headers)
        String treatmentContent = treatment.substring(treatment.indexOf("\n") + 1);
        String financialContent = financial.substring(financial.indexOf("\n") + 1);
        String diagnosticContent = diagnostic.substring(diagnostic.indexOf("\n") + 1);
        
        report.append(treatmentContent).append("\n"); 
        report.append(financialContent).append("\n");
        report.append(diagnosticContent);
        
        return report.toString();
    }
    
    public void close() {
        if (connection != null) {
            DBConnection.closeConnection(connection); 
        }
    }
}