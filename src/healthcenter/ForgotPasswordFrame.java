package healthcenter;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class ForgotPasswordFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ForgotPasswordFrame.class.getName());

    private static ForgotPasswordFrame activeInstance = null;
    private static int failedAttempts = 0;
    private static long lockoutUntilMillis = 0;

    /** Single-window rule: brings existing recovery window to front if already open. */
    public static void openWindow(String prefillUsername) {
        if (activeInstance != null && activeInstance.isDisplayable()) {
            if (prefillUsername != null && !prefillUsername.trim().isEmpty()) {
                activeInstance.txtUsername.setText(prefillUsername.trim());
            }
            activeInstance.setExtendedState(JFrame.NORMAL);
            activeInstance.toFront();
            activeInstance.requestFocus();
            return;
        }
        activeInstance = new ForgotPasswordFrame(prefillUsername);
        activeInstance.setVisible(true);
    }

    public ForgotPasswordFrame() {
        this("");
    }

    public ForgotPasswordFrame(String prefillUsername) {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Admin Password Recovery - Barangay Labrador Health Center");
        setSize(480, 540);
        setResizable(false);
        setLocationRelativeTo(null);

        if (prefillUsername != null && !prefillUsername.trim().isEmpty()) {
            txtUsername.setText(prefillUsername.trim());
        }
        wireEvents();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlMainBg = new javax.swing.JPanel();
        pnlCard = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtRecoveryCode = new javax.swing.JTextField();
        txtNewPass = new javax.swing.JPasswordField();
        txtConfirmPass = new javax.swing.JPasswordField();
        btnResetPass = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        chkShowPass = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Admin Password Recovery - Barangay Labrador Health Center");
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(15, 52, 96));
        pnlHeader.setForeground(new java.awt.Color(173, 216, 255));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("ADMIN PASSWORD RECOVERY");

        lblSub.setForeground(new java.awt.Color(173, 216, 255));
        lblSub.setText("Offline recovery for Admin accounts using a one-time code");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSub, javax.swing.GroupLayout.PREFERRED_SIZE, 367, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pnlMainBg.setBackground(new java.awt.Color(244, 246, 249));

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 225, 232)));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(30, 35, 45));
        jLabel1.setText("Admin Username:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(30, 35, 45));
        jLabel2.setText("One-Time Recovery Code (XXXX-XXXX-XXXX):");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(30, 35, 45));
        jLabel3.setText("New Password (min 6 chars):");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(30, 35, 45));
        jLabel4.setText("Confirm New Password:");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtUsername.setForeground(new java.awt.Color(30, 35, 45));

        txtRecoveryCode.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtRecoveryCode.setForeground(new java.awt.Color(30, 35, 45));

        txtConfirmPass.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtConfirmPass.setForeground(new java.awt.Color(30, 35, 45));

        btnResetPass.setBackground(new java.awt.Color(34, 139, 87));
        btnResetPass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnResetPass.setForeground(new java.awt.Color(255, 255, 255));
        btnResetPass.setText("RESET PASSWORD");

        btnCancel.setBackground(new java.awt.Color(95, 108, 123));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("CANCEL");

        chkShowPass.setText("Show Password");

        javax.swing.GroupLayout pnlCardLayout = new javax.swing.GroupLayout(pnlCard);
        pnlCard.setLayout(pnlCardLayout);
        pnlCardLayout.setHorizontalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chkShowPass)
                    .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                        .addComponent(txtUsername)
                        .addComponent(txtRecoveryCode)
                        .addComponent(txtNewPass)
                        .addComponent(txtConfirmPass))
                    .addGroup(pnlCardLayout.createSequentialGroup()
                        .addComponent(btnResetPass, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        pnlCardLayout.setVerticalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRecoveryCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNewPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtConfirmPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(chkShowPass, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnResetPass, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlMainBgLayout = new javax.swing.GroupLayout(pnlMainBg);
        pnlMainBg.setLayout(pnlMainBgLayout);
        pnlMainBgLayout.setHorizontalGroup(
            pnlMainBgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainBgLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );
        pnlMainBgLayout.setVerticalGroup(
            pnlMainBgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMainBgLayout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(59, 59, 59))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlMainBg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlMainBg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    
    private void wireEvents() {
        final char defaultEcho = txtNewPass.getEchoChar();
        chkShowPass.addActionListener(e -> {
            char echo = chkShowPass.isSelected() ? (char) 0 : defaultEcho;
            txtNewPass.setEchoChar(echo);
            txtConfirmPass.setEchoChar(echo);
        });

        txtConfirmPass.addActionListener(e -> performPasswordRecovery());
        btnResetPass.addActionListener(e -> performPasswordRecovery());
        btnCancel.addActionListener(e -> dispose());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (activeInstance == ForgotPasswordFrame.this) {
                    activeInstance = null;
                }
            }
        });
    }

    private void performPasswordRecovery() {
        long now = System.currentTimeMillis();
        if (now < lockoutUntilMillis) {
            long secsLeft = (lockoutUntilMillis - now + 999) / 1000;
            JOptionPane.showMessageDialog(this,
                    "Too many failed recovery attempts.\nPlease wait " + secsLeft + " second(s) and try again.",
                    "Recovery Temporarily Locked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = txtUsername.getText().trim();
        String codeInput = txtRecoveryCode.getText().trim();
        String newPass = new String(txtNewPass.getPassword());
        String confirmPass = new String(txtConfirmPass.getPassword());

        if (username.isEmpty() || codeInput.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Username, Recovery Code, and New Password.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "New password must be at least 6 characters long.",
                    "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this,
                    "New password and confirmation do not match.",
                    "Password Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectSql = "SELECT id, role, recovery_code_hash FROM staff_users WHERE username = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    registerFailedAttempt(username, "UNKNOWN", "Unknown username in recovery attempt");
                    return;
                }

                int staffId = rs.getInt("id");
                String role = rs.getString("role");
                String storedCodeHash = rs.getString("recovery_code_hash");

                if (!"ADMIN".equalsIgnoreCase(role)) {
                    JOptionPane.showMessageDialog(this,
                            "Account '" + username + "' has role [" + role + "].\n\n"
                            + "Only ADMIN accounts use recovery codes.\n"
                            + "Please ask your Health Center Admin to reset your password under:\n"
                            + "Admin & Audit -> Manage Staff Accounts & Roles -> Reset Password.",
                            "Ask an Admin to Reset", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                if (storedCodeHash == null || storedCodeHash.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "This Admin account does not have a recovery code set yet.\n\n"
                            + "Options:\n"
                            + "1. Ask another Admin to reset your password in Staff Accounts.\n"
                            + "2. If all Admins are locked out, contact the system maintainer for database recovery.",
                            "No Recovery Code Set", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!SecurityUtil.verifyRecoveryCode(codeInput, storedCodeHash)) {
                    registerFailedAttempt(username, role, "Invalid recovery code entered");
                    return;
                }

                String nextPlainCode = SecurityUtil.generateRecoveryCode();
                String nextCodeHash = SecurityUtil.hashRecoveryCode(nextPlainCode);
                String newPassHash = SecurityUtil.hashPassword(newPass);

                String updateSql = "UPDATE staff_users "
                        + "SET password = ?, recovery_code_hash = ?, recovery_code_set_at = NOW() "
                        + "WHERE id = ?";
                try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                    upd.setString(1, newPassHash);
                    upd.setString(2, nextCodeHash);
                    upd.setInt(3, staffId);
                    upd.executeUpdate();
                }

                failedAttempts = 0;
                SecurityUtil.logAudit(username, role, "PASSWORD_RECOVERY_SUCCESS", "",
                        "Admin password reset via one-time recovery code");
                SecurityUtil.logAudit(username, role, "RECOVERY_CODE_CREATED", "",
                        "Issued new one-time recovery code after password recovery");

                JOptionPane.showMessageDialog(this,
                        "Password for '" + username + "' has been reset!\n\n"
                        + "Your old recovery code is now deactivated.\n"
                        + "Click OK to view and save your NEW one-time recovery code.",
                        "Password Recovery Successful", JOptionPane.INFORMATION_MESSAGE);

                SecurityUtil.showRecoveryCodeOnceDialog(this, username, nextPlainCode);
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registerFailedAttempt(String username, String role, String reason) {
        failedAttempts++;
        SecurityUtil.logAudit(username, role, "PASSWORD_RECOVERY_FAILED", "",
                reason + " (Attempt #" + failedAttempts + ")");

        if (failedAttempts >= 5) {
            lockoutUntilMillis = System.currentTimeMillis() + 30_000L;
            failedAttempts = 0;
            JOptionPane.showMessageDialog(this,
                    "5 failed recovery attempts reached. Locked for 30 seconds.",
                    "Recovery Locked", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid Username or Recovery Code.\nAttempt " + failedAttempts + " of 5.",
                    "Recovery Failed", JOptionPane.ERROR_MESSAGE);
        }
        txtRecoveryCode.setText("");
        txtRecoveryCode.requestFocus();
    }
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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ForgotPasswordFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnResetPass;
    private javax.swing.JCheckBox chkShowPass;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMainBg;
    private javax.swing.JPasswordField txtConfirmPass;
    private javax.swing.JPasswordField txtNewPass;
    private javax.swing.JTextField txtRecoveryCode;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
