// =============================================================
// GamePanel.java — Main game UI and logic
// Contains all screens: Home, Game, Result, Instructions, Scores
// =============================================================

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {

    // ===== COLOR PALETTE (Funbrain-inspired) =====
    static final Color PURPLE = new Color(124, 58, 237);
    static final Color LIGHT_PURPLE = new Color(167, 139, 250);
    static final Color SKY_BLUE = new Color(56, 189, 248);
    static final Color PINK = new Color(236, 72, 153);
    static final Color YELLOW = new Color(251, 191, 36);
    static final Color GREEN = new Color(34, 197, 94);
    static final Color RED = new Color(239, 68, 68);
    static final Color BG_TOP = new Color(109, 60, 220);
    static final Color BG_BOT = new Color(40, 120, 220);
    static final Color CARD = new Color(255, 255, 255, 235);

    // ===== FONTS =====
    static final Font TITLE_F = new Font("Segoe UI", Font.BOLD, 28);
    static final Font HEAD_F = new Font("Segoe UI", Font.BOLD, 20);
    static final Font BODY_F = new Font("Segoe UI", Font.PLAIN, 15);
    static final Font BTN_F = new Font("Segoe UI", Font.BOLD, 15);
    static final Font BIG_F = new Font("Segoe UI", Font.BOLD, 48);

    // ===== GAME STATE =====
    private int secretNumber, attemptsLeft, maxAttempts, numberRange;
    private int totalScore, currentRound;
    private String difficulty = "Medium";
    private boolean gameActive = false;
    private ArrayList<Integer> guesses = new ArrayList<>();
    private Random random = new Random();
    private int elapsedSeconds = 0;
    private Timer clockTimer;

    // ===== UI COMPONENTS =====
    private CardLayout cards;
    private JPanel cardPanel;
    private JLabel lblFeedback, lblMascot, lblAttempts, lblTimer, lblRound, lblScore;
    private JTextField txtGuess;
    private JButton btnGuess, btnHint;
    private JProgressBar progressBar;
    private JPanel bubblePanel;
    private JPanel confettiLayer;
    private ArrayList<int[]> confetti = new ArrayList<>();
    private Timer confettiTimer;

    // ===== CONSTRUCTOR =====
    public GamePanel() {
        setLayout(new BorderLayout());

        // --- Top navigation ---
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        nav.setOpaque(true);
        JButton navPlay = makeNav("🎮 Play", true);
        JButton navHow = makeNav("📖 How to Play", true);
        JButton navScores = makeNav("🏆 Scores", true);
        nav.add(navPlay);
        nav.add(navHow);
        nav.add(navScores);

        // --- Header ---
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(18, 10, 0, 10));
        JLabel title = new JLabel("🎯 Guess the Number", SwingConstants.CENTER);
        title.setFont(TITLE_F);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Can you crack the secret number?", SwingConstants.CENTER);
        sub.setFont(BODY_F);
        sub.setForeground(new Color(220, 220, 255));
        sub.setAlignmentX(CENTER_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        header.add(Box.createVerticalStrut(6));
        header.add(nav);

        // --- Card panel for screens ---
        cards = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setOpaque(false);
        cardPanel.add(buildHomeScreen(), "home");
        cardPanel.add(buildGameScreen(), "game");
        cardPanel.add(buildHowScreen(), "how");
        cardPanel.add(buildScoresScreen(), "scores");

        add(header, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);

        // --- Confetti overlay (transparent) ---
        confettiLayer = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                for (int[] p : confetti) {
                    g2.setColor(new Color(p[4], p[5], p[6]));
                    g2.fillRoundRect(p[0], p[1], p[2], p[3], 4, 4);
                }
            }
        };
        confettiLayer.setOpaque(false);
        confettiLayer.setVisible(false);

        // --- Nav button actions ---
        navPlay.addActionListener(e -> cards.show(cardPanel, "home"));
        navHow.addActionListener(e -> cards.show(cardPanel, "how"));
        navScores.addActionListener(e -> {
            refreshScores();
            cards.show(cardPanel, "scores");
        });

        // --- Game timer ---
        clockTimer = new Timer(1000, e -> {
            elapsedSeconds++;
            int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
            lblTimer.setText(String.format("⏱ %02d:%02d", m, s));
        });
    }

    // ===== PAINT GRADIENT BACKGROUND =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    // ============================================================
    // SCREEN BUILDERS
    // ============================================================

    // --- HOME / DIFFICULTY PICKER ---
    private JComponent buildHomeScreen() {
        JPanel p = makeCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel h = centered("Choose Difficulty", HEAD_F, PURPLE);
        p.add(h);
        p.add(Box.createVerticalStrut(20));

        String[][] diffs = {
                { "😊 Easy", "1–50 • 10 tries", "easy" },
                { "🤔 Medium", "1–100 • 7 tries", "medium" },
                { "🔥 Hard", "1–200 • 5 tries", "hard" }
        };
        Color[] cols = { GREEN, YELLOW, RED };

        for (int i = 0; i < 3; i++) {
            final String diff = diffs[i][2];
            JButton b = makeColorBtn(diffs[i][0] + "  —  " + diffs[i][1], cols[i]);
            b.setMaximumSize(new Dimension(360, 55));
            b.setAlignmentX(CENTER_ALIGNMENT);
            b.addActionListener(e -> startNewGame(diff));
            p.add(b);
            p.add(Box.createVerticalStrut(12));
        }
        return wrap(p);
    }

    // --- MAIN GAME SCREEN ---
    private JComponent buildGameScreen() {
        JPanel p = makeCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        // Info row
        JPanel info = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        info.setOpaque(false);
        lblRound = new JLabel("Round: 1");
        lblRound.setFont(BTN_F);
        lblRound.setForeground(PURPLE);
        lblScore = new JLabel("Score: 0");
        lblScore.setFont(BTN_F);
        lblScore.setForeground(PINK);
        lblTimer = new JLabel("⏱ 00:00");
        lblTimer.setFont(BTN_F);
        lblTimer.setForeground(SKY_BLUE);
        info.add(lblRound);
        info.add(lblScore);
        info.add(lblTimer);
        info.setAlignmentX(CENTER_ALIGNMENT);
        p.add(info);

        // Progress bar
        lblAttempts = new JLabel("Attempts left: 7 / 7");
        lblAttempts.setFont(BODY_F);
        lblAttempts.setAlignmentX(CENTER_ALIGNMENT);
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(100);
        progressBar.setForeground(GREEN);
        progressBar.setPreferredSize(new Dimension(300, 16));
        progressBar.setMaximumSize(new Dimension(400, 16));
        progressBar.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(8));
        p.add(lblAttempts);
        p.add(Box.createVerticalStrut(4));
        p.add(progressBar);

        // Mascot + Feedback
        lblMascot = new JLabel("🤖", SwingConstants.CENTER);
        lblMascot.setFont(BIG_F);
        lblMascot.setAlignmentX(CENTER_ALIGNMENT);
        lblFeedback = new JLabel("Take a guess!", SwingConstants.CENTER);
        lblFeedback.setFont(HEAD_F);
        lblFeedback.setForeground(PURPLE);
        lblFeedback.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(14));
        p.add(lblMascot);
        p.add(Box.createVerticalStrut(6));
        p.add(lblFeedback);

        // Input row
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        inputRow.setOpaque(false);
        txtGuess = new JTextField(8);
        txtGuess.setFont(HEAD_F);
        txtGuess.setHorizontalAlignment(JTextField.CENTER);
        txtGuess.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LIGHT_PURPLE, 2, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        btnGuess = makeColorBtn("Guess!", PURPLE);
        inputRow.add(txtGuess);
        inputRow.add(btnGuess);
        inputRow.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(16));
        p.add(inputRow);

        // Previous guesses
        JLabel prevL = new JLabel("Your guesses:");
        prevL.setFont(BODY_F);
        prevL.setAlignmentX(CENTER_ALIGNMENT);
        bubblePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        bubblePanel.setOpaque(false);
        bubblePanel.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(12));
        p.add(prevL);
        p.add(bubblePanel);

        // Hint button
        btnHint = makeColorBtn("💡 Hint", SKY_BLUE);
        btnHint.setAlignmentX(CENTER_ALIGNMENT);
        p.add(Box.createVerticalStrut(10));
        p.add(btnHint);

        // ---- EVENT LISTENERS ----
        btnGuess.addActionListener(e -> processGuess());
        txtGuess.addActionListener(e -> processGuess()); // Enter key
        btnHint.addActionListener(e -> showHint());

        return wrap(p);
    }

    // --- HOW TO PLAY SCREEN ---
    private JComponent buildHowScreen() {
        JPanel p = makeCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        p.add(centered("📖 How to Play", HEAD_F, PURPLE));
        p.add(Box.createVerticalStrut(14));

        String[] steps = {
                "1️⃣  Pick a difficulty — Easy, Medium, or Hard.",
                "2️⃣  Type a number and click 'Guess!' or press Enter.",
                "3️⃣  Read the hint — Too High ⬆️, Too Low ⬇️, or Correct 🎉",
                "4️⃣  Fewer guesses = more points!"
        };
        for (String s : steps) {
            JLabel l = new JLabel(s);
            l.setFont(BODY_F);
            l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            l.setAlignmentX(LEFT_ALIGNMENT);
            p.add(l);
        }

        p.add(Box.createVerticalStrut(16));
        p.add(centered("⭐ Scoring", HEAD_F, PINK));
        p.add(Box.createVerticalStrut(8));

        String[][] scoring = {
                { "1 – 3 guesses", "🌟 100 points" },
                { "4 – 6 guesses", "⭐ 70 points" },
                { "7 – 10 guesses", "✨ 50 points" }
        };
        for (String[] row : scoring) {
            JLabel l = new JLabel("   " + row[0] + "  →  " + row[1]);
            l.setFont(BODY_F);
            l.setAlignmentX(LEFT_ALIGNMENT);
            p.add(l);
        }
        return wrap(p);
    }

    // --- SCOREBOARD SCREEN ---
    private JComponent buildScoresScreen() {
        JPanel p = makeCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        p.add(centered("🏆 High Scores", HEAD_F, PURPLE));
        p.add(Box.createVerticalStrut(12));
        // Scores will be added dynamically by refreshScores()
        JButton clear = makeColorBtn("🗑 Clear Scores", RED);
        clear.setAlignmentX(CENTER_ALIGNMENT);
        clear.addActionListener(e -> {
            ScoreManager.clearScores();
            refreshScores();
            JOptionPane.showMessageDialog(this, "Scores cleared!");
        });
        p.add(Box.createVerticalStrut(12));
        p.add(clear);
        return wrap(p);
    }

    // ============================================================
    // GAME LOGIC
    // ============================================================

    // --- Start a new game with chosen difficulty ---
    private void startNewGame(String diff) {
        this.difficulty = diff;
        currentRound = 1;
        totalScore = 0;

        // Set range and max attempts based on difficulty
        switch (diff) {
            case "easy":
                numberRange = 50;
                maxAttempts = 10;
                break;
            case "hard":
                numberRange = 200;
                maxAttempts = 5;
                break;
            default:
                numberRange = 100;
                maxAttempts = 7;
                break; // medium
        }
        startRound();
    }

    // --- Start a new round (generate number, reset UI) ---
    private void startRound() {
        // Generate a random number between 1 and numberRange
        secretNumber = random.nextInt(numberRange) + 1;
        attemptsLeft = maxAttempts;
        gameActive = true;
        guesses.clear();
        elapsedSeconds = 0;

        // Update UI labels
        lblRound.setText("Round: " + currentRound);
        lblScore.setText("Score: " + totalScore);
        lblTimer.setText("⏱ 00:00");
        lblMascot.setText("🤖");
        lblFeedback.setText("I'm thinking of 1–" + numberRange + "...");
        lblFeedback.setForeground(PURPLE);
        updateProgress();
        bubblePanel.removeAll();
        txtGuess.setText("");
        txtGuess.setEnabled(true);
        btnGuess.setEnabled(true);
        btnHint.setEnabled(true);

        // Start the timer
        clockTimer.restart();

        // Show game screen
        cards.show(cardPanel, "game");
        txtGuess.requestFocusInWindow();
    }

    // --- Process the user's guess ---
    private void processGuess() {
        if (!gameActive)
            return;

        String text = txtGuess.getText().trim();

        // Validate input
        int guess;
        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            lblFeedback.setText("⚠️ Enter a valid number!");
            lblFeedback.setForeground(RED);
            shakeEffect(txtGuess);
            return;
        }

        // Check range
        if (guess < 1 || guess > numberRange) {
            lblFeedback.setText("⚠️ Enter 1–" + numberRange + "!");
            lblFeedback.setForeground(RED);
            shakeEffect(txtGuess);
            return;
        }

        // Record the guess
        guesses.add(guess);
        attemptsLeft--;
        addBubble(guess);
        updateProgress();
        txtGuess.setText("");

        // --- Check the guess ---
        if (guess == secretNumber) {
            // CORRECT! Player wins this round
            onWin();
        } else if (attemptsLeft <= 0) {
            // Out of attempts — player loses
            onLose();
        } else if (guess > secretNumber) {
            lblMascot.setText("⬇️");
            lblFeedback.setText("Too High! Try lower.");
            lblFeedback.setForeground(RED);
            shakeEffect(txtGuess);
            playBeep(300, 150);
        } else {
            lblMascot.setText("⬆️");
            lblFeedback.setText("Too Low! Try higher.");
            lblFeedback.setForeground(SKY_BLUE);
            shakeEffect(txtGuess);
            playBeep(400, 150);
        }

        txtGuess.requestFocusInWindow();
    }

    // --- Player guessed correctly ---
    private void onWin() {
        clockTimer.stop();
        gameActive = false;

        int used = guesses.size();
        int points = (used <= 3) ? 100 : (used <= 6) ? 70 : 50;
        totalScore += points;

        lblMascot.setText("🎉");
        lblFeedback.setText("CORRECT! +" + points + " pts");
        lblFeedback.setForeground(GREEN);
        txtGuess.setEnabled(false);
        btnGuess.setEnabled(false);

        playBeep(600, 100);
        playBeep(800, 200);

        // Show result dialog after a short delay
        Timer t = new Timer(800, e -> showResult(true, points));
        t.setRepeats(false);
        t.start();
    }

    // --- Player ran out of attempts ---
    private void onLose() {
        clockTimer.stop();
        gameActive = false;

        lblMascot.setText("😢");
        lblFeedback.setText("Game Over! It was " + secretNumber);
        lblFeedback.setForeground(RED);
        txtGuess.setEnabled(false);
        btnGuess.setEnabled(false);

        playBeep(200, 300);

        Timer t = new Timer(800, e -> showResult(false, 0));
        t.setRepeats(false);
        t.start();
    }

    // --- Show win/lose result dialog ---
    private void showResult(boolean won, int points) {
        String emoji = won ? "🎉🏆🎉" : "😢💔😢";
        String title = won ? "You Won!" : "Game Over!";
        String msg = won
                ? "Guessed in " + guesses.size() + " attempts!\n"
                        + "+" + points + " points (Total: " + totalScore + ")\n"
                        + "Time: " + lblTimer.getText()
                : "The number was: " + secretNumber + "\n"
                        + "Better luck next time!\n"
                        + "Total Score: " + totalScore;

        Object[] options = won
                ? new Object[] { "▶ Next Round", "🔄 New Game" }
                : new Object[] { "🔄 Try Again" };

        // Custom dialog
        int choice = JOptionPane.showOptionDialog(
                this, emoji + "\n\n" + msg, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (won && choice == 0) {
            // Next round
            currentRound++;
            startRound();
        } else {
            // Save score and go back to home
            if (totalScore > 0) {
                ScoreManager.saveScore(totalScore, currentRound, difficulty);
            }
            cards.show(cardPanel, "home");
        }
    }

    // --- Show a hint ---
    private void showHint() {
        if (!gameActive)
            return;
        btnHint.setEnabled(false); // Only one hint per round

        String hint;
        if (secretNumber % 2 == 0) {
            hint = "💡 The number is EVEN";
        } else {
            hint = "💡 The number is ODD";
        }

        // Add range hint
        int mid = numberRange / 2;
        if (secretNumber <= mid) {
            hint += " and in the LOWER half (1–" + mid + ")";
        } else {
            hint += " and in the UPPER half (" + (mid + 1) + "–" + numberRange + ")";
        }

        JOptionPane.showMessageDialog(this, hint, "Hint", JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================================================
    // UI HELPERS & ANIMATIONS
    // ============================================================

    // --- Update progress bar ---
    private void updateProgress() {
        int pct = (int) ((attemptsLeft * 100.0) / maxAttempts);
        progressBar.setValue(pct);
        lblAttempts.setText("Attempts left: " + attemptsLeft + " / " + maxAttempts);

        // Change color based on remaining attempts
        if (pct > 60)
            progressBar.setForeground(GREEN);
        else if (pct > 30)
            progressBar.setForeground(YELLOW);
        else
            progressBar.setForeground(RED);
    }

    // --- Add a colored bubble for a guess ---
    private void addBubble(int guess) {
        JLabel b = new JLabel(" " + guess + " ", SwingConstants.CENTER);
        b.setFont(BTN_F);
        b.setForeground(Color.WHITE);
        Color bg = (guess > secretNumber) ? RED : (guess < secretNumber) ? SKY_BLUE : GREEN;
        b.setOpaque(true);
        b.setBackground(bg);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bg.darker(), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        bubblePanel.add(b);
        bubblePanel.revalidate();
        bubblePanel.repaint();
    }

    // --- Shake animation for wrong answers ---
    private void shakeEffect(JComponent comp) {
        Point orig = comp.getLocation();
        Timer shaker = new Timer(40, null);
        int[] count = { 0 };
        shaker.addActionListener(e -> {
            if (count[0] >= 6) {
                comp.setLocation(orig);
                shaker.stop();
            } else {
                int offset = (count[0] % 2 == 0) ? 8 : -8;
                comp.setLocation(orig.x + offset, orig.y);
                count[0]++;
            }
        });
        shaker.start();
    }

    // --- Play a simple beep sound ---
    private void playBeep(int freq, int ms) {
        new Thread(() -> {
            try {
                float rate = 8000f;
                byte[] buf = new byte[(int) (rate * ms / 1000)];
                for (int i = 0; i < buf.length; i++) {
                    buf[i] = (byte) (Math.sin(2.0 * Math.PI * i / (rate / freq)) * 60);
                }
                javax.sound.sampled.AudioFormat af = new javax.sound.sampled.AudioFormat(rate, 8, 1, true, false);
                javax.sound.sampled.SourceDataLine sdl = javax.sound.sampled.AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception ex) {
                /* sound is optional */ }
        }).start();
    }

    // --- Refresh the scoreboard screen ---
    private void refreshScores() {
        // Remove old scores screen and rebuild it
        // CardLayout stores components by name — we remove and re-add
        for (int i = 0; i < cardPanel.getComponentCount(); i++) {
            // Remove any existing scores screen (it's the 4th one, index 3)
        }
        // Simplest approach: show scores in a dialog
        ArrayList<ScoreManager.ScoreEntry> scores = ScoreManager.loadScores();
        if (scores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No high scores yet — go play! 🎮",
                    "🏆 High Scores", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("🏆 TOP SCORES\n\n");
            sb.append(String.format("%-4s %-8s %-8s %-10s %-12s\n", "#", "Score", "Rounds", "Difficulty", "Date"));
            sb.append("—————————————————————————\n");
            for (int i = 0; i < scores.size(); i++) {
                ScoreManager.ScoreEntry e = scores.get(i);
                sb.append(String.format("%-4d %-8d %-8d %-10s %-12s\n",
                        i + 1, e.score, e.rounds, e.difficulty, e.date));
            }
            JTextArea ta = new JTextArea(sb.toString());
            ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
            ta.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                    "🏆 High Scores", JOptionPane.PLAIN_MESSAGE);
        }
    }

    // ============================================================
    // FACTORY METHODS (create styled components)
    // ============================================================

    // --- Create a styled navigation button ---
    private JButton makeNav(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFont(BTN_F);
        b.setForeground(active ? PURPLE : Color.WHITE);
        b.setBackground(active ? Color.WHITE : new Color(255, 255, 255, 50));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Hover effect
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(Color.WHITE);
                b.setForeground(PURPLE);
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(new Color(255, 255, 255, 80));
                b.setForeground(Color.WHITE);
            }
        });
        return b;
    }

    // --- Create a colored button ---
    private JButton makeColorBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BTN_F);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            Color orig = bg;

            public void mouseEntered(MouseEvent e) {
                b.setBackground(orig.brighter());
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(orig);
            }

            public void mousePressed(MouseEvent e) {
                b.setBackground(orig.darker());
            }

            public void mouseReleased(MouseEvent e) {
                b.setBackground(orig);
            }
        });
        return b;
    }

    // --- Create a white rounded card panel ---
    private JPanel makeCard() {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
            }
        };
        p.setOpaque(false);
        return p;
    }

    // --- Create a centered label ---
    private JLabel centered(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }

    // --- Wrap a panel in a scroll pane with padding ---
    private JScrollPane wrap(JPanel p) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(14, 20, 20, 20));
        outer.add(p);
        JScrollPane sp = new JScrollPane(outer);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(12);
        return sp;
    }
}
