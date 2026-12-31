/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package healthcenter;

import java.awt.CardLayout;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.print.PrinterException;
import java.sql.Statement;
import java.time.temporal.ChronoUnit;
import javax.swing.JTable;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.YearMonth;
import javax.swing.DefaultComboBoxModel;
import java.awt.Component;
import java.awt.Font;
import java.util.Comparator;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.Cursor;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.util.HashMap;
import java.util.Map;
import java.text.MessageFormat;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 *
 * @author USER
 */
public class MainDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainDashboard.class.getName());

    /**
     * Creates new form MainDashboard
     */
    private int selectedSeniorId = -1;
    private static final int PAGE_SIZE = 25;
    private int currentPage = 1;
    private int totalPages = 1;
    private int latestLoadRequestId = 0;
    private Timer searchDebounceTimer;
    private final List<Object[]> allNoticeRows = new ArrayList<>();
    private final Map<String, String> noticeContactMap = new HashMap<>();
    private final Map<String, Integer> noticeSeniorIdMap = new HashMap<>();
    private boolean printingMasterList = false;
    private int overdueNoticeCount = 0;
    private int dueTodayNoticeCount = 0;
    private int upcomingNoticeCount = 0;
    private String cachedNextDoctorVisit = "Not yet scheduled";
    private final String currentUsername;
    private final String currentFullName;
    private final String currentRole;

    public MainDashboard() {
        this("admin", "Health Center Admin", "ADMIN");
    }

    public MainDashboard(String username, String fullName, String role) {
        this.currentUsername = username;
        this.currentFullName = fullName;
        this.currentRole = (role == null) ? "BHW" : role.toUpperCase();

        initComponents();
        DatabaseConnection.initializeDatabase();
        initImprovedFormControls();
        initTopMenuActions();
        applyRolePermissions();

        setSize(1280, 840);
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        showCard("cardRecords");
        loadSeniorsData("");
    }
    
    private void initTopMenuActions() {
        miExportCsv.addActionListener(e -> BackupExportUtil.exportSeniorsToCSV(this, currentUsername, currentRole));
        miBackupSql.addActionListener(e -> BackupExportUtil.backupDatabaseToSQL(this, currentUsername, currentRole));
        miChangePass.addActionListener(e -> SecurityUtil.showChangePasswordDialog(this, currentUsername, currentRole));
        miLogout.addActionListener(e -> {
            SecurityUtil.logAudit(currentUsername, currentRole, "LOGOUT", "", "User logged out");
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w != this && w.isDisplayable()) {
                    w.dispose();
                }
            }
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        miViewHistory.addActionListener(e -> openSelectedSeniorHistory());
        miCopySms.addActionListener(e -> copySelectedNoticeSms());

        Runnable refreshAll = () -> {
            loadSeniorsData(txtSearch.getText().trim());
            loadNoticesData();
            generateReportSummary();
        };

        miAudit.addActionListener(e -> new AdminToolsFrame(currentUsername, currentRole, 0, refreshAll).setVisible(true));
        miStaff.addActionListener(e -> new AdminToolsFrame(currentUsername, currentRole, 1, refreshAll).setVisible(true));
        miArchived.addActionListener(e -> new AdminToolsFrame(currentUsername, currentRole, 2, refreshAll).setVisible(true));
        JMenuItem miDoctorSchedule = new JMenuItem("Doctor Schedule...");
        miDoctorSchedule.addActionListener(e ->
             new DoctorScheduleFrame(currentUsername, currentRole, refreshAll).setVisible(true));
        menuPatient.addSeparator();
        menuPatient.add(miDoctorSchedule);
        
        miExportCsv.setEnabled(isNurseOrAdmin());
        miBackupSql.setEnabled(isNurseOrAdmin());
        menuAdmin.setEnabled(isAdmin());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnNotices = new javax.swing.JButton();
        btnRecords = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        mainCardPanel = new javax.swing.JPanel();
        cardRecords = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        txtOscaId = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtContact = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtMeds = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtNextDate = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        cbBirthMonth = new javax.swing.JComboBox<>();
        cbBirthDay = new javax.swing.JComboBox<>();
        cbBirthYear = new javax.swing.JComboBox<>();
        cbZone = new javax.swing.JComboBox<>();
        btnPickRxDate = new javax.swing.JButton();
        btnRx7 = new javax.swing.JButton();
        btnRx15 = new javax.swing.JButton();
        btnRx30 = new javax.swing.JButton();
        btnRxClear = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSeniors = new javax.swing.JTable();
        cbFilterPurok = new javax.swing.JComboBox<>();
        btnPrevPage = new javax.swing.JButton();
        lblPageInfo = new javax.swing.JLabel();
        btnNextPage = new javax.swing.JButton();
        cardNotices = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        noticesListCard = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblNotices = new javax.swing.JTable();
        slipPreviewCard = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtSlipPreview = new javax.swing.JTextArea();
        btnPrintSlip = new javax.swing.JButton();
        btnMarkPickedUp = new javax.swing.JButton();
        btnRescheduleRx = new javax.swing.JButton();
        cbNoticeFilter = new javax.swing.JComboBox<>();
        lblNextDoctorVisit = new javax.swing.JLabel();
        cardReports = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        lblStatTotal = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        lblStatMeds = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        lblStatDueSoon = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtReportSummary = new javax.swing.JTextArea();
        btnPrintSummary = new javax.swing.JButton();
        btnPrintMaster = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuFile = new javax.swing.JMenu();
        miExportCsv = new javax.swing.JMenuItem();
        miBackupSql = new javax.swing.JMenuItem();
        miChangePass = new javax.swing.JMenuItem();
        miLogout = new javax.swing.JMenuItem();
        menuPatient = new javax.swing.JMenu();
        miViewHistory = new javax.swing.JMenuItem();
        miCopySms = new javax.swing.JMenuItem();
        menuAdmin = new javax.swing.JMenu();
        miAudit = new javax.swing.JMenuItem();
        miStaff = new javax.swing.JMenuItem();
        miArchived = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(15, 52, 96));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("BARANGAY LABRADOR");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(173, 216, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("HEALTH CENTER");

        jLabel3.setForeground(new java.awt.Color(215, 228, 242));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Senior Citizens System");

        btnNotices.setBackground(new java.awt.Color(26, 82, 148));
        btnNotices.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNotices.setForeground(new java.awt.Color(255, 255, 255));
        btnNotices.setText("NOTICES");
        btnNotices.addActionListener(this::btnNoticesActionPerformed);

        btnRecords.setBackground(new java.awt.Color(26, 82, 148));
        btnRecords.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRecords.setForeground(new java.awt.Color(255, 255, 255));
        btnRecords.setText("SENIOR RECORDS");
        btnRecords.addActionListener(this::btnRecordsActionPerformed);

        btnReports.setBackground(new java.awt.Color(26, 82, 148));
        btnReports.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReports.setForeground(new java.awt.Color(255, 255, 255));
        btnReports.setText("REPORTS");
        btnReports.addActionListener(this::btnReportsActionPerformed);

        btnExit.setBackground(new java.awt.Color(180, 43, 43));
        btnExit.setForeground(new java.awt.Color(255, 255, 255));
        btnExit.setText("EXIT SYSTEM");
        btnExit.addActionListener(this::btnExitActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnNotices, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(113, 113, 113)
                .addComponent(btnNotices, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnExit, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(90, 90, 90))
        );

        mainCardPanel.setBackground(new java.awt.Color(244, 246, 249));
        mainCardPanel.setLayout(new java.awt.CardLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(15, 52, 96));
        jLabel4.setText("SENIOR CITIZENS RECORDS MANAGEMENT");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel5.setText("Search (Name / OSCA ID):");

        txtSearch.addActionListener(this::txtSearchActionPerformed);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(30, 35, 45));
        jLabel6.setText("OSCA ID:");

        txtOscaId.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOscaId.addActionListener(this::txtOscaIdActionPerformed);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(30, 35, 45));
        jLabel7.setText("Full Name:");

        txtFullName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtFullName.addActionListener(this::txtFullNameActionPerformed);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(30, 35, 45));
        jLabel8.setText("Birth Date:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(34, 139, 87));
        jLabel9.setText("Calculated Age: -- (Must be 60+)");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(30, 35, 45));
        jLabel10.setText("Purok (Brgy. Labrador):");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(30, 35, 45));
        jLabel11.setText("Contact Number:");

        txtContact.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtContact.addActionListener(this::txtContactActionPerformed);

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(30, 35, 45));
        jLabel12.setText("Maintenance Medicines:");

        txtMeds.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMeds.addActionListener(this::txtMedsActionPerformed);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(30, 35, 45));
        jLabel13.setText("Next Prescription Date:");

        txtNextDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNextDate.addActionListener(this::txtNextDateActionPerformed);

        btnSave.setBackground(new java.awt.Color(34, 139, 87));
        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSave.setForeground(new java.awt.Color(255, 255, 255));
        btnSave.setText("SAVE");
        btnSave.addActionListener(this::btnSaveActionPerformed);

        btnDelete.setBackground(new java.awt.Color(180, 43, 43));
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("ARCHIVE");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnUpdate.setBackground(new java.awt.Color(26, 82, 148));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("UPDATE");
        btnUpdate.setToolTipText("");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnClear.setBackground(new java.awt.Color(95, 108, 123));
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setText("CLEAR");
        btnClear.addActionListener(this::btnClearActionPerformed);

        cbBirthMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbBirthDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbBirthYear.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbZone.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnPickRxDate.setText("Pick");
        btnPickRxDate.addActionListener(this::btnPickRxDateActionPerformed);

        btnRx7.setText("+7d");
        btnRx7.addActionListener(this::btnRx7ActionPerformed);

        btnRx15.setText("+15d");
        btnRx15.addActionListener(this::btnRx15ActionPerformed);

        btnRx30.setText("+30d");
        btnRx30.addActionListener(this::btnRx30ActionPerformed);

        btnRxClear.setText("None");
        btnRxClear.addActionListener(this::btnRxClearActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnRx7, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRx15, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRx30, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRxClear, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(cbZone, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(cbBirthMonth, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGap(18, 18, 18)
                            .addComponent(cbBirthDay, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(cbBirthYear, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtOscaId, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtFullName, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                        .addComponent(txtContact, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                        .addComponent(txtMeds, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                            .addComponent(txtNextDate, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnPickRxDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSave, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtOscaId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addGap(2, 2, 2)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbBirthMonth, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
                    .addComponent(cbBirthDay)
                    .addComponent(cbBirthYear))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addGap(2, 2, 2)
                .addComponent(cbZone, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtContact, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMeds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNextDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPickRxDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRx7, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRx15, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRx30, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRxClear, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        tblSeniors.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblSeniors.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "OSCA ID", "Full Name", "Birth Date", "Age", "Purok", "Contact No.", "Maintenance Meds", "Next Rx Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSeniors.setGridColor(new java.awt.Color(220, 225, 232));
        tblSeniors.setRowHeight(28);
        tblSeniors.setSelectionBackground(new java.awt.Color(15, 52, 96));
        tblSeniors.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblSeniors.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSeniorsMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSeniors);

        cbFilterPurok.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnPrevPage.setText("< Prev");
        btnPrevPage.addActionListener(this::btnPrevPageActionPerformed);

        lblPageInfo.setText("Page 1 of 1 | 0 records");

        btnNextPage.setText("Next >");
        btnNextPage.addActionListener(this::btnNextPageActionPerformed);

        javax.swing.GroupLayout cardRecordsLayout = new javax.swing.GroupLayout(cardRecords);
        cardRecords.setLayout(cardRecordsLayout);
        cardRecordsLayout.setHorizontalGroup(
            cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardRecordsLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cardRecordsLayout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 492, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 146, Short.MAX_VALUE)
                        .addComponent(cbFilterPurok, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12))
                    .addGroup(cardRecordsLayout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(cardRecordsLayout.createSequentialGroup()
                                .addComponent(btnPrevPage, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(214, 214, 214)
                                .addComponent(lblPageInfo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnNextPage, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap())))
        );
        cardRecordsLayout.setVerticalGroup(
            cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardRecordsLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbFilterPurok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 643, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cardRecordsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPrevPage, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPageInfo))
                    .addComponent(btnNextPage, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(46, Short.MAX_VALUE))
        );

        mainCardPanel.add(cardRecords, "cardRecords");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(15, 52, 96));
        jLabel14.setText("PRESCRIPTION PICKUP NOTICES OVERDUE & DUE (0 - 7 DAYS)");

        noticesListCard.setBackground(new java.awt.Color(255, 255, 255));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(30, 35, 45));
        jLabel15.setText("Seniors Due for Maintenance Medicine Pickup");

        tblNotices.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblNotices.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "OSCA ID", "Full Name", "Purok", "Maintenance Meds", "Next Rx Date", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblNotices.setGridColor(new java.awt.Color(220, 225, 232));
        tblNotices.setRowHeight(28);
        tblNotices.setSelectionBackground(new java.awt.Color(15, 52, 96));
        tblNotices.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblNotices.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNoticesMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblNotices);

        javax.swing.GroupLayout noticesListCardLayout = new javax.swing.GroupLayout(noticesListCard);
        noticesListCard.setLayout(noticesListCardLayout);
        noticesListCardLayout.setHorizontalGroup(
            noticesListCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(noticesListCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(noticesListCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(noticesListCardLayout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane2))
                .addContainerGap())
        );
        noticesListCardLayout.setVerticalGroup(
            noticesListCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(noticesListCardLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 644, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(76, Short.MAX_VALUE))
        );

        slipPreviewCard.setBackground(new java.awt.Color(255, 255, 255));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(30, 35, 45));
        jLabel16.setText("Prescription Reminder Slip Preview");

        txtSlipPreview.setEditable(false);
        txtSlipPreview.setColumns(20);
        txtSlipPreview.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        txtSlipPreview.setRows(5);
        jScrollPane3.setViewportView(txtSlipPreview);

        btnPrintSlip.setBackground(new java.awt.Color(34, 139, 87));
        btnPrintSlip.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPrintSlip.setForeground(new java.awt.Color(255, 255, 255));
        btnPrintSlip.setText("PRINT REMINDER SLIP");
        btnPrintSlip.addActionListener(this::btnPrintSlipActionPerformed);

        btnMarkPickedUp.setBackground(new java.awt.Color(26, 82, 148));
        btnMarkPickedUp.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMarkPickedUp.setForeground(new java.awt.Color(255, 255, 255));
        btnMarkPickedUp.setText("MARK PICKED UP");
        btnMarkPickedUp.addActionListener(this::btnMarkPickedUpActionPerformed);

        btnRescheduleRx.setBackground(new java.awt.Color(217, 119, 6));
        btnRescheduleRx.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRescheduleRx.setForeground(new java.awt.Color(255, 255, 255));
        btnRescheduleRx.setText("RESCHEDULE");
        btnRescheduleRx.addActionListener(this::btnRescheduleRxActionPerformed);

        javax.swing.GroupLayout slipPreviewCardLayout = new javax.swing.GroupLayout(slipPreviewCard);
        slipPreviewCard.setLayout(slipPreviewCardLayout);
        slipPreviewCardLayout.setHorizontalGroup(
            slipPreviewCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(slipPreviewCardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(slipPreviewCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addComponent(btnPrintSlip, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(slipPreviewCardLayout.createSequentialGroup()
                        .addComponent(jLabel16)
                        .addGap(0, 176, Short.MAX_VALUE))
                    .addGroup(slipPreviewCardLayout.createSequentialGroup()
                        .addComponent(btnMarkPickedUp, javax.swing.GroupLayout.DEFAULT_SIZE, 197, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRescheduleRx, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        slipPreviewCardLayout.setVerticalGroup(
            slipPreviewCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(slipPreviewCardLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 538, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(slipPreviewCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRescheduleRx, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMarkPickedUp, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPrintSlip, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        cbNoticeFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblNextDoctorVisit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNextDoctorVisit.setText("Next doctor visit: Loading...");
        lblNextDoctorVisit.setOpaque(true);

        javax.swing.GroupLayout cardNoticesLayout = new javax.swing.GroupLayout(cardNotices);
        cardNotices.setLayout(cardNoticesLayout);
        cardNoticesLayout.setHorizontalGroup(
            cardNoticesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardNoticesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(cardNoticesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cardNoticesLayout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbNoticeFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(noticesListCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(slipPreviewCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(cardNoticesLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblNextDoctorVisit, javax.swing.GroupLayout.PREFERRED_SIZE, 492, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        cardNoticesLayout.setVerticalGroup(
            cardNoticesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardNoticesLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(cardNoticesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbNoticeFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblNextDoctorVisit)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(cardNoticesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(slipPreviewCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(cardNoticesLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(noticesListCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        mainCardPanel.add(cardNotices, "cardNotices");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(15, 52, 96));
        jLabel17.setText("HEALTH CENTER SUMMARY REPORTS & PRINTING");

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(4, 0, 0, 0, new java.awt.Color(15, 52, 96)));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(90, 95, 105));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("TOTAL REGISTERED SENIORS");

        lblStatTotal.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatTotal.setForeground(new java.awt.Color(15, 52, 96));
        lblStatTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatTotal.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 289, Short.MAX_VALUE)
                    .addComponent(lblStatTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStatTotal)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createMatteBorder(4, 0, 0, 0, new java.awt.Color(34, 139, 87)));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(90, 95, 105));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("WITH MAINTENANCE MEDS");

        lblStatMeds.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatMeds.setForeground(new java.awt.Color(34, 139, 87));
        lblStatMeds.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatMeds.setText("0");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 503, Short.MAX_VALUE)
                    .addComponent(lblStatMeds, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStatMeds)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createMatteBorder(4, 0, 0, 0, new java.awt.Color(217, 119, 6)));

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(90, 95, 105));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("OVERDUE & DUE (0 - 7 DAYS");

        lblStatDueSoon.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatDueSoon.setForeground(new java.awt.Color(217, 119, 6));
        lblStatDueSoon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatDueSoon.setText("0");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 268, Short.MAX_VALUE)
                    .addComponent(lblStatDueSoon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStatDueSoon)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        txtReportSummary.setEditable(false);
        txtReportSummary.setBackground(new java.awt.Color(255, 255, 255));
        txtReportSummary.setColumns(20);
        txtReportSummary.setFont(new java.awt.Font("Monospaced", 0, 13)); // NOI18N
        txtReportSummary.setRows(5);
        jScrollPane4.setViewportView(txtReportSummary);

        btnPrintSummary.setBackground(new java.awt.Color(15, 52, 96));
        btnPrintSummary.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPrintSummary.setForeground(new java.awt.Color(255, 255, 255));
        btnPrintSummary.setText("PRINT SUMMARY REPORT");
        btnPrintSummary.addActionListener(this::btnPrintSummaryActionPerformed);

        btnPrintMaster.setBackground(new java.awt.Color(34, 139, 87));
        btnPrintMaster.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPrintMaster.setForeground(new java.awt.Color(255, 255, 255));
        btnPrintMaster.setText("PRINT MASTER LIST");
        btnPrintMaster.addActionListener(this::btnPrintMasterActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnPrintSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPrintMaster, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 180, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrintSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrintMaster, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(76, 76, 76))
        );

        javax.swing.GroupLayout cardReportsLayout = new javax.swing.GroupLayout(cardReports);
        cardReports.setLayout(cardReportsLayout);
        cardReportsLayout.setHorizontalGroup(
            cardReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardReportsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel17)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, cardReportsLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(cardReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(cardReportsLayout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        cardReportsLayout.setVerticalGroup(
            cardReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardReportsLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel17)
                .addGap(12, 12, 12)
                .addGroup(cardReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        mainCardPanel.add(cardReports, "cardReports");

        menuFile.setText("File & Data");

        miExportCsv.setText("Export Seniors to Excel (.csv)...");
        miExportCsv.addActionListener(this::miExportCsvActionPerformed);
        menuFile.add(miExportCsv);

        miBackupSql.setText("Backup Full Database (.sql)...");
        menuFile.add(miBackupSql);

        miChangePass.setText("Change My Password...");
        menuFile.add(miChangePass);

        miLogout.setText("Logout / Switch User");
        menuFile.add(miLogout);

        jMenuBar1.add(menuFile);

        menuPatient.setText("Patient Tools");

        miViewHistory.setText("View Selected Senior's Pickup History...");
        menuPatient.add(miViewHistory);

        miCopySms.setText("Copy SMS Reminder (Selected Notice)");
        menuPatient.add(miCopySms);

        jMenuBar1.add(menuPatient);

        menuAdmin.setText("Admin & Audit");

        miAudit.setText("View Audit Trail (Who Changed What)...");
        menuAdmin.add(miAudit);

        miStaff.setText("Manage Staff Accounts & Roles...");
        menuAdmin.add(miStaff);

        miArchived.setText("Archived Seniors (Restore) & Clear Test Data...");
        menuAdmin.add(miArchived);

        jMenuBar1.add(menuAdmin);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mainCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(mainCardPanel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtOscaIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtOscaIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtOscaIdActionPerformed

    private void txtFullNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFullNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFullNameActionPerformed

    private void txtContactActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContactActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContactActionPerformed

    private void txtMedsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMedsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMedsActionPerformed

    private void txtNextDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNextDateActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNextDateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
if (!isAdmin()) {
          JOptionPane.showMessageDialog(this,
                  "Only ADMIN accounts can archive senior records.",
                  "Permission Denied", JOptionPane.WARNING_MESSAGE);
          return;
      }
      if (selectedSeniorId == -1) {
          JOptionPane.showMessageDialog(this,
                  "Please select a row in the table to archive.",
                  "No Record Selected", JOptionPane.WARNING_MESSAGE);
          return;
      }

      String oscaId = txtOscaId.getText().trim();
      String fullName = txtFullName.getText().trim();
      int confirm = JOptionPane.showConfirmDialog(this,
              "Archive record for " + fullName + " (" + oscaId + ")?\n"
              + "(Archived records are hidden from active lists and can be restored anytime under Admin & Audit.)",
              "Confirm Archive", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

      if (confirm == JOptionPane.YES_OPTION) {
          String sql = "UPDATE senior_citizens SET is_archived = 1 WHERE id = ?";
          try (Connection conn = DatabaseConnection.connect();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {

              pstmt.setInt(1, selectedSeniorId);
              pstmt.executeUpdate();

              SecurityUtil.logAudit(currentUsername, currentRole, "ARCHIVE_SENIOR", oscaId,
                      "Archived senior: " + fullName);
              JOptionPane.showMessageDialog(this,
                      "Record archived successfully.",
                      "Archived", JOptionPane.INFORMATION_MESSAGE);
              clearFields();
              loadSeniorsData(txtSearch.getText().trim());

          } catch (SQLException e) {
              JOptionPane.showMessageDialog(this,
                      "Archive Error: " + e.getMessage(),
                      "Database Error", JOptionPane.ERROR_MESSAGE);
          }
      }
    }//GEN-LAST:event_btnDeleteActionPerformed
    
    private void clearFields() {
        txtOscaId.setText("");
        txtFullName.setText("");
        setBirthDateDropdowns("");
        cbZone.setSelectedIndex(0);
        txtContact.setText("");
        txtMeds.setText("");
        txtNextDate.setText("");
        selectedSeniorId = -1;
        tblSeniors.clearSelection();
        setRecordButtonState(false);
    }
    
    private void showCard(String cardName) {
        CardLayout cl = (CardLayout) mainCardPanel.getLayout();
        cl.show(mainCardPanel, cardName);
    }
    
    private void btnNoticesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNoticesActionPerformed
        // TODO add your handling code here:
        showCard("cardNotices");
        loadNoticesData();
    }//GEN-LAST:event_btnNoticesActionPerformed

    private void loadNoticesData() {
        allNoticeRows.clear();
        noticeContactMap.clear();
        noticeSeniorIdMap.clear();
        overdueNoticeCount = 0;
        dueTodayNoticeCount = 0;
        upcomingNoticeCount = 0;
        
        String sql = "SELECT id, osca_id, full_name, address_zone, contact_number, maintenance_meds, next_prescription_date "
                   + "FROM senior_citizens "
                   + "WHERE is_archived = 0 AND next_prescription_date IS NOT NULL AND TRIM(next_prescription_date) != '' "
                   + "ORDER BY next_prescription_date ASC";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            LocalDate today = LocalDate.now();
            while (rs.next()) {
                String nextDateStr = rs.getString("next_prescription_date").trim();
                try {
                    LocalDate nextDate = LocalDate.parse(nextDateStr);
                    long days = ChronoUnit.DAYS.between(today, nextDate);

                    if (days <= 7) {
                        String status;
                        if (days < 0) {
                            status = "OVERDUE (" + Math.abs(days) + "D AGO)";
                            overdueNoticeCount++;
                        } else if (days == 0) {
                            status = "DUE TODAY";
                            dueTodayNoticeCount++;
                        } else if (days == 1) {
                            status = "DUE TOMORROW";
                            upcomingNoticeCount++;
                        } else {
                            status = "DUE IN " + days + " DAYS";
                            upcomingNoticeCount++;
                        }

                        String oscaId = rs.getString("osca_id");
                        String contact = rs.getString("contact_number");
                        noticeContactMap.put(oscaId, (contact == null || contact.trim().isEmpty()) ? "None on file" : contact.trim());
                        noticeSeniorIdMap.put(oscaId, rs.getInt("id"));

                        allNoticeRows.add(new Object[]{
                            oscaId,
                            rs.getString("full_name"),
                            rs.getString("address_zone"),
                            rs.getString("maintenance_meds"),
                            nextDateStr,
                            status
                        });
                    }
                } catch (DateTimeParseException ignored) {
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading notices: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        jLabel15.setText("Follow-Up List  (" + overdueNoticeCount + " Overdue  |  "
                + dueTodayNoticeCount + " Today  |  " + upcomingNoticeCount + " Upcoming)");
        applyNoticeFilter();
        updateNextDoctorVisitBanner();
    }


    private void applyNoticeFilter() {
        DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
        model.setRowCount(0);

        String filter = (cbNoticeFilter != null && cbNoticeFilter.getSelectedItem() != null)
                ? cbNoticeFilter.getSelectedItem().toString()
                : "All Notices";

        for (Object[] row : allNoticeRows) {
            String status = row[5].toString();
            boolean match = filter.equals("All Notices")
                    || (filter.equals("Overdue Only") && status.startsWith("OVERDUE"))
                    || (filter.equals("Due Today") && status.equals("DUE TODAY"))
                    || (filter.equals("Upcoming (1-7d)") && !status.startsWith("OVERDUE") && !status.equals("DUE TODAY"));
            if (match) {
                model.addRow(row);
            }
        }

        txtSlipPreview.setText(
                "======================================\n" +
                "   BARANGAY LABRADOR HEALTH CENTER    \n" +
                "     PRESCRIPTION REMINDER SLIP       \n" +
                "======================================\n\n" +
                "Click any senior on the left table to:\n" +
                " • View Contact No. for follow-up\n" +
                " • Print their Reminder Slip\n" +
                " • Mark Picked Up or Reschedule\n\n" +
                "======================================"
        );
    }

    private void updateNextDoctorVisitBanner() {
    new SwingWorker<Object[], Void>() {
        @Override
        protected Object[] doInBackground() {
            return DoctorScheduleDAO.getNextVisit();
        }

        @Override
        protected void done() {
            try {
                Object[] next = get();
                if (next != null) {
                    LocalDate d = (LocalDate) next[0];
                    LocalTime t = (LocalTime) next[1];
                    String doc = (String) next[2];
                    String dateStr = d.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH));
                    String timeStr = t.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
                    cachedNextDoctorVisit = dateStr + " " + timeStr + " (" + doc + ")";
                    lblNextDoctorVisit.setText("  Next doctor visit: " + dateStr + " - " + timeStr + " (" + doc + ")");
                    lblNextDoctorVisit.setBackground(new Color(220, 238, 255));
                    lblNextDoctorVisit.setForeground(new Color(26, 82, 148));
                } else {
                    cachedNextDoctorVisit = "Not yet scheduled";
                    lblNextDoctorVisit.setText("  Next doctor visit: No upcoming doctor visit scheduled.");
                    lblNextDoctorVisit.setBackground(new Color(255, 243, 205));
                    lblNextDoctorVisit.setForeground(new Color(160, 95, 0));
                }
                lblNextDoctorVisit.setOpaque(true);
                if (tblNotices.getSelectedRow() >= 0) {
                    updateSlipPreviewForSelectedNotice();
                }
            } catch (Exception ignored) {
                cachedNextDoctorVisit = "Unavailable";
                lblNextDoctorVisit.setText("  Next doctor visit: Unavailable.");
            }
        }
    }.execute();
}
    
    private void btnRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordsActionPerformed
        // TODO add your handling code here:
        showCard("cardRecords");
        loadSeniorsData(txtSearch.getText().trim());
    }//GEN-LAST:event_btnRecordsActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        // TODO add your handling code here:
        showCard("cardReports");
        generateReportSummary();
    }//GEN-LAST:event_btnReportsActionPerformed
    
    private void generateReportSummary() {
        loadNoticesData();
        int dueSoonCount = allNoticeRows.size();

        StringBuilder sb = new StringBuilder();
        sb.append("BARANGAY LABRADOR HEALTH CENTER — SENIOR CITIZEN SUMMARY REPORT\n");
        sb.append("Ormoc City, Leyte\n");
        sb.append("======================================================================\n");
        sb.append("Report Generated On: ").append(LocalDate.now()).append("\n\n");

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {

            int totalSeniors = 0;
            try (ResultSet rsTotal = stmt.executeQuery(
                    "SELECT COUNT(*) AS total FROM senior_citizens WHERE is_archived = 0")) {
                if (rsTotal.next()) {
                    totalSeniors = rsTotal.getInt("total");
                }
            }

            int withMeds = 0;
            try (ResultSet rsMeds = stmt.executeQuery(
                    "SELECT COUNT(*) AS med_cnt FROM senior_citizens "
                  + "WHERE is_archived = 0 AND maintenance_meds IS NOT NULL AND TRIM(maintenance_meds) != ''")) {
                if (rsMeds.next()) {
                    withMeds = rsMeds.getInt("med_cnt");
                }
            }

            int age60to69 = 0, age70to79 = 0, age80Plus = 0;
            String ageSql = "SELECT "
                + "SUM(CASE WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(birth_date,'%Y-%m-%d'), CURDATE()) BETWEEN 60 AND 69 THEN 1 ELSE 0 END) AS a60, "
                + "SUM(CASE WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(birth_date,'%Y-%m-%d'), CURDATE()) BETWEEN 70 AND 79 THEN 1 ELSE 0 END) AS a70, "
                + "SUM(CASE WHEN TIMESTAMPDIFF(YEAR, STR_TO_DATE(birth_date,'%Y-%m-%d'), CURDATE()) >= 80 THEN 1 ELSE 0 END) AS a80 "
                + "FROM senior_citizens WHERE is_archived = 0";
            try (ResultSet rsAge = stmt.executeQuery(ageSql)) {
            if (rsAge.next()) {
                age60to69 = rsAge.getInt("a60");
                age70to79 = rsAge.getInt("a70");
                age80Plus = rsAge.getInt("a80");
            }
        }

            lblStatTotal.setText(String.valueOf(totalSeniors));
            lblStatMeds.setText(String.valueOf(withMeds));
            lblStatDueSoon.setText(String.valueOf(dueSoonCount));

            sb.append("BREAKDOWN BY PUROK (BRGY. LABRADOR):\n");
            boolean hasZones = false;
                try (ResultSet rsZone = stmt.executeQuery(
                    "SELECT address_zone, COUNT(*) AS cnt FROM senior_citizens "
                  + "WHERE is_archived = 0 GROUP BY address_zone ORDER BY address_zone ASC")) {
                while (rsZone.next()) {
                    hasZones = true;
                    int cnt = rsZone.getInt("cnt");
                    double pct = (totalSeniors > 0) ? (cnt * 100.0 / totalSeniors) : 0.0;
                    sb.append(String.format("  • %-22s : %4d Registered Senior(s) (%.1f%%)\n",
                            rsZone.getString("address_zone"), cnt, pct));
                }
            }
            if (!hasZones) {
                sb.append("  • No senior citizen records encoded yet.\n");
            }

            sb.append("\nAGE BRACKET BREAKDOWN (OSCA MONITORING):\n");
            sb.append(String.format("  • Ages 60 - 69                       : %d\n", age60to69));
            sb.append(String.format("  • Ages 70 - 79                       : %d\n", age70to79));
            sb.append(String.format("  • Ages 80 & Above (Priority Seniors) : %d\n", age80Plus));

            double medsPct = (totalSeniors > 0) ? (withMeds * 100.0 / totalSeniors) : 0.0;
            sb.append("\nMEDICATION & PICKUP OVERVIEW:\n");
            sb.append(String.format("  • Total Registered Seniors           : %d\n", totalSeniors));
            sb.append(String.format("  • On Maintenance Medication          : %d (%.1f%%)\n", withMeds, medsPct));
            sb.append(String.format("  • Without Maintenance Medication     : %d\n", Math.max(0, totalSeniors - withMeds)));
            sb.append(String.format("  • Total Requiring Follow-Up          : %d\n", dueSoonCount));
            sb.append(String.format("  • Overdue / Missed Pickups (Urgent)  : %d\n", overdueNoticeCount));
            sb.append(String.format("  • Due Today / Upcoming (0-7 Days)    : %d\n\n", dueTodayNoticeCount + upcomingNoticeCount));

            sb.append("OVERDUE & UPCOMING PRESCRIPTION REMINDERS (0 TO 7 DAYS):\n");
            if (dueSoonCount == 0) {
                sb.append("  • No seniors due for prescription refill within the next 7 days.\n");
            } else {
                for (Object[] noticeRow : allNoticeRows) {
                    sb.append(String.format("  • [%-14s] %-22s | %-8s | Rx Date: %s (%s)\n",
                            noticeRow[0], noticeRow[1], noticeRow[2], noticeRow[4], noticeRow[5]));
                }
            }

            sb.append("\nTOP ASSIGNED MAINTENANCE MEDICINES (CATALOG):\n");
            List<Object[]> topMeds = MedicineDAO.getTopAssignedMedicines(10);
            if (topMeds.isEmpty()) {
                sb.append("  • No catalog medicines assigned yet.\n");
            } else {
                for (Object[] row : topMeds) {
                    sb.append(String.format("  • %-30s : %4d Senior(s)\n", row[0], row[1]));
                }
            }

        } catch (SQLException e) {
            sb.append("Error generating report: ").append(e.getMessage());
        }



        
        txtReportSummary.setText(sb.toString());
        txtReportSummary.setCaretPosition(0);
        
    }   
    
    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit the system?",
                "Confirm Exit", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_btnExitActionPerformed

    private int calculateAge(String birthDateStr) {
        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr.trim());
            LocalDate today = LocalDate.now();
            if (birthDate.isAfter(today)) {
                return -1;
            }
            return Period.between(birthDate, today).getYears();
        } catch (DateTimeParseException e) {
            return -1;
        }
    }
    
private void updateAgePreview() {
String text = getSelectedBirthDate();
        if (text.isEmpty()) {
            jLabel9.setText("Calculated Age: -- (Must be 60+)");
            jLabel9.setForeground(new Color(34, 139, 87));
            return;
        }
        int age = calculateAge(text);
        if (age >= 60) {
            jLabel9.setText("Calculated Age: " + age + " yrs old (Eligible Senior)");
            jLabel9.setForeground(new Color(34, 139, 87));
        } else if (age >= 0) {
            jLabel9.setText("Calculated Age: " + age + " yrs old (Must be 60 or older!)");
            jLabel9.setForeground(new Color(180, 43, 43));
        } else {
            jLabel9.setText("Calculated Age: Date cannot be in the future!");
            jLabel9.setForeground(new Color(180, 43, 43));
        }
    }

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        // TODO add your handling code here:
        
        if (!isNurseOrAdmin()) {
                JOptionPane.showMessageDialog(this, "Only Nurse or Admin accounts can add senior records.");
            return;
        }
        
        if (!validateFormInputs()) return;

        String oscaId = txtOscaId.getText().trim();
        String fullName = txtFullName.getText().trim();
        String birthDate = getSelectedBirthDate();
        int age = calculateAge(birthDate);
        String zone = cbZone.getSelectedItem().toString();
        String contact = txtContact.getText().trim();
        String meds = txtMeds.getText().trim();
        String nextDate = txtNextDate.getText().trim();

        String sql = "INSERT INTO senior_citizens (osca_id, full_name, birth_date, age, "
                   + "address_zone, contact_number, maintenance_meds, next_prescription_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, oscaId);
            pstmt.setString(2, fullName);
            pstmt.setString(3, birthDate);
            pstmt.setInt(4, age);
            pstmt.setString(5, zone);
            pstmt.setString(6, contact);
            pstmt.setString(7, meds);
            pstmt.setString(8, nextDate);
            pstmt.executeUpdate();

            int newSeniorId = -1;
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    newSeniorId = keys.getInt(1);
                }
            }

            SecurityUtil.logAudit(currentUsername, currentRole, "CREATE_SENIOR", oscaId,
                    "Added senior: " + fullName + " (" + zone + ")");

            clearFields();
            currentPage = 1;
            loadSeniorsData(txtSearch.getText().trim());

            int addNow = JOptionPane.showConfirmDialog(this,
                    "Senior citizen record saved successfully!\n\nAdd maintenance medicines for " + fullName + " now?",
                    "Record Saved — Add Medicines?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (addNow == JOptionPane.YES_OPTION && newSeniorId > 0) {
                openMedicationsForSenior(newSeniorId, oscaId, fullName);
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062
                || (e.getMessage() != null && (e.getMessage().contains("Duplicate")
                || e.getMessage().contains("UNIQUE")))) {
                JOptionPane.showMessageDialog(this,
                        "OSCA ID '" + oscaId + "' already exists in the system!",
                        "Duplicate OSCA ID", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Save Error: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        if (!isNurseOrAdmin()) {
            JOptionPane.showMessageDialog(this, "Only Nurse or Admin accounts can update senior records.");
         return;
        }
        
        if (selectedSeniorId == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please click a senior citizen row in the table first before updating.",
                    "No Record Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateFormInputs()) return;

        String oscaId = txtOscaId.getText().trim();
        String fullName = txtFullName.getText().trim();
        String birthDate = getSelectedBirthDate();          
        int age = calculateAge(birthDate);
        String zone = cbZone.getSelectedItem().toString();  
        String contact = txtContact.getText().trim();
        String nextDate = txtNextDate.getText().trim();

                String sql = "UPDATE senior_citizens SET osca_id = ?, full_name = ?, birth_date = ?, "
                           + "age = ?, address_zone = ?, contact_number = ?, "
                           + "next_prescription_date = ? WHERE id = ?";

                try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                String oldOscaId = null;
                try (PreparedStatement sel = conn.prepareStatement("SELECT osca_id FROM senior_citizens WHERE id = ?")) {
                    sel.setInt(1, selectedSeniorId);
                    try (ResultSet rs = sel.executeQuery()) {
                        if (rs.next()) oldOscaId = rs.getString("osca_id");
                    }
                }
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, oscaId);
                    pstmt.setString(2, fullName);
                    pstmt.setString(3, birthDate);
                    pstmt.setInt(4, age);
                    pstmt.setString(5, zone);
                    pstmt.setString(6, contact);
                    pstmt.setString(7, nextDate);
                    pstmt.setInt(8, selectedSeniorId);
                    pstmt.executeUpdate();
                }
                if (oldOscaId != null && !oldOscaId.equals(oscaId)) {
                    try (PreparedStatement updHist = conn.prepareStatement(
                            "UPDATE pickup_history SET osca_id = ? WHERE osca_id = ?")) {
                        updHist.setString(1, oscaId);
                        updHist.setString(2, oldOscaId);
                        updHist.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
            
            SecurityUtil.logAudit(currentUsername, currentRole, "UPDATE_SENIOR", oscaId,
                "Updated senior: " + fullName + " (" + zone + ")");

            JOptionPane.showMessageDialog(this,
                    "Senior citizen record updated successfully!",
                    "Record Updated", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadSeniorsData(txtSearch.getText().trim());

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062
                || (e.getMessage() != null && (e.getMessage().contains("Duplicate")
                || e.getMessage().contains("UNIQUE")))) {
                JOptionPane.showMessageDialog(this,
                        "Another senior already uses OSCA ID '" + oscaId + "'.",
                        "Duplicate OSCA ID", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Update Error: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        clearFields();
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchKeyReleased
        // TODO add your handling code here:
            if (searchDebounceTimer != null) {
                searchDebounceTimer.restart();
            }
    }//GEN-LAST:event_txtSearchKeyReleased

private static class PageResult {
        final List<Object[]> rows;
        final int totalRecords;
        final int page;
        final int totalPages;

        PageResult(List<Object[]> rows, int totalRecords, int page, int totalPages) {
            this.rows = rows;
            this.totalRecords = totalRecords;
            this.page = page;
            this.totalPages = totalPages;
        }
    }

    private void loadSeniorsData(String keyword) {
        final int requestId = ++latestLoadRequestId;
        final String searchKey = (keyword == null) ? "" : keyword.trim();
        final String selectedPurok = (cbFilterPurok != null && cbFilterPurok.getSelectedIndex() > 0)
                ? cbFilterPurok.getSelectedItem().toString()
                : "";
        final int requestedPage = currentPage;

        lblPageInfo.setText("Loading...");
        btnPrevPage.setEnabled(false);
        btnNextPage.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<PageResult, Void>() {
            @Override
            protected PageResult doInBackground() throws Exception {
                String whereClause = selectedPurok.isEmpty()
                    ? "WHERE is_archived = 0 AND (full_name LIKE ? OR osca_id LIKE ?) "
                    : "WHERE is_archived = 0 AND (full_name LIKE ? OR osca_id LIKE ?) AND address_zone = ? ";

                String countSql = "SELECT COUNT(*) AS total FROM senior_citizens " + whereClause;
                String dataSql = "SELECT id, osca_id, full_name, birth_date, age, address_zone, "
                        + "contact_number, maintenance_meds, next_prescription_date "
                        + "FROM senior_citizens " + whereClause
                        + "ORDER BY id DESC LIMIT ? OFFSET ?";

                String pattern = "%" + searchKey + "%";
                List<Object[]> rows = new ArrayList<>();
                int totalRecords = 0;
                int safePage = 1;
                int computedTotalPages = 1;

                try (Connection conn = DatabaseConnection.connect()) {
                    // 1. Count matching rows so we know total pages
                    try (PreparedStatement countStmt = conn.prepareStatement(countSql)) {
                        countStmt.setString(1, pattern);
                        countStmt.setString(2, pattern);
                        if (!selectedPurok.isEmpty()) {
                            countStmt.setString(3, selectedPurok);
                        }
                        try (ResultSet rs = countStmt.executeQuery()) {
                            if (rs.next()) {
                                totalRecords = rs.getInt("total");
                            }
                        }
                    }

                    computedTotalPages = Math.max(1, (int) Math.ceil((double) totalRecords / PAGE_SIZE));
                    safePage = Math.min(Math.max(1, requestedPage), computedTotalPages);
                    int offset = (safePage - 1) * PAGE_SIZE;

                    // 2. Fetch ONLY the 25 rows for the active page
                    try (PreparedStatement dataStmt = conn.prepareStatement(dataSql)) {
                        int idx = 1;
                        dataStmt.setString(idx++, pattern);
                        dataStmt.setString(idx++, pattern);
                        if (!selectedPurok.isEmpty()) {
                            dataStmt.setString(idx++, selectedPurok);
                        }
                        dataStmt.setInt(idx++, PAGE_SIZE);
                        dataStmt.setInt(idx, offset);

                        try (ResultSet rs = dataStmt.executeQuery()) {
                            while (rs.next()) {
                                String birthDate = rs.getString("birth_date");
                                int liveAge = calculateAge(birthDate);
                                int displayAge = (liveAge >= 0) ? liveAge : rs.getInt("age");

                                rows.add(new Object[]{
                                    rs.getInt("id"),
                                    rs.getString("osca_id"),
                                    rs.getString("full_name"),
                                    birthDate,
                                    displayAge,
                                    rs.getString("address_zone"),
                                    rs.getString("contact_number"),
                                    rs.getString("maintenance_meds"),
                                    rs.getString("next_prescription_date")
                                });
                            }
                        }
                    }
                }
                return new PageResult(rows, totalRecords, safePage, computedTotalPages);
            }

            @Override
            protected void done() {
                if (requestId != latestLoadRequestId) {
                    return; // A newer search/page request is already running
                }
                setCursor(Cursor.getDefaultCursor());
                try {
                    PageResult result = get();
                    currentPage = result.page;
                    totalPages = result.totalPages;

                    DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();
                    model.setRowCount(0);
                    for (Object[] row : result.rows) {
                        model.addRow(row);
                    }

                    if (result.totalRecords == 0) {
                        lblPageInfo.setText("Page 1 of 1  |  0 records");
                    } else {
                        int start = (currentPage - 1) * PAGE_SIZE + 1;
                        int end = Math.min(currentPage * PAGE_SIZE, result.totalRecords);
                        lblPageInfo.setText("Page " + currentPage + " of " + totalPages
                                + "  |  Showing " + start + "-" + end + " of " + result.totalRecords + " records");
                    }

                    btnPrevPage.setEnabled(currentPage > 1);
                    btnNextPage.setEnabled(currentPage < totalPages);

                } catch (Exception e) {
                    lblPageInfo.setText("Load failed");
                    JOptionPane.showMessageDialog(MainDashboard.this,
                            "Error loading records: " + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    
    private void tblSeniorsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSeniorsMouseClicked
    int viewRow = tblSeniors.getSelectedRow();
            if (viewRow < 0) return;

            int row = tblSeniors.convertRowIndexToModel(viewRow);
            DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();

            selectedSeniorId = Integer.parseInt(model.getValueAt(row, 0).toString());
            txtOscaId.setText(getCellText(model, row, 1));
            txtFullName.setText(getCellText(model, row, 2));
            setBirthDateDropdowns(getCellText(model, row, 3));  

            String zoneVal = getCellText(model, row, 5);        
            cbZone.setSelectedItem(zoneVal);
            if (!zoneVal.equals(cbZone.getSelectedItem())) {
                cbZone.setSelectedIndex(0); 
            }

            txtContact.setText(getCellText(model, row, 6));
            txtMeds.setText(getCellText(model, row, 7));
            txtNextDate.setText(getCellText(model, row, 8));
            updateAgePreview();
            setRecordButtonState(true);

            int clickedRow = tblSeniors.rowAtPoint(evt.getPoint());
            int clickedCol = tblSeniors.columnAtPoint(evt.getPoint());
            if (javax.swing.SwingUtilities.isLeftMouseButton(evt) && clickedRow == viewRow && clickedCol == 7) {
                openMedicationsForSenior(selectedSeniorId, getCellText(model, row, 1), getCellText(model, row, 2));
            }

        
    }//GEN-LAST:event_tblSeniorsMouseClicked


        
    private void btnPrintSlipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintSlipActionPerformed
        int viewRow = tblNotices.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a senior citizen from the table first.",
                    "No Senior Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (txtSlipPreview.print()) {
                int row = tblNotices.convertRowIndexToModel(viewRow);
                DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
                String oscaId = getCellText(model, row, 0);
                String fullName = getCellText(model, row, 1);
                String rxDate = getCellText(model, row, 4);
                SecurityUtil.logAudit(currentUsername, currentRole, "PRINT_SLIP", oscaId,
                        "Printed reminder slip for " + fullName + " (Return Date: " + rxDate + ")");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this,
                    "Printing Error: " + e.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnPrintSlipActionPerformed
    
        private void updateSlipPreviewForSelectedNotice() {
        int viewRow = tblNotices.getSelectedRow();
        if (viewRow < 0) return;

        int row = tblNotices.convertRowIndexToModel(viewRow);
        DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();

        String oscaId   = getCellText(model, row, 0);
        String fullName = getCellText(model, row, 1);
        String purok    = getCellText(model, row, 2);
        String meds     = getCellText(model, row, 3);
        String rxDate   = getCellText(model, row, 4);
        String status   = getCellText(model, row, 5);
        String contact  = noticeContactMap.getOrDefault(oscaId, "None on file");

        String issuedOn = java.time.LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a", Locale.ENGLISH));

        String headerBanner = status.startsWith("OVERDUE")
                ? "*** MISSED PICKUP - BHW FOLLOW-UP ***\n"
                + "Action: Call/visit family to check on\n"
                + "patient & reschedule pickup date.\n"
                + "--------------------------------------\n"
                : "*** EARLY REFILL REMINDER NOTICE ***\n"
                + "Return on or before the date below\n"
                + "so your medicine does not run out.\n"
                + "--------------------------------------\n";

        txtSlipPreview.setText(
                "======================================\n" +
                "   BARANGAY LABRADOR HEALTH CENTER    \n" +
                "     PRESCRIPTION REMINDER SLIP       \n" +
                "======================================\n" +
                headerBanner +
                "Date Issued  : " + issuedOn + "\n" +
                "Issued By    : " + currentUsername + " (" + currentRole + ")\n" +
                "--------------------------------------\n" +
                "OSCA ID      : " + oscaId + "\n" +
                "Senior Name  : " + fullName + "\n" +
                "Purok        : " + purok + "\n" +
                "Contact No.  : " + contact + "\n" +
                "Medicines    : " + (meds.isEmpty() ? "N/A" : meds) + "\n" +
                "Return Date  : " + rxDate + "\n" +
                "Status       : " + status + "\n" +
                "Doctor Visit : " + cachedNextDoctorVisit + "\n" +
                "--------------------------------------\n" +
                "PATIENT REMINDERS:\n" +
                "1. Bring your OSCA ID & Senior Booklet\n" +
                "   when getting your prescription.\n" +
                "2. MISSED A DOSE? Do NOT double your\n" +
                "   medicine. Inform the Health Center\n" +
                "   doctor or nurse for safe guidance.\n" +
                "3. Notice only; not an appointment.\n" +
                "======================================"
        );
        txtSlipPreview.setCaretPosition(0);
    }
    
    private void tblNoticesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNoticesMouseClicked
        int viewRow = tblNotices.getSelectedRow();
        if (viewRow < 0) return;
        updateSlipPreviewForSelectedNotice();

        int clickedRow = tblNotices.rowAtPoint(evt.getPoint());
        int clickedCol = tblNotices.columnAtPoint(evt.getPoint());
        if (javax.swing.SwingUtilities.isLeftMouseButton(evt) && clickedRow == viewRow && clickedCol == 3) {
            int row = tblNotices.convertRowIndexToModel(viewRow);
            DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
            String oscaId = getCellText(model, row, 0);
            String fullName = getCellText(model, row, 1);
            int sid = noticeSeniorIdMap.getOrDefault(oscaId, -1);
            openMedicationsForSenior(sid, oscaId, fullName);
        }
    }//GEN-LAST:event_tblNoticesMouseClicked

    private void btnPrintSummaryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintSummaryActionPerformed
        // TODO add your handling code here:
        try {
            txtReportSummary.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this,
                    "Print Error: " + e.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnPrintSummaryActionPerformed

    private void btnPrintMasterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintMasterActionPerformed
        // TODO add your handling code here:
        String[] scopeOptions = {
            "All Puroks",
            "Purok 1", "Purok 2", "Purok 3", "Purok 4",
            "Purok 5", "Purok 6", "Purok 7"
        };
        String chosenScope = (String) JOptionPane.showInputDialog(
                this,
                "Choose which Purok to include in the printed Master List:",
                "Print Master List Scope",
                JOptionPane.QUESTION_MESSAGE,
                null,
                scopeOptions,
                scopeOptions[0]);

        if (chosenScope == null) {
            return; // User clicked Cancel
        }

        final String selectedScope = chosenScope;
        btnPrintMaster.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> allRows = new ArrayList<>();
                boolean all = "All Puroks".equals(selectedScope);
                String sql = all
                    ? "SELECT id, osca_id, full_name, birth_date, age, address_zone, "
                    + "contact_number, maintenance_meds, next_prescription_date "
                    + "FROM senior_citizens WHERE is_archived = 0 ORDER BY address_zone ASC, full_name ASC"
                    : "SELECT id, osca_id, full_name, birth_date, age, address_zone, "
                    + "contact_number, maintenance_meds, next_prescription_date "
                    + "FROM senior_citizens WHERE is_archived = 0 AND address_zone = ? ORDER BY full_name ASC";
                try (Connection conn = DatabaseConnection.connect();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    if (!all) {
                        pstmt.setString(1, selectedScope);
                    }
                    try (ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            String birthDate = rs.getString("birth_date");
                            int liveAge = calculateAge(birthDate);
                            int displayAge = (liveAge >= 0) ? liveAge : rs.getInt("age");
                            allRows.add(new Object[]{
                                rs.getInt("id"),
                                rs.getString("osca_id"),
                                rs.getString("full_name"),
                                birthDate,
                                displayAge,
                                rs.getString("address_zone"),
                                rs.getString("contact_number"),
                                rs.getString("maintenance_meds"),
                                rs.getString("next_prescription_date")
                            });
                        }
                    }
                }
                return allRows;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                btnPrintMaster.setEnabled(true);
                try {
                    List<Object[]> allRows = get();
                    if (allRows.isEmpty()) {
                        JOptionPane.showMessageDialog(MainDashboard.this,
                                "No registered seniors found for " + selectedScope + ".",
                                "Nothing to Print", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();
                    model.setRowCount(0);
                    for (Object[] row : allRows) {
                        model.addRow(row);
                    }
                    MessageFormat header = new MessageFormat(
                            "Barangay Labrador Health Center — Senior Citizens Master List (" + selectedScope + ")");
                    MessageFormat footer = new MessageFormat("Generated " + LocalDate.now() + "  |  Page {0}");
                    printingMasterList = true;
                    try {
                        tblSeniors.print(JTable.PrintMode.FIT_WIDTH, header, footer);
                    } finally {
                        printingMasterList = false;
                    }
                } catch (PrinterException e) {
                    JOptionPane.showMessageDialog(MainDashboard.this,
                            "Print Error: " + e.getMessage(),
                            "Print Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainDashboard.this,
                            "Error preparing master list: " + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    // Always restore the 25-row paginated view after printing
                    loadSeniorsData(txtSearch.getText().trim());
                }
            }
        }.execute();
    }//GEN-LAST:event_btnPrintMasterActionPerformed

    private void btnPickRxDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPickRxDateActionPerformed
        // TODO add your handling code here:
        LocalDate current = null;
        try {
            if (!txtNextDate.getText().trim().isEmpty()) {
                current = LocalDate.parse(txtNextDate.getText().trim());
            }
        } catch (DateTimeParseException ignored) {}

        // false = blocks selecting past dates for next prescription pickup
        LocalDate picked = CalendarPickerDialog.showDialog(this, current, false);
        if (picked != null) {
            txtNextDate.setText(picked.toString());
        }
    }//GEN-LAST:event_btnPickRxDateActionPerformed

    private void btnRx7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRx7ActionPerformed
        // TODO add your handling code here:
        setNextRxDaysFromToday(MedicineDAO.calculateEarlyPickupDays(7)); // 5 days (2 days early)
    }//GEN-LAST:event_btnRx7ActionPerformed

    private void btnRx15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRx15ActionPerformed
        // TODO add your handling code here:
        setNextRxDaysFromToday(MedicineDAO.calculateEarlyPickupDays(15)); // 8 days      
    }//GEN-LAST:event_btnRx15ActionPerformed

    private void btnRx30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRx30ActionPerformed
        // TODO add your handling code here:
        setNextRxDaysFromToday(MedicineDAO.calculateEarlyPickupDays(30)); // 23 days (1 week early)
    }//GEN-LAST:event_btnRx30ActionPerformed

    private void btnRxClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRxClearActionPerformed
        // TODO add your handling code here:
        txtNextDate.setText("");
    }//GEN-LAST:event_btnRxClearActionPerformed

    private void btnPrevPageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevPageActionPerformed
        // TODO add your handling code here:
        if (currentPage > 1) {
            currentPage--;
            loadSeniorsData(txtSearch.getText().trim());
        }
    }//GEN-LAST:event_btnPrevPageActionPerformed

    private void btnNextPageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextPageActionPerformed
        // TODO add your handling code here:
        if (currentPage < totalPages) {
            currentPage++;
            loadSeniorsData(txtSearch.getText().trim());
        }
    }//GEN-LAST:event_btnNextPageActionPerformed

    private void btnMarkPickedUpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkPickedUpActionPerformed
        // TODO add your handling code here:
        if (!isNurseOrAdmin()) {
          JOptionPane.showMessageDialog(this,
                  "Only Nurse or Admin accounts can mark prescriptions as picked up.",
                  "Permission Denied", JOptionPane.WARNING_MESSAGE);
          return;
      }
      int viewRow = tblNotices.getSelectedRow();
      if (viewRow < 0) {
          JOptionPane.showMessageDialog(this,
                  "Please select a senior citizen from the notices table first.",
                  "No Senior Selected", JOptionPane.WARNING_MESSAGE);
          return;
      }

      int row = tblNotices.convertRowIndexToModel(viewRow);
      DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
      String oscaId = getCellText(model, row, 0);
      String fullName = getCellText(model, row, 1);
      String scheduledDate = getCellText(model, row, 4);
      String status = getCellText(model, row, 5);

      String lateNote = status.startsWith("OVERDUE")
              ? "\n(Note: Late pickup — next refill date is calculated from TODAY so their supply stays aligned.)"
              : "";

      int sid = noticeSeniorIdMap.getOrDefault(oscaId, -1);
      Integer shortestSupply = (sid > 0) ? MedicineDAO.getShortestSupplyDays(sid) : null;
      String supplyHint;
      if (shortestSupply != null) {
          int buf = MedicineDAO.getEarlyBufferDays(shortestSupply);
          String bufText = (buf == 7) ? "1 week early" : (buf + " days early");
          supplyHint = "\nAssigned supply: " + shortestSupply + " days -> Suggested pickup (" + bufText + "): +"
                  + MedicineDAO.calculateEarlyPickupDays(shortestSupply) + " days ("
                  + MedicineDAO.calculateEarlyRefillDate(LocalDate.now(), shortestSupply) + ")";
      } else {
          supplyHint = "\nEarly Refill Rule: 15d+ supplies return 1 week early; 7d supplies return 2 days early.";
      }

      Object[] options = {
          "7d Supply (+5d)",
          "15d Supply (+8d)",
          "30d Supply (+23d)",
          "60d Supply (+53d)",
          "Custom Date...",
          "Cancel"
      };
      int defaultIdx = 2; // 30d Supply
      if (shortestSupply != null) {
          if (shortestSupply == 7) defaultIdx = 0;
          else if (shortestSupply == 15) defaultIdx = 1;
          else if (shortestSupply == 30) defaultIdx = 2;
          else if (shortestSupply == 60) defaultIdx = 3;
          else defaultIdx = 4; // Custom Date
      }
      int choice = JOptionPane.showOptionDialog(this,
              "Mark prescription as PICKED UP for:\n" + fullName + " (" + oscaId + ")" + lateNote + supplyHint
              + "\n\nSelect supply given (return date is automatically scheduled early from " + LocalDate.now() + "):",
              "Confirm Prescription Pickup (Early Refill)",
              JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[defaultIdx]);

      if (choice == 5 || choice == JOptionPane.CLOSED_OPTION) {
          return;
      }

      LocalDate newRxDate;
      if (choice == 0) {
          newRxDate = MedicineDAO.calculateEarlyRefillDate(LocalDate.now(), 7);
      } else if (choice == 1) {
          newRxDate = MedicineDAO.calculateEarlyRefillDate(LocalDate.now(), 15);
      } else if (choice == 2) {
          newRxDate = MedicineDAO.calculateEarlyRefillDate(LocalDate.now(), 30);
      } else if (choice == 3) {
          newRxDate = MedicineDAO.calculateEarlyRefillDate(LocalDate.now(), 60);
      } else {
          int defaultDays = (shortestSupply != null) ? MedicineDAO.calculateEarlyPickupDays(shortestSupply) : 23;
          newRxDate = CalendarPickerDialog.showDialog(this, LocalDate.now().plusDays(defaultDays), false);
          if (newRxDate == null) return;
      }
      
      int daysLate = 0;
      try {
          long diff = ChronoUnit.DAYS.between(LocalDate.parse(scheduledDate.trim()), LocalDate.now());
          daysLate = (int) Math.max(0, diff);
      } catch (DateTimeParseException ignored) {}

      List<MedicineDAO.DispensedItem> dispensed = (sid > 0)
              ? MedicineDAO.showDispenseConfirmDialog(this, sid, fullName)
              : java.util.Collections.emptyList();
      if (dispensed == null) {
          return; // User cancelled quantity confirmation
      }

      String eventType = (daysLate > 0) ? "PICKED_UP_LATE" : "PICKED_UP_ON_TIME";
      String histNote = (daysLate > 0)
              ? "Picked up " + daysLate + " day(s) late; next refill " + newRxDate
              : "Picked up on schedule; next refill " + newRxDate;

      updateSeniorNextRxDate(oscaId, fullName, scheduledDate, newRxDate.toString(),
              eventType, daysLate, histNote, "Prescription marked as picked up!", sid, dispensed);
    }//GEN-LAST:event_btnMarkPickedUpActionPerformed

    private void btnRescheduleRxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRescheduleRxActionPerformed
        // TODO add your handling code here:
         int viewRow = tblNotices.getSelectedRow();
      if (viewRow < 0) {
          JOptionPane.showMessageDialog(this,
                  "Please select a senior citizen from the notices table first.",
                  "No Senior Selected", JOptionPane.WARNING_MESSAGE);
          return;
      }

      int row = tblNotices.convertRowIndexToModel(viewRow);
      DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
      String oscaId = getCellText(model, row, 0);
      String fullName = getCellText(model, row, 1);
      String scheduledDate = getCellText(model, row, 4);

      LocalDate picked = CalendarPickerDialog.showDialog(this, LocalDate.now().plusDays(1), false);
      if (picked == null) return;

        String reason = JOptionPane.showInputDialog(this,
                "Optional follow-up note (e.g., 'Called family - will pick up Monday'):",
                "Reschedule Follow-Up Note", JOptionPane.PLAIN_MESSAGE);
        if (reason == null) return;
        String noteText = reason.trim().isEmpty()
                ? "Rescheduled to " + picked
                : reason.trim() + " (New date: " + picked + ")";
        if (noteText.length() > 255) noteText = noteText.substring(0, 255);

      int daysLate = 0;
      try {
          long diff = ChronoUnit.DAYS.between(LocalDate.parse(scheduledDate.trim()), LocalDate.now());
          daysLate = (int) Math.max(0, diff);
      } catch (DateTimeParseException ignored) {}

      updateSeniorNextRxDate(oscaId, fullName, scheduledDate, picked.toString(),
              "RESCHEDULED", daysLate, noteText, "Prescription pickup rescheduled!");
    }//GEN-LAST:event_btnRescheduleRxActionPerformed

    private void miExportCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miExportCsvActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_miExportCsvActionPerformed

    private void updateSeniorNextRxDate(String oscaId, String fullName, String scheduledDate,
            String newDateIso, String eventType, int daysLate, String histNote, String title) {
        updateSeniorNextRxDate(oscaId, fullName, scheduledDate, newDateIso,
                eventType, daysLate, histNote, title, -1, null);
    }

    private void updateSeniorNextRxDate(String oscaId, String fullName, String scheduledDate,
            String newDateIso, String eventType, int daysLate, String histNote, String title,
            int seniorId, List<MedicineDAO.DispensedItem> dispensedItems) {
        String updateSql = "UPDATE senior_citizens SET next_prescription_date = ? WHERE osca_id = ?";
        String histSql = "INSERT INTO pickup_history "
                + "(osca_id, scheduled_date, action_date, event_type, days_late, notes, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setString(1, newDateIso);
                    pstmt.setString(2, oscaId);
                    pstmt.executeUpdate();
                }
                int pickupId = -1;
                try (PreparedStatement hstmt = conn.prepareStatement(histSql, Statement.RETURN_GENERATED_KEYS)) {
                    hstmt.setString(1, oscaId);
                    hstmt.setString(2, scheduledDate);
                    hstmt.setString(3, LocalDate.now().toString());
                    hstmt.setString(4, eventType);
                    hstmt.setInt(5, daysLate);
                    hstmt.setString(6, histNote);
                    hstmt.setString(7, currentUsername + " (" + currentRole + ")");
                    hstmt.executeUpdate();
                    try (ResultSet keys = hstmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            pickupId = keys.getInt(1);
                        }
                    }
                }
                if (pickupId > 0 && seniorId > 0 && dispensedItems != null && !dispensedItems.isEmpty()) {
                    MedicineDAO.saveDispenseLog(conn, pickupId, seniorId, dispensedItems);
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }

            String dispensedSummary = MedicineDAO.formatDispensedSummary(dispensedItems);
            String auditMsg = fullName + " — " + histNote
                    + (dispensedSummary.isEmpty() ? "" : " | Given: " + dispensedSummary);
            SecurityUtil.logAudit(currentUsername, currentRole, eventType, oscaId, auditMsg);

            String givenLine = dispensedSummary.isEmpty() ? "" : "\nMedicines Given: " + dispensedSummary;
            JOptionPane.showMessageDialog(this,
                    title + "\n\nSenior: " + fullName + givenLine + "\nNew Return Date: " + newDateIso,
                    "Updated", JOptionPane.INFORMATION_MESSAGE);

            if (selectedSeniorId > 0
                    && (selectedSeniorId == seniorId || oscaId.equals(txtOscaId.getText().trim()))) {
                txtNextDate.setText(newDateIso);
            }
            loadNoticesData();
            loadSeniorsData(txtSearch.getText().trim());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update return date: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateFormInputs() {
        String oscaId = txtOscaId.getText().trim();
        String fullName = txtFullName.getText().trim();
        String birthDate = getSelectedBirthDate();
        String contact = txtContact.getText().trim();
        String nextDate = txtNextDate.getText().trim();

        if (oscaId.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both OSCA ID and Full Name.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (birthDate.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select Month, Day, and Year for Birth Date.",
                    "Missing Birth Date", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (cbZone.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a Purok in Barangay Labrador.",
                    "Missing Purok", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        int age = calculateAge(birthDate);
        if (age < 0) {
            JOptionPane.showMessageDialog(this,
                    "Birth Date cannot be in the future.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (age < 60) {
            JOptionPane.showMessageDialog(this,
                    "Calculated age is " + age + ". Senior citizens must be at least 60 years old.",
                    "Age Requirement", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!contact.isEmpty() && !contact.matches("^09\\d{9}$")) {
            JOptionPane.showMessageDialog(this,
                    "Contact Number must be 11 digits starting with 09 (e.g., 09171234567).",
                    "Invalid Contact Number", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!nextDate.isEmpty()) {
            try {
                LocalDate.parse(nextDate);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                        "Invalid Next Prescription Date. Please use the Calendar Picker or preset buttons.",
                        "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        return true;
    }
    
    private String getCellText(DefaultTableModel model, int row, int col) {
        Object val = model.getValueAt(row, col);
        return (val == null) ? "" : val.toString();
    }
    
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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainDashboard().setVisible(true));
    }
    
    private boolean updatingBirthDays = false;
    
    private void initImprovedFormControls() {
        // 1. Setup Birth Date Dropdowns (Month, Day, Year)
// 1. Setup Birth Date Dropdowns (Month, Day, Year)  <-- RESTORED HERE
        String[] months = {
            "-- Month --", "01 - Jan", "02 - Feb", "03 - Mar", "04 - Apr",
            "05 - May", "06 - Jun", "07 - Jul", "08 - Aug",
            "09 - Sep", "10 - Oct", "11 - Nov", "12 - Dec"
        };
        cbBirthMonth.setModel(new DefaultComboBoxModel<>(months));

        DefaultComboBoxModel<String> yearModel = new DefaultComboBoxModel<>();
        yearModel.addElement("-- Year --");
        int currentYear = LocalDate.now().getYear();
        // Start from currentYear down to 1915 so 60+ validation still fires if Sir tests a younger age!
        for (int y = currentYear; y >= 1915; y--) {
            yearModel.addElement(String.valueOf(y));
        }
        cbBirthYear.setModel(yearModel);
        updateBirthDayList();

        cbBirthMonth.addActionListener(e -> {
            updateBirthDayList();
            updateAgePreview();
        });
        cbBirthYear.addActionListener(e -> {
            updateBirthDayList();
            updateAgePreview();
        });
        cbBirthDay.addActionListener(e -> {
            if (!updatingBirthDays) {
                updateAgePreview();
            }
        });

        // 2. Setup Barangay Labrador Purok Dropdown
        String[] puroks = {
            "-- Select Purok --",
            "Purok 1",
            "Purok 2",
            "Purok 3",
            "Purok 4",
            "Purok 5",
            "Purok 6",
            "Purok 7"
        };
        cbZone.setModel(new DefaultComboBoxModel<>(puroks));
        
                // 3b. Maintenance Medicines field becomes read-only summary — clicking opens MedicationsFrame
        txtMeds.setEditable(false);
        txtMeds.setBackground(new Color(245, 248, 252));
        txtMeds.setForeground(new Color(26, 82, 148));
        txtMeds.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        txtMeds.setToolTipText("Click to open Maintenance Medicines manager for the selected senior");
        txtMeds.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (selectedSeniorId > 0) {
                    openMedicationsForSenior(selectedSeniorId, txtOscaId.getText().trim(), txtFullName.getText().trim());
                } else {
                    JOptionPane.showMessageDialog(MainDashboard.this,
                            "Save the new senior record first, then you will be prompted to add medicines.\n"
                            + "Or click an existing senior in the table to manage their medicines.",
                            "Manage Medicines", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        // 3c. Update Quick Rx Preset buttons to reflect the 1-week (7-day) early refill rule
        // 3c. Update Quick Rx Preset buttons to reflect scaled early refill rule
        btnRx7.setText("7d");
        btnRx7.setToolTipText("7-day (1-week) supply minus 2-day buffer = return in 5 days");
        btnRx15.setText("15d");
        btnRx15.setToolTipText("15-day supply minus 7-day buffer = return in 8 days");
        btnRx30.setText("30d");
        btnRx30.setToolTipText("30-day supply (e.g., Losartan) minus 7-day buffer = return in 23 days");
        jLabel13.setText("Next Prescription Date (early-refill presets):");
        
        // 3. Make Next Prescription Date read-only
        
        // 3. Make Next Prescription Date read-only (must use Calendar Picker or Preset Buttons)
        txtNextDate.setEditable(false);
        txtNextDate.setBackground(Color.WHITE);

        // 4. Bonus Guard: Contact Number accepts digits only (max 11 digits)
        txtContact.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                } else if (Character.isDigit(c) && txtContact.getText().length() >= 11) {
                    e.consume();
                }
            }
        });

        // 5. Setup Purok Filter Dropdown next to Search  <-- MOVED HERE
        String[] filterPuroks = {
            "All Puroks",
            "Purok 1", "Purok 2", "Purok 3", "Purok 4",
            "Purok 5", "Purok 6", "Purok 7"
        };
        cbFilterPurok.setModel(new DefaultComboBoxModel<>(filterPuroks));
        cbFilterPurok.addActionListener(e -> {
            currentPage = 1;
            loadSeniorsData(txtSearch.getText().trim());
        });

        // Search Debounce: waits 250ms after user stops typing before querying DB
        searchDebounceTimer = new Timer(250, e -> {
            currentPage = 1;
            loadSeniorsData(txtSearch.getText().trim());
        });
        searchDebounceTimer.setRepeats(false);
        // 6. Polish Table Appearance, Numeric Sorting & Rx Due Highlighting  <-- REPLACED OLD STEP 5
        styleAndConfigureSeniorsTable();
        setRecordButtonState(false);
        
        // 7. Setup Notices Status Filter & Urgency Color Styling
        String[] noticeFilters = {
            "All Notices", "Overdue Only", "Due Today", "Upcoming (1-7d)"
        };
        cbNoticeFilter.setModel(new DefaultComboBoxModel<>(noticeFilters));
        cbNoticeFilter.addActionListener(e -> applyNoticeFilter());
        styleAndConfigureNoticesTable();
        
        jLabel20.setText("OVERDUE & DUE (0 - 7 DAYS)");
        btnDelete.setText("ARCHIVE");
txtSlipPreview.setLineWrap(true);
        txtSlipPreview.setWrapStyleWord(true);
        txtReportSummary.setLineWrap(true);
        txtReportSummary.setWrapStyleWord(true);
        initReportActionBar();
        attachTableContextMenus();
    }

    private void initReportActionBar() {
        javax.swing.JButton btnCopyReport = new javax.swing.JButton("COPY REPORT");
        btnCopyReport.setBackground(new Color(95, 108, 123));
        btnCopyReport.setForeground(Color.WHITE);
        btnCopyReport.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCopyReport.setPreferredSize(new java.awt.Dimension(150, 42));
        btnCopyReport.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCopyReport.addActionListener(e -> BackupExportUtil.copySummaryReport(
                this, txtReportSummary.getText(), currentUsername, currentRole));

        javax.swing.JButton btnExportReport = new javax.swing.JButton("EXPORT REPORT");
        btnExportReport.setBackground(new Color(217, 119, 6));
        btnExportReport.setForeground(Color.WHITE);
        btnExportReport.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExportReport.setPreferredSize(new java.awt.Dimension(165, 42));
        btnExportReport.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExportReport.addActionListener(e -> {
            Object[] options = isNurseOrAdmin()
                    ? new Object[]{"Save Summary Report (.txt)", "Export Master List (.csv / Excel)", "Cancel"}
                    : new Object[]{"Save Summary Report (.txt)", "Cancel"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Choose what you want to export:",
                    "Export Report",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);
            if (choice == 0) {
                BackupExportUtil.exportSummaryReportToFile(
                        this, txtReportSummary.getText(), currentUsername, currentRole);
            } else if (isNurseOrAdmin() && choice == 1) {
                BackupExportUtil.exportSeniorsToCSV(this, currentUsername, currentRole);
            }
        });

        btnPrintSummary.setPreferredSize(new java.awt.Dimension(205, 42));
        btnPrintMaster.setPreferredSize(new java.awt.Dimension(185, 42));

        javax.swing.JPanel reportActionBar = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 4));
        reportActionBar.setBackground(Color.WHITE);
        reportActionBar.add(btnCopyReport);
        reportActionBar.add(btnExportReport);
        reportActionBar.add(btnPrintSummary);
        reportActionBar.add(btnPrintMaster);

        // Switch jPanel4 to BorderLayout so the buttons stay visible on all screen sizes
        jPanel4.removeAll();
        jPanel4.setLayout(new java.awt.BorderLayout(0, 8));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jScrollPane4.setMinimumSize(new java.awt.Dimension(100, 100));
        jScrollPane4.setPreferredSize(new java.awt.Dimension(100, 200));
        jPanel4.add(jScrollPane4, java.awt.BorderLayout.CENTER);
        jPanel4.add(reportActionBar, java.awt.BorderLayout.SOUTH);
        jPanel4.revalidate();
        jPanel4.repaint();
        
        getContentPane().removeAll();
        getContentPane().setLayout(new java.awt.BorderLayout(6, 0));
        getContentPane().add(jPanel1, java.awt.BorderLayout.WEST);
        getContentPane().add(mainCardPanel, java.awt.BorderLayout.CENTER);
        getContentPane().revalidate();
        getContentPane().repaint();
    }
    
    private boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(currentRole);
    }

    private boolean isNurseOrAdmin() {
        return "ADMIN".equalsIgnoreCase(currentRole) || "NURSE".equalsIgnoreCase(currentRole);
    }

    private void applyRolePermissions() {
        jLabel3.setText("<html><center>" + currentFullName + "<br><b>[" + currentRole + "]</b></center></html>");

        if (!isNurseOrAdmin()) {
            // BHW role: Read-only on Senior Records form; can still search, print slips, copy SMS, reschedule
            txtOscaId.setEditable(false);
            txtFullName.setEditable(false);
            cbBirthMonth.setEnabled(false);
            cbBirthDay.setEnabled(false);
            cbBirthYear.setEnabled(false);
            cbZone.setEnabled(false);
            txtContact.setEditable(false);
            txtMeds.setEditable(false);
            btnPickRxDate.setEnabled(false);
            btnRx7.setEnabled(false);
            btnRx15.setEnabled(false);
            btnRx30.setEnabled(false);
            btnRxClear.setEnabled(false);
            btnMarkPickedUp.setEnabled(false);
            btnMarkPickedUp.setToolTipText("Nurse or Admin role required to dispense/mark picked up");
        }
        if (!isAdmin()) {
            btnDelete.setToolTipText("Admin role required to archive senior records");
        }
        setRecordButtonState(false);
    }
    
    

    private void attachTableContextMenus() {
        JPopupMenu seniorsPopup = new JPopupMenu();
        JMenuItem miHist1 = new JMenuItem("View Pickup History...");
        miHist1.addActionListener(e -> openSelectedSeniorHistory());
        seniorsPopup.add(miHist1);
        tblSeniors.setComponentPopupMenu(seniorsPopup);

        JPopupMenu noticesPopup = new JPopupMenu();
        JMenuItem miHist2 = new JMenuItem("View Pickup History...");
        miHist2.addActionListener(e -> openSelectedSeniorHistory());
        JMenuItem miSms = new JMenuItem("Copy SMS Reminder to Clipboard");
        miSms.addActionListener(e -> copySelectedNoticeSms());
        noticesPopup.add(miHist2);
        noticesPopup.add(miSms);
        
        JMenuItem miMeds2 = new JMenuItem("Manage / View Maintenance Medicines...");
        miMeds2.addActionListener(e -> openSelectedSeniorMedications());
        noticesPopup.add(miMeds2);
        tblNotices.setComponentPopupMenu(noticesPopup);
        
        JMenuItem miMeds1 = new JMenuItem("Manage / View Maintenance Medicines...");
        miMeds1.addActionListener(e -> openSelectedSeniorMedications());
        seniorsPopup.add(miMeds1);
    }
    
    private void openMedicationsForSenior(int seniorId, String oscaId, String fullName) {
    if (seniorId <= 0) {
        JOptionPane.showMessageDialog(this,
                "Save the senior record first or select an existing senior from the table to manage medicines.",
                "Select a Senior First", JOptionPane.INFORMATION_MESSAGE);
        return;
    }
    Runnable refreshAfterMeds = () -> {
        loadSeniorsData(txtSearch.getText().trim());
        loadNoticesData();
        generateReportSummary();
        // Refresh the form's read-only txtMeds if this senior is currently selected
        if (selectedSeniorId == seniorId) {
            try (Connection conn = DatabaseConnection.connect();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT maintenance_meds, next_prescription_date FROM senior_citizens WHERE id = ?")) {
                ps.setInt(1, seniorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String m = rs.getString("maintenance_meds");
                        String d = rs.getString("next_prescription_date");
                        txtMeds.setText(m == null ? "" : m);
                        txtNextDate.setText(d == null ? "" : d);
                    }
                }
            } catch (SQLException ignored) {}
        }
    };
    MedicationsFrame.openWindow(seniorId, oscaId, fullName, currentUsername, currentRole, refreshAfterMeds);
}

    private void openSelectedSeniorMedications() {
        if (cardNotices.isShowing() && tblNotices.getSelectedRow() >= 0) {
            int row = tblNotices.convertRowIndexToModel(tblNotices.getSelectedRow());
            DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
            String oscaId = getCellText(model, row, 0);
            String fullName = getCellText(model, row, 1);
            int sid = noticeSeniorIdMap.getOrDefault(oscaId, -1);
            openMedicationsForSenior(sid, oscaId, fullName);
            return;
        }
        if (tblSeniors.getSelectedRow() >= 0) {
            int row = tblSeniors.convertRowIndexToModel(tblSeniors.getSelectedRow());
            DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();
            int sid = Integer.parseInt(model.getValueAt(row, 0).toString());
            openMedicationsForSenior(sid, getCellText(model, row, 1), getCellText(model, row, 2));
            return;
        }
        if (selectedSeniorId > 0) {
            openMedicationsForSenior(selectedSeniorId, txtOscaId.getText().trim(), txtFullName.getText().trim());
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Please select a senior citizen row first.",
                "No Senior Selected", JOptionPane.WARNING_MESSAGE);
    }
    

    private void openSelectedSeniorHistory() {
        if (cardNotices.isShowing() && tblNotices.getSelectedRow() >= 0) {
            int row = tblNotices.convertRowIndexToModel(tblNotices.getSelectedRow());
            DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
            new PickupHistoryFrame(getCellText(model, row, 0), getCellText(model, row, 1)).setVisible(true);
            return;
        }
        if (tblSeniors.getSelectedRow() >= 0) {
            int row = tblSeniors.convertRowIndexToModel(tblSeniors.getSelectedRow());
            DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();
            new PickupHistoryFrame(getCellText(model, row, 1), getCellText(model, row, 2)).setVisible(true);
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Please select a senior citizen row in Senior Records or Notices first.",
                "No Senior Selected", JOptionPane.WARNING_MESSAGE);
    }

    private void copySelectedNoticeSms() {
        int viewRow = tblNotices.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please open NOTICES and select a senior row first.",
                    "No Notice Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tblNotices.convertRowIndexToModel(viewRow);
        DefaultTableModel model = (DefaultTableModel) tblNotices.getModel();
        String oscaId = getCellText(model, row, 0);
        String fullName = getCellText(model, row, 1);
        String meds = getCellText(model, row, 3);
        String rxDate = getCellText(model, row, 4);
        String status = getCellText(model, row, 5);
        String contact = noticeContactMap.getOrDefault(oscaId, "None on file");

        BackupExportUtil.copySmsReminder(this, oscaId, fullName, contact, meds, rxDate, status,
                currentUsername, currentRole);
    }
    
    
     private void styleAndConfigureNoticesTable() {
        tblNotices.getTableHeader().setReorderingAllowed(false);
        tblNotices.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblNotices.getTableHeader().setForeground(new Color(15, 52, 96));
        tblNotices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNotices.setShowGrid(true);

        if (tblNotices.getColumnCount() >= 6) {
            int[] widths = {115, 165, 70, 210, 95, 130};
            for (int i = 0; i < widths.length; i++) {
                tblNotices.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }

        tblNotices.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (column == 2 || column == 4 || column == 5) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                setFont(new Font("Segoe UI", Font.PLAIN, 13));

                if (!isSelected) {
                    Color stripe = (row % 2 == 0) ? Color.WHITE : new Color(245, 248, 252);
                    c.setBackground(stripe);
                    c.setForeground(new Color(30, 35, 45));

                    if (column == 5 && value != null) {
                        String status = value.toString();
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                        if (status.startsWith("OVERDUE")) {
                            c.setBackground(new Color(255, 226, 226));
                            c.setForeground(new Color(180, 30, 30));
                        } else if (status.equals("DUE TODAY")) {
                            c.setBackground(new Color(255, 243, 205));
                            c.setForeground(new Color(160, 95, 0));
                        } else {
                            c.setBackground(new Color(224, 245, 230));
                            c.setForeground(new Color(24, 120, 60));
                        }
                    }
                }
                
                            if (column == 3) {
                                String fullMeds = (value == null) ? "" : value.toString();
                                setToolTipText(MedicineDAO.buildTooltipHtml(fullMeds));
                                setText(MedicineDAO.formatCompactDisplay(fullMeds, isNurseOrAdmin()));
                                if (!isSelected) {
                                    c.setForeground(new Color(26, 82, 148));
                                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                                }
                            } else {
                                setToolTipText(null);
                            }

                            return c;
                        }
                    });

                        tblNotices.getSelectionModel().addListSelectionListener(e -> {
                            if (!e.getValueIsAdjusting()) {
                                updateSlipPreviewForSelectedNotice();
                            }
                        });

                        tblNotices.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                                    @Override
                                    public void mouseMoved(java.awt.event.MouseEvent e) {
                                        int col = tblNotices.columnAtPoint(e.getPoint());
                                        tblNotices.setCursor(col == 3
                                                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                                : Cursor.getDefaultCursor());
                        }
                    });
                }
                
     
                private void styleAndConfigureSeniorsTable() {
        // Prevent dragging columns out of order & restrict to single-row selection
        tblSeniors.getTableHeader().setReorderingAllowed(false);
        tblSeniors.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblSeniors.getTableHeader().setForeground(new Color(15, 52, 96));
        tblSeniors.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSeniors.setShowGrid(true);

        // Set balanced column widths
        if (tblSeniors.getColumnCount() >= 9) {
            int[] widths = {45, 130, 160, 95, 45, 70, 105, 155, 95};
            for (int i = 0; i < widths.length; i++) {
                tblSeniors.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }

        // Enable click-to-sort with true numeric sorting on ID (col 0) and Age (col 4)
        DefaultTableModel model = (DefaultTableModel) tblSeniors.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        Comparator<Object> intComparator = (a, b) -> {
            int n1 = (a == null || a.toString().isEmpty()) ? 0 : Integer.parseInt(a.toString());
            int n2 = (b == null || b.toString().isEmpty()) ? 0 : Integer.parseInt(b.toString());
            return Integer.compare(n1, n2);
        };
        sorter.setComparator(0, intComparator);
        sorter.setComparator(4, intComparator);
        tblSeniors.setRowSorter(sorter);

        // Zebra striping, column alignment, and Overdue / Due Soon highlighting on Next Rx Date
        tblSeniors.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Center short/numeric columns; left-align text columns
                if (column == 0 || column == 3 || column == 4 || column == 5 || column == 8) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                setFont(new Font("Segoe UI", Font.PLAIN, 13));

                if (!isSelected) {
                    Color stripe = (row % 2 == 0) ? Color.WHITE : new Color(245, 248, 252);
                    c.setBackground(stripe);
                    c.setForeground(new Color(30, 35, 45));

                    // Highlight Next Rx Date column (col 8) if Overdue or Due within 7 days
                    if (column == 8 && value != null && !value.toString().trim().isEmpty()) {
                        try {
                            LocalDate rxDate = LocalDate.parse(value.toString().trim());
                            long days = ChronoUnit.DAYS.between(LocalDate.now(), rxDate);
                            if (days < 0) {
                                c.setBackground(new Color(255, 226, 226));
                                c.setForeground(new Color(180, 30, 30));
                                setFont(new Font("Segoe UI", Font.BOLD, 13));
                            } else if (days <= 7) {
                                c.setBackground(new Color(255, 243, 205));
                                c.setForeground(new Color(160, 95, 0));
                                setFont(new Font("Segoe UI", Font.BOLD, 13));
                            }
                        } catch (DateTimeParseException ignored) {
                        }
                    }
                }

                if (column == 7) {
                    String fullMeds = (value == null) ? "" : value.toString();
                    setToolTipText(MedicineDAO.buildTooltipHtml(fullMeds));
                    if (!printingMasterList) {
                        setText(MedicineDAO.formatCompactDisplay(fullMeds, isNurseOrAdmin()));
                        if (!isSelected) {
                            c.setForeground(new Color(26, 82, 148));
                            setFont(new Font("Segoe UI", Font.BOLD, 12));
                        }
                    }
                } else {
                    setToolTipText(null);
                }

                return c;
            }
        });

        tblSeniors.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int col = tblSeniors.columnAtPoint(e.getPoint());
                tblSeniors.setCursor(col == 7
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
    }
        

    private void updateBirthDayList() {
        updatingBirthDays = true;
        int prevDayIndex = cbBirthDay.getSelectedIndex();

        int month = cbBirthMonth.getSelectedIndex(); // 1..12 (0 = placeholder)
        int year = 2000; // default leap year until a real year is picked
        if (cbBirthYear.getSelectedIndex() > 0) {
            year = Integer.parseInt(cbBirthYear.getSelectedItem().toString());
        }

        int maxDays = (month >= 1 && month <= 12) ? YearMonth.of(year, month).lengthOfMonth() : 31;

        DefaultComboBoxModel<String> dayModel = new DefaultComboBoxModel<>();
        dayModel.addElement("-- Day --");
        for (int d = 1; d <= maxDays; d++) {
            dayModel.addElement(String.format("%02d", d));
        }
        cbBirthDay.setModel(dayModel);

        if (prevDayIndex > 0 && prevDayIndex <= maxDays) {
            cbBirthDay.setSelectedIndex(prevDayIndex);
        } else if (prevDayIndex > maxDays) {
            cbBirthDay.setSelectedIndex(maxDays);
        }
        updatingBirthDays = false;
    }
    
    private String getSelectedBirthDate() {
        if (cbBirthMonth.getSelectedIndex() <= 0
                || cbBirthDay.getSelectedIndex() <= 0
                || cbBirthYear.getSelectedIndex() <= 0) {
            return "";
        }
        int year = Integer.parseInt(cbBirthYear.getSelectedItem().toString());
        int month = cbBirthMonth.getSelectedIndex();
        int day = Integer.parseInt(cbBirthDay.getSelectedItem().toString());
        return String.format("%04d-%02d-%02d", year, month, day);
    }
    
    private void setBirthDateDropdowns(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            cbBirthMonth.setSelectedIndex(0);
            cbBirthYear.setSelectedIndex(0);
            updateBirthDayList();
            cbBirthDay.setSelectedIndex(0);
            updateAgePreview();
         return;
        }
        try {
            LocalDate date = LocalDate.parse(isoDate.trim());
            cbBirthYear.setSelectedItem(String.valueOf(date.getYear()));
            cbBirthMonth.setSelectedIndex(date.getMonthValue());
            updateBirthDayList();
            cbBirthDay.setSelectedItem(String.format("%02d", date.getDayOfMonth()));
            updateAgePreview();
        } catch (DateTimeParseException ex) {
            cbBirthMonth.setSelectedIndex(0);
            cbBirthDay.setSelectedIndex(0);
            cbBirthYear.setSelectedIndex(0);
            }
        }
    
    private void setRecordButtonState(boolean isRowSelected) {
        btnSave.setEnabled(isNurseOrAdmin() && !isRowSelected);
        btnUpdate.setEnabled(isNurseOrAdmin() && isRowSelected);
        btnDelete.setEnabled(isAdmin() && isRowSelected);
        }
    
    private void setNextRxDaysFromToday(int days) {
        txtNextDate.setText(LocalDate.now().plusDays(days).toString());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnMarkPickedUp;
    private javax.swing.JButton btnNextPage;
    private javax.swing.JButton btnNotices;
    private javax.swing.JButton btnPickRxDate;
    private javax.swing.JButton btnPrevPage;
    private javax.swing.JButton btnPrintMaster;
    private javax.swing.JButton btnPrintSlip;
    private javax.swing.JButton btnPrintSummary;
    private javax.swing.JButton btnRecords;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnRescheduleRx;
    private javax.swing.JButton btnRx15;
    private javax.swing.JButton btnRx30;
    private javax.swing.JButton btnRx7;
    private javax.swing.JButton btnRxClear;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JPanel cardNotices;
    private javax.swing.JPanel cardRecords;
    private javax.swing.JPanel cardReports;
    private javax.swing.JComboBox<String> cbBirthDay;
    private javax.swing.JComboBox<String> cbBirthMonth;
    private javax.swing.JComboBox<String> cbBirthYear;
    private javax.swing.JComboBox<String> cbFilterPurok;
    private javax.swing.JComboBox<String> cbNoticeFilter;
    private javax.swing.JComboBox<String> cbZone;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblNextDoctorVisit;
    private javax.swing.JLabel lblPageInfo;
    private javax.swing.JLabel lblStatDueSoon;
    private javax.swing.JLabel lblStatMeds;
    private javax.swing.JLabel lblStatTotal;
    private javax.swing.JPanel mainCardPanel;
    private javax.swing.JMenu menuAdmin;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuPatient;
    private javax.swing.JMenuItem miArchived;
    private javax.swing.JMenuItem miAudit;
    private javax.swing.JMenuItem miBackupSql;
    private javax.swing.JMenuItem miChangePass;
    private javax.swing.JMenuItem miCopySms;
    private javax.swing.JMenuItem miExportCsv;
    private javax.swing.JMenuItem miLogout;
    private javax.swing.JMenuItem miStaff;
    private javax.swing.JMenuItem miViewHistory;
    private javax.swing.JPanel noticesListCard;
    private javax.swing.JPanel slipPreviewCard;
    private javax.swing.JTable tblNotices;
    private javax.swing.JTable tblSeniors;
    private javax.swing.JTextField txtContact;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtMeds;
    private javax.swing.JTextField txtNextDate;
    private javax.swing.JTextField txtOscaId;
    private javax.swing.JTextArea txtReportSummary;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextArea txtSlipPreview;
    // End of variables declaration//GEN-END:variables
}
