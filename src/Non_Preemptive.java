import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Non_Preemptive {

    private JFrame frame;
    private JTable processTable, tatTable, wtTable;
    private DefaultTableModel processTableModel, tatTableModel, wtTableModel;
    private JTextField atField, btField, priorityField;
    private JLabel avgTATLabel, avgWTLabel, totalTATLabel, totalWTLabel;
    private JPanel ganttChartPanel;

    private List<Process> processList = new ArrayList<>();
    private List<Process> ganttChartProcesses = new ArrayList<>();

    Non_Preemptive() {

        // Create Frame
        frame = new JFrame("Non Pre-Emptive Priority Program");
        frame.setSize(800, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.getContentPane().setBackground(new Color(123, 211, 234)); // Set the frame background color to light blue (#7BD3EA)

        // Input Fields and Labels
        JLabel atLabel = new JLabel("Enter Arrival Time:");
        atLabel.setBounds(20, 20, 150, 30);
        frame.add(atLabel);

        atField = new JTextField();
        atField.setBounds(170, 20, 150, 30);
        frame.add(atField);

        JLabel btLabel = new JLabel("Enter Burst Time:");
        btLabel.setBounds(20, 60, 150, 30);
        frame.add(btLabel);

        btField = new JTextField();
        btField.setBounds(170, 60, 150, 30);
        frame.add(btField);

        JLabel priorityLabel = new JLabel("Enter Priority:");
        priorityLabel.setBounds(20, 100, 150, 30);
        frame.add(priorityLabel);

        priorityField = new JTextField();
        priorityField.setBounds(170, 100, 150, 30);
        frame.add(priorityField);

        // Buttons
        JButton submitButton = new JButton("Enter");
        submitButton.setBounds(20, 150, 100, 30);
        submitButton.setFocusable(false);
        frame.add(submitButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBounds(140, 150, 100, 30);
        deleteButton.setFocusable(false);
        frame.add(deleteButton);

        JButton calculateButton = new JButton("Calculate");
        calculateButton.setBounds(260, 150, 100, 30);
        calculateButton.setFocusable(false);
        frame.add(calculateButton);


        JButton clearAllButton = new JButton("Clear All");
        clearAllButton.setBounds(380, 150, 100, 30);
        clearAllButton.setFocusable(false);
        frame.add(clearAllButton);

        // Add ActionListeners for 'Enter' key submission
        atField.addActionListener(e -> submitButton.doClick());
        btField.addActionListener(e -> submitButton.doClick());
        priorityField.addActionListener(e -> submitButton.doClick());

        // Process Table
        processTableModel = new DefaultTableModel(
                new String[]{"Process", "AT", "BT", "Priority"}, 0
        );
        processTable = new JTable(processTableModel);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        processTable.setDefaultRenderer(Object.class, centerRenderer);

        processTable.setRowHeight(30);
        JScrollPane processScrollPane = new JScrollPane(processTable);
        processScrollPane.setBounds(20, 200, 740, 200);
        frame.add(processScrollPane);

        // Turnaround Time Table
        tatTableModel = new DefaultTableModel(new String[]{"Turnaround Time"}, 0);
        tatTable = new JTable(tatTableModel);
        tatTable.setRowHeight(30);
        JScrollPane tatScrollPane = new JScrollPane(tatTable);
        tatScrollPane.setBounds(20, 420, 360, 150);
        frame.add(tatScrollPane);

        // Waiting Time Table
        wtTableModel = new DefaultTableModel(new String[]{"Waiting Time"}, 0);
        wtTable = new JTable(wtTableModel);
        wtTable.setRowHeight(30);
        JScrollPane wtScrollPane = new JScrollPane(wtTable);
        wtScrollPane.setBounds(400, 420, 360, 150);
        frame.add(wtScrollPane);

        // Totals and Averages
        totalTATLabel = new JLabel("TTAT = ");
        totalTATLabel.setBounds(20, 580, 300, 30);
        frame.add(totalTATLabel);

        avgTATLabel = new JLabel("ATAT = ");
        avgTATLabel.setBounds(200, 580, 300, 30);
        frame.add(avgTATLabel);

        totalWTLabel = new JLabel("TWT = ");
        totalWTLabel.setBounds(400, 580, 300, 30);
        frame.add(totalWTLabel);

        avgWTLabel = new JLabel("AWT = ");
        avgWTLabel.setBounds(600, 580, 300, 30);
        frame.add(avgWTLabel);

        // Gantt Chart Panel
        ganttChartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int x = 20; // Starting X position
                int y = 20; // Y position
                int height = 50; // Height of each block

                // Calculate total burst time of all processes
                int totalBurstTime = ganttChartProcesses.stream()
                        .mapToInt(process -> process.burstTime)
                        .sum();

                // Get panel width and calculate scale dynamically
                int panelWidth = getWidth() - 40; // Subtract margins
                int scale = (totalBurstTime > 0) ? panelWidth / totalBurstTime : 1;

                // Defines colors for each process
                Map<Integer, Color> processColors = new HashMap<>();
                processColors.put(1, new Color(175, 220, 235)); // P1 = #afdceb
                processColors.put(2, new Color(202, 233, 245)); // P2 = #cae9f5
                processColors.put(3, new Color(240, 248, 255)); // P3 = #f0f8ff
                processColors.put(4, new Color(173, 216, 230)); // P4 = #add8e6
                processColors.put(5, new Color(134, 197, 216)); // P5 = #86c5d8
                processColors.put(6, new Color(176, 226, 232)); // P6 = #b0e2e8
                processColors.put(7, new Color(135, 206, 235)); // P7 = #87ceeb
                processColors.put(8, new Color(176, 219, 233)); // P8 = #b0dbe9

                for (Process process : ganttChartProcesses) {
                    int width = process.burstTime * scale;

                    // Set color based on process ID, default to white if ID is not in the map
                    g.setColor(processColors.getOrDefault(process.id, Color.WHITE));
                    g.fillRect(x, y, width, height);

                    // Draw black border around each process block
                    g.setColor(Color.BLACK);
                    g.drawRect(x, y, width, height);

                    // Draw process label
                    g.drawString("P" + process.id, x + width / 2 - 10, y + height / 2);

                    // Draw timeline markers
                    g.drawString(String.valueOf(process.completionTime - process.burstTime), x, y + height + 15);
                    x += width;
                }

                // Draw the final time marker
                if (!ganttChartProcesses.isEmpty()) {
                    int lastEndTime = ganttChartProcesses.get(ganttChartProcesses.size() - 1).completionTime;
                    g.drawString(String.valueOf(lastEndTime), x, y + height + 15);
                }

            }
        };
        ganttChartPanel.setBounds(20, 620, 740, 100); // Expanded for more processes
        ganttChartPanel.setBackground(Color.WHITE);
        frame.add(ganttChartPanel);

        // Add Footer with color
        JLabel footerLabel = new JLabel("Developed by: Austria, Basbas, Del Castillo", JLabel.CENTER);
        footerLabel.setBounds(0, 730, 800, 30); // Positioned at the very bottom
        footerLabel.setFont(new Font("Serif", Font.BOLD, 15)); // Bold font
        footerLabel.setOpaque(true); // Enable background color
        footerLabel.setBackground(new Color(255, 255, 255)); // Background white
        footerLabel.setForeground(Color.BLACK); // Set text color to black
        frame.add(footerLabel);

        // Button Actions
        submitButton.addActionListener(e -> addProcess());
        deleteButton.addActionListener(e -> deleteProcess());
        calculateButton.addActionListener(e -> calculateScheduling());
        clearAllButton.addActionListener(e -> deleteAllProcesses());

        // Show Frame
        frame.setVisible(true);
    }


    private void addProcess() {
        try {
            // Check if the limit of 8 processes has been reached
            if (processList.size() >= 8) {
                JOptionPane.showMessageDialog(frame,
                        "Process limit reached! You can only add up to 8 processes.",
                        "Limit Exceeded", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int at = Integer.parseInt(atField.getText());
            int bt = Integer.parseInt(btField.getText());
            int priority = Integer.parseInt(priorityField.getText());

            if (at < 0 || bt < 0 || priority < 0) {
                JOptionPane.showMessageDialog(frame,
                        "Negative values are not allowed! Please enter non-negative values for Arrival Time, Burst Time, and Priority.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int processId = processList.size() + 1;

            Process process = new Process(processId, at, bt, priority);
            processList.add(process);

            processTableModel.addRow(new Object[]{process.id, process.arrivalTime, process.burstTime, process.priority});

            // Clear input fields after successful submission
            atField.setText("");
            btField.setText("");
            priorityField.setText("");

            // Set focus back to Arrival Time field for convenience
            atField.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Invalid input! Please enter numeric values for Arrival Time, Burst Time, and Priority.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            atField.requestFocus(); // Ensure focus goes back to Arrival Time field even on error
        }
    }


    private void deleteProcess() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow != -1) {
            processList.remove(selectedRow);

            for (int i = 0; i < processList.size(); i++) {
                processList.get(i).id = i + 1;
            }

            processTableModel.setRowCount(0);
            for (Process process : processList) {
                processTableModel.addRow(new Object[]{process.id, process.arrivalTime, process.burstTime, process.priority});
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please select a process to delete.");
        }
    }

    private void deleteAllProcesses() {
        // Check if there are any processes to delete
        if (processList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No input to delete.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Clear process list and Gantt chart data
        processList.clear();
        ganttChartProcesses.clear();

        // Clear table models
        processTableModel.setRowCount(0);
        tatTableModel.setRowCount(0);
        wtTableModel.setRowCount(0);

        // Reset totals and averages labels
        totalTATLabel.setText("TTAT = ");
        avgTATLabel.setText("ATAT = ");
        totalWTLabel.setText("TWT = ");
        avgWTLabel.setText("AWT = ");

        // Repaint Gantt Chart
        ganttChartPanel.repaint();

        // Show confirmation dialog
        JOptionPane.showMessageDialog(frame, "All processes and results have been cleared.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }


    private void calculateScheduling() {
        // Check if there are enough processes to calculate
        if (processList.size() < 4) {
            JOptionPane.showMessageDialog(frame,
                    "Not enough processes to calculate. Please add at least 4 processes.",
                    "Insufficient Processes", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (Process process : processList) {
            if (process.arrivalTime < 0 || process.burstTime < 0 || process.priority < 0) {
                JOptionPane.showMessageDialog(frame,
                        "Negative values detected in the process list! Please fix the inputs before calculating.",
                        "Invalid Data", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<Process> processesCopy = new ArrayList<>(processList);
        processesCopy.sort(Comparator.comparingInt(p -> p.arrivalTime));
        PriorityQueue<Process> queue = new PriorityQueue<>(Comparator.comparingInt(p -> p.priority));

        ganttChartProcesses.clear();
        int currentTime = 0;
        double totalTAT = 0;
        double totalWT = 0;

        tatTableModel.setRowCount(0);
        wtTableModel.setRowCount(0);

        while (!processesCopy.isEmpty() || !queue.isEmpty()) {
            while (!processesCopy.isEmpty() && processesCopy.get(0).arrivalTime <= currentTime) {
                queue.add(processesCopy.remove(0));
            }

            if (!queue.isEmpty()) {
                Process process = queue.poll();

                int startTime = Math.max(currentTime, process.arrivalTime);
                int endTime = startTime + process.burstTime;
                currentTime = endTime;
                process.completionTime = endTime;

                Process ganttProcess = new Process(process.id, startTime, process.burstTime, process.priority);
                ganttProcess.completionTime = endTime;
                ganttChartProcesses.add(ganttProcess);

                process.turnAroundTime = process.completionTime - process.arrivalTime;
                process.waitingTime = startTime - process.arrivalTime;

                totalTAT += process.turnAroundTime;
                totalWT += process.waitingTime;
            } else {
                currentTime++;
            }
        }

        processList.sort(Comparator.comparingInt(p -> p.id));

        for (Process process : processList) {
            tatTableModel.addRow(new Object[]{
                    String.format("P%d = %d - %d = %d", process.id, process.completionTime, process.arrivalTime, process.turnAroundTime)
            });

            wtTableModel.addRow(new Object[]{
                    String.format("P%d = %d - %d = %d", process.id,
                            process.completionTime - process.burstTime, process.arrivalTime, process.waitingTime)
            });
        }

        avgTATLabel.setText(String.format("ATAT = %.2f ms", totalTAT / processList.size()));
        avgWTLabel.setText(String.format("AWT = %.2f ms", totalWT / processList.size()));
        totalTATLabel.setText(String.format("TTAT = %.0f ", totalTAT));
        totalWTLabel.setText(String.format("TWT = %.0f ", totalWT));

        ganttChartPanel.repaint();
    }
}