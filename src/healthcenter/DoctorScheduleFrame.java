/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package healthcenter;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author USER
 */
public class DoctorScheduleFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DoctorScheduleFrame.class.getName());

    /**
     * Creates new form DoctorScheduleFrame
     */
    private static final Color COLOR_NAVY = new Color(15, 52, 96);
    private static final Color COLOR_BLUE = new Color(26, 82, 148);
    private static final Color COLOR_GREEN = new Color(34, 139, 87);
    private static final Color COLOR_RED = new Color(180, 43, 43);
    private static final Color COLOR_ORANGE = new Color(217, 119, 6);
    private static final Color COLOR_GREY = new Color(95, 108, 123);
    private static final Color COLOR_WHITE = new Color(255, 255, 255);
    private static final Color COLOR_TEXT_DARK = new Color(30, 35, 45);
    private static final Color COLOR_ZEBRA = new Color(245, 248, 252);
    private static final Color COLOR_DISABLED_BG = new Color(210, 215, 222);
    private static final Color COLOR_DISABLED_FG = new Color(120, 128, 138);

    private static final Color STATUS_SCHED_BG = new Color(220, 238, 255);
    private static final Color STATUS_SCHED_FG = new Color(26, 82, 148);
    private static final Color STATUS_ARRIVED_BG = new Color(224, 245, 230);
    private static final Color STATUS_ARRIVED_FG = new Color(24, 120, 60);
    private static final Color STATUS_CANCEL_BG = new Color(255, 226, 226);
    private static final Color STATUS_CANCEL_FG = new Color(180, 30, 30);
    private static final Color STATUS_WARN_BG = new Color(255, 243, 205);
    private static final Color STATUS_WARN_FG = new Color(160, 95, 0);

    private static final String DEFAULT_DOCTOR = "Dr. Ganna";
    private static final DateTimeFormatter ISO_DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter BANNER_DATE_FMT = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter ARRIVED_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.ENGLISH);

    private final String currentUsername;
    private final String currentRole;
    private final Runnable onDataChanged;

    private final List<ScheduleEntry> displayedEntries = new ArrayList<>();
    private ScheduleEntry selectedEntry = null;
    private int selectedScheduleId = -1;
    private String selectedStatus = "";
    private int latestLoadRequestId = 0;
    private boolean busy = false;

    public DoctorScheduleFrame() {
        this("admin", "ADMIN", null);
    }

    public DoctorScheduleFrame(String currentUsername, String currentRole, Runnable onDataChanged) {
        this.currentUsername = (currentUsername == null || currentUsername.isBlank())
                ? "admin" : currentUsername.trim();
        this.currentRole = (currentRole == null || currentRole.isBlank())
                ? "BHW" : currentRole.trim().toUpperCase();
        this.onDataChanged = onDataChanged;

        initComponents();
        initCustomControls();

        setTitle("Doctor Schedule - Barangay Labrador Health Center");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setSize(1240, 580);
        setMinimumSize(new java.awt.Dimension(980, 540));
        setLocationRelativeTo(null);

        loadScheduleData();
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblNextVisit = new javax.swing.JLabel();
        pnlMainBg = new javax.swing.JPanel();
        pnlFormCard = new javax.swing.JPanel();
        lblDoctorName = new javax.swing.JLabel();
        txtDoctorName = new javax.swing.JTextField();
        lblVisitDate = new javax.swing.JLabel();
        txtVisitDate = new javax.swing.JTextField();
        btnPickDate = new javax.swing.JButton();
        lblStartTime = new javax.swing.JLabel();
        spStartTime = new javax.swing.JSpinner();
        lblEndTime = new javax.swing.JLabel();
        spEndTime = new javax.swing.JSpinner();
        chkNoEndTime = new javax.swing.JCheckBox();
        lblNotes = new javax.swing.JLabel();
        txtNotes = new javax.swing.JTextField();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnCancelVisit = new javax.swing.JButton();
        btnMarkArrived = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnCopyNotice = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        lblFilter = new javax.swing.JLabel();
        cbScheduleFilter = new javax.swing.JComboBox<>();
        lblRecordCount = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSchedule = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Doctor Schedule - Barangay Labrador Health Center");
        setPreferredSize(new java.awt.Dimension(1240, 580));

        pnlHeader.setBackground(new java.awt.Color(15, 52, 96));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Doctor Schedule - Barangay Labrador Health Center");

        lblNextVisit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNextVisit.setForeground(new java.awt.Color(173, 216, 255));
        lblNextVisit.setText("Loading next doctor visit...");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblNextVisit, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNextVisit)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlMainBg.setBackground(new java.awt.Color(244, 246, 249));

        pnlFormCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 225, 232)));
        pnlFormCard.setForeground(new java.awt.Color(30, 35, 45));

        lblDoctorName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDoctorName.setForeground(new java.awt.Color(30, 35, 45));
        lblDoctorName.setText("Doctor Name:");

        lblVisitDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblVisitDate.setForeground(new java.awt.Color(30, 35, 45));
        lblVisitDate.setText("Visit Date:");

        txtVisitDate.setEditable(false);
        txtVisitDate.setBackground(new java.awt.Color(255, 255, 255));
        txtVisitDate.setForeground(new java.awt.Color(30, 35, 45));

        btnPickDate.setBackground(new java.awt.Color(26, 82, 148));
        btnPickDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPickDate.setForeground(new java.awt.Color(255, 255, 255));
        btnPickDate.setText("Pick");
        btnPickDate.addActionListener(this::btnPickDateActionPerformed);

        lblStartTime.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStartTime.setForeground(new java.awt.Color(30, 35, 45));
        lblStartTime.setText("Start Time:");

        spStartTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblEndTime.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEndTime.setText("End Time (optional):");

        spEndTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        chkNoEndTime.setBackground(new java.awt.Color(255, 255, 255));
        chkNoEndTime.setForeground(new java.awt.Color(30, 35, 45));
        chkNoEndTime.setText("No end time");
        chkNoEndTime.addActionListener(this::chkNoEndTimeActionPerformed);

        lblNotes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNotes.setForeground(new java.awt.Color(30, 35, 45));
        lblNotes.setText("Notes:");

        txtNotes.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnSave.setBackground(new java.awt.Color(34, 139, 87));
        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSave.setForeground(new java.awt.Color(255, 255, 255));
        btnSave.setText("SAVE");
        btnSave.addActionListener(this::btnSaveActionPerformed);

        btnUpdate.setBackground(new java.awt.Color(26, 82, 148));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("UPDATE");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnCancelVisit.setBackground(new java.awt.Color(180, 43, 43));
        btnCancelVisit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelVisit.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelVisit.setText("CANCEL VISIT");
        btnCancelVisit.addActionListener(this::btnCancelVisitActionPerformed);

        btnMarkArrived.setBackground(new java.awt.Color(26, 82, 148));
        btnMarkArrived.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMarkArrived.setForeground(new java.awt.Color(255, 255, 255));
        btnMarkArrived.setText("MARK ARRIVED");
        btnMarkArrived.addActionListener(this::btnMarkArrivedActionPerformed);

        btnClear.setBackground(new java.awt.Color(95, 108, 123));
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setText("CLEAR");
        btnClear.addActionListener(this::btnClearActionPerformed);

        btnCopyNotice.setBackground(new java.awt.Color(217, 119, 6));
        btnCopyNotice.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCopyNotice.setForeground(new java.awt.Color(255, 255, 255));
        btnCopyNotice.setText("COPY NOTICE");
        btnCopyNotice.addActionListener(this::btnCopyNoticeActionPerformed);

        javax.swing.GroupLayout pnlFormCardLayout = new javax.swing.GroupLayout(pnlFormCard);
        pnlFormCard.setLayout(pnlFormCardLayout);
        pnlFormCardLayout.setHorizontalGroup(
            pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormCardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblNotes)
                        .addComponent(lblDoctorName)
                        .addComponent(lblVisitDate)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFormCardLayout.createSequentialGroup()
                            .addComponent(txtVisitDate)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnPickDate, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(txtDoctorName)
                        .addComponent(lblStartTime)
                        .addComponent(spStartTime)
                        .addComponent(lblEndTime)
                        .addGroup(pnlFormCardLayout.createSequentialGroup()
                            .addComponent(spEndTime, javax.swing.GroupLayout.DEFAULT_SIZE, 181, Short.MAX_VALUE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(chkNoEndTime)
                            .addGap(39, 39, 39))
                        .addComponent(txtNotes))
                    .addGroup(pnlFormCardLayout.createSequentialGroup()
                        .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormCardLayout.createSequentialGroup()
                        .addComponent(btnMarkArrived, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCancelVisit, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlFormCardLayout.createSequentialGroup()
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCopyNotice, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        pnlFormCardLayout.setVerticalGroup(
            pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblDoctorName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDoctorName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblVisitDate)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtVisitDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPickDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStartTime)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spStartTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblEndTime)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(spEndTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkNoEndTime))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNotes)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMarkArrived, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelVisit, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCopyNotice, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 225, 232)));

        lblFilter.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFilter.setForeground(new java.awt.Color(30, 35, 45));
        lblFilter.setText("Show:");

        cbScheduleFilter.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cbScheduleFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Upcoming", "Past", "All" }));
        cbScheduleFilter.addActionListener(this::cbScheduleFilterActionPerformed);

        lblRecordCount.setForeground(new java.awt.Color(95, 108, 123));
        lblRecordCount.setText("0 visit(s)");

        tblSchedule.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Date", "Day", "Start", "End", "Doctor", "Status", "Arrived At", "Notes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSchedule.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblScheduleMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSchedule);

        javax.swing.GroupLayout pnlTableCardLayout = new javax.swing.GroupLayout(pnlTableCard);
        pnlTableCard.setLayout(pnlTableCardLayout);
        pnlTableCardLayout.setHorizontalGroup(
            pnlTableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTableCardLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlTableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlTableCardLayout.createSequentialGroup()
                        .addComponent(lblFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbScheduleFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblRecordCount))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 817, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        pnlTableCardLayout.setVerticalGroup(
            pnlTableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTableCardLayout.createSequentialGroup()
                .addGroup(pnlTableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTableCardLayout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(pnlTableCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblFilter)
                            .addComponent(cbScheduleFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTableCardLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblRecordCount)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 376, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(76, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlMainBgLayout = new javax.swing.GroupLayout(pnlMainBg);
        pnlMainBg.setLayout(pnlMainBgLayout);
        pnlMainBgLayout.setHorizontalGroup(
            pnlMainBgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainBgLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(pnlFormCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlTableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlMainBgLayout.setVerticalGroup(
            pnlMainBgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainBgLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlMainBgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlFormCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTableCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    private void cbScheduleFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbScheduleFilterActionPerformed
        // TODO add your handling code here:
        clearForm();
        loadScheduleData();
    }//GEN-LAST:event_cbScheduleFilterActionPerformed

    private void btnPickDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPickDateActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        LocalDate initial = null;
        String currentText = txtVisitDate.getText().trim();
        if (!currentText.isEmpty()) {
            try {
                initial = LocalDate.parse(currentText, ISO_DATE_FMT);
            } catch (DateTimeParseException ignored) {
            }
        }
        LocalDate picked = CalendarPickerDialog.showDialog(this, initial, false);
        if (picked != null) {
            txtVisitDate.setText(picked.format(ISO_DATE_FMT));
        }
    }//GEN-LAST:event_btnPickDateActionPerformed

    private void chkNoEndTimeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkNoEndTimeActionPerformed
        // TODO add your handling code here:
        spEndTime.setEnabled(canEdit() && !busy && !chkNoEndTime.isSelected());
    }//GEN-LAST:event_chkNoEndTimeActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        if (busy) {
            return;
        }
        ValidatedInput input = validateForm();
        if (input == null) {
            return;
        }
        saveOrUpdateVisit(-1, input);
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        if (busy) {
            return;
        }
        if (selectedScheduleId == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please click a schedule row in the table first.",
                    "No Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"SCHEDULED".equalsIgnoreCase(selectedStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Only SCHEDULED visits can be updated.",
                    "Cannot Update Visit", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ValidatedInput input = validateForm();
        if (input == null) {
            return;
        }
        saveOrUpdateVisit(selectedScheduleId, input);
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnMarkArrivedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkArrivedActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        if (busy) {
            return;
        }
        if (selectedEntry == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a scheduled visit first.",
                    "No Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"SCHEDULED".equalsIgnoreCase(selectedEntry.status)) {
            JOptionPane.showMessageDialog(this,
                    "Only SCHEDULED visits can be marked as ARRIVED.",
                    "Invalid Status", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedEntry.visitDate.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "Cannot mark a future visit (" + selectedEntry.visitDate.format(ISO_DATE_FMT) + ") as ARRIVED yet.\n"
                    + "You can mark arrival on or after the scheduled visit date.",
                    "Future Visit Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final ScheduleEntry entry = selectedEntry;
        final String dateStr = entry.visitDate.format(ISO_DATE_FMT);
        final String timeLabel = entry.startTime.format(TIME_FMT);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark " + entry.doctorName + " as ARRIVED for " + dateStr + " (" + timeLabel + ")?",
                "Confirm Doctor Arrival", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        new SwingWorker<ActionResult, Void>() {
            @Override
            protected ActionResult doInBackground() {
                String sql = "UPDATE doctor_schedule SET status = 'ARRIVED', arrived_at = NOW() "
                           + "WHERE id = ? AND status = 'SCHEDULED'";
                try (Connection conn = DatabaseConnection.connect();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, entry.id);
                    if (pstmt.executeUpdate() == 0) {
                        return ActionResult.fail("This visit is no longer SCHEDULED. Refreshing the list.");
                    }
                    SecurityUtil.logAudit(currentUsername, currentRole, "DOCTOR_ARRIVED", "",
                            "Marked arrived: " + entry.doctorName + " (" + dateStr + " " + timeLabel + ")");
                    return ActionResult.ok("Doctor marked as ARRIVED!");
                } catch (SQLException e) {
                    return ActionResult.fail("Database Error: " + e.getMessage());
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                finishMutation(this, "Arrival Recorded");
            }
        }.execute();
    }//GEN-LAST:event_btnMarkArrivedActionPerformed

    private void btnCancelVisitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelVisitActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        if (busy) {
            return;
        }
        if (selectedEntry == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a doctor visit to cancel first.",
                    "No Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("CANCELLED".equalsIgnoreCase(selectedEntry.status)) {
            JOptionPane.showMessageDialog(this,
                    "This visit is already CANCELLED.",
                    "Already Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        final ScheduleEntry entry = selectedEntry;
        final String dateStr = entry.visitDate.format(ISO_DATE_FMT);
        final String timeLabel = entry.startTime.format(TIME_FMT);
        final String arrivedNote = "ARRIVED".equalsIgnoreCase(entry.status)
                ? "\n(Note: This visit is currently marked ARRIVED.)" : "";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel doctor visit for " + entry.doctorName + " on " + dateStr + " (" + timeLabel + ")?" + arrivedNote,
                "Confirm Cancel Visit", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        new SwingWorker<ActionResult, Void>() {
            @Override
            protected ActionResult doInBackground() {
                String sql = "UPDATE doctor_schedule SET status = 'CANCELLED' "
                           + "WHERE id = ? AND status <> 'CANCELLED'";
                try (Connection conn = DatabaseConnection.connect();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, entry.id);
                    if (pstmt.executeUpdate() == 0) {
                        return ActionResult.fail("This visit could not be cancelled (already cancelled or removed).");
                    }
                    SecurityUtil.logAudit(currentUsername, currentRole, "CANCEL_DOCTOR_VISIT", "",
                            "Cancelled visit: " + entry.doctorName + " (" + dateStr + " " + timeLabel + ")");
                    return ActionResult.ok("Doctor visit cancelled.");
                } catch (SQLException e) {
                    return ActionResult.fail("Database Error: " + e.getMessage());
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                finishMutation(this, "Visit Cancelled");
            }
        }.execute();
    }//GEN-LAST:event_btnCancelVisitActionPerformed

    private void tblScheduleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblScheduleMouseClicked
        // TODO add your handling code here:
        if (busy) {
            return;
        }
        int viewRow = tblSchedule.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblSchedule.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= displayedEntries.size()) {
            return;
        }
        ScheduleEntry entry = displayedEntries.get(modelRow);
        selectedEntry = entry;
        selectedScheduleId = entry.id;
        selectedStatus = entry.status;

        txtDoctorName.setText(entry.doctorName);
        txtVisitDate.setText(entry.visitDate.format(ISO_DATE_FMT));
        setSpinnerTime(spStartTime, entry.startTime);
        if (entry.endTime == null) {
            chkNoEndTime.setSelected(true);
            setSpinnerTime(spEndTime, LocalTime.of(12, 0));
        } else {
            chkNoEndTime.setSelected(false);
            setSpinnerTime(spEndTime, entry.endTime);
        }
        txtNotes.setText(entry.notes == null ? "" : entry.notes);
        updateButtonStates();
    }//GEN-LAST:event_tblScheduleMouseClicked

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnCopyNoticeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCopyNoticeActionPerformed
        // TODO add your handling code here:
        
        if (!canEdit()) {
            showPermissionDenied();
            return;
        }
        if (busy) {
            return;
        }
        if (selectedEntry == null || !"SCHEDULED".equalsIgnoreCase(selectedEntry.status)) {
            JOptionPane.showMessageDialog(this,
                    "Please select a SCHEDULED doctor visit row first.",
                    "No Scheduled Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedEntry.visitDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "This visit date has already passed.\nPlease select an upcoming SCHEDULED visit to announce.",
                    "Past Visit Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BackupExportUtil.copyDoctorVisitAnnouncement(this,
                selectedEntry.doctorName,
                selectedEntry.visitDate,
                selectedEntry.startTime,
                selectedEntry.endTime,
                currentUsername,
                currentRole);
    }//GEN-LAST:event_btnCopyNoticeActionPerformed

    private void initCustomControls() {
                // Replace the fixed-width header layout so the "Next visit" text is never cut off
        pnlHeader.removeAll();
        pnlHeader.setLayout(new javax.swing.BoxLayout(pnlHeader, javax.swing.BoxLayout.Y_AXIS));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNextVisit.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlHeader.add(lblTitle);
        pnlHeader.add(javax.swing.Box.createVerticalStrut(4));
        pnlHeader.add(lblNextVisit);
        pnlHeader.revalidate();
        pnlHeader.repaint();
        
        cbScheduleFilter.setModel(new DefaultComboBoxModel<>(new String[]{"Upcoming", "Past", "All"}));
        configureTimeSpinner(spStartTime, LocalTime.of(9, 0));
        configureTimeSpinner(spEndTime, LocalTime.of(12, 0));
        txtVisitDate.setEditable(false);
        txtVisitDate.setBackground(COLOR_WHITE);
        txtDoctorName.setText(DEFAULT_DOCTOR);

        styleScheduleTable();
        updateButtonStates();
    }    
    
    private void configureTimeSpinner(JSpinner spinner, LocalTime defaultTime) {
        java.util.Date initDate = java.util.Date.from(
                defaultTime.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(initDate, null, null, Calendar.MINUTE);
        spinner.setModel(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "hh:mm a");
        editor.getTextField().setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.setEditor(editor);
    }

    private void styleScheduleTable() {
        tblSchedule.setRowHeight(28);
        tblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblSchedule.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSchedule.setShowGrid(true);
        tblSchedule.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        tblSchedule.getTableHeader().setReorderingAllowed(false);
        tblSchedule.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblSchedule.getTableHeader().setForeground(COLOR_NAVY);

        int[] widths = {92, 46, 78, 78, 105, 96, 136, 180};
        for (int i = 0; i < widths.length && i < tblSchedule.getColumnCount(); i++) {
            tblSchedule.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        tblSchedule.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (column == 0 || column == 1 || column == 2 || column == 3 || column == 5 || column == 6) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                setFont(new Font("Segoe UI", Font.PLAIN, 13));

                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? COLOR_WHITE : COLOR_ZEBRA);
                    c.setForeground(COLOR_TEXT_DARK);

                    if (column == 5 && value != null) {
                        String st = value.toString().toUpperCase(Locale.ENGLISH);
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                        if ("SCHEDULED".equals(st)) {
                            c.setBackground(STATUS_SCHED_BG);
                            c.setForeground(STATUS_SCHED_FG);
                        } else if ("ARRIVED".equals(st)) {
                            c.setBackground(STATUS_ARRIVED_BG);
                            c.setForeground(STATUS_ARRIVED_FG);
                        } else if ("CANCELLED".equals(st)) {
                            c.setBackground(STATUS_CANCEL_BG);
                            c.setForeground(STATUS_CANCEL_FG);
                        } else {
                            c.setBackground(STATUS_WARN_BG);
                            c.setForeground(STATUS_WARN_FG);
                        }
                    }
                }
                return c;
            }
        });
    }

    private boolean canEdit() {
        return "ADMIN".equalsIgnoreCase(currentRole) || "NURSE".equalsIgnoreCase(currentRole);
    }

    private void showPermissionDenied() {
        JOptionPane.showMessageDialog(this,
                "Nurse or Admin role required.",
                "Permission Denied", JOptionPane.WARNING_MESSAGE);
    }

    private void setBusy(boolean isBusy) {
        this.busy = isBusy;
        setCursor(isBusy
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
        updateButtonStates();
    }
    
    private void updateButtonStates() {
        boolean editableRole = canEdit() && !busy;
        boolean rowSelected = (selectedScheduleId != -1);
        boolean isScheduled = rowSelected && "SCHEDULED".equalsIgnoreCase(selectedStatus);
        boolean isNotCancelled = rowSelected && !"CANCELLED".equalsIgnoreCase(selectedStatus);

        txtDoctorName.setEditable(editableRole);
        txtNotes.setEditable(editableRole);
        spStartTime.setEnabled(editableRole);
        chkNoEndTime.setEnabled(editableRole);
        spEndTime.setEnabled(editableRole && !chkNoEndTime.isSelected());
        btnPickDate.setEnabled(editableRole);
        cbScheduleFilter.setEnabled(!busy);

        btnSave.setEnabled(editableRole && !rowSelected);
        btnUpdate.setEnabled(editableRole && isScheduled);
        btnMarkArrived.setEnabled(editableRole && isScheduled);
        btnCancelVisit.setEnabled(editableRole && isNotCancelled);
        btnClear.setEnabled(editableRole);
        btnCopyNotice.setEnabled(canEdit() && !busy && isScheduled);

        applyButtonVisual(btnSave, COLOR_GREEN);
        applyButtonVisual(btnUpdate, COLOR_BLUE);
        applyButtonVisual(btnMarkArrived, COLOR_BLUE);
        applyButtonVisual(btnCancelVisit, COLOR_RED);
        applyButtonVisual(btnClear, COLOR_GREY);
        applyButtonVisual(btnCopyNotice, COLOR_ORANGE);
        applyButtonVisual(btnPickDate, COLOR_BLUE);

        if (!canEdit()) {
            String tip = "Nurse or Admin role required";
            btnSave.setToolTipText(tip);
            btnUpdate.setToolTipText(tip);
            btnMarkArrived.setToolTipText(tip);
            btnCancelVisit.setToolTipText(tip);
            btnClear.setToolTipText(tip);
            btnPickDate.setToolTipText(tip);
        } else {
            btnSave.setToolTipText(rowSelected ? "Click CLEAR to schedule a new visit" : null);
            btnUpdate.setToolTipText(isScheduled ? null : "Select a SCHEDULED visit row to update");
            btnMarkArrived.setToolTipText(isScheduled ? null : "Select a SCHEDULED visit to mark arrived");
            btnCancelVisit.setToolTipText(isNotCancelled ? null : "Select a non-cancelled visit to cancel");
            btnClear.setToolTipText(null);
            btnPickDate.setToolTipText(null);
        }
        btnCopyNotice.setToolTipText(!canEdit()
                ? "Nurse or Admin role required"
                : (isScheduled
                        ? "Copy announcement message & senior mobile numbers"
                        : "Select a SCHEDULED visit to copy announcement"));
    }
    
    private void applyButtonVisual(JButton btn, Color activeBg) {
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        if (btn.isEnabled()) {
            btn.setBackground(activeBg);
            btn.setForeground(COLOR_WHITE);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            btn.setBackground(COLOR_DISABLED_BG);
            btn.setForeground(COLOR_DISABLED_FG);
            btn.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void clearForm() {
        selectedEntry = null;
        selectedScheduleId = -1;
        selectedStatus = "";
        txtDoctorName.setText(DEFAULT_DOCTOR);
        txtVisitDate.setText("");
        setSpinnerTime(spStartTime, LocalTime.of(9, 0));
        setSpinnerTime(spEndTime, LocalTime.of(12, 0));
        chkNoEndTime.setSelected(false);
        txtNotes.setText("");
        tblSchedule.clearSelection();
        updateButtonStates();
    }

    // =========================================================================
    // VALIDATION & DATABASE OPERATIONS (SwingWorker)
    // =========================================================================

    private ValidatedInput validateForm() {
        commitSpinnerEdit(spStartTime);
        if (!chkNoEndTime.isSelected()) {
            commitSpinnerEdit(spEndTime);
        }

        String doctor = txtDoctorName.getText().trim();
        String dateText = txtVisitDate.getText().trim();
        LocalTime startTime = getSpinnerTime(spStartTime);
        LocalTime endTime = chkNoEndTime.isSelected() ? null : getSpinnerTime(spEndTime);
        String notes = txtNotes.getText().trim();

        if (doctor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Doctor Name is required.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            txtDoctorName.requestFocus();
            return null;
        }
        if (doctor.length() > 100) {
            JOptionPane.showMessageDialog(this,
                    "Doctor Name must be 100 characters or fewer.",
                    "Input Too Long", JOptionPane.WARNING_MESSAGE);
            txtDoctorName.requestFocus();
            return null;
        }
        if (dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please choose a Visit Date using the Pick button.",
                    "Missing Visit Date", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        LocalDate visitDate;
        try {
            visitDate = LocalDate.parse(dateText, ISO_DATE_FMT);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Visit Date. Please use the Pick button.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (startTime == null) {
            JOptionPane.showMessageDialog(this,
                    "Start Time is required.",
                    "Missing Start Time", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!chkNoEndTime.isSelected() && (endTime == null || !endTime.isAfter(startTime))) {
            JOptionPane.showMessageDialog(this,
                    "End Time must be later than Start Time (or check 'No end time').",
                    "Invalid Time Range", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (notes.length() > 255) {
            JOptionPane.showMessageDialog(this,
                    "Notes must be 255 characters or fewer.",
                    "Input Too Long", JOptionPane.WARNING_MESSAGE);
            txtNotes.requestFocus();
            return null;
        }

        return new ValidatedInput(doctor, visitDate, startTime, endTime, notes);
    }

    private void saveOrUpdateVisit(int existingId, ValidatedInput input) {
        final boolean isUpdate = (existingId != -1);
        setBusy(true);

        new SwingWorker<ActionResult, Void>() {
            @Override
            protected ActionResult doInBackground() {
                String dupSql = isUpdate
                        ? "SELECT COUNT(*) FROM doctor_schedule "
                          + "WHERE LOWER(TRIM(doctor_name)) = LOWER(?) AND visit_date = ? AND start_time = ? "
                          + "AND status <> 'CANCELLED' AND id <> ?"
                        : "SELECT COUNT(*) FROM doctor_schedule "
                          + "WHERE LOWER(TRIM(doctor_name)) = LOWER(?) AND visit_date = ? AND start_time = ? "
                          + "AND status <> 'CANCELLED'";

                try (Connection conn = DatabaseConnection.connect()) {
                    try (PreparedStatement dupStmt = conn.prepareStatement(dupSql)) {
                        dupStmt.setString(1, input.doctorName);
                        dupStmt.setDate(2, Date.valueOf(input.visitDate));
                        dupStmt.setTime(3, Time.valueOf(input.startTime));
                        if (isUpdate) {
                            dupStmt.setInt(4, existingId);
                        }
                        try (ResultSet rs = dupStmt.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                return ActionResult.fail(input.doctorName + " already has a visit scheduled on "
                                        + input.visitDate.format(ISO_DATE_FMT) + " at "
                                        + input.startTime.format(TIME_FMT) + ".");
                            }
                        }
                    }

                    if (isUpdate) {
                        String updateSql = "UPDATE doctor_schedule "
                                + "SET doctor_name = ?, visit_date = ?, start_time = ?, end_time = ?, notes = ? "
                                + "WHERE id = ?";
                        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                            pstmt.setString(1, input.doctorName);
                            pstmt.setDate(2, Date.valueOf(input.visitDate));
                            pstmt.setTime(3, Time.valueOf(input.startTime));
                            if (input.endTime != null) {
                                pstmt.setTime(4, Time.valueOf(input.endTime));
                            } else {
                                pstmt.setNull(4, Types.TIME);
                            }
                            pstmt.setString(5, input.notes);
                            pstmt.setInt(6, existingId);
                            pstmt.executeUpdate();
                        }
                        SecurityUtil.logAudit(currentUsername, currentRole, "UPDATE_DOCTOR_VISIT", "",
                                "Updated visit: " + input.doctorName + " (" + input.visitDate
                                + " " + input.startTime.format(TIME_FMT) + ")");
                        return ActionResult.ok("Doctor visit updated successfully!");
                    } else {
                        String insertSql = "INSERT INTO doctor_schedule "
                                + "(doctor_name, visit_date, start_time, end_time, status, notes, created_by) "
                                + "VALUES (?, ?, ?, ?, 'SCHEDULED', ?, ?)";
                        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                            pstmt.setString(1, input.doctorName);
                            pstmt.setDate(2, Date.valueOf(input.visitDate));
                            pstmt.setTime(3, Time.valueOf(input.startTime));
                            if (input.endTime != null) {
                                pstmt.setTime(4, Time.valueOf(input.endTime));
                            } else {
                                pstmt.setNull(4, Types.TIME);
                            }
                            pstmt.setString(5, input.notes);
                            pstmt.setString(6, currentUsername);
                            pstmt.executeUpdate();
                        }
                        SecurityUtil.logAudit(currentUsername, currentRole, "ADD_DOCTOR_VISIT", "",
                                "Scheduled visit: " + input.doctorName + " (" + input.visitDate
                                + " " + input.startTime.format(TIME_FMT) + ")");
                        return ActionResult.ok("Doctor visit saved successfully!");
                    }
                } catch (SQLException e) {
                    return ActionResult.fail("Database Error: " + e.getMessage());
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                finishMutation(this, isUpdate ? "Visit Updated" : "Visit Saved");
            }
        }.execute();
    }

    private void finishMutation(SwingWorker<ActionResult, Void> worker, String successTitle) {
        try {
            ActionResult result = worker.get();
            if (result.success) {
                JOptionPane.showMessageDialog(this, result.message,
                        successTitle, JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadScheduleData();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, result.message,
                        "Cannot Complete Action", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Unexpected Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadScheduleData() {
        final int requestId = ++latestLoadRequestId;
        final String filter = (cbScheduleFilter.getSelectedItem() != null)
                ? cbScheduleFilter.getSelectedItem().toString()
                : "Upcoming";

        lblRecordCount.setText("Loading...");
        lblNextVisit.setText("Checking next doctor visit...");

        new SwingWorker<LoadResult, Void>() {
            @Override
            protected LoadResult doInBackground() throws SQLException {
                String whereClause;
                String orderClause;
                if ("Upcoming".equalsIgnoreCase(filter)) {
                    whereClause = "WHERE visit_date >= CURDATE() ";
                    orderClause = "ORDER BY visit_date ASC, start_time ASC";
                } else if ("Past".equalsIgnoreCase(filter)) {
                    whereClause = "WHERE visit_date < CURDATE() ";
                    orderClause = "ORDER BY visit_date DESC, start_time DESC";
                } else {
                    whereClause = "";
                    orderClause = "ORDER BY visit_date DESC, start_time DESC";
                }

                String sql = "SELECT id, doctor_name, visit_date, start_time, end_time, status, arrived_at, notes "
                           + "FROM doctor_schedule " + whereClause + orderClause;

                List<ScheduleEntry> entries = new ArrayList<>();
                try (Connection conn = DatabaseConnection.connect();
                     PreparedStatement pstmt = conn.prepareStatement(sql);
                     ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Date sqlDate = rs.getDate("visit_date");
                        Time sqlStart = rs.getTime("start_time");
                        Time sqlEnd = rs.getTime("end_time");
                        Timestamp sqlArrived = rs.getTimestamp("arrived_at");

                        entries.add(new ScheduleEntry(
                                rs.getInt("id"),
                                rs.getString("doctor_name"),
                                (sqlDate != null) ? sqlDate.toLocalDate() : LocalDate.now(),
                                (sqlStart != null) ? sqlStart.toLocalTime() : LocalTime.of(9, 0),
                                (sqlEnd != null) ? sqlEnd.toLocalTime() : null,
                                rs.getString("status"),
                                (sqlArrived != null) ? sqlArrived.toLocalDateTime() : null,
                                rs.getString("notes")
                        ));
                    }
                }

                Object[] nextVisit = DoctorScheduleDAO.getNextVisit();
                return new LoadResult(entries, nextVisit);
            }

            @Override
            protected void done() {
                if (requestId != latestLoadRequestId) {
                    return;
                }
                try {
                    LoadResult result = get();
                    displayedEntries.clear();
                    displayedEntries.addAll(result.entries);

                    DefaultTableModel model = (DefaultTableModel) tblSchedule.getModel();
                    model.setRowCount(0);
                    for (ScheduleEntry entry : result.entries) {
                        model.addRow(new Object[]{
                            entry.visitDate.format(ISO_DATE_FMT),
                            entry.visitDate.format(DAY_FMT),
                            entry.startTime.format(TIME_FMT),
                            (entry.endTime != null) ? entry.endTime.format(TIME_FMT) : "--",
                            entry.doctorName,
                            entry.status,
                            (entry.arrivedAt != null) ? entry.arrivedAt.format(ARRIVED_FMT) : "--",
                            (entry.notes != null) ? entry.notes : ""
                        });
                    }

                    lblRecordCount.setText(result.entries.size() + " visit(s)");
                    if (result.nextVisit != null) {
                        LocalDate d = (LocalDate) result.nextVisit[0];
                        LocalTime t = (LocalTime) result.nextVisit[1];
                        String doc = (String) result.nextVisit[2];
                        lblNextVisit.setText("Next visit: " + d.format(BANNER_DATE_FMT)
                                + " - " + t.format(TIME_FMT) + " (" + doc + ")");
                    } else {
                        lblNextVisit.setText("No upcoming doctor visit scheduled.");
                    }
                } catch (Exception e) {
                    lblRecordCount.setText("Load failed");
                    lblNextVisit.setText("Unable to load doctor schedule.");
                    JOptionPane.showMessageDialog(DoctorScheduleFrame.this,
                            "Error loading doctor schedule: " + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void commitSpinnerEdit(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
        }
    }

    private LocalTime getSpinnerTime(JSpinner spinner) {
        Object value = spinner.getValue();
        if (value instanceof java.util.Date date) {
            return date.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
                    .withSecond(0)
                    .withNano(0);
        }
        return null;
    }

    private void setSpinnerTime(JSpinner spinner, LocalTime time) {
        java.util.Date date = java.util.Date.from(
                time.atDate(LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
        spinner.setValue(date);
    }

    private static class ScheduleEntry {
        final int id;
        final String doctorName;
        final LocalDate visitDate;
        final LocalTime startTime;
        final LocalTime endTime;
        final String status;
        final LocalDateTime arrivedAt;
        final String notes;

        ScheduleEntry(int id, String doctorName, LocalDate visitDate, LocalTime startTime,
                LocalTime endTime, String status, LocalDateTime arrivedAt, String notes) {
            this.id = id;
            this.doctorName = doctorName;
            this.visitDate = visitDate;
            this.startTime = startTime;
            this.endTime = endTime;
            this.status = status;
            this.arrivedAt = arrivedAt;
            this.notes = notes;
        }
    }

    private static class ValidatedInput {
        final String doctorName;
        final LocalDate visitDate;
        final LocalTime startTime;
        final LocalTime endTime;
        final String notes;

        ValidatedInput(String doctorName, LocalDate visitDate, LocalTime startTime,
                LocalTime endTime, String notes) {
            this.doctorName = doctorName;
            this.visitDate = visitDate;
            this.startTime = startTime;
            this.endTime = endTime;
            this.notes = notes;
        }
    }

    private static class LoadResult {
        final List<ScheduleEntry> entries;
        final Object[] nextVisit;

        LoadResult(List<ScheduleEntry> entries, Object[] nextVisit) {
            this.entries = entries;
            this.nextVisit = nextVisit;
        }
    }

    private static class ActionResult {
        final boolean success;
        final String message;

        private ActionResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        static ActionResult ok(String message) {
            return new ActionResult(true, message);
        }

        static ActionResult fail(String message) {
            return new ActionResult(false, message);
        }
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
        java.awt.EventQueue.invokeLater(() -> new DoctorScheduleFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelVisit;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnCopyNotice;
    private javax.swing.JButton btnMarkArrived;
    private javax.swing.JButton btnPickDate;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cbScheduleFilter;
    private javax.swing.JCheckBox chkNoEndTime;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDoctorName;
    private javax.swing.JLabel lblEndTime;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblNextVisit;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblRecordCount;
    private javax.swing.JLabel lblStartTime;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblVisitDate;
    private javax.swing.JPanel pnlFormCard;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMainBg;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JSpinner spEndTime;
    private javax.swing.JSpinner spStartTime;
    private javax.swing.JTable tblSchedule;
    private javax.swing.JTextField txtDoctorName;
    private javax.swing.JTextField txtNotes;
    private javax.swing.JTextField txtVisitDate;
    // End of variables declaration//GEN-END:variables
}
