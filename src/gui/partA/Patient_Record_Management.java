package gui.partA;

import backend.PatientRecordManagementBackend;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

public class Patient_Record_Management extends javax.swing.JFrame {

    private String userRole;
    private String staffName;
    private JDialog viewAllPatientsDialog;
    private JTable patientsTable;
    private JTextField searchField;

    public Patient_Record_Management(String role, String staffName) {
        this.userRole = role;
        this.staffName = staffName;
        initComponents();
        setupRoleBasedAccess();
    }

    private void setupRoleBasedAccess() {
    jLabel8.setText(userRole + " - " + staffName);

    patientDOB.setEnabled(false);
    patientGender.setEnabled(false);

    switch (userRole) {
        case "Admin":
            addPatient.setEnabled(false);
            updatePatientData.setEnabled(false);
            setPanelEnabled(jPanel2, false);
            viewAllPaatients.setEnabled(true);
            patientMedicalHistory.setEditable(false);
            patientFullName.setEnabled(false);
            patientAge.setEnabled(false);
            break;

        case "Doctor":
            addPatient.setEnabled(false);
            viewAllPaatients.setEnabled(true);
            // Doctor can edit name, age, and medical history
            patientFullName.setEnabled(true);
            patientAge.setEnabled(true);
            patientMedicalHistory.setEditable(true);
            break;

        case "Nurse":
            viewAllPaatients.setEnabled(true);
            // Nurse can edit name, age, and medical history
            patientFullName.setEnabled(true);
            patientAge.setEnabled(true);
            patientMedicalHistory.setEditable(true);
            break;

        case "Pharmacist":
            addPatient.setEnabled(false);
            updatePatientData.setEnabled(false);
            setPanelEnabled(jPanel2, false);
            viewAllPaatients.setEnabled(true);
            patientMedicalHistory.setEditable(false);
            patientFullName.setEnabled(false);
            patientAge.setEnabled(false);
            break;

        default:
            JOptionPane.showMessageDialog(this, "Unknown role: " + userRole, "Error", JOptionPane.ERROR_MESSAGE);
            this.dispose();
            new gui.Home().setVisible(true);
            break;
    }
}

