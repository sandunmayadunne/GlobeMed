package gui.partC;

import backend.BillingBackend;
import backend.BillingBackend.Claim;
import backend.BillingBackend.InsuranceProvider;
import backend.BillingBackend.Service;
import backend.PatientRecordManagementBackend;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class BillingSystem extends javax.swing.JFrame {

    private BillingBackend backend;
    private List<Service> services;
    private List<InsuranceProvider> insuranceProviders;

    private JDialog viewAllPatientsDialog;
    private JTable patientsTable;
    private JTextField searchField;

    public BillingSystem() {
        initComponents();
        backend = new BillingBackend();
        loadComboBoxData();
        loadClaimsTable();
        addTableListeners();

        derectBillingCheck.addItemListener(evt -> toggleInsuranceFields());

        toggleInsuranceFields();

        claimInsurance.setEnabled(false);

        search.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchKeyReleased(evt);
            }
        });
    }

    private void toggleInsuranceFields() {
        boolean isDirectBilling = derectBillingCheck.getState();

        jLabel11.setVisible(true);
        selectInsurance.setVisible(true);

        selectInsurance.setEnabled(!isDirectBilling);
    }

    private void loadComboBoxData() {
        // Load services
        services = backend.loadServices();
        selectService.removeAllItems();
        selectService.addItem("Select Service"); 
        for (Service service : services) {
            selectService.addItem(service.getName());
        }

        insuranceProviders = backend.loadInsuranceProviders();
        selectInsurance.removeAllItems();
        selectInsurance.addItem("Select Insurance"); 
        for (InsuranceProvider provider : insuranceProviders) {
            selectInsurance.addItem(provider.getName());
        }

        selectService.setSelectedIndex(0);
        selectInsurance.setSelectedIndex(0);
    }

    private void loadClaimsTable() {
        allClaimsTabel.setModel(backend.loadAllClaims());
    }

    private void addTableListeners() {
        allClaimsTabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateClaimInsuranceButtonState();
            }
        });

        allClaimsTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = allClaimsTabel.getSelectedRow();
                    if (row >= 0) {
                        String claimId = (String) allClaimsTabel.getValueAt(row, 0);
                        showClaimDetails(claimId);
                    }
                }
            }
        });
    }

    private void updateClaimInsuranceButtonState() {
        int selectedRow = allClaimsTabel.getSelectedRow();
        if (selectedRow >= 0) {
            String status = (String) allClaimsTabel.getValueAt(selectedRow, 3);
            claimInsurance.setEnabled("Pending".equals(status));
        } else {
            claimInsurance.setEnabled(false);
        }
    }

    private void showClaimDetails(String claimId) {
        Claim claim = backend.getClaimDetails(claimId);
        if (claim != null) {
            String details = "Claim ID: " + claim.getClaimId() + "\n"
                    + "Patient ID: " + claim.getPatientId() + "\n"
                    + "Amount: " + claim.getAmount() + "\n"
                    + "Status: " + claim.getStatus() + "\n"
                    + "Notes: " + claim.getNotes() + "\n"
                    + "Submission Date: " + claim.getSubmissionDate() + "\n"
                    + "Direct Billing: " + (claim.isDirectBilling() ? "Yes" : "No");

            int option = JOptionPane.showOptionDialog(this, details, "Claim Details",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, new Object[]{"Delete", "Close"}, "Close");

            if (option == 0) { 
                deleteClaim(claimId);
            }
        }
    }

    private void deleteClaim(String claimId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete claim " + claimId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (backend.deleteClaim(claimId)) {
                JOptionPane.showMessageDialog(this, "Claim deleted successfully!");
                loadClaimsTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete claim.");
            }
        }
    }

    private void showAllPatients() {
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

        viewAllPatientsDialog.setVisible(true);
    }

    private void loadAllPatients() {
        List<Map<String, String>> patients = PatientRecordManagementBackend.getAllPatients("Admin");
        updatePatientsTable(patients);
    }

    private void searchPatients() {
        String searchTerm = searchField.getText().trim();
        List<Map<String, String>> patients = PatientRecordManagementBackend.searchPatients(searchTerm, "Admin");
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        amount = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        note = new javax.swing.JTextArea();
        patientId = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        selectService = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        selectInsurance = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        derectBillingCheck = new java.awt.Checkbox();
        submitClaim = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        allClaimsTabel = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        claimInsurance = new javax.swing.JButton();
        viewAllPaatients = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Billing and Insurance Claims Management");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(51, 51, 51));
        jLabel7.setText("Patient : ");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(51, 51, 51));
        jLabel8.setText("Amount :");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(51, 51, 51));
        jLabel9.setText("Note :");

        note.setColumns(20);
        note.setRows(5);
        jScrollPane2.setViewportView(note);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Service : ");

        selectService.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 51, 51));
        jLabel11.setText("Insurance Provider : ");

        selectInsurance.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(51, 51, 51));
        jLabel12.setText("Direct Billing : ");

        derectBillingCheck.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        submitClaim.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        submitClaim.setText("Submit Claim");
        submitClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                submitClaimActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(selectInsurance, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jLabel10)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(selectService, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jLabel9)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel7)
                                .addComponent(jLabel8))
                            .addGap(32, 32, 32)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(amount, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(patientId, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(jScrollPane2)
                        .addComponent(submitClaim, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jLabel12)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(derectBillingCheck, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE)
                    .addComponent(patientId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(amount, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectService, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(derectBillingCheck, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectInsurance, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 59, Short.MAX_VALUE)
                .addComponent(submitClaim, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55))
        );

        allClaimsTabel.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(allClaimsTabel);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("All Claims");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(51, 51, 51));
        jLabel16.setText("Search");

        claimInsurance.setText("Claim Insurance");
        claimInsurance.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                claimInsuranceActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(354, 354, 354)
                                .addComponent(jLabel2))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(101, 101, 101)
                                .addComponent(jLabel16)
                                .addGap(18, 18, 18)
                                .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 534, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 106, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(claimInsurance, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 506, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(claimInsurance, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                .addContainerGap())
        );

        viewAllPaatients.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        viewAllPaatients.setText("View All Patients");
        viewAllPaatients.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                viewAllPaatientsActionPerformed(evt);
            }
        });

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/res/close.png"))); // NOI18N
        jLabel3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel3MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(412, 412, 412)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(viewAllPaatients, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(46, 46, 46))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(viewAllPaatients, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(10, Short.MAX_VALUE))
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

    private void submitClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_submitClaimActionPerformed
        String patient = patientId.getText().trim();
        String amountText = amount.getText().trim();

        // Validate Patient ID
        if (patient.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Patient ID");
            return;
        }

        // Validate Amount
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Amount");
            return;
        }

        double claimAmount;
        try {
            claimAmount = Double.parseDouble(amountText.replace(",", ""));
            if (claimAmount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount");
            return;
        }

        // Validate Service selection
        String selectedServiceName = (String) selectService.getSelectedItem();
        if (selectedServiceName == null || selectedServiceName.equals("Select Service")) {
            JOptionPane.showMessageDialog(this, "Please select a Service");
            return;
        }

        Service selectedService = services.stream()
                .filter(s -> s.getName().equals(selectedServiceName))
                .findFirst()
                .orElse(null);

        // Validate Insurance Provider if NOT direct billing
        InsuranceProvider selectedProvider = null;
        if (!derectBillingCheck.getState()) {
            String selectedProviderName = (String) selectInsurance.getSelectedItem();
            if (selectedProviderName == null || selectedProviderName.equals("Select Insurance")) {
                JOptionPane.showMessageDialog(this, "Please select an Insurance Provider");
                return;
            }
            selectedProvider = insuranceProviders.stream()
                    .filter(p -> p.getName().equals(selectedProviderName))
                    .findFirst()
                    .orElse(null);
        }

        Claim claim = new Claim(
                null,
                patient,
                claimAmount,
                null, 
                note.getText(),
                null,
                derectBillingCheck.getState(),
                selectedService != null ? selectedService.getServiceId() : 0,
                selectedProvider != null ? selectedProvider.getProviderId() : 0
        );

        if (backend.submitClaim(claim)) {
            JOptionPane.showMessageDialog(this, "Claim submitted successfully!");

            patientId.setText("");
            amount.setText("");
            note.setText("");
            derectBillingCheck.setState(false);
            toggleInsuranceFields();

            selectService.setSelectedIndex(0);
            selectInsurance.setSelectedIndex(0);

            loadClaimsTable();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to submit claim.");
        }
    }//GEN-LAST:event_submitClaimActionPerformed

    private void viewAllPaatientsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewAllPaatientsActionPerformed
        showAllPatients();
    }//GEN-LAST:event_viewAllPaatientsActionPerformed

    private void jLabel3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel3MouseClicked
        this.dispose();
        new gui.Home().setVisible(true);
    }//GEN-LAST:event_jLabel3MouseClicked

    private void claimInsuranceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_claimInsuranceActionPerformed
        int selectedRow = allClaimsTabel.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a claim first");
            return;
        }

        String claimId = (String) allClaimsTabel.getValueAt(selectedRow, 0);
        String status = (String) allClaimsTabel.getValueAt(selectedRow, 3);

        if (!"Pending".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only pending claims can be processed");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to mark claim " + claimId + " as paid?",
                "Confirm Payment", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (backend.updateClaimStatus(claimId, "Paid")) {
                JOptionPane.showMessageDialog(this, "Claim marked as paid successfully!");
                loadClaimsTable(); 

                claimInsurance.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update claim status");
            }
        }
    }//GEN-LAST:event_claimInsuranceActionPerformed

    private void searchKeyReleased(java.awt.event.KeyEvent evt) {
        String query = search.getText().trim();
        if (query.isEmpty()) {
            loadClaimsTable();
        } else {
            allClaimsTabel.setModel(backend.searchClaims(query));
        }
        updateClaimInsuranceButtonState();
    }

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new BillingSystem().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable allClaimsTabel;
    private javax.swing.JTextField amount;
    private javax.swing.JButton claimInsurance;
    private java.awt.Checkbox derectBillingCheck;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextArea note;
    private javax.swing.JTextField patientId;
    private javax.swing.JTextField search;
    private javax.swing.JComboBox<String> selectInsurance;
    private javax.swing.JComboBox<String> selectService;
    private javax.swing.JButton submitClaim;
    private javax.swing.JButton viewAllPaatients;
    // End of variables declaration//GEN-END:variables
}
