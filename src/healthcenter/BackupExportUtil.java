package healthcenter;

import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class BackupExportUtil {

    public static void exportSeniorsToCSV(Component parent, String username, String role) {
        
        if (!"ADMIN".equalsIgnoreCase(role) && !"NURSE".equalsIgnoreCase(role)) {
            JOptionPane.showMessageDialog(parent, "Nurse or Admin role required.",
                    "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String[] scopeOptions = {
            "All Puroks",
            "Purok 1", "Purok 2", "Purok 3", "Purok 4",
            "Purok 5", "Purok 6", "Purok 7"
        };
        String scope = (String) JOptionPane.showInputDialog(parent,
                "Choose which Purok to export to Excel (.csv):",
                "Export Senior Citizens to CSV",
                JOptionPane.QUESTION_MESSAGE, null, scopeOptions, scopeOptions[0]);
        if (scope == null) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Excel CSV File");
        String safeScope = scope.replace(" ", "_");
        chooser.setSelectedFile(new File("BrgyLabrador_" + safeScope + "_" + LocalDate.now() + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        boolean all = "All Puroks".equals(scope);
        String ageExpr = "TIMESTAMPDIFF(YEAR, STR_TO_DATE(birth_date,'%Y-%m-%d'), CURDATE()) AS age";
        String sql = all
                ? "SELECT id, osca_id, full_name, birth_date, " + ageExpr + ", address_zone, contact_number, "
                  + "maintenance_meds, next_prescription_date FROM senior_citizens "
                  + "WHERE is_archived = 0 ORDER BY address_zone ASC, full_name ASC"
                : "SELECT id, osca_id, full_name, birth_date, " + ageExpr + ", address_zone, contact_number, "
                  + "maintenance_meds, next_prescription_date FROM senior_citizens "
                  + "WHERE is_archived = 0 AND address_zone = ? ORDER BY full_name ASC";

        int count = 0;
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            if (!all) {
                pstmt.setString(1, scope);
            }

            // UTF-8 BOM so Microsoft Excel opens special characters cleanly
            writer.write('\uFEFF');
            writer.write("ID,OSCA ID,Full Name,Birth Date,Age,Purok,Contact Number,Maintenance Medicines,Next Prescription Date");
            writer.newLine();

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    writer.write(String.join(",",
                            csvEscape(rs.getString("id")),
                            csvEscape(rs.getString("osca_id")),
                            csvEscape(rs.getString("full_name")),
                            csvEscape(rs.getString("birth_date")),
                            csvEscape(rs.getString("age")),
                            csvEscape(rs.getString("address_zone")),
                            csvEscape(rs.getString("contact_number")),
                            csvEscape(rs.getString("maintenance_meds")),
                            csvEscape(rs.getString("next_prescription_date"))
                    ));
                    writer.newLine();
                    count++;
                }
            }

            SecurityUtil.logAudit(username, role, "EXPORT_CSV", "",
                    "Exported " + count + " records (" + scope + ") to " + file.getName());
            JOptionPane.showMessageDialog(parent,
                    "Export complete!\n\nRecords exported: " + count + "\nSaved to: " + file.getAbsolutePath(),
                    "CSV Export Successful", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "Export Error: " + e.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void backupDatabaseToSQL(Component parent, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role) && !"NURSE".equalsIgnoreCase(role)) {
            JOptionPane.showMessageDialog(parent, "Nurse or Admin role required.",
                    "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Full Database Backup (.sql)");
        chooser.setSelectedFile(new File("BrgyLabrador_DB_Backup_" + LocalDate.now() + ".sql"));
        chooser.setFileFilter(new FileNameExtensionFilter("SQL Backup File (*.sql)", "sql"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".sql")) {
            file = new File(file.getAbsolutePath() + ".sql");
        }

        String[] tables = {
        "senior_citizens", "medicines", "senior_medications",
        "pickup_history", "medicine_dispense_log",
        "staff_users", "audit_logs", "doctor_schedule"
        };
        int totalRows = 0;

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writer.write("-- Barangay Labrador Health Center Database Backup\n");
            writer.write("-- Generated: " + LocalDateTime.now() + " by " + username + " (" + role + ")\n");
            writer.write("CREATE DATABASE IF NOT EXISTS barangay_healthcenter;\n");
            writer.write("USE barangay_healthcenter;\n\n");
            writer.write("SET FOREIGN_KEY_CHECKS=0;\n\n");

            for (String table : tables) {
                writer.write("-- --------------------------------------------------\n");
                writer.write("-- Table: " + table + "\n");
                writer.write("-- --------------------------------------------------\n");

                try (ResultSet rsCreate = stmt.executeQuery("SHOW CREATE TABLE " + table)) {
                    if (rsCreate.next()) {
                        String ddl = rsCreate.getString(2).replaceFirst(
                                "(?i)^CREATE TABLE ", "CREATE TABLE IF NOT EXISTS ");
                        writer.write(ddl + ";\n\n");
                    }
                }

                try (ResultSet rs = stmt.executeQuery("SELECT * FROM " + table)) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();

                    StringBuilder colList = new StringBuilder();
                    for (int i = 1; i <= colCount; i++) {
                        if (i > 1) colList.append(", ");
                        colList.append("`").append(meta.getColumnName(i)).append("`");
                    }

                    while (rs.next()) {
                        StringBuilder values = new StringBuilder();
                        for (int i = 1; i <= colCount; i++) {
                            if (i > 1) values.append(", ");
                            Object obj = rs.getObject(i);
                            if (obj == null) {
                                values.append("NULL");
                            } else if (obj instanceof Boolean) {
                                values.append(((Boolean) obj) ? "1" : "0");
                            } else if (obj instanceof Number) {
                                values.append(obj.toString());
                            } else {
                                values.append(sqlEscape(rs.getString(i)));
                            }
                        }
                        writer.write("REPLACE INTO `" + table + "` (" + colList + ") VALUES (" + values + ");\n");
                        totalRows++;
                    }
                }
                writer.write("\n");
            }
            writer.write("SET FOREIGN_KEY_CHECKS=1;\n");
                
            SecurityUtil.logAudit(username, role, "BACKUP_DB", "",
                    "Backed up " + totalRows + " total rows to " + file.getName());
            JOptionPane.showMessageDialog(parent,
                    "Full database backup saved!\n\nTotal rows backed up: " + totalRows
                    + "\nFile: " + file.getAbsolutePath()
                    + "\n\nTip: Copy this .sql file to a USB drive or cloud storage.\n"
                    + "To restore, import it in phpMyAdmin → Import.",
                    "Backup Successful", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "Backup Error: " + e.getMessage(),
                    "Backup Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void copySmsReminder(Component parent, String oscaId, String fullName,
            String contact, String meds, String rxDate, String status,
            String username, String role) {
        String medText = (meds == null || meds.trim().isEmpty()) ? "your maintenance medicine" : meds.trim();
        Object[] nextVisit = DoctorScheduleDAO.getNextVisit();
        String visitNote = "";
        if (nextVisit != null) {
            LocalDate vDate = (LocalDate) nextVisit[0];
            LocalTime vTime = (LocalTime) nextVisit[1];
            String vDoc = (String) nextVisit[2];
            String vDateStr = vDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH));
            String vTimeStr = vTime.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
            visitNote = " Next doctor visit: " + vDateStr + " at " + vTimeStr + " (" + vDoc + ").";
        }

        String msg;
        if (status != null && status.startsWith("OVERDUE")) {
            msg = "Maayong adlaw! From Barangay Labrador Health Center (Ormoc City): "
                + "Reminder for " + fullName + " (" + oscaId + ") - your scheduled prescription pickup for "
                + medText + " was on " + rxDate + " (" + status + ")." + visitNote
                + " Please visit the Health Center with your OSCA ID & Senior Booklet, or reply to reschedule."
                + " If you missed a dose, do NOT double up; ask our doctor/nurse first.";
        } else {
            msg = "Maayong adlaw! From Barangay Labrador Health Center (Ormoc City): "
                + "Reminder for " + fullName + " (" + oscaId + ") - your maintenance medicine ("
                + medText + ") prescription pickup is scheduled on " + rxDate + " (" + status + ")."
                + visitNote + " Please bring your OSCA ID and Senior Booklet.";
        }

        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(msg), null);
        SecurityUtil.logAudit(username, role, "COPY_SMS", oscaId,
                "Copied SMS reminder for " + fullName + " (" + contact + ")");

        String preview = "Send to Contact No.: " + contact + "\n\nMessage Preview:\n" + msg;
        JTextArea area = new JTextArea(preview, 9, 44);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setCaretPosition(0);
        area.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));

        JOptionPane.showMessageDialog(parent, new JScrollPane(area),
                "SMS Ready to Paste (copied to clipboard)", JOptionPane.INFORMATION_MESSAGE);
    }
        
    
    public static void copyDoctorVisitAnnouncement(Component parent, String doctorName,
            LocalDate visitDate, LocalTime startTime, LocalTime endTime,
            String username, String role) {

        if (visitDate == null || startTime == null) {
            JOptionPane.showMessageDialog(parent,
                    "Please select a valid scheduled doctor visit first.",
                    "No Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String safeDoc = (doctorName == null || doctorName.trim().isEmpty())
                ? "our Health Center Doctor" : doctorName.trim();

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH);
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

        LocalDate today = LocalDate.now();
        String whenText;
        if (visitDate.equals(today)) {
            whenText = "TODAY (" + visitDate.format(dateFmt) + ")";
        } else if (visitDate.equals(today.plusDays(1))) {
            whenText = "TOMORROW (" + visitDate.format(dateFmt) + ")";
        } else {
            whenText = "on " + visitDate.format(dateFmt);
        }

        String timeText = (endTime != null)
                ? "from " + startTime.format(timeFmt) + " to " + endTime.format(timeFmt)
                : "starting at " + startTime.format(timeFmt);

        String message = "Maayong adlaw! Pahibalo gikan sa Barangay Labrador Health Center (Ormoc City): "
                + safeDoc + " will be at the Health Center " + whenText + " " + timeText + ". "
                + "Registered senior citizens needing a check-up or prescription may visit with their "
                + "OSCA ID and Senior Booklet. Daghang salamat!";

        List<String> validNumbers = new ArrayList<>();
        String sql = "SELECT contact_number FROM senior_citizens "
                   + "WHERE is_archived = 0 AND contact_number IS NOT NULL "
                   + "AND TRIM(contact_number) != '' ORDER BY full_name ASC";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String num = rs.getString("contact_number").trim();
                if (num.matches("^09\\d{9}$") && !validNumbers.contains(num)) {
                    validNumbers.add(num);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "Could not load senior contact numbers: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String numberList = String.join(", ", validNumbers);
        String preview = "VALID UNIQUE RECIPIENTS: " + validNumbers.size() + " senior contact(s)\n"
                + (validNumbers.isEmpty() ? "(No valid 09XXXXXXXXX numbers found)\n" : numberList + "\n")
                + "\nMESSAGE PREVIEW:\n" + message;

        JTextArea area = new JTextArea(preview, 10, 48);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);

        Object[] options = {"Copy Message", "Copy Numbers", "Copy Both", "Close"};
        int choice = JOptionPane.showOptionDialog(parent,
                new JScrollPane(area),
                "Doctor Visit Announcement Ready",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(message), null);
            SecurityUtil.logAudit(username, role, "COPY_DOC_ANNOUNCEMENT", "",
                    "Copied doctor visit message for " + safeDoc + " (" + visitDate + ")");
            JOptionPane.showMessageDialog(parent, "Announcement message copied! Paste it into your SMS app or GC.");
        } else if (choice == 1) {
            if (validNumbers.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "No valid 09XXXXXXXXX numbers to copy.");
                return;
            }
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(numberList), null);
            SecurityUtil.logAudit(username, role, "COPY_DOC_RECIPIENTS", "",
                    "Copied " + validNumbers.size() + " recipient numbers for " + safeDoc + " (" + visitDate + ")");
            JOptionPane.showMessageDialog(parent, "Copied " + validNumbers.size() + " unique mobile numbers!");
        } else if (choice == 2) {
            String combined = message + "\n\nRecipients (" + validNumbers.size() + "):\n"
                    + (validNumbers.isEmpty() ? "None" : numberList);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(combined), null);
            SecurityUtil.logAudit(username, role, "COPY_DOC_ANNOUNCEMENT", "",
                    "Copied message + " + validNumbers.size() + " numbers for " + safeDoc + " (" + visitDate + ")");
            JOptionPane.showMessageDialog(parent, "Message and recipient list copied!");
        }
    }

        public static void copySummaryReport(Component parent, String reportText,
            String username, String role) {
        if (reportText == null || reportText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "No summary report content available to copy.",
                    "Nothing to Copy", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(reportText), null);
        SecurityUtil.logAudit(username, role, "COPY_REPORT", "",
                "Copied health center summary report to clipboard");
        JOptionPane.showMessageDialog(parent,
                "Summary report copied to clipboard!\nYou can now paste it into Word, Notepad, or Email.",
                "Report Copied", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void exportSummaryReportToFile(Component parent, String reportText,
            String username, String role) {
        if (reportText == null || reportText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "No summary report content available to export.",
                    "Nothing to Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Summary Report (.txt)");
        chooser.setSelectedFile(new File("BrgyLabrador_SummaryReport_" + LocalDate.now() + ".txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text Report (*.txt)", "txt"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getAbsolutePath() + ".txt");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF'); // UTF-8 BOM so bullets/dashes display cleanly in Windows Notepad
            writer.write(reportText.replace("\n", System.lineSeparator()));

            SecurityUtil.logAudit(username, role, "EXPORT_REPORT", "",
                    "Exported summary report to " + file.getName());
            JOptionPane.showMessageDialog(parent,
                    "Summary report exported successfully!\n\nSaved to: " + file.getAbsolutePath(),
                    "Report Exported", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent,
                    "Export Error: " + e.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csvEscape(String val) {
        if (val == null) {
            return "\"\"";
        }
        
        String escaped = val.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private static String sqlEscape(String val) {
        String escaped = val
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
        return "'" + escaped + "'";
    }
}