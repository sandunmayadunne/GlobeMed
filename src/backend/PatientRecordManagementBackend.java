package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import globemed.database.DBConnection;

interface PatientRecordComponent {

    Map<String, String> getPatientById(String patientId);

    boolean updatePatientMedicalHistory(String patientId, String medicalHistory);

    boolean updatePatientDetails(String patientId, String fullName, String age, String medicalHistory);

    List<Map<String, String>> getAllPatients();

    List<Map<String, String>> searchPatients(String searchTerm);

    boolean addPatient(String id, String fullName, String dob, int age, int genderId,
            String contactNumber, String insuranceNumber, String medicalHistory);

    boolean deletePatient(String patientId);
}

class BasicPatientRecord implements PatientRecordComponent {

    @Override
    public Map<String, String> getPatientById(String patientId) {
        Map<String, String> patient = new HashMap<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT p.*, g.name as gender_name FROM patients p "
                    + "LEFT JOIN gender g ON p.gender_id = g.id WHERE p.id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, patientId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                patient.put("id", rs.getString("id"));
                patient.put("full_name", rs.getString("full_name"));
                patient.put("dob", rs.getString("dob"));
                patient.put("age", rs.getString("age"));
                patient.put("gender", rs.getString("gender_name"));
                patient.put("contact_number", rs.getString("contact_number"));
                patient.put("insurance_number", rs.getString("insurance_number"));
                patient.put("medical_history", rs.getString("medical_history"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return patient;
    }

    @Override
    public boolean updatePatientMedicalHistory(String patientId, String medicalHistory) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean success = false;

        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE patients SET medical_history = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, medicalHistory);
            pstmt.setString(2, patientId);

            int rowsAffected = pstmt.executeUpdate();
            success = rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return success;
    }

    @Override
    public boolean updatePatientDetails(String patientId, String fullName, String age, String medicalHistory) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean success = false;

        try {
            conn = DBConnection.getConnection();
            String sql = "UPDATE patients SET full_name = ?, age = ?, medical_history = ? WHERE id = ?";
            pstmt.setString(1, fullName);
            pstmt.setString(2, age);
            pstmt.setString(3, medicalHistory);
            pstmt.setString(4, patientId);

            int rowsAffected = pstmt.executeUpdate();
            success = rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return success;
    }

    @Override
    public List<Map<String, String>> getAllPatients() {
        List<Map<String, String>> patients = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT p.id, p.full_name, p.contact_number FROM patients p";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, String> patient = new HashMap<>();
                patient.put("id", rs.getString("id"));
                patient.put("full_name", rs.getString("full_name"));
                patient.put("contact_number", rs.getString("contact_number"));
                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return patients;
    }

    @Override
    public List<Map<String, String>> searchPatients(String searchTerm) {
        List<Map<String, String>> patients = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT p.id, p.full_name, p.contact_number FROM patients p "
                    + "WHERE p.id LIKE ? OR p.full_name LIKE ? OR p.contact_number LIKE ?";
            pstmt = conn.prepareStatement(sql);
            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            pstmt.setString(3, likeTerm);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, String> patient = new HashMap<>();
                patient.put("id", rs.getString("id"));
                patient.put("full_name", rs.getString("full_name"));
                patient.put("contact_number", rs.getString("contact_number"));
                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return patients;
    }

    @Override
    public boolean addPatient(String id, String fullName, String dob, int age,
            int genderId, String contactNumber, String insuranceNumber,
            String medicalHistory) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        boolean success = false;

        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO patients (id, full_name, dob, age, gender_id, "
                    + "contact_number, insurance_number, medical_history) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            pstmt.setString(2, fullName);
            pstmt.setString(3, dob);
            pstmt.setInt(4, age);
            pstmt.setInt(5, genderId);
            pstmt.setString(6, contactNumber);
            pstmt.setString(7, insuranceNumber);
            pstmt.setString(8, medicalHistory);

            int rowsAffected = pstmt.executeUpdate();
            success = rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return success;
    }

