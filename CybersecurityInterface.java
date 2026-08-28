import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CybersecurityInterface extends JFrame {
    private JTextArea incidentArea;
    private JLabel classificationLabel;
    private JLabel analyzerLabel;
    private JLabel responsePlanLabel;
    private JLabel alertLabel;
    private JLabel statusLabel;
    private JButton analyzeButton;
    private int exampleIndex = 0;

    private static final String[] EXAMPLES = {
        "Several employees received suspicious emails asking them to click a link and enter their Microsoft 365 passwords.",
        "Several computers suddenly started encrypting files and displaying ransom messages.",
        "The firewall detected thousands of suspicious connections from unknown IP addresses."
    };

    public CybersecurityInterface() {
        setTitle("AI Cybersecurity Response Factory");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Top panel - Title
        JPanel titlePanel = createTitlePanel();
        add(titlePanel, BorderLayout.NORTH);

        // Middle panel - Main content
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        // Bottom panel - Status
        JPanel statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(33, 45, 69));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("AI Cybersecurity Response Factory");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("AI Classification + Abstract Factory Pattern");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(180, 180, 180));
        panel.add(subtitleLabel);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Left panel - Input
        JPanel inputPanel = createInputPanel();
        panel.add(inputPanel, BorderLayout.WEST);

        // Right panel - Results
        JPanel resultsPanel = createResultsPanel();
        panel.add(resultsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(350, 0));

        JLabel label = new JLabel("Describe the Incident:");
        label.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(label, BorderLayout.NORTH);

        incidentArea = new JTextArea(10, 30);
        incidentArea.setLineWrap(true);
        incidentArea.setWrapStyleWord(true);
        incidentArea.setFont(new Font("Arial", Font.PLAIN, 11));
        incidentArea.setText("Enter a cybersecurity incident description here...");
        incidentArea.setForeground(Color.GRAY);

        incidentArea.addFocusListener(new java.awt.event.FocusListener() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (incidentArea.getText().equals("Enter a cybersecurity incident description here...")) {
                    incidentArea.setText("");
                    incidentArea.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (incidentArea.getText().isEmpty()) {
                    incidentArea.setText("Enter a cybersecurity incident description here...");
                    incidentArea.setForeground(Color.GRAY);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(incidentArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        analyzeButton = new JButton("Analyze");
        analyzeButton.setFont(new Font("Arial", Font.BOLD, 11));
        analyzeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                analyzeIncident();
            }
        });
        buttonPanel.add(analyzeButton);

        JButton exampleButton = new JButton("Load Example");
        exampleButton.setFont(new Font("Arial", Font.PLAIN, 11));
        exampleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadExample();
            }
        });
        buttonPanel.add(exampleButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Arial", Font.PLAIN, 11));
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clear();
            }
        });
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));

        // Classification area
        JPanel classificationPanel = new JPanel(new BorderLayout());
        classificationPanel.setBorder(BorderFactory.createTitledBorder("AI Classification"));
        classificationLabel = new JLabel("Waiting for analysis");
        classificationLabel.setFont(new Font("Arial", Font.BOLD, 18));
        classificationLabel.setHorizontalAlignment(JLabel.CENTER);
        classificationLabel.setForeground(new Color(100, 100, 100));
        classificationPanel.add(classificationLabel, BorderLayout.CENTER);
        panel.add(classificationPanel, BorderLayout.NORTH);

        // Response family panels
        JPanel familyPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        familyPanel.setBorder(BorderFactory.createTitledBorder("Factory Response Family"));

        analyzerLabel = createResponseBox("Analyzer", "");
        responsePlanLabel = createResponseBox("Response Plan", "");
        alertLabel = createResponseBox("Alert", "");

        familyPanel.add(analyzerLabel.getParent());
        familyPanel.add(responsePlanLabel.getParent());
        familyPanel.add(alertLabel.getParent());

        panel.add(familyPanel, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createResponseBox(String title, String content) {
        JPanel box = new JPanel(new BorderLayout(0, 5));
        box.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        box.setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 11));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(220, 220, 220));
        box.add(titleLabel, BorderLayout.NORTH);

        JLabel contentLabel = new JLabel(content.isEmpty() ? "(pending)" : content);
        contentLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        contentLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentLabel.setVerticalAlignment(JLabel.TOP);
        box.add(contentLabel, BorderLayout.CENTER);

        return contentLabel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panel.setBackground(new Color(240, 240, 240));

        statusLabel = new JLabel("Ready. GROQ_API_KEY: " + (System.getenv("GROQ_API_KEY") != null ? "configured" : "NOT FOUND"));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        statusLabel.setForeground(System.getenv("GROQ_API_KEY") != null ? new Color(0, 120, 0) : new Color(180, 0, 0));
        panel.add(statusLabel, BorderLayout.CENTER);

        return panel;
    }

    private void loadExample() {
        incidentArea.setText(EXAMPLES[exampleIndex]);
        incidentArea.setForeground(Color.BLACK);
        exampleIndex = (exampleIndex + 1) % EXAMPLES.length;
    }

    private void clear() {
        incidentArea.setText("Enter a cybersecurity incident description here...");
        incidentArea.setForeground(Color.GRAY);
        classificationLabel.setText("Waiting for analysis");
        classificationLabel.setForeground(new Color(100, 100, 100));
        analyzerLabel.setText("(pending)");
        responsePlanLabel.setText("(pending)");
        alertLabel.setText("(pending)");
        statusLabel.setText("Ready. GROQ_API_KEY: " + (System.getenv("GROQ_API_KEY") != null ? "configured" : "NOT FOUND"));
        exampleIndex = 0;
    }

    private void analyzeIncident() {
        String incident = incidentArea.getText().trim();

        if (incident.isEmpty() || incident.equals("Enter a cybersecurity incident description here...")) {
            JOptionPane.showMessageDialog(this, "Please describe an incident first.", "Input Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        analyzeButton.setEnabled(false);
        classificationLabel.setText("Analyzing with Groq AI…");
        classificationLabel.setForeground(new Color(100, 100, 150));
        statusLabel.setText("Contacting Groq API...");

        // Use SwingWorker to avoid blocking the GUI
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                performAnalysis(incident);
                return null;
            }
        };

        worker.execute();
    }

    private void performAnalysis(String incident) {
        AIService aiService = new AIService();
        String classification = aiService.classifyIncident(incident);
        
        // Must update GUI on the Event Dispatch Thread
        final String finalClassification = classification;
        final String finalError = aiService.getLastError();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                CybersecurityFactory factory = null;
                String factoryName = "";

                switch (finalClassification) {
                    case "PHISHING":
                        factory = new PhishingFactory();
                        factoryName = "PhishingFactory";
                        classificationLabel.setText("PHISHING");
                        classificationLabel.setForeground(new Color(200, 50, 50));
                        break;
                    case "MALWARE":
                        factory = new MalwareFactory();
                        factoryName = "MalwareFactory";
                        classificationLabel.setText("MALWARE");
                        classificationLabel.setForeground(new Color(180, 80, 0));
                        break;
                    case "NETWORK_ATTACK":
                        factory = new NetworkAttackFactory();
                        factoryName = "NetworkAttackFactory";
                        classificationLabel.setText("NETWORK_ATTACK");
                        classificationLabel.setForeground(new Color(50, 100, 200));
                        break;
                    case "API_KEY_MISSING":
                        showError("Error: GROQ_API_KEY environment variable not configured.");
                        return;
                    case "HTTP_ERROR":
                        showError("Error: " + finalError);
                        return;
                    case "CONNECTION_ERROR":
                        showError("Error: Cannot connect to Groq API.");
                        return;
                    case "UNKNOWN":
                        showError("Error: AI could not classify the incident. (" + finalError + ")");
                        return;
                    default:
                        showError("Error: Unexpected response.");
                        return;
                }

                // Create the related family of cybersecurity objects through Abstract Factory
                Analyzer analyzer = factory.createAnalyzer();
                ResponsePlan responsePlan = factory.createResponsePlan();
                Alert alert = factory.createAlert();

                // Display the results
                analyzerLabel.setText(analyzer.analyze());
                responsePlanLabel.setText(responsePlan.createPlan());
                alertLabel.setText(alert.createAlert());

                statusLabel.setText("Groq AI classified the incident and " + factoryName + " created the response family.");
                analyzeButton.setEnabled(true);
            }
        });
    }

    private void showError(String message) {
        classificationLabel.setText("ERROR");
        classificationLabel.setForeground(new Color(200, 0, 0));
        analyzerLabel.setText(message);
        responsePlanLabel.setText("");
        alertLabel.setText("");
        statusLabel.setText(message);
        analyzeButton.setEnabled(true);
    }
}
