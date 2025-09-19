import models.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    // Enhanced Bar chart panel for visualizing department-wise data
    // Data structure: Department -> {Type (Students/Faculties) -> Count}
    static class BarChartPanel extends JPanel {
        Map<String, Map<String, Integer>> data;
        int barWidth = 35;
        int gapBetweenBars = 5;
        int gapBetweenGroups = 25;
        String title;

        private Color studentColor = new Color(54, 162, 235); // Blue for students
        private Color facultyColor = new Color(255, 159, 64); // Orange for faculties

        BarChartPanel(Map<String, Map<String, Integer>> data, String title) {
            this.data = data;
            this.title = title;
            setBackground(new Color(248, 249, 250));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 60;

            // Gradient background
            GradientPaint backgroundGradient = new GradientPaint(
                0, 0, new Color(240, 248, 255),
                0, height, new Color(248, 249, 250)
            );
            g2d.setPaint(backgroundGradient);
            g2d.fillRect(0, 0, width, height);

            // Title
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.setColor(new Color(100, 100, 100, 100)); // shadow
            g2d.drawString(title, padding + 2, 27);
            g2d.setColor(new Color(51, 51, 51)); // main
            g2d.drawString(title, padding, 25);

            // Axes
            g2d.setStroke(new BasicStroke(2));
            g2d.setColor(new Color(100, 100, 100));
            g2d.drawLine(padding, height - padding, width - padding, height - padding); // X-axis
            g2d.drawLine(padding, padding, padding, height - padding); // Y-axis

            // Max value for scaling
            int max = 0;
            for (Map<String, Integer> counts : data.values()) {
                for (int value : counts.values()) {
                    if (value > max) max = value;
                }
            }
            if (max == 0) max = 1;

            // Grid lines
            g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
            g2d.setColor(new Color(200, 200, 200, 150));
            int gridSteps = Math.min(10, max);
            for (int i = 1; i <= gridSteps; i++) {
                int y = height - padding - (int)((double)i / gridSteps * (height - 2 * padding));
                g2d.drawLine(padding, y, width - padding, y);
            }

            // Legend
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.setColor(studentColor);
            g2d.fillRect(width - 150, 30, 20, 20);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(width - 150, 30, 20, 20);
            g2d.drawString("Students", width - 120, 45);

            g2d.setColor(facultyColor);
            g2d.fillRect(width - 150, 60, 20, 20);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(width - 150, 60, 20, 20);
            g2d.drawString("Faculties", width - 120, 75);

            // Draw grouped bars
            g2d.setStroke(new BasicStroke(2));
            int x = padding + 30;
            for (String dept : data.keySet()) {
                Map<String, Integer> counts = data.get(dept);
                int studentCount = counts.getOrDefault("Students", 0);
                int facultyCount = counts.getOrDefault("Faculties", 0);

                // Student bar
                if (studentCount > 0) {
                    int barHeight = (int)((double)studentCount / max * (height - 2 * padding - 20));
                    g2d.setColor(studentColor);
                    g2d.fillRect(x, height - padding - barHeight, barWidth, barHeight);
                    g2d.setColor(studentColor.darker());
                    g2d.drawRect(x, height - padding - barHeight, barWidth, barHeight);

                    String valueStr = String.valueOf(studentCount);
                    FontMetrics fm = g2d.getFontMetrics();
                    int valueX = x + (barWidth - fm.stringWidth(valueStr)) / 2;
                    g2d.setColor(Color.BLACK);
                    g2d.drawString(valueStr, valueX, height - padding - barHeight - 8);
                }

                // Faculty bar
                if (facultyCount > 0) {
                    int barHeight = (int)((double)facultyCount / max * (height - 2 * padding - 20));
                    g2d.setColor(facultyColor);
                    g2d.fillRect(x + barWidth + gapBetweenBars, height - padding - barHeight, barWidth, barHeight);
                    g2d.setColor(facultyColor.darker());
                    g2d.drawRect(x + barWidth + gapBetweenBars, height - padding - barHeight, barWidth, barHeight);

                    String valueStr = String.valueOf(facultyCount);
                    FontMetrics fm = g2d.getFontMetrics();
                    int valueX = x + barWidth + gapBetweenBars + (barWidth - fm.stringWidth(valueStr)) / 2;
                    g2d.setColor(Color.BLACK);
                    g2d.drawString(valueStr, valueX, height - padding - barHeight - 8);
                }

                // Department label
                g2d.setFont(new Font("Arial", Font.BOLD, 12));
                g2d.setColor(new Color(51, 51, 51));
                String label = dept.length() > 8 ? dept.substring(0, 8) + "..." : dept;
                FontMetrics fm = g2d.getFontMetrics();
                int labelX = x + (2 * barWidth + gapBetweenBars - fm.stringWidth(label)) / 2;
                g2d.drawString(label, labelX, height - padding + 25);

                x += 2 * barWidth + gapBetweenBars + gapBetweenGroups;
            }

            // Y-axis labels
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            g2d.setColor(new Color(100, 100, 100));
            int labelSteps = Math.min(6, max);
            for (int i = 0; i <= labelSteps; i++) {
                int labelValue = (int)((double)i / labelSteps * max);
                int y = height - padding - (int)((double)i / labelSteps * (height - 2 * padding - 20));
                g2d.drawString(String.valueOf(labelValue), padding - 35, y + 4);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(padding - 8, y, padding, y);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Preloaded data
        // Predefined data with 18 students and 18 employees (faculties), academic departments only
        List<Student> students = new ArrayList<>();
        students.add(new Student("S1", "Alice", "CSE", 9.0));
        students.add(new Student("S2", "Bob", "ECE", 8.0));
        students.add(new Student("S3", "Charlie", "MECH", 7.5));
        students.add(new Student("S4", "David", "CSE", 8.5));
        students.add(new Student("S5", "Eva", "ECE", 7.8));
        students.add(new Student("S6", "Fiona", "CIVIL", 8.2));
        students.add(new Student("S7", "George", "CHEM", 7.9));
        students.add(new Student("S8", "Hannah", "CSE", 9.2));
        students.add(new Student("S9", "Ian", "ECE", 8.1));
        students.add(new Student("S10", "Judy", "MECH", 7.6));
        students.add(new Student("S11", "Kevin", "CIVIL", 8.4));
        students.add(new Student("S12", "Laura", "CHEM", 7.7));
        students.add(new Student("S13", "Mike", "CSE", 8.8));
        students.add(new Student("S14", "Nina", "ECE", 8.3));
        students.add(new Student("S15", "Oscar", "MECH", 7.4));
        students.add(new Student("S16", "Pam", "CIVIL", 8.0));
        students.add(new Student("S17", "Quinn", "CHEM", 7.8));
        students.add(new Student("S18", "Rachel", "CSE", 9.1));

       List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("E1", "John", "Professor", 60000, "CSE"));
        employees.add(new Employee("E2", "Jane", "Associate Professor", 55000, "ECE"));
        employees.add(new Employee("E3", "Mike", "Assistant Professor", 50000, "MECH"));
        employees.add(new Employee("E4", "Sarah", "Professor", 62000, "CSE"));
        employees.add(new Employee("E5", "Tom", "Associate Professor", 53000, "ECE"));
        employees.add(new Employee("E6", "Lisa", "Assistant Professor", 48000, "CIVIL"));
        employees.add(new Employee("E7", "Mark", "Professor", 61000, "CHEM"));
        employees.add(new Employee("E8", "Anna", "Associate Professor", 54000, "CSE"));
        employees.add(new Employee("E9", "Paul", "Assistant Professor", 49000, "ECE"));
        employees.add(new Employee("E10", "Emma", "Professor", 63000, "MECH"));
        employees.add(new Employee("E11", "James", "Associate Professor", 52000, "CIVIL"));
        employees.add(new Employee("E12", "Sophie", "Assistant Professor", 47000, "CHEM"));
        employees.add(new Employee("E13", "Liam", "Professor", 64000, "CSE"));
        employees.add(new Employee("E14", "Olivia", "Associate Professor", 51000, "ECE"));
        employees.add(new Employee("E15", "Noah", "Assistant Professor", 46000, "MECH"));
        employees.add(new Employee("E16", "Ava", "Professor", 65000, "CIVIL"));
        employees.add(new Employee("E17", "William", "Associate Professor", 50000, "CHEM"));
        employees.add(new Employee("E18", "Mia", "Assistant Professor", 48000, "CSE"));

        System.out.println("=== DATA VISUALIZATION SYSTEM ===");
        System.out.print("Do you want to visualize students, faculties, or both? ");
        String choice = sc.nextLine().trim().toLowerCase();

        while (!choice.equals("student") && !choice.equals("faculty") && !choice.equals("both")) {
            System.out.println("❌ Invalid choice! Enter 'student', 'faculty', or 'both'.");
            System.out.print("Your choice: ");
            choice = sc.nextLine().trim().toLowerCase();
        }

        // Generate charts
        if (choice.equals("student")) {
            Map<String, Map<String, Integer>> studentData = new HashMap<>();
            for (Student student : students) {
                String dept = student.getDepartment();
                studentData.computeIfAbsent(dept, k -> new HashMap<>()).merge("Students", 1, Integer::sum);
            }

            JFrame studentFrame = new JFrame("Student Department Visualization");
            studentFrame.add(new BarChartPanel(studentData, "Students by Department"));
            studentFrame.setSize(800, 600);
            studentFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            studentFrame.setLocationRelativeTo(null);
            studentFrame.setVisible(true);

        } else if (choice.equals("faculty")) {
            Map<String, Map<String, Integer>> facultyData = new HashMap<>();
            for (Employee emp : employees) {
                String dept = emp.getDepartment();
                facultyData.computeIfAbsent(dept, k -> new HashMap<>()).merge("Faculties", 1, Integer::sum);
            }

            JFrame facultyFrame = new JFrame("Faculty Department Visualization");
            facultyFrame.add(new BarChartPanel(facultyData, "Faculties by Department"));
            facultyFrame.setSize(800, 600);
            facultyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            facultyFrame.setLocationRelativeTo(null);
            facultyFrame.setVisible(true);

        } else if (choice.equals("both")) {
            Map<String, Map<String, Integer>> combinedData = new HashMap<>();
            for (Student s : students)
                combinedData.computeIfAbsent(s.getDepartment(), k -> new HashMap<>()).merge("Students", 1, Integer::sum);
            for (Employee e : employees)
                combinedData.computeIfAbsent(e.getDepartment(), k -> new HashMap<>()).merge("Faculties", 1, Integer::sum);

            JFrame combinedFrame = new JFrame("Student-Faculty Department Comparison");
            combinedFrame.add(new BarChartPanel(combinedData, "Students vs Faculties by Department"));
            combinedFrame.setSize(1200, 600);
            combinedFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            combinedFrame.setLocationRelativeTo(null);
            combinedFrame.setVisible(true);
        }

        System.out.println("\n📊 Charts are displayed in separate windows.");
        System.out.println("💡 Close the chart windows when done.");
        System.out.print("Press Enter to exit...");
        sc.nextLine();
        sc.close();
    }
}
