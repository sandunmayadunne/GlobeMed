package gui.partE;

import backend.ReportGeneratorBackend;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;

public class ReportGenerator extends javax.swing.JFrame {

    private ReportGeneratorBackend backend;
    private String currentReport = "";

    public ReportGenerator() {
        initComponents();
        backend = new ReportGeneratorBackend();
        populatePatientComboBox();
        populateReportTypeComboBox();
        setupEventHandlers();
    }

    private void populatePatientComboBox() {
        List<String> patientIds = backend.getPatientIds();
        selectPatient.removeAllItems();
        selectPatient.addItem("Select Patient"); 
        for (String id : patientIds) {
            selectPatient.addItem(id);
        }
    }

    private void populateReportTypeComboBox() {
        reportType.removeAllItems();
        reportType.addItem("Select Report Type"); 
        reportType.addItem("Treatment Report");
        reportType.addItem("Financial Report");
        reportType.addItem("Diagnostic Report");
        reportType.addItem("Comprehensive Report");
    }

    private void setupEventHandlers() {
        ganerateReport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });

        saveReport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveReportToFile();
            }
        });
    }

    private void generateReport() {
        String patientId = (String) selectPatient.getSelectedItem();
        String reportTypeStr = (String) reportType.getSelectedItem();

        // Check if a valid patient is selected
        if (patientId == null || patientId.equals("Select Patient")) {
            JOptionPane.showMessageDialog(this, "Please select a patient", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if a valid report type is selected
        if (reportTypeStr == null || reportTypeStr.equals("Select Report Type")) {
            JOptionPane.showMessageDialog(this, "Please select a report type", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            switch (reportTypeStr) {
                case "Treatment Report":
                    currentReport = backend.generateTreatmentReport(patientId);
                    break;
                case "Financial Report":
                    currentReport = backend.generateFinancialReport(patientId);
                    break;
                case "Diagnostic Report":
                    currentReport = backend.generateDiagnosticReport(patientId);
                    break;
                case "Comprehensive Report":
                    currentReport = backend.generateComprehensiveReport(patientId);
                    break;
                default:
                    currentReport = "Invalid report type selected";
            }

            showReport.setText(currentReport);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

private void saveReportToFile() {
    if (currentReport == null || currentReport.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No report to save. Please generate a report first.",
                "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Get selected patient and report type for filename
    String patientId = (String) selectPatient.getSelectedItem();
    String reportTypeStr = (String) reportType.getSelectedItem();
    
    String fileName = "";
    if (patientId != null && !patientId.equals("Select Patient")) {
        fileName = patientId;
    }
    if (reportTypeStr != null && !reportTypeStr.equals("Select Report Type")) {
        String reportTypeForFile = reportTypeStr.replaceAll("\\s+", "");
        fileName += "(" + reportTypeForFile + ")";
    }
    if (fileName.isEmpty()) {
        fileName = "medical_report";
    }
    
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Save Report");
    fileChooser.setSelectedFile(new File(fileName + ".html"));
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("HTML Files", "html"));

    int userSelection = fileChooser.showSaveDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File fileToSave = fileChooser.getSelectedFile();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
            writer.write("<!DOCTYPE html>");
            writer.write("<html><head><title>Medical Report</title>");
            writer.write("<style>");
            writer.write("body { font-family: Arial, sans-serif; margin: 40px; }");
            writer.write("h1 { color: #2c3e50; border-bottom: 2px solid #2c3e50; padding-bottom: 10px; }");
            writer.write("h2 { color: #3498db; margin-top: 20px; }");
            writer.write(".section { margin-bottom: 20px; }");
            writer.write("</style>");
            writer.write("</head><body>");
            writer.write("<h1>MEDICAL REPORT</h1>");
            
            String htmlReport = currentReport
                .replace("\n", "<br>")
                .replace("TREATMENT REPORT", "</div><div class='section'><h2>TREATMENT REPORT</h2>")
                .replace("FINANCIAL REPORT", "</div><div class='section'><h2>FINANCIAL REPORT</h2>")
                .replace("DIAGNOSTIC REPORT", "</div><div class='section'><h2>DIAGNOSTIC REPORT</h2>")
                .replace("COMPREHENSIVE MEDICAL REPORT", "</div><div class='section'><h2>COMPREHENSIVE MEDICAL REPORT</h2>");
            
            writer.write("<div class='section'>" + htmlReport + "</div>");
            writer.write("</body></html>");
            
            JOptionPane.showMessageDialog(this, "Report saved successfully to: " + fileToSave.getAbsolutePath(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
    
private String createPDFContent(String reportText) {
    StringBuilder pdf = new StringBuilder();
    
    pdf.append("%PDF-1.4\n");
    
    String[] lines = reportText.split("\n");
    List<String> pages = new ArrayList<>();
    StringBuilder currentPage = new StringBuilder();
    int lineCount = 0;
    int maxLinesPerPage = 45; 
    
    for (String line : lines) {
        if (lineCount >= maxLinesPerPage || 
            (currentPage.length() + line.length() > 2000 && lineCount > 30)) {
            pages.add(currentPage.toString());
            currentPage = new StringBuilder();
            lineCount = 0;
        }
        currentPage.append(line).append("\n");
        lineCount++;
    }
    if (currentPage.length() > 0) {
        pages.add(currentPage.toString());
    }
    
    pdf.append("1 0 obj\n");
    pdf.append("<< /Type /Catalog /Pages 2 0 R >>\n");
    pdf.append("endobj\n");
    
    // Pages object
    pdf.append("2 0 obj\n");
    pdf.append("<< /Type /Pages /Kids [");
    for (int i = 0; i < pages.size(); i++) {
        pdf.append((3 + i * 2)).append(" 0 R ");
    }
    pdf.append("] /Count ").append(pages.size()).append(" >>\n");
    pdf.append("endobj\n");
    
    List<Integer> contentLengths = new ArrayList<>();
    int objCount = 3; 
    
    for (int i = 0; i < pages.size(); i++) {
        String pageContent = pages.get(i);
        
        StringBuilder content = new StringBuilder();
        content.append("BT\n");
        
        if (i == 0) {
            content.append("/F2 20 Tf\n");
            content.append("1 0 0 rg\n"); // Red color
            content.append("50 750 Td\n");
            content.append("(MEDICAL REPORT) Tj\n");
            content.append("0 -30 Td\n");
            // Reset color to black
            content.append("0 0 0 rg\n");
        }
        
        content.append("/F1 12 Tf\n");
        
        // Add the page text (with basic formatting)
        String[] pageLines = pageContent.split("\n");
        int yOffset = (i == 0) ? 720 : 750; 
        
        for (String line : pageLines) {
            if (line.trim().isEmpty()) {
                content.append("0 -15 Td\n"); 
                yOffset -= 15;
                continue;
            }
            
            if (line.toUpperCase().equals(line) && line.length() > 3 && !line.contains(":")) {
                content.append("/F2 14 Tf\n");
                content.append("50 ").append(yOffset).append(" Td\n");
                content.append("(").append(escapePDFString(line)).append(") Tj\n");
                content.append("0 -20 Td\n");
                content.append("/F1 12 Tf\n");
                yOffset -= 20;
            } else if (line.contains(":")) {
                // Bold for labels
                content.append("/F2 12 Tf\n");
                content.append("50 ").append(yOffset).append(" Td\n");
                content.append("(").append(escapePDFString(line)).append(") Tj\n");
                content.append("0 -15 Td\n");
                content.append("/F1 12 Tf\n");
                yOffset -= 15;
            } else {
                content.append("50 ").append(yOffset).append(" Td\n");
                content.append("(").append(escapePDFString(line)).append(") Tj\n");
                content.append("0 -15 Td\n");
                yOffset -= 15;
            }
            
            if (yOffset < 50) {
                content.append("ET\n");
                content.append("BT\n");
                content.append("/F1 10 Tf\n");
                content.append("300 30 Td\n");
                content.append("(Page ").append(i + 1).append(" of ").append(pages.size()).append(") Tj\n");
                content.append("ET\n");
                break;
            }
        }
        
        content.append("ET\n");
        
        pdf.append(objCount).append(" 0 obj\n");
        pdf.append("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents ").append(objCount + 1).append(" 0 R /Resources << /Font << /F1 ").append(3 + pages.size() * 2).append(" 0 R /F2 ").append(4 + pages.size() * 2).append(" 0 R >> >> >>\n");
        pdf.append("endobj\n");
        
        // Content object
        pdf.append((objCount + 1)).append(" 0 obj\n");
        pdf.append("<< /Length ").append(content.length()).append(" >>\n");
        pdf.append("stream\n");
        pdf.append(content.toString());
        pdf.append("endstream\n");
        pdf.append("endobj\n");
        
        contentLengths.add(content.length());
        objCount += 2;
    }
    
    pdf.append(objCount).append(" 0 obj\n");
    pdf.append("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\n");
    pdf.append("endobj\n");
    
    pdf.append((objCount + 1)).append(" 0 obj\n");
    pdf.append("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\n");
    pdf.append("endobj\n");
    
    int xrefPosition = pdf.length();
    pdf.append("xref\n");
    pdf.append("0 ").append(objCount + 2).append("\n");
    pdf.append("0000000000 65535 f \n");
    
    for (int i = 1; i < objCount + 2; i++) {
        pdf.append(String.format("%010d", 100 + i * 50)).append(" 00000 n \n");
    }
    
    // Trailer
    pdf.append("trailer\n");
    pdf.append("<< /Size ").append(objCount + 2).append(" /Root 1 0 R >>\n");
    pdf.append("startxref\n");
    pdf.append(xrefPosition).append("\n");
    pdf.append("%%EOF\n");
    
    return pdf.toString();
}

private String escapePDFString(String text) {
    return text.replace("\\", "\\\\")
               .replace("(", "\\(")
               .replace(")", "\\)")
               .replace("\r", "\\r")
               .replace("\n", "\\n");
}
    


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        selectPatient = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        reportType = new javax.swing.JComboBox<>();
        ganerateReport = new javax.swing.JButton();
        saveReport = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        showReport = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Report Generator");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Select Patient :");

        selectPatient.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Report Type :");

        reportType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        ganerateReport.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ganerateReport.setText("Generate Report");

        saveReport.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        saveReport.setText("Save Report");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(selectPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(reportType, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(saveReport, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(ganerateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(94, 94, 94)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selectPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(reportType, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47)
                .addComponent(ganerateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(saveReport, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(140, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("View Generate Repoart");

        showReport.setColumns(20);
        showReport.setRows(5);
        jScrollPane1.setViewportView(showReport);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(248, 248, 248)
                .addComponent(jLabel4)
                .addContainerGap(265, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/res/close.png"))); // NOI18N
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(289, 289, 289)
                .addComponent(jLabel5))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel5))
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(27, Short.MAX_VALUE))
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

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        this.dispose();
        new gui.Home().setVisible(true);
    }//GEN-LAST:event_jLabel5MouseClicked

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ReportGenerator().setVisible(true); 
            } 
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ganerateReport;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> reportType;
    private javax.swing.JButton saveReport;
    private javax.swing.JComboBox<String> selectPatient;
    private javax.swing.JTextArea showReport;
    // End of variables declaration//GEN-END:variables
}
