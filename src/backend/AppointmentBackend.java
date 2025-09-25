package backend;

import globemed.database.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentBackend {
    
    public interface AppointmentMediator {
        boolean scheduleAppointment(String patientId, String professionalId, 
                                   LocalDate date, LocalTime time, String location, 
                                   String type, String serviceId);
        boolean cancelAppointment(String appointmentId);
        List<Appointment> getAppointmentsForPatient(String patientId);
        List<Appointment> getAppointmentsForProfessional(String professionalId);
        boolean isTimeSlotAvailable(String professionalId, LocalDate date, LocalTime time);
        List<Patient> getAllPatients();
        List<HealthcareProfessional> getAllDoctors();
        List<String> getAllAppointmentTypes();
        List<Appointment> getAllAppointments();
        List<Service> getAllServices();
        String generateNextAppointmentId();
    }
    
    public static class DatabaseAppointmentMediator implements AppointmentMediator {
        
        @Override
        public String generateNextAppointmentId() {
            String sql = "SELECT MAX(id) FROM appointment WHERE id LIKE 'Ap%'";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                if (rs.next()) {
                    String lastId = rs.getString(1);
                    if (lastId != null && lastId.startsWith("Ap")) {
                        try {
                            int number = Integer.parseInt(lastId.substring(2));
                            return String.format("Ap%04d", number + 1);
                        } catch (NumberFormatException e) {
                            return "Ap0001";
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return "Ap0001";
        }
        
        @Override
        public boolean scheduleAppointment(String patientId, String professionalId, 
                                         LocalDate date, LocalTime time, String location, 
                                         String type, String serviceId) {
            String appointmentId = generateNextAppointmentId();
            
            String sql = "INSERT INTO appointment " +
                         "(id, patients_id, medicalstaff_id, date, time, location, appointment_type_id, services_service_id) " +
                         "VALUES (?, ?, ?, ?, ?, ?, (SELECT id FROM appointment_type WHERE name = ?), ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, appointmentId);
                pstmt.setString(2, patientId);
                pstmt.setInt(3, Integer.parseInt(professionalId));
                pstmt.setDate(4, Date.valueOf(date));
                pstmt.setTime(5, Time.valueOf(time));
                pstmt.setString(6, location);
                pstmt.setString(7, type);
                
                if (serviceId != null && !serviceId.isEmpty()) {
                    pstmt.setInt(8, Integer.parseInt(serviceId));
                } else {
                    pstmt.setNull(8, Types.INTEGER);
                }
                
                int affectedRows = pstmt.executeUpdate();
                return affectedRows > 0;
                
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
        
        @Override
        public boolean cancelAppointment(String appointmentId) {
            String sql = "DELETE FROM appointment WHERE id = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, appointmentId);
                int affectedRows = pstmt.executeUpdate();
                return affectedRows > 0;
                
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
        
        @Override
        public List<Appointment> getAppointmentsForPatient(String patientId) {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.id, a.patients_id, a.medicalstaff_id, ms.full_name as doctor_name, " +
                         "a.date, a.time, a.location, at.name as appointment_type, " +
                         "s.service_id, s.name as service_name " +
                         "FROM appointment a " +
                         "JOIN medicalstaff ms ON a.medicalstaff_id = ms.id " +
                         "JOIN appointment_type at ON a.appointment_type_id = at.id " +
                         "LEFT JOIN services s ON a.services_service_id = s.service_id " +
                         "WHERE a.patients_id = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, patientId);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    String appointmentId = rs.getString("id");
                    String patId = rs.getString("patients_id");
                    int professionalId = rs.getInt("medicalstaff_id");
                    String doctorName = rs.getString("doctor_name");
                    Date date = rs.getDate("date");
                    Time time = rs.getTime("time");
                    String location = rs.getString("location");
                    String type = rs.getString("appointment_type");
                    int serviceId = rs.getInt("service_id");
                    String serviceName = rs.getString("service_name");
                    
                    Appointment appointment = new Appointment(
                        appointmentId, patId, String.valueOf(professionalId), 
                        doctorName, date.toLocalDate(), time.toLocalTime(), 
                        location, type, serviceId, serviceName
                    );
                    appointments.add(appointment);
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return appointments;
        }
        
        @Override
        public List<Appointment> getAppointmentsForProfessional(String professionalId) {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.id, a.patients_id, p.full_name as patient_name, " +
                         "a.medicalstaff_id, a.date, a.time, a.location, at.name as appointment_type, " +
                         "s.service_id, s.name as service_name " +
                         "FROM appointment a " +
                         "JOIN patients p ON a.patients_id = p.id " +
                         "JOIN appointment_type at ON a.appointment_type_id = at.id " +
                         "LEFT JOIN services s ON a.services_service_id = s.service_id " +
                         "WHERE a.medicalstaff_id = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, Integer.parseInt(professionalId));
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    String appointmentId = rs.getString("id");
                    String patientId = rs.getString("patients_id");
                    String patientName = rs.getString("patient_name");
                    int profId = rs.getInt("medicalstaff_id");
                    Date date = rs.getDate("date");
                    Time time = rs.getTime("time");
                    String location = rs.getString("location");
                    String type = rs.getString("appointment_type");
                    int serviceId = rs.getInt("service_id");
                    String serviceName = rs.getString("service_name");
                    
                    Appointment appointment = new Appointment(
                        appointmentId, patientId, String.valueOf(profId), 
                        patientName, date.toLocalDate(), time.toLocalTime(), 
                        location, type, serviceId, serviceName
                    );
                    appointments.add(appointment);
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return appointments;
        }
        
        @Override
        public List<Appointment> getAllAppointments() {
            List<Appointment> appointments = new ArrayList<>();
            String sql = "SELECT a.id, a.patients_id, p.full_name as patient_name, " +
                         "a.medicalstaff_id, ms.full_name as doctor_name, " +
                         "a.date, a.time, a.location, at.name as appointment_type, " +
                         "s.service_id, s.name as service_name " +
                         "FROM appointment a " +
                         "JOIN patients p ON a.patients_id = p.id " +
                         "JOIN medicalstaff ms ON a.medicalstaff_id = ms.id " +
                         "JOIN appointment_type at ON a.appointment_type_id = at.id " +
                         "LEFT JOIN services s ON a.services_service_id = s.service_id";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    String appointmentId = rs.getString("id");
                    String patientId = rs.getString("patients_id");
                    String patientName = rs.getString("patient_name");
                    int professionalId = rs.getInt("medicalstaff_id");
                    String doctorName = rs.getString("doctor_name");
                    Date date = rs.getDate("date");
                    Time time = rs.getTime("time");
                    String location = rs.getString("location");
                    String type = rs.getString("appointment_type");
                    int serviceId = rs.getInt("service_id");
                    String serviceName = rs.getString("service_name");
                    
                    Appointment appointment = new Appointment(
                        appointmentId, patientId, String.valueOf(professionalId), 
                        doctorName, date.toLocalDate(), time.toLocalTime(), 
                        location, type, serviceId, serviceName
                    );
                    appointments.add(appointment);
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return appointments;
        }
        
        @Override
        public boolean isTimeSlotAvailable(String professionalId, LocalDate date, LocalTime time) {
            String sql = "SELECT COUNT(*) FROM appointment WHERE medicalstaff_id = ? AND date = ? AND time = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, Integer.parseInt(professionalId));
                pstmt.setDate(2, Date.valueOf(date));
                pstmt.setTime(3, Time.valueOf(time));
                
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return false;
        }
        
        @Override
        public List<Patient> getAllPatients() {
            List<Patient> patients = new ArrayList<>();
            String sql = "SELECT id, full_name FROM patients";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    String patientId = rs.getString("id");
                    String fullName = rs.getString("full_name");
                    patients.add(new Patient(null, patientId, fullName));
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return patients;
        }
        
        @Override
        public List<HealthcareProfessional> getAllDoctors() {
            List<HealthcareProfessional> doctors = new ArrayList<>();
            String sql = "SELECT id, full_name FROM medicalstaff WHERE medicalstaff_type_id = 2";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    int doctorId = rs.getInt("id");
                    String fullName = rs.getString("full_name");
                    doctors.add(new HealthcareProfessional(null, String.valueOf(doctorId), fullName, "Doctor"));
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return doctors;
        }
        
        @Override
        public List<String> getAllAppointmentTypes() {
            List<String> types = new ArrayList<>();
            String sql = "SELECT name FROM appointment_type";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    types.add(rs.getString("name"));
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return types;
        }
        
        @Override
        public List<Service> getAllServices() {
            List<Service> services = new ArrayList<>();
            String sql = "SELECT service_id, name, default_cost FROM services";
            
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                
                while (rs.next()) {
                    int id = rs.getInt("service_id");
                    String name = rs.getString("name");
                    double cost = rs.getDouble("default_cost");
                    services.add(new Service(id, name, cost));
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            return services;
        }
    }
    
    public static class Appointment {
        private String id;
        private String patientId;
        private String professionalId;
        private String professionalName;
        private int serviceId;  
        private String serviceName;
        private LocalDate date;
        private LocalTime time;
        private String location;
        private String type;
        private String status;
        
        public Appointment(String id, String patientId, String professionalId, 
                          String professionalName, LocalDate date, LocalTime time, 
                          String location, String type, int serviceId, String serviceName) {
            this.id = id;
            this.patientId = patientId;
            this.professionalId = professionalId;
            this.professionalName = professionalName;
            this.date = date;
            this.time = time;
            this.location = location;
            this.type = type;
            this.status = "Scheduled";
            this.serviceId = serviceId;
            this.serviceName = serviceName;
        }
        
        public String getId() { return id; }
        public String getPatientId() { return patientId; }
        public String getProfessionalId() { return professionalId; }
        public String getProfessionalName() { return professionalName; }
        public LocalDate getDate() { return date; }
        public LocalTime getTime() { return time; }
        public String getLocation() { return location; }
        public String getType() { return type; }
        public String getStatus() { return status; }
        public int getServiceId() { return serviceId; }   // ✅ exists now
        public String getServiceName() { return serviceName; }
        
        public void setStatus(String status) { this.status = status; }
        
        @Override
        public String toString() {
            return "Appointment [ID=" + id + ", Patient=" + patientId + 
                   ", Professional=" + professionalName + ", Date=" + date + 
                   ", Time=" + time + ", Location=" + location + ", Type=" + type + 
                   ", Service=" + serviceName + "]";
        }
    }
    
    public static class Service {
        private int id;
        private String name;
        private double defaultCost;
        
        public Service(int id, String name, double defaultCost) {
            this.id = id;
            this.name = name;
            this.defaultCost = defaultCost;
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        public double getDefaultCost() { return defaultCost; }
        
        @Override
        public String toString() {
            return name + " (₱" + defaultCost + ")";
        }
    }
    
    public static abstract class User {
        protected AppointmentMediator mediator;
        protected String id;
        protected String name;
        
        public User(AppointmentMediator mediator, String id, String name) {
            this.mediator = mediator;
            this.id = id;
            this.name = name;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
    }
    
    public static class Patient extends User {
        public Patient(AppointmentMediator mediator, String id, String name) {
            super(mediator, id, name);
        }
    }
    
    public static class HealthcareProfessional extends User {
        private String specialty;
        
        public HealthcareProfessional(AppointmentMediator mediator, String id, 
                                     String name, String specialty) {
            super(mediator, id, name);
            this.specialty = specialty;
        }
        
        public String getSpecialty() { return specialty; }
    }
    
    public static AppointmentMediator createDatabaseMediator() {
        return new DatabaseAppointmentMediator();
    }
}


