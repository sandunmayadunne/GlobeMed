package gui.partF;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import globemed.database.DBConnection;

public class ClaimsTableDialog extends JDialog {
    private JTable claimsTable;
    private JScrollPane scrollPane;

    public ClaimsTableDialog(JFrame parent, boolean modal) {
        super(parent, modal);
        setTitle("All Claims");
        setSize(600, 400);
        setLocationRelativeTo(parent);
        
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Claim ID", "Submission Date"}, 0
        );
        
        claimsTable = new JTable(model);
        scrollPane = new JScrollPane(claimsTable);
        add(scrollPane);
        
        loadClaimsData();
    }
    
    private void loadClaimsData() {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT claim_id, submission_date FROM claims";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            DefaultTableModel model = (DefaultTableModel) claimsTable.getModel();
            model.setRowCount(0); // Clear existing data
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("claim_id"),
                    rs.getString("submission_date")
                });
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading claims data: " + e.getMessage());
        }
    }
}