    @Override
    public boolean deletePatient(String patientId) {
        Connection conn = null;
        PreparedStatement pstmtAppointment = null;
        PreparedStatement pstmtClaims = null;
        PreparedStatement pstmtPatient = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // First delete from appointment table
            String sqlAppointment = "DELETE FROM appointment WHERE patients_id = ?";
            pstmtAppointment = conn.prepareStatement(sqlAppointment);
            pstmtAppointment.setString(1, patientId);
            pstmtAppointment.executeUpdate();

            // Then delete from claims table
            String sqlClaims = "DELETE FROM claims WHERE patients_id = ?";
            pstmtClaims = conn.prepareStatement(sqlClaims);
            pstmtClaims.setString(1, patientId);
            pstmtClaims.executeUpdate();

            // Finally delete the patient
            String sqlPatient = "DELETE FROM patients WHERE id = ?";
            pstmtPatient = conn.prepareStatement(sqlPatient);
            pstmtPatient.setString(1, patientId);
            int rows = pstmtPatient.executeUpdate();

            conn.commit(); 
            return rows > 0;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback(); 
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmtAppointment != null) {
                    pstmtAppointment.close();
                }
                if (pstmtClaims != null) {
                    pstmtClaims.close();
                }
                if (pstmtPatient != null) {
                    pstmtPatient.close();
                }
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset auto commit
                    DBConnection.closeConnection(conn);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

// Decorator Abstract Class
abstract class PatientRecordDecorator implements PatientRecordComponent {

    protected PatientRecordComponent decoratedRecord;

    public PatientRecordDecorator(PatientRecordComponent decoratedRecord) {
        this.decoratedRecord = decoratedRecord;
    }

    @Override
    public Map<String, String> getPatientById(String patientId) {
        return decoratedRecord.getPatientById(patientId);
    }

    @Override
    public boolean updatePatientMedicalHistory(String patientId, String medicalHistory) {
        return decoratedRecord.updatePatientMedicalHistory(patientId, medicalHistory);
    }

    @Override
    public boolean updatePatientDetails(String patientId, String fullName, String age, String medicalHistory) {
        return decoratedRecord.updatePatientDetails(patientId, fullName, age, medicalHistory);
    }

    @Override
    public List<Map<String, String>> getAllPatients() {
        return decoratedRecord.getAllPatients();
    }

    @Override
    public List<Map<String, String>> searchPatients(String searchTerm) {
        return decoratedRecord.searchPatients(searchTerm);
    }

    @Override
    public boolean addPatient(String id, String fullName, String dob, int age,
            int genderId, String contactNumber, String insuranceNumber,
            String medicalHistory) {
        return decoratedRecord.addPatient(id, fullName, dob, age, genderId,
                contactNumber, insuranceNumber, medicalHistory);
    }

    @Override
    public boolean deletePatient(String patientId) {
        return decoratedRecord.deletePatient(patientId);
    }
}

class AccessControlDecorator extends PatientRecordDecorator {

    private String userRole;

    public AccessControlDecorator(PatientRecordComponent decoratedRecord, String userRole) {
        super(decoratedRecord);
        this.userRole = userRole;
    }

    @Override
    public Map<String, String> getPatientById(String patientId) {
        if (hasReadAccess()) {
            return super.getPatientById(patientId);
        } else {
            throw new SecurityException("Access denied: Insufficient privileges to view patient records");
        }
    }

    @Override
    public boolean updatePatientMedicalHistory(String patientId, String medicalHistory) {
        if (hasWriteAccess()) {
            return super.updatePatientMedicalHistory(patientId, medicalHistory);
        } else {
            throw new SecurityException("Access denied: Only doctors and nurses can update medical records");
        }
    }

    @Override
    public boolean updatePatientDetails(String patientId, String fullName, String age, String medicalHistory) {
        if (hasWriteAccess()) {
            return super.updatePatientDetails(patientId, fullName, age, medicalHistory);
        } else {
            throw new SecurityException("Access denied: Only doctors and nurses can update patient details");
        }
    }

    @Override
    public List<Map<String, String>> getAllPatients() {
        if (hasReadAccess()) {
            return super.getAllPatients();
        } else {
            throw new SecurityException("Access denied: Insufficient privileges to view all patients");
        }
    }

    @Override
    public boolean addPatient(String id, String fullName, String dob, int age,
            int genderId, String contactNumber, String insuranceNumber,
            String medicalHistory) {
        if (hasWriteAccess()) {
            return super.addPatient(id, fullName, dob, age, genderId,
                    contactNumber, insuranceNumber, medicalHistory);
        } else {
            throw new SecurityException("Access denied: Only nurses can add new patients");
        }
    }

    @Override
    public boolean deletePatient(String patientId) {
        if (hasDeleteAccess()) {
            return super.deletePatient(patientId);
        } else {
            throw new SecurityException("Access denied: Only doctors can delete patients");
        }
    }

    private boolean hasReadAccess() {
        return "Doctor".equals(userRole) || "Nurse".equals(userRole)
                || "Admin".equals(userRole) || "Pharmacist".equals(userRole);
    }

