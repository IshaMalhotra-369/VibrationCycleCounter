import javax.swing.*;
import java.awt.*;

public class VibrationCycleCounter extends JFrame {
    private int currentCycle = 0;
    private final int targetCycles = 100;
    private JLabel countLabel;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private VibrationPanel vibPanel;
    private Timer testTimer;
    private JButton startBtn;
    private JButton resetBtn;

    public VibrationCycleCounter() {
        setTitle("Vibration Cycle Counter [Java Swing]");
        setSize(840, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(240, 244, 248));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        JLabel title = new JLabel("Vibration Cycle Counter");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Monitor endurance test bench vibration cycles against durability requirements.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 116, 139));

        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setBackground(new Color(240, 244, 248));
        box.add(title);
        box.add(subtitle);
        header.add(box, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Centre panel
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Vibration animation panel
        vibPanel = new VibrationPanel();
        vibPanel.setPreferredSize(new Dimension(800, 180));
        panel.add(vibPanel, BorderLayout.CENTER);

        // Bottom controls
        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        bottomPanel.setBackground(Color.WHITE);

        // Cycle count label
        countLabel = new JLabel("Test Cycles Completed: 0 / " + targetCycles, JLabel.CENTER);
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        countLabel.setForeground(new Color(30, 41, 59));
        bottomPanel.add(countLabel);

        // Progress bar
        progressBar = new JProgressBar(0, targetCycles);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(59, 130, 246));
        progressBar.setBackground(new Color(226, 232, 240));
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bottomPanel.add(progressBar);

        // Button row + status
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(Color.WHITE);

        startBtn = new JButton("▶  Start Vibration Test");
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        startBtn.setBackground(new Color(59, 130, 246));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFocusPainted(false);
        startBtn.addActionListener(e -> startTest());

        resetBtn = new JButton("↺  Reset");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        resetBtn.setBackground(new Color(100, 116, 139));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> resetTest());

        statusLabel = new JLabel("Status: Test bench ready.", JLabel.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(new Color(59, 130, 246));

        btnRow.add(startBtn);
        btnRow.add(resetBtn);
        btnRow.add(statusLabel);
        bottomPanel.add(btnRow);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        add(panel, BorderLayout.CENTER);
    }

    private void startTest() {
        if (testTimer != null && testTimer.isRunning()) return;
        if (currentCycle >= targetCycles) return;

        startBtn.setEnabled(false);
        statusLabel.setText("\uD83D\uDD04 Test bench running...");
        statusLabel.setForeground(new Color(59, 130, 246));
        vibPanel.setRunning(true);

        testTimer = new Timer(50, e -> {
            currentCycle += 5;
            if (currentCycle > targetCycles) currentCycle = targetCycles;

            countLabel.setText("Test Cycles Completed: " + currentCycle + " / " + targetCycles);
            progressBar.setValue(currentCycle);
            vibPanel.tick();

            if (currentCycle >= targetCycles) {
                testTimer.stop();
                vibPanel.setRunning(false);
                statusLabel.setText("\uD83C\uDF89 Endurance test passed! Target cycle count achieved.");
                statusLabel.setForeground(new Color(16, 185, 129));
                progressBar.setForeground(new Color(16, 185, 129));
                startBtn.setEnabled(false);
            }
        });
        testTimer.start();
    }

    private void resetTest() {
        if (testTimer != null) testTimer.stop();
        currentCycle = 0;
        vibPanel.setRunning(false);
        vibPanel.reset();
        countLabel.setText("Test Cycles Completed: 0 / " + targetCycles);
        progressBar.setValue(0);
        progressBar.setForeground(new Color(59, 130, 246));
        statusLabel.setText("Status: Test bench ready.");
        statusLabel.setForeground(new Color(59, 130, 246));
        startBtn.setEnabled(true);
    }

    // ── Animated vibration visualisation ──
    static class VibrationPanel extends JPanel {
        private boolean running = false;
        private int tick = 0;

        VibrationPanel() {
            setBackground(new Color(248, 250, 252));
        }

        void setRunning(boolean r) { running = r; repaint(); }

        void tick() { tick++; repaint(); }

        void reset() { tick = 0; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int cy = h / 2;

            // Axis
            g2.setColor(new Color(203, 213, 225));
            g2.drawLine(30, cy, w - 30, cy);

            // Waveform
            g2.setColor(running ? new Color(59, 130, 246) : new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(2f));
            int points = w - 60;
            int prevX = 30, prevY = cy;
            for (int x = 31; x <= w - 30; x++) {
                double angle = ((x - 30 + tick * 8) / (double) points) * Math.PI * 12;
                int amplitude = running ? 50 : 20;
                int y = cy - (int) (Math.sin(angle) * amplitude);
                g2.drawLine(prevX, prevY, x, y);
                prevX = x;
                prevY = y;
            }

            // Test bench icon
            g2.setColor(new Color(226, 232, 240));
            int bx = w / 2 - 30, by = cy - 20;
            if (running) {
                int shake = (int)(Math.sin(tick * 0.8) * 4);
                bx += shake;
                by += shake / 2;
            }
            g2.fillRoundRect(bx, by, 60, 40, 6, 6);
            g2.setColor(new Color(100, 116, 139));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(bx, by, 60, 40, 6, 6);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString("Test Bench", bx + 5, by + 25);

            // Labels
            g2.setColor(new Color(148, 163, 184));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString("Vibration Amplitude", 32, cy - 58);
            g2.drawString("← Time →", w - 100, cy + 14);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VibrationCycleCounter().setVisible(true));
    }
}
