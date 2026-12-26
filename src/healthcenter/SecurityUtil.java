package healthcenter;

import java.awt.Frame;
import java.awt.GridLayout;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

public class SecurityUtil {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final String PREFIX = "pbkdf2$";

    public static String hashPassword(String plainPassword) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);
            return PREFIX
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed: " + e.getMessage(), e);
        }
    }

    public static boolean isHashed(String storedPassword) {
        return storedPassword != null && storedPassword.startsWith(PREFIX);
    }

    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }
        if (isHashed(storedPassword)) {
            String[] parts = storedPassword.split("\\$");
            if (parts.length != 3) {
                return false;
            }
            try {
                byte[] salt = Base64.getDecoder().decode(parts[1]);
                byte[] expectedHash = Base64.getDecoder().decode(parts[2]);
                byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt);
                return MessageDigest.isEqual(expectedHash, actualHash);
            } catch (Exception e) {
                return false;
            }
        }
        // Fallback for any legacy plain-text record before migration
        return storedPassword.equals(plainPassword);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return skf.generateSecret(spec).getEncoded();
    }

    public static void logAudit(String username, String role, String action,
            String targetOscaId, String details) {
        String sql = "INSERT INTO audit_logs (username, role, action, target_osca_id, details) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, (username == null || username.isEmpty()) ? "system" : username);
            pstmt.setString(2, (role == null || role.isEmpty()) ? "SYSTEM" : role);
            pstmt.setString(3, action);
            pstmt.setString(4, (targetOscaId == null) ? "" : targetOscaId);
            String safeDetails = (details == null) ? "" : details;
            if (safeDetails.length() > 250) {
                safeDetails = safeDetails.substring(0, 250);
            }
            pstmt.setString(5, safeDetails);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Audit log warning: " + e.getMessage());
        }
    }

    public static void showChangePasswordDialog(Frame parent, String username, String role) {
        JPasswordField txtCurrent = new JPasswordField(18);
        JPasswordField txtNew = new JPasswordField(18);
        JPasswordField txtConfirm = new JPasswordField(18);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Current Password:"));
        panel.add(txtCurrent);
        panel.add(new JLabel("New Password (min 6 chars):"));
        panel.add(txtNew);
        panel.add(new JLabel("Confirm New Password:"));
        panel.add(txtConfirm);

        int res = JOptionPane.showConfirmDialog(parent, panel,
                "Change Password (" + username + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String currentPass = new String(txtCurrent.getPassword());
        String newPass = new String(txtNew.getPassword());
        String confirmPass = new String(txtConfirm.getPassword());

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(parent,
                    "New password must be at least 6 characters long.",
                    "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(parent,
                    "New password and confirmation do not match.",
                    "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement checkStmt = conn.prepareStatement(
                     "SELECT password FROM staff_users WHERE username = ?")) {
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next() || !verifyPassword(currentPass, rs.getString("password"))) {
                    JOptionPane.showMessageDialog(parent,
                            "Current password is incorrect.",
                            "Verification Failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            try (PreparedStatement updStmt = conn.prepareStatement(
                    "UPDATE staff_users SET password = ? WHERE username = ?")) {
                updStmt.setString(1, hashPassword(newPass));
                updStmt.setString(2, username);
                updStmt.executeUpdate();
            }

            logAudit(username, role, "CHANGE_PASSWORD", "", "User updated their own password");
            JOptionPane.showMessageDialog(parent,
                    "Password changed successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent,
                    "Error updating password: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}