    private boolean hasWriteAccess() {
        return "Doctor".equals(userRole) || "Nurse".equals(userRole);
    }

    private boolean hasDeleteAccess() {
        return "Doctor".equals(userRole); 
    }
}

// Concrete Decorator for Logging
class LoggingDecorator extends PatientRecordDecorator {

    public LoggingDecorator(PatientRecordComponent decoratedRecord) {
        super(decoratedRecord);
    }

    @Override
    public Map<String, String> getPatientById(String patientId) {
        System.out.println("Accessing patient record with ID: " + patientId);
        return super.getPatientById(patientId);
    }

    @Override
    public boolean updatePatientMedicalHistory(String patientId, String medicalHistory) {
        System.out.println("Updating medical history for patient ID: " + patientId);
        boolean result = super.updatePatientMedicalHistory(patientId, medicalHistory);
        System.out.println("Update " + (result ? "successful" : "failed"));
        return result;
    }

    @Override
    public boolean updatePatientDetails(String patientId, String fullName, String age, String medicalHistory) {
        System.out.println("Updating patient details for ID: " + patientId);
        boolean result = super.updatePatientDetails(patientId, fullName, age, medicalHistory);
        System.out.println("Update patient details " + (result ? "successful" : "failed"));
        return result;
    }

    @Override
    public List<Map<String, String>> getAllPatients() {
        System.out.println("Accessing all patient records");
        return super.getAllPatients();
    }

    @Override
    public boolean addPatient(String id, String fullName, String dob, int age,
            int genderId, String contactNumber, String insuranceNumber,
            String medicalHistory) {
        System.out.println("Adding new patient: " + fullName + " (ID: " + id + ")");
        boolean result = super.addPatient(id, fullName, dob, age, genderId,
                contactNumber, insuranceNumber, medicalHistory);
        System.out.println("Add patient " + (result ? "successful" : "failed"));
        return result;
    }

    @Override
    public boolean deletePatient(String patientId) {
        System.out.println("Deleting patient with ID: " + patientId);
        boolean result = super.deletePatient(patientId);
        System.out.println("Delete " + (result ? "successful" : "failed"));
        return result;
    }
}

// Main class that uses the Decorator Pattern
public class PatientRecordManagementBackend {

    private static PatientRecordComponent createPatientRecordComponent(String userRole) {
        // Create the basic component
        PatientRecordComponent basicComponent = new BasicPatientRecord();

        // Add logging functionality
        PatientRecordComponent loggedComponent = new LoggingDecorator(basicComponent);

        // Add access control based on user role
        PatientRecordComponent securedComponent = new AccessControlDecorator(loggedComponent, userRole);

        return securedComponent;
    }

    // Updated methods that use the decorator pattern
    public static Map<String, String> getPatientById(String patientId, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.getPatientById(patientId);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return new HashMap<>(); 
        }
    }

    public static boolean updatePatientMedicalHistory(String patientId, String medicalHistory, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.updatePatientMedicalHistory(patientId, medicalHistory);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePatientDetails(String patientId, String fullName, String age,
            String medicalHistory, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.updatePatientDetails(patientId, fullName, age, medicalHistory);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return false;
        }
    }

    public static List<Map<String, String>> getAllPatients(String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.getAllPatients();
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<Map<String, String>> searchPatients(String searchTerm, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.searchPatients(searchTerm);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static boolean addPatient(String id, String fullName, String dob, int age,
            int genderId, String contactNumber, String insuranceNumber,
            String medicalHistory, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.addPatient(id, fullName, dob, age, genderId,
                    contactNumber, insuranceNumber, medicalHistory);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return false;
        }
    }

    public static boolean deletePatient(String patientId, String userRole) {
        try {
            PatientRecordComponent component = createPatientRecordComponent(userRole);
            return component.deletePatient(patientId);
        } catch (SecurityException e) {
            System.out.println("Security exception: " + e.getMessage());
            return false;
        }
    }

    // Keep the existing helper methods that don't need security
    public static Map<Integer, String> getAllGenders() {
        Map<Integer, String> genders = new HashMap<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT id, name FROM gender";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                genders.put(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return genders;
    }

    public static String generateNewPatientId() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String newId = "P001"; // default first

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT id FROM patients ORDER BY id DESC LIMit 1";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String lastId = rs.getString("id"); 
                int num = Integer.parseInt(lastId.substring(1)); 
                num++;
                newId = String.format("P%03d", num); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return newId;
    }

    public static boolean patientIdExists(String id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        boolean exists = false;

        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT COUNT(*) FROM patients WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                exists = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                DBConnection.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return exists;
    }
}
