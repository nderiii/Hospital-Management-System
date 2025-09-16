/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import Project.ConnectionProvider;
import java.sql.*;
import javax.swing.JOptionPane;
import net.proteanit.sql.DbUtils;
import javax.swing.table.DefaultTableModel;

/**
 * AppointmentPage.java
 * -----------------------------------
 * This class implements a Swing-based GUI for managing patient appointments in a Hospital Management System (HMS).
 * It provides CRUD (Create, Read, Update, Delete) functionality with filtering, searching, and table population features.
 *
 * Features:
 * - Add new appointments
 * - Update existing appointments
 * - Delete appointments (with confirmation)
 * - Search by Patient ID/Name
 * - Filter by appointment status (All, Pending, Completed, Cancelled)
 * - Auto-load and refresh appointments from the database
 *
 * Database: MySQL (Schema: HMS, Table: appointment)
 * Dependencies: ConnectionProvider, JCalendar, Swing components
 */

/**
 *
 * @author LENOVO
 */
public class appointmentpage extends javax.swing.JFrame {
    /** Table model used to manage appointment data in JTable */
    
    private DefaultTableModel model;
    /**
     * Creates new form appointmentpage
     */
    /**
     * Constructor initializes components, sets up listeners, and loads appointments.
     */
    public appointmentpage() {
    initComponents();
    // Attach listener to filter dropdown
    jComboBox1.addActionListener(new java.awt.event.ActionListener() {
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        filterAppointments();
    }
});

    // Initialize the table model
    model = new DefaultTableModel(
    new String[]{"Appointment ID", "Patient ID", "Patient Name", "Doctor", "Date", "Time", "Purpose", "Status","Created At"}, 
    0
    );
    jTable1.setModel(model);
    

    setDefaultCloseOperation(EXIT_ON_CLOSE);

    // ... your existing GUI setup code ...

    // auto-load appointments
    loadAppointments();
     // search button
      btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                String patientId = jTextField1.getText().trim(); // search box input

                if (patientId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter a Patient ID to search.");
                    return;
                }

                try {
                    Connection con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/HMS", "root", "Postmalone#1"
                    );
                    PreparedStatement pst = con.prepareStatement(
                        "SELECT * FROM patient WHERE patientID = ?"
                    );
                    pst.setString(1, patientId);

                    ResultSet rs = pst.executeQuery();

                    if (rs.next()) {
                        txtPatientID.setText(rs.getString("patientID"));
                        txtPatientName.setText(rs.getString("name"));
                        JOptionPane.showMessageDialog(null, "Patient found!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Patient ID does not exist.");
                    }