    private void setPanelEnabled(JPanel panel, boolean enabled) {
        panel.setEnabled(enabled);
        Component[] components = panel.getComponents();
        for (Component component : components) {
            component.setEnabled(enabled);
            if (component instanceof JPanel) {
                setPanelEnabled((JPanel) component, enabled);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        viewAllPaatients = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        patientId = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        patientFullName = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        patientDOB = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        patientAge = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        patientGender = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        patientMedicalHistory = new javax.swing.JTextArea();
        updatePatientData = new javax.swing.JButton();
        viewPation = new javax.swing.JButton();
        addPatient = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Patient Management");

        viewAllPaatients.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        viewAllPaatients.setText("View All Patients");
        viewAllPaatients.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                viewAllPaatientsActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Add Patient id :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Medical History :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Date of Birth :");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Age :");

        patientAge.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                patientAgeActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Gender :");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Full Name :");

        patientMedicalHistory.setColumns(20);
        patientMedicalHistory.setRows(5);
        jScrollPane1.setViewportView(patientMedicalHistory);

        updatePatientData.setText("Update Patient Data");
        updatePatientData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updatePatientDataActionPerformed(evt);
            }
        });

        viewPation.setText("View Patient");
        viewPation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                viewPationActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(updatePatientData)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(patientFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(patientDOB, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(patientAge, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(30, 30, 30)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(patientGender, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(patientId, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(viewPation, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane1)))
                .addContainerGap(53, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(viewPation, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(patientId))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(patientGender, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(patientDOB)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(patientAge)
                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(patientFullName, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(18, 18, 18)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 353, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(updatePatientData, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        addPatient.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        addPatient.setText("Add New Parient");
        addPatient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addPatientActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText(" admin : kamal");

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/res/close.png"))); // NOI18N
        jLabel9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel9MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 269, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(addPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(viewAllPaatients, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(26, 26, 26))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(435, 435, 435)
                        .addComponent(jLabel9))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(viewAllPaatients, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58))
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

    private void closeMouseClicked(java.awt.event.MouseEvent evt) {
        this.dispose();
        new gui.Home().setVisible(true);
    }

    private void showAllPatients() {
      
        if (!"Admin".equals(userRole)
                && !"Doctor".equals(userRole)
                && !"Nurse".equals(userRole)
                && !"Pharmacist".equals(userRole)) {

            JOptionPane.showMessageDialog(this, "You don't have permission to view all patients", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        viewAllPatientsDialog = new JDialog(this, "All Patients", true);
        viewAllPatientsDialog.setSize(800, 500);
        viewAllPatientsDialog.setLocationRelativeTo(this);
        viewAllPatientsDialog.getContentPane().setBackground(new Color(240, 248, 255));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(240, 248, 255));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(new Color(240, 248, 255));
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(0, 69, 139));
        searchPanel.add(searchLabel);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchPatients();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchPatients();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchPatients();
            }
        });
        searchPanel.add(searchField);

        // Table
        patientsTable = new JTable() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };

        // Center align text
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        patientsTable.setDefaultRenderer(Object.class, centerRenderer);

        patientsTable.setRowHeight(25);
        patientsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        patientsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        patientsTable.getTableHeader().setBackground(new Color(70, 130, 180));
        patientsTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(patientsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        viewAllPatientsDialog.add(panel);

        loadAllPatients();

        if (!"Pharmacist".equals(userRole)) {
            patientsTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    if (evt.getClickCount() == 2 && patientsTable.getSelectedRow() != -1) {
                        int row = patientsTable.getSelectedRow();
                        String patientId = patientsTable.getValueAt(row, 0).toString();

                        int confirm = JOptionPane.showConfirmDialog(
                                viewAllPatientsDialog,
                                "Are you sure you want to delete patient ID: " + patientId + "?",
                                "Delete Patient",
                                JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );

                        if (confirm == JOptionPane.OK_OPTION) {
                            boolean deleted = PatientRecordManagementBackend.deletePatient(patientId, userRole);
                            if (deleted) {
                                JOptionPane.showMessageDialog(viewAllPatientsDialog, "Patient deleted successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                                loadAllPatients(); // refresh table
                            } else {
                                JOptionPane.showMessageDialog(viewAllPatientsDialog, "Failed to delete patient", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            });
        }

        viewAllPatientsDialog.setVisible(true);
    }

    private void loadAllPatients() {
        List<Map<String, String>> patients = PatientRecordManagementBackend.getAllPatients(userRole);
        updatePatientsTable(patients);
    }

    private void searchPatients() {
        String searchTerm = searchField.getText().trim();
        List<Map<String, String>> patients = PatientRecordManagementBackend.searchPatients(searchTerm, userRole);
        updatePatientsTable(patients);
    }

    private void updatePatientsTable(List<Map<String, String>> patients) {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Full Name");
        model.addColumn("Contact Number");

        for (Map<String, String> patient : patients) {
            model.addRow(new Object[]{
                patient.get("id"),
                patient.get("full_name"),
                patient.get("contact_number")
            });
        }

        patientsTable.setModel(model);
    }

    private void viewPatient() {
        String enteredId = patientId.getText().trim();

        if (enteredId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Patient ID", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<String, String> patient = PatientRecordManagementBackend.getPatientById(enteredId, userRole);

        if (patient.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Patient not found with ID: " + enteredId, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        patientFullName.setText(patient.get("full_name"));
        patientDOB.setText(patient.get("dob"));
        patientAge.setText(patient.get("age"));
        patientGender.setText(patient.get("gender"));
        patientMedicalHistory.setText(patient.get("medical_history"));
    }

   private void updatePatient() {
    if ("Admin".equals(userRole) || "Pharmacist".equals(userRole)) {
        JOptionPane.showMessageDialog(this, "You don't have permission to update patient data", "Access Denied", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String patientId = this.patientId.getText().trim();
    String fullName = patientFullName.getText().trim();
    String age = patientAge.getText().trim();
    String medicalHistory = patientMedicalHistory.getText().trim();

    if (patientId.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a Patient ID", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    boolean success = PatientRecordManagementBackend.updatePatientMedicalHistory(patientId, medicalHistory, userRole);

    if (success) {
        JOptionPane.showMessageDialog(this, "Patient data updated successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
    } else {
        JOptionPane.showMessageDialog(this, "Failed to update patient data", "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private void addNewPatient() {
        if (!"Nurse".equals(userRole)) {
            JOptionPane.showMessageDialog(this, "Only nurses can add new patients", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Create a dialog for adding new patient
        JDialog addPatientDialog = new JDialog(this, "Add New Patient", true);
        addPatientDialog.setSize(600, 650);
        addPatientDialog.setLocationRelativeTo(this);
        addPatientDialog.getContentPane().setBackground(new Color(240, 248, 255));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        String generatedId = PatientRecordManagementBackend.generateNewPatientId();
        JTextField idField = new JTextField();
        idField.setText(generatedId);
        idField.setEditable(false);

        JTextField nameField = new JTextField();

        JSpinner dobSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd");
        dobSpinner.setEditor(dateEditor);
        dobSpinner.setValue(new Date());

        JTextField ageField = new JTextField();
        JComboBox<String> genderCombo = new JComboBox<>();
        JTextField contactField = new JTextField();
        JTextField insuranceField = new JTextField();

        JTextArea historyArea = new JTextArea(8, 30);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        JScrollPane historyScroll = new JScrollPane(historyArea);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        idField.setFont(fieldFont);
        nameField.setFont(fieldFont);
        dobSpinner.setFont(fieldFont);
        ageField.setFont(fieldFont);
        genderCombo.setFont(fieldFont);
        contactField.setFont(fieldFont);
        insuranceField.setFont(fieldFont);
        historyArea.setFont(fieldFont);

        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );
        idField.setBorder(fieldBorder);
        nameField.setBorder(fieldBorder);
        ((JSpinner.DefaultEditor) dobSpinner.getEditor()).getTextField().setBorder(fieldBorder);
        ageField.setBorder(fieldBorder);
        genderCombo.setBorder(fieldBorder);
        contactField.setBorder(fieldBorder);
        insuranceField.setBorder(fieldBorder);
        historyScroll.setBorder(fieldBorder);

        // Gender combo
        genderCombo.addItem("Select Gender");
        Map<Integer, String> genders = PatientRecordManagementBackend.getAllGenders();
        for (String gender : genders.values()) {
            genderCombo.addItem(gender);
        }

        // Labels
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Color labelColor = new Color(0, 69, 139);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createLabel("Patient ID:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createLabel("Full Name:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(createLabel("Date of Birth:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(dobSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(createLabel("Age:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(ageField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(createLabel("Gender:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(genderCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(createLabel("Contact Number:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(contactField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(createLabel("Insurance Number:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        panel.add(insuranceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(createLabel("Medical History:", labelFont, labelColor), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        panel.add(historyScroll, gbc);

        // Save button
        JButton saveButton = new JButton("Save");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setBackground(new Color(70, 130, 180));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        saveButton.addActionListener(e -> {
            String patientId = idField.getText().trim();

            // Check if ID already exists
            if (PatientRecordManagementBackend.patientIdExists(patientId)) {
                JOptionPane.showMessageDialog(addPatientDialog, "Generated Patient ID already exists. Please reopen form.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Get gender ID
            int genderId = -1;
            String selectedGender = (String) genderCombo.getSelectedItem();
            for (Map.Entry<Integer, String> entry : genders.entrySet()) {
                if (entry.getValue().equals(selectedGender)) {
                    genderId = entry.getKey();
                    break;
                }
            }

            if (genderId == -1 || "Select Gender".equals(selectedGender)) {
                JOptionPane.showMessageDialog(addPatientDialog, "Please select a gender", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date selectedDate = (Date) dobSpinner.getValue();
            String formattedDob = new SimpleDateFormat("yyyy-MM-dd").format(selectedDate);

            try {
                boolean success = PatientRecordManagementBackend.addPatient(
                        patientId, nameField.getText().trim(), formattedDob,
                        Integer.parseInt(ageField.getText().trim()), genderId,
                        contactField.getText().trim(), insuranceField.getText().trim(),
                        historyArea.getText().trim(), userRole
                );

                if (success) {
                    JOptionPane.showMessageDialog(addPatientDialog, "Patient added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    addPatientDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(addPatientDialog, "Failed to add patient", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex1) {
                JOptionPane.showMessageDialog(addPatientDialog, "Please enter a valid age", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.add(saveButton);

        addPatientDialog.add(panel, BorderLayout.CENTER);
        addPatientDialog.add(buttonPanel, BorderLayout.SOUTH);
        addPatientDialog.setVisible(true);
    }

    private JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }


    private void patientAgeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_patientAgeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_patientAgeActionPerformed

    private void addPatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addPatientActionPerformed
        addNewPatient();
    }//GEN-LAST:event_addPatientActionPerformed

    private void viewAllPaatientsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewAllPaatientsActionPerformed
        showAllPatients();
    }//GEN-LAST:event_viewAllPaatientsActionPerformed

    private void viewPationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewPationActionPerformed
        viewPatient();
    }//GEN-LAST:event_viewPationActionPerformed

    private void updatePatientDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updatePatientDataActionPerformed
        updatePatient();
    }//GEN-LAST:event_updatePatientDataActionPerformed

    private void jLabel9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel9MouseClicked
        this.dispose();
        new gui.Home().setVisible(true);
    }//GEN-LAST:event_jLabel9MouseClicked

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Patient_Record_Management("Admin", "Test Admin").setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addPatient;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField patientAge;
    private javax.swing.JTextField patientDOB;
    private javax.swing.JTextField patientFullName;
    private javax.swing.JTextField patientGender;
    private javax.swing.JTextField patientId;
    private javax.swing.JTextArea patientMedicalHistory;
    private javax.swing.JButton updatePatientData;
    private javax.swing.JButton viewAllPaatients;
    private javax.swing.JButton viewPation;
    // End of variables declaration//GEN-END:variables
}
