package healthcenter;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CalendarPickerDialog extends JDialog {

    private LocalDate selectedDate;
    private YearMonth displayedMonth;
    private final boolean allowPastDates;

    private JComboBox<String> cbMonth;
    private JSpinner spYear;
    private JPanel daysGrid;
    private boolean updatingControls = false;

    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    private CalendarPickerDialog(Frame parent, LocalDate initialDate, boolean allowPastDates) {
        super(parent, "Select Date", true);
        this.allowPastDates = allowPastDates;
        LocalDate base = (initialDate != null) ? initialDate : LocalDate.now();
        this.selectedDate = null; // null unless user picks a date
        this.displayedMonth = YearMonth.from(base);

        setSize(340, 320);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(Color.WHITE);
        setContentPane(root);

        // Top Navigation Bar: <  [Month v]  [Year]  >
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        navPanel.setBackground(new Color(15, 52, 96));

        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");
        btnPrev.setFocusPainted(false);
        btnNext.setFocusPainted(false);

        cbMonth = new JComboBox<>(MONTHS);
        spYear = new JSpinner(new SpinnerNumberModel(displayedMonth.getYear(), 1900, 2100, 1));
        JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(spYear, "#");
        spYear.setEditor(yearEditor);

        btnPrev.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            syncHeaderAndGrid();
        });
        btnNext.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            syncHeaderAndGrid();
        });
        cbMonth.addActionListener(e -> {
            if (!updatingControls) {
                displayedMonth = YearMonth.of((int) spYear.getValue(), cbMonth.getSelectedIndex() + 1);
                refreshDays();
            }
        });
        spYear.addChangeListener(e -> {
            if (!updatingControls) {
                displayedMonth = YearMonth.of((int) spYear.getValue(), cbMonth.getSelectedIndex() + 1);
                refreshDays();
            }
        });

        navPanel.add(btnPrev);
        navPanel.add(cbMonth);
        navPanel.add(spYear);
        navPanel.add(btnNext);
        root.add(navPanel, BorderLayout.NORTH);

        // Center Calendar Grid
        daysGrid = new JPanel(new GridLayout(7, 7, 3, 3));
        daysGrid.setBackground(Color.WHITE);
        root.add(daysGrid, BorderLayout.CENTER);

        // Bottom Bar: Today & Cancel
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        footer.setBackground(Color.WHITE);
        JButton btnToday = new JButton("Today");
        JButton btnCancel = new JButton("Cancel");
        btnToday.addActionListener(e -> {
            selectedDate = LocalDate.now();
            dispose();
        });
        btnCancel.addActionListener(e -> {
            selectedDate = null;
            dispose();
        });
        footer.add(btnToday);
        footer.add(btnCancel);
        root.add(footer, BorderLayout.SOUTH);

        syncHeaderAndGrid();
    }

    private void syncHeaderAndGrid() {
        updatingControls = true;
        cbMonth.setSelectedIndex(displayedMonth.getMonthValue() - 1);
        spYear.setValue(displayedMonth.getYear());
        updatingControls = false;
        refreshDays();
    }

    private void refreshDays() {
        daysGrid.removeAll();
        String[] dayHeaders = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String h : dayHeaders) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(new Color(15, 52, 96));
            daysGrid.add(lbl);
        }

        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int startCol = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday = 0
        int daysInMonth = displayedMonth.lengthOfMonth();

        for (int i = 0; i < startCol; i++) {
            daysGrid.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate cellDate = displayedMonth.atDay(day);
            JButton btnDay = new JButton(String.valueOf(day));
            btnDay.setMargin(new Insets(2, 2, 2, 2));
            btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btnDay.setFocusPainted(false);

            if (cellDate.equals(today)) {
                btnDay.setBackground(new Color(220, 238, 255));
                btnDay.setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else {
                btnDay.setBackground(Color.WHITE);
            }

            if (!allowPastDates && cellDate.isBefore(today)) {
                btnDay.setEnabled(false);
            } else {
                btnDay.addActionListener(e -> {
                    selectedDate = cellDate;
                    dispose();
                });
            }
            daysGrid.add(btnDay);
        }

        // Fill remaining grid cells so rows stay even
        int totalCells = 7 + startCol + daysInMonth;
        while (totalCells < 49) {
            daysGrid.add(new JLabel(""));
            totalCells++;
        }

        daysGrid.revalidate();
        daysGrid.repaint();
    }

    public static LocalDate showDialog(Frame parent, LocalDate initialDate, boolean allowPastDates) {
        CalendarPickerDialog dialog = new CalendarPickerDialog(parent, initialDate, allowPastDates);
        dialog.setVisible(true);
        return dialog.selectedDate;
    }
}