                    con.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error while searching: " + ex.getMessage());
                }
            }
        });
      
      

    setVisible(true);
    }
    /**
* Loads all appointments from the database into the JTable.
*/
     private void loadAppointments() {
        try {
        Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/HMS", "root", "Postmalone#1");
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM appointment ORDER BY created_at DESC");

        // Clear table first
        model.setRowCount(0);
        
        // Populate table with results
        while (rs.next()) {
    model.addRow(new Object[]{
        rs.getInt("appointmentID"),     // Appointment ID
        rs.getString("patientID"),      // Patient ID
        rs.getString("patientName"),    // Patient Name
        rs.getString("doctorName"),     // Doctor Name
        rs.getDate("appointmentDate"),  // Date
        rs.getString("appointmentTime"),// Time
        rs.getString("purpose"),        // Purpose
        rs.getString("status"),         // Status
        rs.getTimestamp("created_at"),  // time stamp
    });
}


        con.close();
        
         //  Enable scrolling properly
        jTable1.setAutoResizeMode(jTable1.AUTO_RESIZE_OFF);

        // Set preferred widths so horizontal scroll appears
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(100); // Appointment ID
        jTable1.getColumnModel().getColumn(1).setPreferredWidth(100); // Patient ID
        jTable1.getColumnModel().getColumn(2).setPreferredWidth(100); // Patient Name
        jTable1.getColumnModel().getColumn(3).setPreferredWidth(100); // Doctor
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(100); // Date
        jTable1.getColumnModel().getColumn(5).setPreferredWidth(100); // Time
        jTable1.getColumnModel().getColumn(6).setPreferredWidth(100); // Purpose
        jTable1.getColumnModel().getColumn(7).setPreferredWidth(100); // Status
        jTable1.getColumnModel().getColumn(8).setPreferredWidth(150); // timestamp

        // Force table viewport to show scrollbars
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error loading appointments: " + ex.getMessage());
    }
    }
     /**
* Clears all input fields in the appointment form.
*/
     private void clearFields() {
        txtPatientID.setText("");
        txtPatientName.setText("");
        txtDoctorName.setText("");
        txtTime.setText("");
        txtPurpose.setText("");
        cmbStatus.setSelectedIndex(0);
        dateChooser.setDate(null);
    }
     /**
* Filters appointments by status (Pending, Completed, Cancelled).
*/
    private void filterAppointments() {
    String selected = jComboBox1.getSelectedItem().toString();

    try {
        Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/HMS", "root", "Postmalone#1");

        String sql;
        if (selected.equals("All")) {
            sql = "SELECT * FROM appointment ORDER BY created_at DESC";
        } else {
            sql = "SELECT * FROM appointment WHERE status = ? ORDER BY created_at DESC";
        }

        PreparedStatement pst = con.prepareStatement(sql);

        if (!selected.equals("All")) {
            pst.setString(1, selected);
        }

        ResultSet rs = pst.executeQuery();

        // Clear old rows
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("appointmentID"),
                rs.getString("patientID"),
                rs.getString("patientName"),
                rs.getString("doctorName"),
                rs.getDate("appointmentDate"),
                rs.getString("appointmentTime"),
                rs.getString("purpose"),
                rs.getString("status"),
                rs.getTimestamp("created_at")
            });
        }

        con.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error filtering: " + e.getMessage());
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtPatientID = new javax.swing.JTextField();
        txtPatientName = new javax.swing.JTextField();
        txtTime = new javax.swing.JTextField();
        txtPurpose = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtDoctorName = new javax.swing.JTextField();
        dateChooser = new de.wannawork.jcalendar.JCalendarComboBox();
        cmbStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setLocation(new java.awt.Point(280, 50));
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Paitent ID");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(54, 55, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Patient Name");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 90, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Time");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 120, -1, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Purpose");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 170, -1, -1));

        txtPatientID.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(txtPatientID, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 52, 157, -1));

        txtPatientName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(txtPatientName, new org.netbeans.lib.awtextra.AbsoluteConstraints(161, 84, 156, -1));

        txtTime.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(txtTime, new org.netbeans.lib.awtextra.AbsoluteConstraints(161, 116, 156, -1));

        txtPurpose.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(txtPurpose, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 170, 485, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Doctor Name");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(356, 55, -1, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Date");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(356, 93, -1, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Status");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(356, 124, -1, -1));

        txtDoctorName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(txtDoctorName, new org.netbeans.lib.awtextra.AbsoluteConstraints(461, 52, 158, -1));
        getContentPane().add(dateChooser, new org.netbeans.lib.awtextra.AbsoluteConstraints(461, 93, 158, -1));

        cmbStatus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pending", "Completed", "Cancelled", " " }));
        getContentPane().add(cmbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(461, 121, 158, -1));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 720, 260));

        jButton1.setText("Add");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 490, -1, -1));

        jButton2.setText("Update");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 490, -1, -1));

        jButton3.setText("Delete");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 490, -1, -1));

        jButton4.setText("Clear");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 490, -1, -1));

        jButton5.setText("Refresh");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 490, -1, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Patient ID");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, -1, -1));

        jTextField1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        getContentPane().add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, 120, -1));

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/search.png"))); // NOI18N
        btnSearch.setText("search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        getContentPane().add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 10, -1, -1));

        jButton6.setText("Close");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 490, -1, -1));

        jComboBox1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Completed", "Cancelled" }));
        getContentPane().add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 210, -1, -1));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/appointment background.jpg"))); // NOI18N
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents
    /**
* Adds a new appointment to the database when the "Add" button is clicked.
*/
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
         String patientID = txtPatientID.getText();
        String patientName = txtPatientName.getText();
        String doctorName = txtDoctorName.getText();
        java.sql.Date date = new java.sql.Date(dateChooser.getDate().getTime());
        String time = txtTime.getText();
        String purpose = txtPurpose.getText();
        String status = cmbStatus.getSelectedItem().toString();

        try {
            Connection con = ConnectionProvider.getCon();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO appointment(patientID, patientName, doctorName, appointmentDate, appointmentTime, purpose, status) VALUES (?,?,?,?,?,?,?)"
            );
            ps.setString(1, patientID);
            ps.setString(2, patientName);
            ps.setString(3, doctorName);
            ps.setDate(4, date);
            ps.setString(5, time);
            ps.setString(6, purpose);
            ps.setString(7, status);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Appointment Added Successfully");
            loadAppointments();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }//GEN-LAST:event_jButton1ActionPerformed
    /**
* Updates an existing appointment when the "Update" button is clicked.
*/
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        int row = jTable1.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Please select a record to update");
            return;
        }
        String appointmentID = jTable1.getValueAt(row, 0).toString(); // get selected ID

        try {
            Connection con = ConnectionProvider.getCon();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE appointment SET patientID=?, patientName=?, doctorName=?, appointmentDate=?, appointmentTime=?, purpose=?, status=? WHERE appointmentID=?"
            );
            ps.setString(1, txtPatientID.getText());
            ps.setString(2, txtPatientName.getText());
            ps.setString(3, txtDoctorName.getText());
            ps.setDate(4, new java.sql.Date(dateChooser.getDate().getTime()));
            ps.setString(5, txtTime.getText());
            ps.setString(6, txtPurpose.getText());
            ps.setString(7, cmbStatus.getSelectedItem().toString());
            ps.setString(8, appointmentID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Appointment Updated Successfully");
            loadAppointments();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }//GEN-LAST:event_jButton2ActionPerformed
    /**
* Deletes an appointment when the "Delete" button is clicked.
*/
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
 int row = jTable1.getSelectedRow();
