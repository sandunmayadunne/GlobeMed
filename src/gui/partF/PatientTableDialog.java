package gui.partF;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import globemed.database.DBConnection;

public class PatientTableDialog extends JDialog {
    private JTable patientTable;
    private JScrollPane scrollPane;

    public PatientTableDialog(JFrame parent, boolean modal) {
        super(parent, modal);
        setTitle("All Patients");
        setSize(600, 400);
        setLocationRelativeTo(parent);
        
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Full Name"}, 0
        );
        
        patientTable = new JTable(model);
        scrollPane = new JScrollPane(patientTable);
        add(scrollPane);
        
        loadPatientData();
    }
    
    private void loadPatientData() {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT id, full_name FROM patients";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            DefaultTableModel model = (DefaultTableModel) patientTable.getModel();
            model.setRowCount(0); // Clear existing data
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id"),
                    rs.getString("full_name")
                });
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patient data: " + e.getMessage());
        }
    }
}