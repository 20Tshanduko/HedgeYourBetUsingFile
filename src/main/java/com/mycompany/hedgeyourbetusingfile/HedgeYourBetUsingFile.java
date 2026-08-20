/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.hedgeyourbetusingfile;

/**
 *
 * @author 24013517
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class HedgeYourBetUsingFile extends JFrame implements ActionListener {

    private static final String SCORE_FILE = "previous_score.txt";

    private final String[] options = { "Java", "Python", "C++" };

    private final String[] questions = {
        "Which language was originally developed by Sun Microsystems and runs on the JVM?",
        "Which language is known for simple syntax and is popular in data science?",
        "Which language is a superset of C created by Bjarne Stroustrup?",
        "Which language uses classes such as JCheckBox and JButton in its GUI library?",
        "Which language is famous for the pandas and NumPy libraries?"
    };

    private final int[] correctIndex = { 0, 1, 2, 0, 1 };

    private int currentQuestion = 0;
    private int score = 0;
    private int previousScore = 0;

    private JLabel questionLabel;
    private JCheckBox[] checkBoxes;
    private JButton submitButton;
    private JLabel scoreLabel;
    private JLabel previousScoreLabel;

    public HedgeYourBetUsingFile() {
        previousScore = readPreviousScore();

        setTitle("Hedge Your Bet - Using File");
        setSize(480, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 250));

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 90, 150));
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        previousScoreLabel = new JLabel("Previous score: " + previousScore);
        previousScoreLabel.setForeground(new Color(220, 230, 255));
        previousScoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        previousScoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        questionLabel = new JLabel();
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(previousScoreLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        topPanel.add(questionLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(new Color(245, 245, 250));
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        checkBoxes = new JCheckBox[3];
        for (int i = 0; i < 3; i++) {
            checkBoxes[i] = new JCheckBox();
            checkBoxes[i].setFont(new Font("SansSerif", Font.PLAIN, 14));
            checkBoxes[i].setBackground(new Color(245, 245, 250));
            checkBoxes[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            centerPanel.add(checkBoxes[i]);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bottomPanel.add(scoreLabel, BorderLayout.WEST);

        submitButton = new JButton("Submit");
        submitButton.setPreferredSize(new Dimension(80, 26));
        submitButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        submitButton.addActionListener(this);
        JPanel btnHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnHolder.setBackground(new Color(245, 245, 250));
        btnHolder.add(submitButton);
        bottomPanel.add(btnHolder, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        loadQuestion();
        setVisible(true);
    }

    private void loadQuestion() {
        questionLabel.setText("<html><body style='width:380px'>Q" + (currentQuestion + 1)
                + ". " + questions[currentQuestion] + "</body></html>");
        for (int i = 0; i < 3; i++) {
            checkBoxes[i].setText(options[i]);
            checkBoxes[i].setSelected(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int selectedCount = 0;
        boolean correctSelected = false;

        for (int i = 0; i < 3; i++) {
            if (checkBoxes[i].isSelected()) {
                selectedCount++;
                if (i == correctIndex[currentQuestion]) {
                    correctSelected = true;
                }
            }
        }

        if (selectedCount == 0) {
            JOptionPane.showMessageDialog(this, "Please select at least one answer.");
            return;
        }

        int pointsEarned = 0;
        if (correctSelected) {
            if (selectedCount == 1) pointsEarned = 5;
            else if (selectedCount == 2) pointsEarned = 2;
            else if (selectedCount == 3) pointsEarned = 1;
        }
        score += pointsEarned;
        scoreLabel.setText("Score: " + score);

        currentQuestion++;
        if (currentQuestion < questions.length) {
            loadQuestion();
        } else {
            finishGame();
        }
    }

    private void finishGame() {
        String message;
        if (score > 21) {
            message = "Fantastic!";
        } else if (score > 15) {
            message = "Very good";
        } else {
            message = "OK";
        }

        saveScore(score);

        JOptionPane.showMessageDialog(this,
                "Final score: " + score + " / 25\n" + message
                        + "\nPrevious score was: " + previousScore,
                "Quiz complete", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    private int readPreviousScore() {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.trim().isEmpty()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException ex) {
            System.out.println("Could not read previous score, defaulting to 0.");
        }
        return 0;
    }

    private void saveScore(int newScore) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORE_FILE))) {
            writer.println(newScore);
        } catch (IOException ex) {
            System.out.println("Could not save score: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HedgeYourBetUsingFile::new);
    }
}