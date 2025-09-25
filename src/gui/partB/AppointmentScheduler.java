package gui.partB;

import backend.AppointmentBackend;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class AppointmentScheduler extends javax.swing.JFrame {

    private AppointmentBackend.AppointmentMediator mediator;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public AppointmentScheduler() {
        initComponents();

        search.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchKeyReleased(evt);
            }
        });

        mediator = AppointmentBackend.createDatabaseMediator();

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        viewAllAppointmentTable.setModel(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        viewAllAppointmentTable.setRowSorter(sorter);

        loadComboBoxData();
        setDefaultValues();
        loadAppointmentsTable();
    }

    private void loadComboBoxData() {
        // Load patients
        selectPatient.removeAllItems();
        selectPatient.addItem("Select Patient");
        List<AppointmentBackend.Patient> patients = mediator.getAllPatients();
        for (AppointmentBackend.Patient patient : patients) {
            selectPatient.addItem("(" + patient.getId() + ") - " + patient.getName());
        }

        // Load doctors
        selectDoctor.removeAllItems();
        selectDoctor.addItem("Select Doctor"); 
        List<AppointmentBackend.HealthcareProfessional> doctors = mediator.getAllDoctors();
        for (AppointmentBackend.HealthcareProfessional doctor : doctors) {
            selectDoctor.addItem("(" + doctor.getId() + ") - " + doctor.getName());
        }

        // Load appointment types
        selectAppointmentType.removeAllItems();
        selectAppointmentType.addItem("Select Type");
        List<String> types = mediator.getAllAppointmentTypes();
        for (String type : types) {
            selectAppointmentType.addItem(type);
        }

        // Load services
        selectServiceType.removeAllItems();
        selectServiceType.addItem("Select Service"); 
        List<AppointmentBackend.Service> services = mediator.getAllServices();
        for (AppointmentBackend.Service service : services) {
            selectServiceType.addItem("(" + service.getId() + ") - " + service.getName());
        }
    }

    private String getServiceName(int serviceId) {
        List<AppointmentBackend.Service> services = mediator.getAllServices();
        for (AppointmentBackend.Service service : services) {
            if (service.getId() == serviceId) {
                return service.getName();
            }
        }
        return "Unknown";
    }

    private void setDefaultValues() {
        appointmentDate.setDate(new java.util.Date());

        appointmentTimeHH.setValue(0);
        appointmentTimeMM.setValue(0);
    }

    private void loadAppointmentsTable() {
        // Set column names
        tableModel.setColumnIdentifiers(new String[]{
            "ID", "Patient ID", "Patient Name", "Doctor Name", "Service Name",
            "Date", "Time", "Location", "Type"
        });
        tableModel.setRowCount(0); // Clear existing data

        // Get all appointments
        List<AppointmentBackend.Appointment> appointments = mediator.getAllAppointments();
        for (AppointmentBackend.Appointment appointment : appointments) {
            String patientName = getPatientName(appointment.getPatientId());
            String serviceName = getServiceName(appointment.getServiceId());

            tableModel.addRow(new Object[]{
                appointment.getId(),
                appointment.getPatientId(),
                patientName,
        
                appointment.getProfessionalName(),
                serviceName, 
                appointment.getDate().toString(),
                appointment.getTime().toString(),
                appointment.getLocation(),
                appointment.getType()
            });
        }
    }

    private String getPatientName(String patientId) {
        List<AppointmentBackend.Patient> patients = mediator.getAllPatients();
        for (AppointmentBackend.Patient patient : patients) {
            if (patient.getId().equals(patientId)) {
                return patient.getName();
            }
        }
        return "Unknown";
    }

    private String getServiceName(String serviceId) {
        List<AppointmentBackend.Service> services = mediator.getAllServices();
        for (AppointmentBackend.Service service : services) {
            if (String.valueOf(service.getId()).equals(serviceId)) {
                return service.getName();
            }
        }
        return "Unknown";
    }

    private String extractId(String comboBoxItem) {
     
        if (comboBoxItem == null || comboBoxItem.startsWith("Select")) {
            return null;
        }

        int start = comboBoxItem.indexOf('(') + 1;
        int end = comboBoxItem.indexOf(')');
        return comboBoxItem.substring(start, end);
    }

    private void clearFields() {
        selectPatient.setSelectedIndex(0);
        selectDoctor.setSelectedIndex(0);
        selectAppointmentType.setSelectedIndex(0);
        selectServiceType.setSelectedIndex(0);
        appointmentDate.setDate(new java.util.Date());
        appointmentTimeHH.setValue(0);
        appointmentTimeMM.setValue(0);
        appointmentLocation.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        selectPatient = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        appointmentDate = new com.toedter.calendar.JDateChooser();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        appointmentTimeHH = new javax.swing.JSpinner();
        jLabel12 = new javax.swing.JLabel();
        appointmentTimeMM = new javax.swing.JSpinner();
        sheduleAppointment = new javax.swing.JButton();
        selectDoctor = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        selectAppointmentType = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        appointmentLocation = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        selectServiceType = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        viewAllAppointmentTable = new javax.swing.JTable();
        jLabel15 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Appointment Scheduling");

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(51, 51, 51));
        jLabel7.setText("Patient : ");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(51, 51, 51));
        jLabel13.setText("Doctor : ");

        selectPatient.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(51, 51, 51));
        jLabel9.setText("Date : ");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Time : ");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 51, 51));
        jLabel11.setText("HH : ");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(51, 51, 51));
        jLabel12.setText("MM : ");

        appointmentTimeMM.setPreferredSize(new java.awt.Dimension(64, 37));

        sheduleAppointment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        sheduleAppointment.setText("Shedule Appointment");
        sheduleAppointment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sheduleAppointmentActionPerformed(evt);
            }
        });

        selectDoctor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(51, 51, 51));
        jLabel14.setText("Appointment Tyoe : ");

        selectAppointmentType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(51, 51, 51));
        jLabel17.setText("Location : ");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(51, 51, 51));
        jLabel18.setText("Service Type : ");

        selectServiceType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(selectPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(22, 22, 22)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(selectDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(selectAppointmentType, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel17)
                            .addComponent(jLabel9))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(appointmentDate, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel10)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(appointmentTimeHH, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(appointmentTimeMM, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(appointmentLocation, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(sheduleAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(50, 50, 50)
                                .addComponent(jLabel18)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(selectServiceType, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(selectPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectAppointmentType, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(appointmentDate, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(appointmentTimeHH, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(appointmentTimeMM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(selectServiceType, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(appointmentLocation, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sheduleAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32))
        );

        jPanel3.setBackground(new java.awt.Color(204, 204, 204));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(51, 51, 51));
        jLabel16.setText("Search");

        viewAllAppointmentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        viewAllAppointmentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                viewAllAppointmentTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(viewAllAppointmentTable);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel16)
                .addGap(18, 18, 18)
                .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 534, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(267, 267, 267))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/res/close.png"))); // NOI18N
        jLabel15.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel15MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(57, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(384, 384, 384)
                .addComponent(jLabel15))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(40, 40, 40)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void sheduleAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sheduleAppointmentActionPerformed
        try {
            // Validate all fields
            if (selectPatient.getSelectedIndex() == 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please select a patient",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectDoctor.getSelectedIndex() == 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please select a doctor",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectAppointmentType.getSelectedIndex() == 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please select an appointment type",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (selectServiceType.getSelectedIndex() == 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please select a service",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (appointmentDate.getDate() == null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please select a date",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (appointmentLocation.getText().trim().isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please enter a location",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Extract selected IDs
            String patientId = extractId((String) selectPatient.getSelectedItem());
            String professionalId = extractId((String) selectDoctor.getSelectedItem());
            String serviceId = extractId((String) selectServiceType.getSelectedItem());

            // Get other appointment details
            java.util.Date selectedDate = appointmentDate.getDate();
            LocalDate date = selectedDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            int hours = (Integer) appointmentTimeHH.getValue();
            int minutes = (Integer) appointmentTimeMM.getValue();
            LocalTime time = LocalTime.of(hours, minutes);

            String location = appointmentLocation.getText();
            String type = (String) selectAppointmentType.getSelectedItem();

            // Validate time
            if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Please enter valid time values (HH: 0-23, MM: 0-59)",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if the time slot is available
            if (!mediator.isTimeSlotAvailable(professionalId, date, time)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "This time slot is not available. Please choose a different time.",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Schedule appointment through mediator (updated to include serviceId)
            boolean success = mediator.scheduleAppointment(patientId, professionalId, date, time, location, type, serviceId);

            if (success) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Appointment scheduled successfully!",
                        "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                loadAppointmentsTable(); 
                clearFields(); 
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Failed to schedule appointment.",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error scheduling appointment: " + ex.getMessage(),
                    "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_sheduleAppointmentActionPerformed

    private void jLabel15MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel15MouseClicked
        this.dispose();
        new gui.Home().setVisible(true);
    }//GEN-LAST:event_jLabel15MouseClicked

    private void viewAllAppointmentTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_viewAllAppointmentTableMouseClicked

        if (evt.getClickCount() == 2) {
            int row = viewAllAppointmentTable.getSelectedRow();
            if (row >= 0) {
                int modelRow = viewAllAppointmentTable.convertRowIndexToModel(row);
                String appointmentId = tableModel.getValueAt(modelRow, 0).toString();
                showDeleteDialog(appointmentId);
            }
        }

    }//GEN-LAST:event_viewAllAppointmentTableMouseClicked

    private void showDeleteDialog(String appointmentId) {
        int option = javax.swing.JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete appointment " + appointmentId + "?",
                "Delete Appointment",
                javax.swing.JOptionPane.YES_NO_OPTION);

        if (option == javax.swing.JOptionPane.YES_OPTION) {
            boolean success = mediator.cancelAppointment(appointmentId);
            if (success) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Appointment deleted successfully!",
                        "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                loadAppointmentsTable(); // Refresh the table
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Failed to delete appointment.",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchKeyReleased(java.awt.event.KeyEvent evt) {
        String text = search.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AppointmentScheduler().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser appointmentDate;
    private javax.swing.JTextField appointmentLocation;
    private javax.swing.JSpinner appointmentTimeHH;
    private javax.swing.JSpinner appointmentTimeMM;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField search;
    private javax.swing.JComboBox<String> selectAppointmentType;
    private javax.swing.JComboBox<String> selectDoctor;
    private javax.swing.JComboBox<String> selectPatient;
    private javax.swing.JComboBox<String> selectServiceType;
    private javax.swing.JButton sheduleAppointment;
    private javax.swing.JTable viewAllAppointmentTable;
    // End of variables declaration//GEN-END:variables
}
