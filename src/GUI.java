import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GUI extends JFrame {
    private JTextField clientsField;
    private JTextField serversField;
    private JTextField timeLimitField;
    private JTextField minArrivalField;
    private JTextField maxArrivalField;
    private JTextField minServiceField;
    private JTextField maxServiceField;
    private JComboBox<String> strategyCombo;
    private JTextArea logArea;
    private JButton startButton;
    private JButton stopButton;
    private SimulationManager simulationManager;
    private Thread simulationThread;

    public GUI() {
        setTitle("Queues Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel setupPanel = createSetupPanel();
        JPanel visualizationPanel = createVisualizationPanel();

        add(setupPanel, BorderLayout.NORTH);
        add(visualizationPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createSetupPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 7, 7));
        panel.setBorder(BorderFactory.createTitledBorder("Simulation Setup"));
        panel.setPreferredSize(new Dimension(1000, 250));

        panel.add(new JLabel("Number of Clients:"));
        clientsField = new JTextField();
        panel.add(clientsField);

        panel.add(new JLabel("Number of Servers:"));
        serversField = new JTextField();
        panel.add(serversField);

        panel.add(new JLabel("Simulation Time Limit:"));
        timeLimitField = new JTextField();
        panel.add(timeLimitField);

        panel.add(new JLabel("Min Arrival Time:"));
        minArrivalField = new JTextField();
        panel.add(minArrivalField);

        panel.add(new JLabel("Max Arrival Time:"));
        maxArrivalField = new JTextField();
        panel.add(maxArrivalField);

        panel.add(new JLabel("Min Service Time:"));
        minServiceField = new JTextField();
        panel.add(minServiceField);

        panel.add(new JLabel("Max Service Time:"));
        maxServiceField = new JTextField();
        panel.add(maxServiceField);

        panel.add(new JLabel("Strategy:"));
        strategyCombo = new JComboBox<>(new String[]{"SHORTEST_QUEUE", "SHORTEST_TIME"});
        panel.add(strategyCombo);

        startButton = new JButton("Start Simulation");
        startButton.addActionListener(new StartButtonListener());
        panel.add(startButton);

        stopButton = new JButton("Stop Simulation");
        stopButton.addActionListener(new StopButtonListener());
        stopButton.setEnabled(false);
        panel.add(stopButton);

        return panel;
    }

    private JPanel createVisualizationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Simulation"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 15));
        JScrollPane scrollPane = new JScrollPane(logArea);

        JPanel serversPanel = new JPanel();
        serversPanel.setLayout(new BoxLayout(serversPanel, BoxLayout.Y_AXIS));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                scrollPane, serversPanel);
        splitPane.setResizeWeight(0.7);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private class StartButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int clients = Integer.parseInt(clientsField.getText());
                int servers = Integer.parseInt(serversField.getText());
                int timeLimit = Integer.parseInt(timeLimitField.getText());
                int minArrival = Integer.parseInt(minArrivalField.getText());
                int maxArrival = Integer.parseInt(maxArrivalField.getText());
                int minService = Integer.parseInt(minServiceField.getText());
                int maxService = Integer.parseInt(maxServiceField.getText());
                SelectionPolicy policy = (strategyCombo.getSelectedItem().equals("SHORTEST_QUEUE"))
                        ? SelectionPolicy.SHORTEST_QUEUE : SelectionPolicy.SHORTEST_TIME;

                simulationManager = new SimulationManager(clients, servers, timeLimit,
                        minArrival, maxArrival, minService, maxService);
                simulationManager.setSelectionPolicy(policy);
                simulationManager.setLogArea(logArea);

                simulationThread = new Thread(simulationManager);
                simulationThread.start();

                startButton.setEnabled(false);
                stopButton.setEnabled(true);

                logArea.append("Simulation started with " + clients + " clients and " +
                        servers + " servers.\n");
                logArea.append("Using strategy: " + strategyCombo.getSelectedItem() + "\n");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(GUI.this,
                        "Please enter valid numbers in all fields",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class StopButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (simulationManager != null) {
                simulationManager.stopSimulation();
                simulationThread.interrupt();
                logArea.append("Simulation stopped by user.\n");
            }
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        }
    }

}