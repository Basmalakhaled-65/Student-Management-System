package studentmanagement.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import studentmanagement.facade.SchoolService;
import studentmanagement.factories.CourseFactory;
import studentmanagement.factories.StudentFactory;
import studentmanagement.models.*;
import studentmanagement.proxy.SchoolFacadeProxy;

/** Main window. Built in code (no form designer). Talks only to the facade, through SchoolFacadeProxy (Proxy pattern). */
public class MainFrame extends JFrame {
    private final SchoolService school;

    // List models (the data shown in each list)
    private final DefaultListModel<Student> mStudents = new DefaultListModel<>();
    private final DefaultListModel<Course> mCourses = new DefaultListModel<>();
    private final DefaultListModel<Enrollment> mEnroll = new DefaultListModel<>();
    private final DefaultListModel<Enrollment> mGrades = new DefaultListModel<>();
    private final DefaultListModel<String> mLog = new DefaultListModel<>();

    private final JList<Student> lstStudents = new JList<>(mStudents);
    private final JList<Course> lstCourses = new JList<>(mCourses);
    private final JList<Enrollment> lstEnroll = new JList<>(mEnroll);
    private final JList<Enrollment> lstGrades = new JList<>(mGrades);
    private final JTextField txtSearchStudents = new JTextField();
    private final JTextField txtSearchCourses = new JTextField();
    private final JComboBox<Student> cmbRegStudent = new JComboBox<>();
    private final JComboBox<Course> cmbRegCourse = new JComboBox<>();
    private final JComboBox<Student> cmbTranscript = new JComboBox<>();
    private final DefaultTableModel tmTranscript = new DefaultTableModel(
            new String[]{"Code", "Title", "Hours", "Total", "Grade"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel lblGpa = new JLabel("GPA: -");
    private final JComboBox<Student> cmbTimetable = new JComboBox<>();
    private final DefaultTableModel tmTimetable = new DefaultTableModel(timetableColumns(), 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public MainFrame() {
        super("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        // The facade gets a callback so observers can write into the log list (Observer pattern).
        school = new SchoolFacadeProxy(msg -> mLog.add(0,
                "[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + msg));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", buildStudentsTab());
        tabs.addTab("Courses", buildCoursesTab());
        tabs.addTab("Registration", buildRegistrationTab());
        tabs.addTab("Grades", buildGradesTab());
        tabs.addTab("Transcript", buildTranscriptTab());
        tabs.addTab("Timetable", buildTimetableTab());

        JScrollPane logPane = new JScrollPane(new JList<>(mLog));
        logPane.setPreferredSize(new Dimension(0, 140));
        logPane.setBorder(BorderFactory.createTitledBorder("Notifications (Observer)"));

        add(tabs, BorderLayout.CENTER);
        add(logPane, BorderLayout.SOUTH);

        // Load saved data; if there is none (first run) fill in some demo data.
        if (!school.load()) seedDemoData();
        refreshAll();
    }

    // ---------- helpers ----------
    private static <T extends JComponent> T put(JPanel p, T c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h); p.add(c); return c;
    }
    private static JPanel panel() { return new JPanel(null); }
    private static void warn(String msg) { JOptionPane.showMessageDialog(null, msg, "Notice", JOptionPane.WARNING_MESSAGE); }
    private static JSpinner spinner(int val, int min, int max) { return new JSpinner(new SpinnerNumberModel(val, min, max, 1)); }

    /** Runs "r" every time the text of the field changes (used for live search). */
    private static void onChange(JTextField tf, Runnable r) {
        tf.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    // ---------- Students tab ----------
    private JPanel buildStudentsTab() {
        JPanel p = panel();
        put(p, new JLabel("Type:"), 15, 15, 70, 24);
        JComboBox<String> type = put(p, new JComboBox<>(StudentFactory.TYPES), 90, 15, 160, 24);
        put(p, new JLabel("Name:"), 15, 50, 70, 24);
        JTextField name = put(p, new JTextField(), 90, 50, 250, 24);
        put(p, new JLabel("Email:"), 15, 85, 70, 24);
        JTextField email = put(p, new JTextField(), 90, 85, 250, 24);
        JButton add = put(p, new JButton("Add Student"), 90, 120, 130, 30);

        put(p, new JLabel("Search:"), 380, 15, 60, 24);
        put(p, txtSearchStudents, 440, 15, 410, 24);
        put(p, new JScrollPane(lstStudents), 380, 45, 470, 300);
        JButton edit = put(p, new JButton("Edit Selected"), 380, 355, 150, 30);
        JButton del = put(p, new JButton("Delete Selected"), 540, 355, 150, 30);

        onChange(txtSearchStudents, this::refreshAll);

        add.addActionListener(e -> {
            String err = school.addStudent((String) type.getSelectedItem(), name.getText(), email.getText());
            if (err != null) { warn(err); return; }
            name.setText(""); email.setText(""); refreshAll();
        });
        edit.addActionListener(e -> {
            Student s = lstStudents.getSelectedValue();
            if (s == null) { warn("Select a student from the list first."); return; }
            JTextField n = new JTextField(s.getName());
            JTextField em = new JTextField(s.getEmail());
            int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Name:", n, "Email:", em},
                    "Edit Student", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            String err = school.updateStudent(s, n.getText(), em.getText());
            if (err != null) warn(err); else refreshAll();
        });
        del.addActionListener(e -> {
            Student s = lstStudents.getSelectedValue();
            if (s == null) { warn("Select a student from the list first."); return; }
            school.removeStudent(s); refreshAll();
        });
        return p;
    }

    // ---------- Courses tab ----------
    private JPanel buildCoursesTab() {
        JPanel p = panel();
        put(p, new JLabel("Type:"), 15, 15, 70, 24);
        JComboBox<String> type = put(p, new JComboBox<>(CourseFactory.TYPES), 90, 15, 160, 24);
        put(p, new JLabel("Code:"), 15, 50, 70, 24);
        JTextField code = put(p, new JTextField(), 90, 50, 160, 24);
        put(p, new JLabel("Title:"), 15, 85, 70, 24);
        JTextField title = put(p, new JTextField(), 90, 85, 250, 24);
        put(p, new JLabel("Hours:"), 15, 120, 70, 24);
        JSpinner hours = put(p, spinner(3, 1, 6), 90, 120, 60, 24);
        put(p, new JLabel("Day:"), 15, 155, 70, 24);
        JComboBox<String> day = put(p, new JComboBox<>(Course.DAYS), 90, 155, 160, 24);
        put(p, new JLabel("From:"), 15, 190, 70, 24);
        JSpinner from = put(p, spinner(8, 8, 19), 90, 190, 60, 24);
        put(p, new JLabel("To:"), 170, 190, 30, 24);
        JSpinner to = put(p, spinner(10, 9, 20), 200, 190, 60, 24);
        put(p, new JLabel("Room:"), 15, 225, 70, 24);
        JTextField room = put(p, new JTextField(), 90, 225, 160, 24);
        JButton add = put(p, new JButton("Add Course"), 90, 265, 130, 30);

        put(p, new JLabel("Search:"), 380, 15, 60, 24);
        put(p, txtSearchCourses, 440, 15, 410, 24);
        put(p, new JScrollPane(lstCourses), 380, 45, 470, 300);
        JButton edit = put(p, new JButton("Edit Selected"), 380, 355, 150, 30);
        JButton del = put(p, new JButton("Delete Selected"), 540, 355, 150, 30);
        JButton dup = put(p, new JButton("Duplicate Selected"), 700, 355, 150, 30);

        onChange(txtSearchCourses, this::refreshAll);

        add.addActionListener(e -> {
            String err = school.addCourse((String) type.getSelectedItem(), code.getText(), title.getText(),
                    (Integer) hours.getValue(), (String) day.getSelectedItem(),
                    (Integer) from.getValue(), (Integer) to.getValue(), room.getText());
            if (err != null) { warn(err); return; }
            code.setText(""); title.setText(""); room.setText(""); refreshAll();
        });
        edit.addActionListener(e -> {
            Course c = lstCourses.getSelectedValue();
            if (c == null) { warn("Select a course from the list first."); return; }
            JTextField t = new JTextField(c.getTitle());
            JSpinner h = spinner(c.getCreditHours(), 1, 6);
            JComboBox<String> d = new JComboBox<>(Course.DAYS);
            d.setSelectedItem(c.getDay());
            JSpinner f2 = spinner(c.getStartHour(), 8, 19);
            JSpinner t2 = spinner(c.getEndHour(), 9, 20);
            JTextField r = new JTextField(c.getRoom());
            int ok = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Title:", t, "Credit hours:", h, "Day:", d, "From:", f2, "To:", t2, "Room:", r},
                    "Edit Course", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            String err = school.updateCourse(c, t.getText(), (Integer) h.getValue(), (String) d.getSelectedItem(),
                    (Integer) f2.getValue(), (Integer) t2.getValue(), r.getText());
            if (err != null) warn(err); else refreshAll();
        });
        del.addActionListener(e -> {
            Course c = lstCourses.getSelectedValue();
            if (c == null) { warn("Select a course from the list first."); return; }
            school.removeCourse(c); refreshAll();
        });
        // PROTOTYPE PATTERN: the new course is a copy of the selected one (only the code changes).
        dup.addActionListener(e -> {
            Course c = lstCourses.getSelectedValue();
            if (c == null) { warn("Select a course from the list first."); return; }
            String newCode = JOptionPane.showInputDialog(this, "Code for the copy of " + c.getCode() + ":",
                    "Duplicate Course", JOptionPane.QUESTION_MESSAGE);
            if (newCode == null) return;                       // cancelled
            String err = school.duplicateCourse(c, newCode);
            if (err != null) warn(err); else refreshAll();
        });
        return p;
    }

    // ---------- Registration tab ----------
    private JPanel buildRegistrationTab() {
        JPanel p = panel();
        put(p, new JLabel("Student:"), 15, 15, 70, 24);
        put(p, cmbRegStudent, 90, 15, 300, 24);
        put(p, new JLabel("Course:"), 15, 50, 70, 24);
        put(p, cmbRegCourse, 90, 50, 300, 24);
        JButton reg = put(p, new JButton("Register"), 90, 85, 130, 30);
        JButton unreg = put(p, new JButton("Unregister Selected"), 240, 85, 170, 30);
        put(p, new JScrollPane(lstEnroll), 15, 130, 835, 215);

        reg.addActionListener(e -> {
            Student s = (Student) cmbRegStudent.getSelectedItem();
            Course c = (Course) cmbRegCourse.getSelectedItem();
            if (s == null || c == null) { warn("Select a student and a course."); return; }
            String err = school.register(s, c);
            if (err != null) warn(err); else refreshAll();
        });
        unreg.addActionListener(e -> {
            Enrollment en = lstEnroll.getSelectedValue();
            if (en == null) { warn("Select a registration from the list first."); return; }
            school.unregister(en); refreshAll();
        });
        return p;
    }

    // ---------- Grades tab ----------
    private JPanel buildGradesTab() {
        JPanel p = panel();
        put(p, new JScrollPane(lstGrades), 15, 15, 835, 150);
        put(p, new JLabel("Midterm:"), 15, 185, 70, 24);
        JSpinner mid = put(p, spinner(0, 0, 100), 90, 185, 60, 24);
        put(p, new JLabel("Assignments:"), 180, 185, 90, 24);
        JSpinner asg = put(p, spinner(0, 0, 100), 275, 185, 60, 24);
        put(p, new JLabel("Final:"), 365, 185, 50, 24);
        JSpinner fin = put(p, spinner(0, 0, 100), 415, 185, 60, 24);
        JButton calc = put(p, new JButton("Calculate Grade"), 510, 182, 150, 30);

        calc.addActionListener(e -> {
            Enrollment en = lstGrades.getSelectedValue();
            if (en == null) { warn("Select an enrollment first."); return; }
            int i = lstGrades.getSelectedIndex();
            school.setMarks(en, (Integer) mid.getValue(), (Integer) asg.getValue(), (Integer) fin.getValue());
            refreshAll(); lstGrades.setSelectedIndex(i);
        });
        return p;
    }

    // ---------- Transcript tab ----------
    private JPanel buildTranscriptTab() {
        JPanel p = panel();
        put(p, new JLabel("Student:"), 15, 15, 70, 24);
        put(p, cmbTranscript, 90, 15, 300, 24);
        put(p, new JScrollPane(new JTable(tmTranscript)), 15, 55, 835, 240);
        put(p, lblGpa, 15, 305, 600, 24);
        cmbTranscript.addActionListener(e -> refreshTranscript());
        return p;
    }

    private void refreshTranscript() {
        tmTranscript.setRowCount(0);
        Student s = (Student) cmbTranscript.getSelectedItem();
        if (s == null) { lblGpa.setText("GPA: -"); return; }
        for (Enrollment e : school.getEnrollmentsFor(s)) {
            tmTranscript.addRow(new Object[]{e.getCourse().getCode(), e.getCourse().getTitle(),
                    e.getCourse().getCreditHours(), String.format("%.1f", e.getTotalGrade()), e.getLetterGrade()});
        }
        lblGpa.setText(String.format("GPA: %.2f   |   Registered hours: %d / %d",
                school.getGpa(s), school.getRegisteredHours(s), s.getMaxCreditHours()));
    }

    // ---------- Timetable tab ----------
    /** Column titles: "Time" followed by the teaching days. */
    private static String[] timetableColumns() {
        String[] cols = new String[Course.DAYS.length + 1];
        cols[0] = "Time";
        System.arraycopy(Course.DAYS, 0, cols, 1, Course.DAYS.length);
        return cols;
    }

    private JPanel buildTimetableTab() {
        JPanel p = panel();
        put(p, new JLabel("Student:"), 15, 15, 70, 24);
        put(p, cmbTimetable, 90, 15, 300, 24);
        JTable table = new JTable(tmTimetable);
        table.setRowHeight(24);
        put(p, new JScrollPane(table), 15, 55, 835, 330);
        cmbTimetable.addActionListener(e -> refreshTimetable());
        return p;
    }

    /** Draws the weekly timetable (08:00 to 20:00) of the selected student. */
    private void refreshTimetable() {
        tmTimetable.setRowCount(0);
        Student s = (Student) cmbTimetable.getSelectedItem();
        List<Enrollment> list = s == null ? java.util.Collections.<Enrollment>emptyList() : school.getEnrollmentsFor(s);
        for (int h = 8; h < 20; h++) {
            Object[] row = new Object[Course.DAYS.length + 1];
            row[0] = String.format("%02d:00", h);
            for (int d = 0; d < Course.DAYS.length; d++) {
                String cell = "";
                for (Enrollment en : list) {
                    Course c = en.getCourse();
                    if (c.getDay().equals(Course.DAYS[d]) && c.getStartHour() <= h && h < c.getEndHour())
                        cell = c.getCode() + (c.getRoom().isEmpty() ? "" : " (" + c.getRoom() + ")");
                }
                row[d + 1] = cell;
            }
            tmTimetable.addRow(row);
        }
    }

    // ---------- common ----------
    /** Reloads every list/combo from the facade (applying the search filters). */
    private void refreshAll() {
        String qs = txtSearchStudents.getText().trim().toLowerCase();
        mStudents.clear();
        for (Student s : school.getStudents())
            if (qs.isEmpty() || s.toString().toLowerCase().contains(qs) || s.getEmail().toLowerCase().contains(qs))
                mStudents.addElement(s);

        String qc = txtSearchCourses.getText().trim().toLowerCase();
        mCourses.clear();
        for (Course c : school.getCourses())
            if (qc.isEmpty() || c.toString().toLowerCase().contains(qc)) mCourses.addElement(c);

        fill(mEnroll, school.getEnrollments());
        fill(mGrades, school.getEnrollments());
        fillCombo(cmbRegStudent, school.getStudents());
        fillCombo(cmbRegCourse, school.getCourses());
        fillCombo(cmbTranscript, school.getStudents());
        fillCombo(cmbTimetable, school.getStudents());
        refreshTranscript();
        refreshTimetable();
    }
    private static <T> void fill(DefaultListModel<T> m, List<T> items) {
        m.clear(); for (T t : items) m.addElement(t);
    }
    private static <T> void fillCombo(JComboBox<T> cb, List<T> items) {
        int idx = cb.getSelectedIndex();
        cb.removeAllItems(); for (T t : items) cb.addItem(t);
        if (cb.getItemCount() > 0) cb.setSelectedIndex(idx >= 0 && idx < cb.getItemCount() ? idx : 0);
    }

    /** A little sample data so the app is not empty on first run. */
    private void seedDemoData() {
        school.addStudent("Undergraduate", "Ahmed Ali", "ahmed@uni.edu");
        school.addStudent("Graduate", "Sara Hassan", "sara@uni.edu");
        school.addStudent("Part-time", "Omar Khaled", "omar@uni.edu");
        school.addCourse("Core", "SE101", "Software Engineering", 3, "Saturday", 10, 12, "A101");
        school.addCourse("Elective", "AI201", "Artificial Intelligence", 3, "Sunday", 12, 14, "B203");
        school.addCourse("Lab", "CS110", "Programming Lab", 2, "Monday", 8, 10, "Lab1");
    }
}
