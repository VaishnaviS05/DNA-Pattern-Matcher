import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

public class DNAAlignmentGUI extends JFrame {
    private JTextField patternInput;
    private JTextPane dnaPane;
    private JTextArea resultArea;
    private JComboBox<String> algorithmComboBox;
    private JLabel dnaFileLabel;
    private JButton loadFileButton;
    
    private String dnaSequence = "";
    private String currentFileName = "";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                DNAAlignmentGUI gui = new DNAAlignmentGUI();
                gui.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Error starting application: " + e.getMessage(),
                    "Fatal Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    public DNAAlignmentGUI() {
        setTitle("DNA Alignment Tool");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initializeComponents();
        initializeDefaultFile();
    }

    private void initializeComponents() {
        // Top panel for file loading
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.setBackground(new Color(245, 245, 245));
        
        dnaFileLabel = new JLabel("No file loaded");
        dnaFileLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        loadFileButton = new JButton("Load DNA File");
        loadFileButton.setBackground(new Color(70, 130, 180));
        loadFileButton.setForeground(Color.BLACK);
        loadFileButton.addActionListener(e -> loadDNAFile());
        
        topPanel.add(dnaFileLabel, BorderLayout.CENTER);
        topPanel.add(loadFileButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center panel for input
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel algorithmLabel = new JLabel("Select Algorithm:");
        algorithmLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(algorithmLabel, gbc);

        String[] algorithms = {"Z-Algorithm", "Knuth-Morris-Pratt (KMP)", "Boyer-Moore"};
        algorithmComboBox = new JComboBox<>(algorithms);
        algorithmComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 0;
        centerPanel.add(algorithmComboBox, gbc);

        JLabel patternLabel = new JLabel("Enter DNA Pattern:");
        patternLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(patternLabel, gbc);

        patternInput = new JTextField(25);
        patternInput.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 1;
        centerPanel.add(patternInput, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(centerPanel.getBackground());

        JButton searchButton = createButton("Search", new Color(50, 205, 50), e -> searchPattern());
        JButton clearButton = createButton("Clear", new Color(220, 20, 60), e -> clearFields());

        buttonPanel.add(searchButton);
        buttonPanel.add(clearButton);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        centerPanel.add(buttonPanel, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel for output
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // DNA sequence display
        JPanel dnaPanel = new JPanel(new BorderLayout());
        dnaPanel.setBorder(BorderFactory.createTitledBorder("DNA Sequence"));
        
        dnaPane = new JTextPane();
        dnaPane.setFont(new Font("Monospaced", Font.PLAIN, 14));
        dnaPane.setEditable(false);
        dnaPanel.add(new JScrollPane(dnaPane), BorderLayout.CENTER);
        bottomPanel.add(dnaPanel);

        // Results panel
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Results"));
        
        resultArea = new JTextArea(4, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Arial", Font.PLAIN, 14));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        JButton saveButton = createButton("Save Results", new Color(70, 130, 180), e -> saveResults());
        
        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        savePanel.setBackground(resultPanel.getBackground());
        savePanel.add(saveButton);
        resultPanel.add(savePanel, BorderLayout.SOUTH);

        bottomPanel.add(resultPanel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bgColor, ActionListener listener) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(120, 35));
        button.addActionListener(listener);
        return button;
    }

    private void initializeDefaultFile() {
        File defaultFile = new File("dna_input.fasta");
        if (!defaultFile.exists()) {
            try (FileWriter writer = new FileWriter(defaultFile)) {
                writer.write(">sample_dna_sequence\n");
                writer.write("AGCTAGCTAGCTAGCTAGCTAGCTAGCTAGCT\n");
                writer.write("TCGATCGATCGATCGATCGATCGATCGATCGA\n");
            } catch (IOException e) {
                showError("Could not create default DNA file: " + e.getMessage());
            }
        }
        readFastaFile(defaultFile.getPath());
    }

    private void loadDNAFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
        int returnValue = fileChooser.showOpenDialog(this);
        
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            readFastaFile(selectedFile.getPath());
            currentFileName = selectedFile.getName();
            dnaFileLabel.setText("Loaded: " + currentFileName);
        }
    }

    private void readFastaFile(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            StringBuilder builder = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(">")) {
                    builder.append(line.trim());
                }
            }
            dnaSequence = builder.toString();
            dnaPane.setText(dnaSequence);
        } catch (IOException e) {
            showError("Error reading DNA file: " + e.getMessage());
            dnaSequence = "";
            dnaPane.setText("Error loading DNA sequence");
        }
    }

    private void searchPattern() {
        String pattern = patternInput.getText().toUpperCase().replaceAll("[^ACGT]", "");
        String text = dnaSequence.toUpperCase();

        if (pattern.isEmpty()) {
            showError("Please enter a valid DNA pattern (ACGT only).");
            return;
        }

        if (text.isEmpty()) {
            showError("No DNA sequence loaded. Please load a file first.");
            return;
        }

        String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
        ArrayList<Integer> positions = new ArrayList<>();
        long startTime = System.nanoTime();
        
        switch (selectedAlgorithm) {
            case "Z-Algorithm":
                positions = zAlgorithmSearch(pattern, text);
                break;
            case "Knuth-Morris-Pratt (KMP)":
                positions = kmpSearch(pattern, text);
                break;
            case "Boyer-Moore":
                positions = boyerMooreSearch(pattern, text);
                break;
        }
        
        long endTime = System.nanoTime();
        double durationMs = (endTime - startTime) / 1e6;

        highlightMatches(pattern, positions);

        if (positions.isEmpty()) {
            resultArea.setText(String.format(
                "DNA sequence: %s\nAlgorithm: %s\nPattern not found in the sequence.\nExecution time: %.3f ms",
                currentFileName, selectedAlgorithm, durationMs));
        } else {
            resultArea.setText(String.format(
                "DNA sequence: %s\nAlgorithm: %s\nPattern found at positions: %s\nNumber of matches: %d\nExecution time: %.3f ms",
                currentFileName, selectedAlgorithm, formatPositions(positions), positions.size(), durationMs));
        }
    }

    private ArrayList<Integer> zAlgorithmSearch(String pattern, String text) {
        ArrayList<Integer> positions = new ArrayList<>();
        String concat = pattern + "$" + text;
        int l = concat.length();
        int[] z = new int[l];
        int left = 0, right = 0;

        for (int i = 1; i < l; i++) {
            if (i <= right) {
                z[i] = Math.min(right - i + 1, z[i - left]);
            }
            while (i + z[i] < l && concat.charAt(z[i]) == concat.charAt(i + z[i])) {
                z[i]++;
            }
            if (i + z[i] - 1 > right) {
                left = i;
                right = i + z[i] - 1;
            }
        }

        for (int i = 0; i < l; i++) {
            if (z[i] == pattern.length()) {
                positions.add(i - pattern.length() - 1);
            }
        }

        return positions;
    }

    private ArrayList<Integer> kmpSearch(String pattern, String text) {
        ArrayList<Integer> positions = new ArrayList<>();
        int[] lps = computeLPSArray(pattern);
        int i = 0; // index for text
        int j = 0; // index for pattern
        int n = text.length();
        int m = pattern.length();

        while (i < n) {
            if (pattern.charAt(j) == text.charAt(i)) {
                i++;
                j++;
            }
            if (j == m) {
                positions.add(i - j);
                j = lps[j - 1];
            } else if (i < n && pattern.charAt(j) != text.charAt(i)) {
                if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i++;
                }
            }
        }
        return positions;
    }

    private int[] computeLPSArray(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        int len = 0;
        int i = 1;
        lps[0] = 0;

        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = len;
                    i++;
                }
            }
        }
        return lps;
    }

    private ArrayList<Integer> boyerMooreSearch(String pattern, String text) {
        ArrayList<Integer> positions = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        
        if (m == 0 || n == 0 || m > n) {
            return positions;
        }

        Map<Character, Integer> badChar = preprocessBadCharShift(pattern);
        int[] goodSuffix = preprocessGoodSuffixShift(pattern);

        int s = 0; // shift of the pattern with respect to text
        while (s <= (n - m)) {
            int j = m - 1;

            while (j >= 0 && pattern.charAt(j) == text.charAt(s + j)) {
                j--;
            }

            if (j < 0) {
                positions.add(s);
                s += goodSuffix[0];
            } else {
                int badCharShift = j - badChar.getOrDefault(text.charAt(s + j), -1);
                int goodSuffixShift = goodSuffix[j + 1];
                s += Math.max(badCharShift, goodSuffixShift);
            }
        }

        return positions;
    }

    private Map<Character, Integer> preprocessBadCharShift(String pattern) {
        Map<Character, Integer> badChar = new HashMap<>();
        int m = pattern.length();
        
        for (int i = 0; i < m; i++) {
            badChar.put(pattern.charAt(i), i);
        }
        
        return badChar;
    }

    private int[] preprocessGoodSuffixShift(String pattern) {
        int m = pattern.length();
        int[] goodSuffix = new int[m + 1];
        int[] suffix = computeSuffixArray(pattern);
        
        Arrays.fill(goodSuffix, m);
        
        for (int i = m - 1; i >= 0; i--) {
            if (suffix[i] == i + 1) {
                for (int j = 0; j < m - 1 - i; j++) {
                    if (goodSuffix[j] == m) {
                        goodSuffix[j] = m - 1 - i;
                    }
                }
            }
        }
        
        for (int i = 0; i < m - 1; i++) {
            goodSuffix[m - 1 - suffix[i]] = m - 1 - i;
        }
        
        return goodSuffix;
    }
    
    private int[] computeSuffixArray(String pattern) {
        int m = pattern.length();
        int[] suffix = new int[m];
        suffix[m - 1] = m;
        int f = 0, g = m - 1;
        
        for (int i = m - 2; i >= 0; i--) {
            if (i > g && suffix[i + m - 1 - f] < i - g) {
                suffix[i] = suffix[i + m - 1 - f];
            } else {
                if (i < g) {
                    g = i;
                }
                f = i;
                while (g >= 0 && pattern.charAt(g) == pattern.charAt(g + m - 1 - f)) {
                    g--;
                }
                suffix[i] = f - g;
            }
        }
        return suffix;
    }

    private void highlightMatches(String pattern, ArrayList<Integer> positions) {
        dnaPane.setText(dnaSequence);
        StyledDocument doc = dnaPane.getStyledDocument();
        
        Style style1 = dnaPane.addStyle("Highlight1", null);
        StyleConstants.setBackground(style1, new Color(255, 255, 150));
        Style style2 = dnaPane.addStyle("Highlight2", null);
        StyleConstants.setBackground(style2, new Color(200, 255, 150));
        
        for (int i = 0; i < positions.size(); i++) {
            int pos = positions.get(i);
            if (pos >= 0 && pos + pattern.length() <= dnaSequence.length()) {
                Style style = (i % 2 == 0) ? style1 : style2;
                doc.setCharacterAttributes(pos, pattern.length(), style, false);
            }
        }
    }

    private String formatPositions(ArrayList<Integer> positions) {
        if (positions.size() <= 10) {
            return positions.toString();
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < 5; i++) {
            sb.append(positions.get(i)).append(", ");
        }
        sb.append("..., ");
        for (int i = positions.size() - 5; i < positions.size(); i++) {
            sb.append(positions.get(i));
            if (i < positions.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("] (total: ").append(positions.size()).append(" positions)");
        return sb.toString();
    }

    private void clearFields() {
        patternInput.setText("");
        dnaPane.setText(dnaSequence);
        resultArea.setText("");
    }

    private void saveResults() {
        if (resultArea.getText().isEmpty()) {
            showError("No results to save.");
            return;
        }

        try {
            File file = new File("save_result.txt");
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("=== DNA Alignment Results ===\n");
                writer.write("Timestamp: " + new java.util.Date() + "\n\n");
                writer.write("Input File: " + currentFileName + "\n");
                writer.write("DNA Sequence Length: " + dnaSequence.length() + "\n\n");
                writer.write("Search Parameters:\n");
                writer.write("- Algorithm: " + algorithmComboBox.getSelectedItem() + "\n");
                writer.write("- Pattern: " + patternInput.getText() + "\n\n");
                writer.write("Results:\n" + resultArea.getText() + "\n\n");
                writer.write("DNA Sequence Preview (first 100 chars):\n");
                writer.write(dnaSequence.substring(0, Math.min(100, dnaSequence.length())));
                if (dnaSequence.length() > 100) {
                    writer.write("... [truncated]");
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Results saved to:\n" + file.getAbsolutePath(),
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            showError("Error saving results: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}