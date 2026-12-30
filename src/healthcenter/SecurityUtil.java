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
import java.awt.Component;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.print.PrinterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JCheckBox;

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

        final char defaultEcho = txtCurrent.getEchoChar();
        JCheckBox chkShowPass = new JCheckBox("Show Password");
        chkShowPass.addActionListener(e -> {
            char echo = chkShowPass.isSelected() ? (char) 0 : defaultEcho;
            txtCurrent.setEchoChar(echo);
            txtNew.setEchoChar(echo);
            txtConfirm.setEchoChar(echo);
        });

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Current Password:"));
        panel.add(txtCurrent);
        panel.add(new JLabel("New Password (min 6 chars):"));
        panel.add(txtNew);
        panel.add(new JLabel("Confirm New Password:"));
        panel.add(txtConfirm);
        panel.add(new JLabel(""));
        panel.add(chkShowPass);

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

    // =========================================================================
    // PHASE 2: OFFLINE ADMIN RECOVERY CODE HELPERS (FORMAT: XXXX-XXXX-XXXX)
    // =========================================================================

    private static final String RECOVERY_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    /** Generates a 12-character one-time recovery code (XXXX-XXXX-XXXX), excluding 0/O/1/I/L. */
    public static String generateRecoveryCode() {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(14);
        for (int i = 0; i < 12; i++) {
            if (i == 4 || i == 8) {
                sb.append('-');
            }
            sb.append(RECOVERY_ALPHABET.charAt(rnd.nextInt(RECOVERY_ALPHABET.length())));
        }
        return sb.toString();
    }

    /** Normalizes user input (uppercase, strips spaces/dashes) so typing with or without dashes works. */
    public static String normalizeRecoveryCode(String rawCode) {
        if (rawCode == null) return "";
        return rawCode.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    public static String hashRecoveryCode(String plainCode) {
        return hashPassword(normalizeRecoveryCode(plainCode));
    }

    public static boolean verifyRecoveryCode(String inputCode, String storedHash) {
        String clean = normalizeRecoveryCode(inputCode);
        if (clean.length() != 12 || !isHashed(storedHash)) {
            return false;
        }
        return verifyPassword(clean, storedHash);
    }

    /** Displays a newly generated one-time recovery code ONCE with Print and Copy buttons. */
    public static void showRecoveryCodeOnceDialog(Component parent, String username, String plainCode) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String sheet =
                "==================================================\n" +
                "      BARANGAY LABRADOR HEALTH CENTER (ORMOC)     \n" +
                "        ADMIN ONE-TIME PASSWORD RECOVERY CODE     \n" +
                "==================================================\n\n" +
                "Admin Username : " + username + "\n" +
                "Issued On      : " + timestamp + "\n\n" +
                "RECOVERY CODE  :  " + plainCode + "\n\n" +
                "--------------------------------------------------\n" +
                "SECURITY INSTRUCTIONS:\n" +
                "1. This code is shown ONLY ONCE and is NEVER\n" +
                "   stored in plain text in the database.\n" +
                "2. Print and keep it in a sealed envelope with\n" +
                "   the Barangay Health Officer or Captain.\n" +
                "3. After one successful recovery, this code stops\n" +
                "   working and a new code will be issued.\n" +
                "==================================================";

        JTextArea area = new JTextArea(sheet, 16, 52);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.BOLD, 12));
        area.setCaretPosition(0);

        Object[] options = {"Print Recovery Sheet", "Copy Code", "I Have Saved It"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(parent,
                    new JScrollPane(area),
                    "One-Time Admin Recovery Code — Save Now",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, options, options[0]);
            if (choice == 0) {
                try {
                    area.print();
                } catch (PrinterException ex) {
                    JOptionPane.showMessageDialog(parent, "Print Error: " + ex.getMessage(),
                            "Print Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (choice == 1) {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(plainCode), null);
                JOptionPane.showMessageDialog(parent,
                        "Recovery code copied to clipboard!\nPaste or print it somewhere safe, then close this window.",
                        "Copied", JOptionPane.INFORMATION_MESSAGE);
            } else {
                break;
            }
        }
    }
}