if (row == -1) {
    JOptionPane.showMessageDialog(null, "Please select a record to delete");
    return;
}

String appointmentID = jTable1.getValueAt(row, 0).toString();

// Show confirmation dialog
int confirm = JOptionPane.showConfirmDialog(
        null,
        "Are you sure you want to delete Appointment ID " + appointmentID + "?",
        "Confirm Deletion",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
);

if (confirm == JOptionPane.YES_OPTION) {
    try {
        Connection con = ConnectionProvider.getCon();
        PreparedStatement ps = con.prepareStatement("DELETE FROM appointment WHERE appointmentID=?");
        ps.setString(1, appointmentID);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(null, "Appointment Deleted Successfully");
        loadAppointments();
        clearFields();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, e);
    }
}
    }//GEN-LAST:event_jButton3ActionPerformed
    /** Clears all input fields when "Clear" button is clicked. */
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        clearFields();
    }//GEN-LAST:event_jButton4ActionPerformed
    /** Refreshes the appointment table when "Refresh" button is clicked. */
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        loadAppointments();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
         int row = jTable1.getSelectedRow();
        txtPatientID.setText(jTable1.getValueAt(row, 1).toString());
        txtPatientName.setText(jTable1.getValueAt(row, 2).toString());
        txtDoctorName.setText(jTable1.getValueAt(row, 3).toString());
        dateChooser.setDate(java.sql.Date.valueOf(jTable1.getValueAt(row, 4).toString()));
        txtTime.setText(jTable1.getValueAt(row, 5).toString());
        txtPurpose.setText(jTable1.getValueAt(row, 6).toString());
        cmbStatus.setSelectedItem(jTable1.getValueAt(row, 7).toString());                          
    }//GEN-LAST:event_jTable1MouseClicked
    
/**
* Searches appointments by patient ID .
*/
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String searchText = jTextField1.getText().trim();

    if (searchText.isEmpty()) {
        // If empty, just load all appointments again
        loadAppointments();
        return;
    }

    try {
        Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/HMS", "root", "Postmalone#1");
        String sql = "SELECT * FROM appointment WHERE patientID LIKE ? OR patientName LIKE ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, "%" + searchText + "%");
        pst.setString(2, "%" + searchText + "%");
        ResultSet rs = pst.executeQuery();

        // Clear the table before adding new rows
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("appointmentID"),
                rs.getString("patientID"),
                rs.getString("patientName"),
                rs.getString("doctorName"),
                rs.getDate("appointmentDate"),   // DATE type
                rs.getString("appointmentTime"),
                rs.getString("purpose"),
                rs.getString("status"),
                rs.getTimestamp("created_at") 
            });
        }

        con.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error while searching: " + e.getMessage());
    }
    }//GEN-LAST:event_btnSearchActionPerformed
    /** Closes the form when "Close" button is clicked. */
    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
         setVisible(false);
    }//GEN-LAST:event_jButton6ActionPerformed
   


    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(appointmentpage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(appointmentpage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(appointmentpage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(appointmentpage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new appointmentpage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbStatus;
    private de.wannawork.jcalendar.JCalendarComboBox dateChooser;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField txtDoctorName;
    private javax.swing.JTextField txtPatientID;
    private javax.swing.JTextField txtPatientName;
    private javax.swing.JTextField txtPurpose;
    private javax.swing.JTextField txtTime;
    // End of variables declaration//GEN-END:variables
}
