import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.sound.sampled.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToe extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Game Configuration
    private String playerXName = "Player X";
    private String playerOName = "Player O";
    private boolean isBotMode = false;
    private String botDifficulty = "Medium"; 
    
    // Dynamic Settings
    private boolean renderSpaceDust = true;
    private double masterBgmTempoFactor = 1.0; 
    private int playerWinStreak = 0;
    private int botWinStreak = 0;

    // Game Board Matrix
    private JButton[][] board = new JButton[3][3];
    private JLabel statusLabel;
    private boolean xTurn = true;
    private int movesCount = 0;
    private boolean gameActive = true;

    // Quantum Flip System
    private boolean xHasFlip = true;
    private boolean oHasFlip = true;
    private boolean isFlipModeActive = false;
    private JButton flipAbilityBtn;

    // Audio Pipeline
    private volatile boolean runAudioEngine = true;
    private volatile double globalMusicVolume = 0.11; 
    private Thread bgmThread;
    private SourceDataLine sharedBgmLine;

    // RGB Rendering Clock Engine
    private float rgbHue = 0.0f;
    private Color currentRgbColor = Color.CYAN;
    private Timer globalEngineTimer;
    private JLabel rgbTitleLabel;
    
    // Graphics Vectors
    private List<SpaceDustParticle> starfield = new ArrayList<>();
    private List<ClickLaserPulse> laserPulses = new ArrayList<>();
    private CelebrationPanel celebrationPanel;

    // Audio Frequency Key Array
    private final int[][] pianoScale = {
        {523, 587, 659}, 
        {698, 784, 880}, 
        {988, 1047, 1175}
    };

    public TicTacToe() {
        setTitle("Tic-Tac-Toe - Quantum RGB Matrix");
        setSize(480, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Populate Center Outward Star Field
        Random rand = new Random();
        for (int i = 0; i < 70; i++) {
            starfield.add(new SpaceDustParticle(rand));
        }

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Core 60FPS Refresh Clock Engine
        globalEngineTimer = new Timer(16, e -> {
            rgbHue += 0.004f; 
            if (rgbHue > 1.0f) rgbHue = 0.0f;
            currentRgbColor = Color.getHSBColor(rgbHue, 0.9f, 1.0f);
            
            if (rgbTitleLabel != null) {
                rgbTitleLabel.setForeground(currentRgbColor);
            }
            
            if (renderSpaceDust) {
                int midX = getWidth() / 2;
                int midY = getHeight() / 2;
                for (SpaceDustParticle dust : starfield) {
                    dust.accelerate(midX, midY, isFlipModeActive ? 4.5 : 1.5);
                }
            }
            
            for (int i = laserPulses.size() - 1; i >= 0; i--) {
                ClickLaserPulse pulse = laserPulses.get(i);
                pulse.expand();
                if (pulse.isSpent()) laserPulses.remove(i);
            }
            
            if (gameActive) {
                repaint();
            } else {
                celebrationPanel.updateCelebrationSimulation();
                celebrationPanel.repaint();
            }
        });
        globalEngineTimer.start();

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createGamePanel(), "GAME");
        mainPanel.add(createSettingsPanel(), "SETTINGS");
        
        celebrationPanel = new CelebrationPanel();
        mainPanel.add(celebrationPanel, "CELEBRATION");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");

        startUniversalAudioPipeline();
        setVisible(true);
    }

    // --- PROCEDURAL ENGINE SOUND DESIGNERS ---
    private static void playRawBuffer(byte[] buf, int sampleRate) {
        try {
            AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
            SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
            sdl.open(af, buf.length);
            sdl.start();
            sdl.write(buf, 0, buf.length);
            sdl.drain();
            sdl.close();
        } catch (Exception ignored) {}
    }

    private void startUniversalAudioPipeline() {
        runAudioEngine = true;
        bgmThread = new Thread(() -> {
            int sampleRate = 11025;
            AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
            try {
                sharedBgmLine = AudioSystem.getSourceDataLine(af);
                sharedBgmLine.open(af, 4096);
                sharedBgmLine.start();
            } catch (Exception ex) { return; }

            double[][] baseChords = {
                {220.0, 261.6, 329.6}, // Am
                {174.6, 220.0, 261.6}, // F
                {261.6, 329.6, 392.0}, // C
                {196.0, 246.9, 293.7}  // G
            };

            int chordIdx = 0;
            long sampleIndex = 0;
            int chunkSamples = 1024;
            byte[] outputChunk = new byte[chunkSamples];

            while (runAudioEngine) {
                long chordLengthSamples = (long) ((2.0 * sampleRate) / masterBgmTempoFactor);
                int nextChordIdx = (chordIdx + 1) % baseChords.length;
                double[] currentChord = baseChords[chordIdx];
                double[] nextChord = baseChords[nextChordIdx];

                for (int s = 0; s < chunkSamples; s++) {
                    long currentChordPos = sampleIndex % chordLengthSamples;
                    double progress = (double) currentChordPos / chordLengthSamples;
                    double time = (double) sampleIndex / sampleRate;

                    double currentMix = 0;
                    for (double freq : currentChord) {
                        currentMix += Math.sin(2.0 * Math.PI * freq * time);
                        currentMix += 0.20 * (Math.abs((time * freq) % 1.0 - 0.5) - 0.25);
                    }
                    currentMix /= 3.5;

                    double nextMix = 0;
                    for (double freq : nextChord) {
                        nextMix += Math.sin(2.0 * Math.PI * freq * time);
                        nextMix += 0.20 * (Math.abs((time * freq) % 1.0 - 0.5) - 0.25);
                    }
                    nextMix /= 3.5;

                    double finalMix = (progress > 0.85) 
                        ? (currentMix * (1.0 - ((progress - 0.85) / 0.15))) + (nextMix * ((progress - 0.85) / 0.15))
                        : currentMix;

                    outputChunk[s] = (byte) (finalMix * 127.0 * globalMusicVolume);
                    sampleIndex++;

                    if (sampleIndex % chordLengthSamples == 0) {
                        chordIdx = (chordIdx + 1) % baseChords.length;
                    }
                }
                sharedBgmLine.write(outputChunk, 0, chunkSamples);
                try { Thread.sleep(6); } catch (InterruptedException e) { break; }
            }
        });
        bgmThread.setDaemon(true);
        bgmThread.start();
    }

    private void triggerBulletLaserAudioFX(boolean isFlip) {
        new Thread(() -> {
            int sampleRate = 16000; 
            int totalSamples = (240 * sampleRate) / 1000;
            byte[] buf = new byte[totalSamples];
            
            for (int i = 0; i < buf.length; i++) {
                double progress = (double) i / totalSamples;
                double time = (double) i / sampleRate;
                double currentHz = isFlip ? (350.0 + progress * 950.0) : (1150.0 * (1.0 - progress * 0.80));
                double wave = Math.sin(2.0 * Math.PI * currentHz * time);
                double envelope = (1.0 - progress);
                buf[i] = (byte) (wave * envelope * 127.0 * 0.40);
            }
            playRawBuffer(buf, sampleRate);
        }).start();
    }

    private void playMoveMelodyNote(int r, int c) {
        new Thread(() -> {
            int sampleRate = 11025;
            int totalSamples = (190 * sampleRate) / 1000;
            byte[] buf = new byte[totalSamples];
            double hz = pianoScale[r][c];
            for (int i = 0; i < buf.length; i++) {
                double time = (double) i / sampleRate;
                double wave = Math.sin(2.0 * Math.PI * hz * time) * Math.exp(-4.5 * ((double) i / totalSamples));
                buf[i] = (byte) (wave * 127.0 * 0.35);
            }
            playRawBuffer(buf, sampleRate);
        }).start();
    }

    private void speakPhoneticPhrase(String phraseType) {
        new Thread(() -> {
            globalMusicVolume = 0.02;
            try { Thread.sleep(80); } catch (InterruptedException ignored) {}

            int sampleRate = 8000;
            double[] frequencies = phraseType.equals("WIN") ? new double[]{200, 260, 220, 280} 
                                 : phraseType.equals("DRAW") ? new double[]{150, 135} 
                                 : new double[]{140, 160, 120};
            int syllableLen = phraseType.equals("DRAW") ? 340 : 230;

            for (double baseHz : frequencies) {
                int totalSamples = (syllableLen * sampleRate) / 1000;
                byte[] buf = new byte[totalSamples];
                for (int i = 0; i < buf.length; i++) {
                    double time = (double) i / sampleRate;
                    double v1 = Math.sin(2.0 * Math.PI * baseHz * time);
                    double v2 = 0.40 * Math.sin(2.0 * Math.PI * (baseHz * 2.0) * time);
                    double voiceSignal = (v1 + v2) / 1.40;
                    double envelope = Math.sin(Math.PI * ((double) i / totalSamples)); 
                    buf[i] = (byte) (voiceSignal * envelope * 127.0 * 0.60);
                }
                playRawBuffer(buf, sampleRate);
                try { Thread.sleep(30); } catch (InterruptedException e) { break; }
            }
            globalMusicVolume = 0.11;
        }).start();
    }

    // --- MAIN CONFIGURATION MENU UI ---
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (renderSpaceDust) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    for (SpaceDustParticle particle : starfield) particle.draw(g2d);
                }
            }
        };
        panel.setBackground(new Color(10, 10, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 14, 10, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        rgbTitleLabel = new JLabel("QUANTUM MATRIX", SwingConstants.CENTER);
        rgbTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(rgbTitleLabel, gbc);

        JLabel subLabel = new JLabel("Symmetry-Driven Core Arrays Active", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        panel.add(subLabel, gbc);

        JButton friendModeBtn = new JButton("Play with Friend", drawProceduralIcon(true));
        JButton botModeBtn = new JButton("Challenge Bot", drawProceduralIcon(false));
        styleIconButton(friendModeBtn, new Color(46, 204, 113)); 
        styleIconButton(botModeBtn, new Color(44, 44, 52));

        gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
        panel.add(friendModeBtn, gbc);
        gbc.gridx = 1;
        panel.add(botModeBtn, gbc);

        JLabel diffLabel = new JLabel("Bot Configuration:");
        diffLabel.setForeground(Color.GRAY);
        diffLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(diffLabel, gbc);

        String[] levels = {"Easy", "Medium", "Hard (Unbeatable)"};
        JComboBox<String> diffDropdown = new JComboBox<>(levels);
        diffDropdown.setSelectedIndex(1);
        diffDropdown.setBackground(new Color(44, 44, 52));
        diffDropdown.setForeground(Color.WHITE);
        diffDropdown.setEnabled(false);
        gbc.gridx = 1;
        panel.add(diffDropdown, gbc);

        JLabel xLabel = new JLabel("Player X Label:");
        xLabel.setForeground(Color.WHITE);
        xLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(xLabel, gbc);

        JTextField xField = new JTextField("Player X", 12);
        styleTextField(xField);
        gbc.gridx = 1;
        panel.add(xField, gbc);

        JLabel oLabel = new JLabel("Player O Label:");
        oLabel.setForeground(Color.WHITE);
        oLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(oLabel, gbc);

        JTextField oField = new JTextField("Player O", 12);
        styleTextField(oField);
        gbc.gridx = 1;
        panel.add(oField, gbc);

        friendModeBtn.addActionListener(e -> {
            isBotMode = false;
            friendModeBtn.setBackground(new Color(46, 204, 113));
            botModeBtn.setBackground(new Color(44, 44, 52));
            oField.setText("Player O");
            oField.setEnabled(true);
            diffDropdown.setEnabled(false);
        });

        botModeBtn.addActionListener(e -> {
            isBotMode = true;
            botModeBtn.setBackground(new Color(52, 152, 219));
            friendModeBtn.setBackground(new Color(44, 44, 52));
            oField.setText("SynthBot🤖");
            oField.setEnabled(false);
            diffDropdown.setEnabled(true);
        });

        JButton startBtn = new JButton("INITIATE MATRIX ENGAGEMENT");
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        startBtn.setBackground(Color.WHITE);
        startBtn.setForeground(Color.BLACK);
        startBtn.setFocusPainted(false);
        
        startBtn.addActionListener(e -> {
            botDifficulty = (String) diffDropdown.getSelectedItem();
            if (!xField.getText().trim().isEmpty()) playerXName = xField.getText().trim();
            if (!oField.getText().trim().isEmpty()) playerOName = oField.getText().trim();
            
            resetGameBoardState();
            cardLayout.show(mainPanel, "GAME");
        });

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 12, 12, 12);
        panel.add(startBtn, gbc);

        return panel;
    }

    // --- CYBER MATCH MATRIX CANVAS UI ---
    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (renderSpaceDust) {
                    for (SpaceDustParticle dust : starfield) dust.draw(g2d);
                }
                
                for (ClickLaserPulse pulse : laserPulses) {
                    pulse.draw(g2d);
                }

                // Global Outboard Structural RGB Neon Frame
                g2d.setColor(currentRgbColor);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(6, 6, getWidth() - 13, getHeight() - 13);
            }
        };
        panel.setBackground(new Color(14, 14, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 20, 26));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JButton menuBtn = new JButton("⚙️ Settings");
        menuBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuBtn.setBackground(new Color(48, 48, 58));
        menuBtn.setForeground(Color.WHITE);
        menuBtn.setFocusPainted(false);
        menuBtn.addActionListener(e -> cardLayout.show(mainPanel, "SETTINGS"));
        topBar.add(menuBtn, BorderLayout.WEST);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        statusLabel.setForeground(Color.WHITE);
        topBar.add(statusLabel, BorderLayout.CENTER);
        
        JButton homeBtn = new JButton("🏠 Exit");
        homeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        homeBtn.setBackground(new Color(44, 44, 52));
        homeBtn.setForeground(Color.WHITE);
        homeBtn.addActionListener(e -> backToHomeMenu());
        topBar.add(homeBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Grid Alignment Control Assembly
        JPanel centerGridContainer = new JPanel(new GridBagLayout());
        centerGridContainer.setOpaque(false);
        GridBagConstraints mcGbc = new GridBagConstraints();
        mcGbc.gridx = 0; 
        mcGbc.fill = GridBagConstraints.NONE;

        // Custom Rigid Panel mapping to absolute square ratios
        JPanel squareOutlineShell = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Continuous Dynamic Synchronized Grid RGB Boundary Frame
                g2d.setColor(currentRgbColor);
                g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
                g2d.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
            }
        };
        squareOutlineShell.setOpaque(false);
        squareOutlineShell.setPreferredSize(new Dimension(360, 360));
        squareOutlineShell.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 12, 12));
        gridPanel.setOpaque(false);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                JButton padButton = new JButton("") {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2d = (Graphics2D) g.create();
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        
                        g2d.setColor(getBackground());
                        g2d.fillRect(0, 0, getWidth(), getHeight());

                        String txt = getText();
                        if (!txt.isEmpty()) {
                            boolean isX = txt.equals("X");
                            Color c = isX ? new Color(0, 215, 255) : new Color(255, 65, 100);
                            
                            for (int step = 4; step > 0; step--) {
                                g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 35 - (step * 6)));
                                g2d.setStroke(new BasicStroke(4 + (step * 3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                                drawTokenVectorStyle(g2d, isX, getWidth(), getHeight());
                            }
                            
                            g2d.setColor(Color.WHITE);
                            g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                            drawTokenVectorStyle(g2d, isX, getWidth(), getHeight());
                        }
                        g2d.dispose();
                    }

                    private void drawTokenVectorStyle(Graphics2D g2d, boolean isX, int w, int h) {
                        int inset = 22;
                        if (isX) {
                            g2d.drawLine(inset, inset, w - inset, h - inset);
                            g2d.drawLine(w - inset, inset, inset, h - inset);
                        } else {
                            g2d.drawOval(inset, inset, w - (inset * 2), h - (inset * 2));
                        }
                    }
                };
                
                padButton.setBackground(new Color(22, 22, 32, 220));
                padButton.setFocusPainted(false);
                padButton.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90), 2));
                padButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
                final int r = row; final int c = col;
                padButton.addActionListener(e -> handleCellClick(r, c));
                board[row][col] = padButton;
                gridPanel.add(padButton);
            }
        }
        
        squareOutlineShell.add(gridPanel, BorderLayout.CENTER);
        
        mcGbc.gridy = 0; 
        mcGbc.insets = new Insets(20, 0, 20, 0);
        centerGridContainer.add(squareOutlineShell, mcGbc);

        // Control Matrix Interface Lower Row
        JPanel controlDeck = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        controlDeck.setOpaque(false);
        
        flipAbilityBtn = new JButton("QUANTUM FLIP CHARGED");
        flipAbilityBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        flipAbilityBtn.setPreferredSize(new Dimension(260, 42));
        flipAbilityBtn.setBackground(new Color(155, 89, 182));
        flipAbilityBtn.setForeground(Color.WHITE);
        flipAbilityBtn.setFocusPainted(false);
        flipAbilityBtn.addActionListener(e -> toggleFlipAbilityMode());
        
        controlDeck.add(flipAbilityBtn);
        mcGbc.gridy = 1;
        mcGbc.insets = new Insets(10, 0, 10, 0);
        centerGridContainer.add(controlDeck, mcGbc);
        
        panel.add(centerGridContainer, BorderLayout.CENTER);
        return panel;
    }

    private void handleCellClick(int r, int c) {
        if (!gameActive) return;

        JButton cell = board[r][c];
        Point relativeLoc = cell.getLocationOnScreen();
        Point rootLoc = mainPanel.getLocationOnScreen();
        int drawX = relativeLoc.x - rootLoc.x + cell.getWidth() / 2;
        int drawY = relativeLoc.y - rootLoc.y + cell.getHeight() / 2;

        if (isFlipModeActive) {
            if (cell.getText().isEmpty()) return; 
            
            boolean currentIsX = cell.getText().equals("X");
            if ((xTurn && currentIsX) || (!xTurn && !currentIsX)) return; 

            cell.setText(xTurn ? "X" : "O");
            laserPulses.add(new ClickLaserPulse(drawX, drawY, xTurn ? new Color(0, 215, 255) : new Color(255, 65, 100)));
            triggerBulletLaserAudioFX(true);
            playMoveMelodyNote(r, c);

            if (xTurn) xHasFlip = false; else oHasFlip = false;
            isFlipModeActive = false;
            
            xTurn = !xTurn;
            updateUIControlsForTurn();
            evaluatePadState();
            triggerPostPlayerBotRoutine();
        } else {
            if (!cell.getText().equals("")) return;
            
            laserPulses.add(new ClickLaserPulse(drawX, drawY, xTurn ? new Color(0, 215, 255) : new Color(255, 65, 100)));
            triggerBulletLaserAudioFX(false);
            playMoveMelodyNote(r, c);
            
            cell.setText(xTurn ? "X" : "O");
            movesCount++;
            xTurn = !xTurn;
            
            updateUIControlsForTurn();
            evaluatePadState();
            triggerPostPlayerBotRoutine();
        }
    }

    private void triggerPostPlayerBotRoutine() {
        if (isBotMode && gameActive && !xTurn) {
            Timer responseTimer = new Timer(380, evt -> processBotDecisionCore());
            responseTimer.setRepeats(false);
            responseTimer.start();
        }
    }

    private void toggleFlipAbilityMode() {
        if (!gameActive || (xTurn && !xHasFlip) || (!xTurn && !oHasFlip)) return;
        
        isFlipModeActive = !isFlipModeActive;
        if (isFlipModeActive) {
            flipAbilityBtn.setText("SELECT TARGET TO INVERT");
            flipAbilityBtn.setBackground(Color.RED);
        } else {
            updateUIControlsForTurn();
        }
    }

    private void updateUIControlsForTurn() {
        if (xTurn) {
            statusLabel.setText(playerXName + "'s Turn (X)");
            if (xHasFlip) {
                flipAbilityBtn.setText("QUANTUM FLIP CHARGED");
                flipAbilityBtn.setBackground(new Color(155, 89, 182));
                flipAbilityBtn.setEnabled(true);
            } else {
                flipAbilityBtn.setText("FLIP CORE EXHAUSTED");
                flipAbilityBtn.setBackground(Color.DARK_GRAY);
                flipAbilityBtn.setEnabled(false);
            }
        } else {
            statusLabel.setText(playerOName + "'s Turn (O)");
            if (!isBotMode && oHasFlip) {
                flipAbilityBtn.setText("QUANTUM FLIP CHARGED");
                flipAbilityBtn.setBackground(new Color(155, 89, 182));
                flipAbilityBtn.setEnabled(true);
            } else {
                flipAbilityBtn.setText(isBotMode ? "PROCESSING LOGIC..." : "FLIP CORE EXHAUSTED");
                flipAbilityBtn.setBackground(Color.DARK_GRAY);
                flipAbilityBtn.setEnabled(false);
            }
        }
    }

    // --- SYSTEM CONTROLLER PANEL UI ---
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (renderSpaceDust) {
                    Graphics2D g2d = (Graphics2D) g;
                    for (SpaceDustParticle dust : starfield) dust.draw(g2d);
                }
            }
        };
        panel.setBackground(new Color(16, 16, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 16, 12, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("SYSTEM PROFILE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        JCheckBox particlesChk = new JCheckBox("Render Volumetric Star Trails", renderSpaceDust);
        particlesChk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        particlesChk.setForeground(Color.WHITE);
        particlesChk.setOpaque(false);
        particlesChk.addActionListener(e -> renderSpaceDust = particlesChk.isSelected());
        gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(particlesChk, gbc);

        JLabel tempoLabel = new JLabel("Music Pipeline Stream Speed:");
        tempoLabel.setForeground(Color.LIGHT_GRAY);
        tempoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(tempoLabel, gbc);

        JSlider tempoSlider = new JSlider(50, 175, 100);
        tempoSlider.setOpaque(false);
        tempoSlider.addChangeListener(e -> masterBgmTempoFactor = tempoSlider.getValue() / 100.0);
        gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(tempoSlider, gbc);

        JPanel scoreboard = new JPanel(new GridLayout(1, 2, 10, 0));
        scoreboard.setOpaque(false);
        scoreboard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1), "STREAK VECTORS", 
                TitledBorder.LEADING, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 11), Color.CYAN));
        
        JLabel scoreX = new JLabel("X Vector: " + playerWinStreak, SwingConstants.CENTER);
        scoreX.setForeground(Color.WHITE);
        JLabel scoreO = new JLabel("O Vector: " + botWinStreak, SwingConstants.CENTER);
        scoreO.setForeground(Color.WHITE);
        scoreboard.add(scoreX); scoreboard.add(scoreO);
        
        gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(scoreboard, gbc);

        JButton clearScoreBtn = new JButton("Flush Counter Buffers");
        clearScoreBtn.setBackground(new Color(192, 57, 43));
        clearScoreBtn.setForeground(Color.WHITE);
        clearScoreBtn.addActionListener(e -> {
            playerWinStreak = 0; botWinStreak = 0;
            scoreX.setText("X Vector: 0"); scoreO.setText("O Vector: 0");
        });
        gbc.gridy = 5; gbc.gridwidth = 2;
        panel.add(clearScoreBtn, gbc);

        JButton returnGameBtn = new JButton("RETURN TO GRID");
        returnGameBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        returnGameBtn.setBackground(Color.WHITE);
        returnGameBtn.setForeground(Color.BLACK);
        returnGameBtn.addActionListener(e -> {
            scoreX.setText("X Vector: " + playerWinStreak);
            scoreO.setText("O Vector: " + botWinStreak);
            cardLayout.show(mainPanel, "GAME");
        });
        gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(30, 16, 12, 16);
        panel.add(returnGameBtn, gbc);

        return panel;
    }

    // --- ARTIFICIAL INTEL STRATEGY CORE ---
    private void processBotDecisionCore() {
        if (!gameActive) return;
        int targetR = -1, targetC = -1;
        boolean triggerFlipExecution = false;

        if (oHasFlip && !botDifficulty.startsWith("Easy")) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c].getText().equals("X")) {
                        board[r][c].setText("O");
                        if (inspectWinSequence().equals("O")) {
                            targetR = r; targetC = c;
                            triggerFlipExecution = true;
                        }
                        board[r][c].setText("X");
                        if (triggerFlipExecution) break;
                    }
                }
                if (triggerFlipExecution) break;
            }
        }

        if (!triggerFlipExecution) {
            if (botDifficulty.startsWith("Easy")) {
                List<Point> options = fetchFreePadPoints();
                if (!options.isEmpty()) {
                    Point p = options.get(new Random().nextInt(options.size()));
                    targetR = p.x; targetC = p.y;
                }
            } else if (botDifficulty.startsWith("Medium")) {
                Point p = scanLineThreats("O"); 
                if (p == null) p = scanLineThreats("X"); 
                if (p == null && board[1][1].getText().equals("")) p = new Point(1, 1);
                if (p == null) {
                    List<Point> options = fetchFreePadPoints();
                    if (!options.isEmpty()) p = options.get(new Random().nextInt(options.size()));
                }
                if (p != null) { targetR = p.x; targetC = p.y; }
            } else {
                int highVal = Integer.MIN_VALUE;
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (board[r][c].getText().equals("")) {
                            board[r][c].setText("O");
                            int stepScore = analyzeMinimaxBranch(0, false);
                            board[r][c].setText("");
                            if (stepScore > highVal) {
                                highVal = stepScore;
                                targetR = r; targetC = c;
                            }
                        }
                    }
                }
            }
        }

        if (targetR != -1 && targetC != -1) {
            JButton targetCell = board[targetR][targetC];
            Point relativeLoc = targetCell.getLocationOnScreen();
            Point rootLoc = mainPanel.getLocationOnScreen();
            int pX = relativeLoc.x - rootLoc.x + targetCell.getWidth() / 2;
            int pY = relativeLoc.y - rootLoc.y + targetCell.getHeight() / 2;

            laserPulses.add(new ClickLaserPulse(pX, pY, new Color(255, 65, 100)));
            triggerBulletLaserAudioFX(triggerFlipExecution);
            playMoveMelodyNote(targetR, targetC);
            
            if (triggerFlipExecution) {
                targetCell.setText("O");
                oHasFlip = false;
            } else {
                targetCell.setText("O");
                movesCount++;
            }
            
            xTurn = !xTurn;
            updateUIControlsForTurn();
            evaluatePadState();
        }
    }

    private int analyzeMinimaxBranch(int loopDepth, boolean maximizeState) {
        String outcome = inspectWinSequence();
        if (outcome.equals("O")) return 10 - loopDepth;
        if (outcome.equals("X")) return loopDepth - 10;
        if (isGridPadsExhausted()) return 0;

        if (maximizeState) {
            int alternativeHigh = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c].getText().equals("")) {
                        board[r][c].setText("O");
                        alternativeHigh = Math.max(analyzeMinimaxBranch(loopDepth + 1, false), alternativeHigh);
                        board[r][c].setText("");
                    }
                }
            }
            return alternativeHigh;
        } else {
            int alternativeLow = Integer.MAX_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c].getText().equals("")) {
                        board[r][c].setText("X");
                        alternativeLow = Math.min(analyzeMinimaxBranch(loopDepth + 1, true), alternativeLow);
                        board[r][c].setText("");
                    }
                }
            }
            return alternativeLow;
        }
    }

    private List<Point> fetchFreePadPoints() {
        List<Point> list = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c].getText().equals("")) list.add(new Point(r, c));
            }
        }
        return list;
    }

    private Point scanLineThreats(String mark) {
        for (int i = 0; i < 3; i++) {
            if (tallyMarks(board[i][0], board[i][1], board[i][2], mark) == 2) return isolateBlankCell(i, 0, i, 1, i, 2);
            if (tallyMarks(board[0][i], board[1][i], board[2][i], mark) == 2) return isolateBlankCell(0, i, 1, i, 2, i);
        }
        if (tallyMarks(board[0][0], board[1][1], board[2][2], mark) == 2) return isolateBlankCell(0, 0, 1, 1, 2, 2);
        if (tallyMarks(board[0][2], board[1][1], board[2][0], mark) == 2) return isolateBlankCell(0, 2, 1, 1, 2, 0);
        return null;
    }

    private int tallyMarks(JButton b1, JButton b2, JButton b3, String mark) {
        int m = 0, e = 0;
        if (b1.getText().equals(mark)) m++; else if (b1.getText().isEmpty()) e++;
        if (b2.getText().equals(mark)) m++; else if (b2.getText().isEmpty()) e++;
        if (b3.getText().equals(mark)) m++; else if (b3.getText().isEmpty()) e++;
        return (m == 2 && e == 1) ? 2 : 0;
    }

    private Point isolateBlankCell(int r1, int c1, int r2, int c2, int r3, int c3) {
        if (board[r1][c1].getText().isEmpty()) return new Point(r1, c1);
        if (board[r2][c2].getText().isEmpty()) return new Point(r2, c2);
        return new Point(r3, c3);
    }

    private void evaluatePadState() {
        String victoryToken = inspectWinSequence();
        if (!victoryToken.equals("")) {
            concludeMatchWithWinner(victoryToken);
            return;
        }
        if (isGridPadsExhausted()) concludeMatchWithDraw();
    }

    private String inspectWinSequence() {
        for (int i = 0; i < 3; i++) {
            if (matchTriad(board[i][0], board[i][1], board[i][2])) return board[i][0].getText();
            if (matchTriad(board[0][i], board[1][i], board[2][i])) return board[0][i].getText();
        }
        if (matchTriad(board[0][0], board[1][1], board[2][2])) return board[0][0].getText();
        if (matchTriad(board[0][2], board[1][1], board[2][0])) return board[0][2].getText();
        return "";
    }

    private boolean matchTriad(JButton b1, JButton b2, JButton b3) {
        return !b1.getText().isEmpty() && b1.getText().equals(b2.getText()) && b2.getText().equals(b3.getText());
    }

    private boolean isGridPadsExhausted() {
        return movesCount >= 9;
    }

    private void concludeMatchWithWinner(String token) {
        gameActive = false;
        String winnerName = token.equals("X") ? playerXName : playerOName;
        if (token.equals("X")) playerWinStreak++; else botWinStreak++;
        
        celebrationPanel.triggerCelebrationContext("VICTORY FOR " + winnerName.toUpperCase());
        speakPhoneticPhrase("WIN");
        cardLayout.show(mainPanel, "CELEBRATION");
    }

    private void concludeMatchWithDraw() {
        gameActive = false;
        celebrationPanel.triggerCelebrationContext("MATRIX SHIFT DRAW");
        speakPhoneticPhrase("DRAW");
        cardLayout.show(mainPanel, "CELEBRATION");
    }

    private void backToHomeMenu() {
        resetGameBoardState();
        cardLayout.show(mainPanel, "LOGIN");
    }

    private void resetGameBoardState() {
        movesCount = 0;
        xTurn = true;
        gameActive = true;
        xHasFlip = true;
        oHasFlip = true;
        isFlipModeActive = false;
        
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c].setText("");
            }
        }
        updateUIControlsForTurn();
    }

    // --- DECORATORS & ICON RENDERS ---
    private ImageIcon drawProceduralIcon(boolean isFriend) {
        BufferedImage img = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(isFriend ? new Color(46, 204, 113) : new Color(52, 152, 219));
        if (isFriend) {
            g.fillOval(2, 4, 6, 6); g.fillOval(10, 4, 6, 6);
        } else {
            g.fillRect(3, 3, 12, 12);
        }
        g.dispose();
        return new ImageIcon(img);
    }

    private void styleIconButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(bg.darker(), 1));
    }

    private void styleTextField(JTextField f) {
        f.setBackground(new Color(26, 26, 36));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.CYAN);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 90), 1),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
    }

    // --- REALTIME DYNAMIC VECTOR OBJECTS ---
    private static class SpaceDustParticle {
        double angle, distance, speed;
        int size;
        Color color;

        SpaceDustParticle(Random r) {
            reset(r, true);
        }

        void reset(Random r, boolean init) {
            this.angle = r.nextDouble() * Math.PI * 2;
            this.distance = init ? r.nextInt(300) : 10;
            this.speed = r.nextDouble() * 2.5 + 1.0;
            this.size = r.nextInt(2) + 1;
            this.color = new Color(255, 255, 255, r.nextInt(130) + 70);
        }

        void accelerate(int cx, int cy, double multiplier) {
            distance += speed * multiplier;
            if (distance > 400) {
                reset(new Random(), false);
            }
        }

        void draw(Graphics2D g) {
            int drawX = (int) (480 / 2 + Math.cos(angle) * distance);
            int drawY = (int) (720 / 2 + Math.sin(angle) * distance);
            g.setColor(color);
            g.fillRect(drawX, drawY, size, size);
        }
    }

    private static class ClickLaserPulse {
        int x, y, radius = 0;
        Color color;
        ClickLaserPulse(int x, int y, Color c) { this.x = x; this.y = y; this.color = c; }
        void expand() { radius += 6; }
        boolean isSpent() { return radius > 140; }
        void draw(Graphics2D g) {
            int alpha = Math.max(0, 180 - (radius * 180 / 140));
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g.setStroke(new BasicStroke(3));
            g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
        }
    }

    private class CelebrationPanel extends JPanel {
        private String bannerText = "";
        private List<CelebrationParticle> particles = new ArrayList<>();
        private Random rand = new Random();

        CelebrationPanel() {
            setBackground(new Color(8, 8, 12));
            setLayout(new BorderLayout());

            JButton continueBtn = new JButton("DISMISS QUANTUM SHIFT");
            continueBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            continueBtn.setBackground(Color.WHITE);
            continueBtn.setForeground(Color.BLACK);
            continueBtn.addActionListener(e -> backToHomeMenu());
            
            JPanel bottomWrapper = new JPanel();
            bottomWrapper.setOpaque(false);
            bottomWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 40, 20));
            bottomWrapper.add(continueBtn);
            add(bottomWrapper, BorderLayout.SOUTH);
        }

        void triggerCelebrationContext(String text) {
            this.bannerText = text;
            particles.clear();
            for (int i = 0; i < 75; i++) {
                particles.add(new CelebrationParticle(240, 250, rand));
            }
        }

        void updateCelebrationSimulation() {
            for (CelebrationParticle p : particles) p.update();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (CelebrationParticle p : particles) p.draw(g2d);

            g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
            FontMetrics fm = g2d.getFontMetrics();
            int stringWidth = fm.stringWidth(bannerText);
            
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 210, getWidth(), 70);

            g2d.setColor(currentRgbColor);
            g2d.drawString(bannerText, (getWidth() - stringWidth) / 2, 255);
        }
    }

    private static class CelebrationParticle {
        double x, y, dx, dy;
        int life;
        Color color;
        CelebrationParticle(int x, int y, Random r) {
            this.x = x; this.y = y;
            double angle = r.nextDouble() * Math.PI * 2;
            double speed = r.nextDouble() * 5 + 2;
            this.dx = Math.cos(angle) * speed;
            this.dy = Math.sin(angle) * speed;
            this.life = r.nextInt(40) + 30;
            this.color = Color.getHSBColor(r.nextFloat(), 0.9f, 1.0f);
        }
        void update() {
            x += dx; y += dy; dy += 0.07;
            life--;
        }
        void draw(Graphics2D g) {
            if (life <= 0) return;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, life * 8)));
            g.fillRect((int)x, (int)y, 5, 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToe::new);
    }
}



















// import javax.swing.*;
// import javax.swing.border.TitledBorder;
// import java.awt.*;
// import java.awt.datatransfer.StringSelection;
// import java.awt.image.BufferedImage;
// import java.io.BufferedReader;
// import java.io.InputStreamReader;
// import java.io.PrintWriter;
// import java.net.ServerSocket;
// import java.net.Socket;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.Random;
// import javax.sound.sampled.*;

// public class TicTacToe extends JFrame {
//     private CardLayout cardLayout;
//     private JPanel mainPanel;

//     // Game Configuration
//     private String playerXName = "Player X";
//     private String playerOName = "Player O";
//     private boolean isBotMode = false;
//     private String botDifficulty = "Medium"; 
    
//     // Dynamic Settings
//     private boolean renderSpaceDust = true;
//     private double masterBgmTempoFactor = 1.0; 
//     private int playerWinStreak = 0;
//     private int botWinStreak = 0;

//     // Game Board Matrix
//     private JButton[][] board = new JButton[3][3];
//     private JLabel statusLabel;
//     private boolean xTurn = true;
//     private int movesCount = 0;
//     private boolean gameActive = true;

//     // Quantum Flip System
//     private boolean xHasFlip = true;
//     private boolean oHasFlip = true;
//     private boolean isFlipModeActive = false;
//     private JButton flipAbilityBtn;

//     // Network Architecture Properties
//     private boolean isNetworkGame = false;
//     private boolean amIPlayerX = true; // Host defaults to X, Joiner defaults to O
//     private ServerSocket serverSocket;
//     private Socket clientSocket;
//     private PrintWriter outStream;
//     private BufferedReader inStream;
//     private volatile boolean listenForNetworkMoves = false;

//     // Audio Pipeline
//     private volatile boolean runAudioEngine = true;
//     private volatile double globalMusicVolume = 0.11; 
//     private Thread bgmThread;
//     private SourceDataLine sharedBgmLine;

//     // RGB Rendering Clock Engine
//     private float rgbHue = 0.0f;
//     private Color currentRgbColor = Color.CYAN;
//     private Timer globalEngineTimer;
//     private JLabel rgbTitleLabel;
    
//     // Graphics Vectors
//     private List<SpaceDustParticle> starfield = new ArrayList<>();
//     private List<ClickLaserPulse> laserPulses = new ArrayList<>();
//     private CelebrationPanel celebrationPanel;

//     // Audio Frequency Key Array
//     private final int[][] pianoScale = {
//         {523, 587, 659}, 
//         {698, 784, 880}, 
//         {988, 1047, 1175}
//     };

//     public TicTacToe() {
//         setTitle("Tic-Tac-Toe - Quantum RGB Matrix");
//         setSize(480, 720);
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setLocationRelativeTo(null);
//         setResizable(false);

//         // Populate Center Outward Star Field
//         Random rand = new Random();
//         for (int i = 0; i < 70; i++) {
//             starfield.add(new SpaceDustParticle(rand));
//         }

//         cardLayout = new CardLayout();
//         mainPanel = new JPanel(cardLayout);

//         // Core 60FPS Refresh Clock Engine
//         globalEngineTimer = new Timer(16, e -> {
//             rgbHue += 0.004f; 
//             if (rgbHue > 1.0f) rgbHue = 0.0f;
//             currentRgbColor = Color.getHSBColor(rgbHue, 0.9f, 1.0f);
            
//             if (rgbTitleLabel != null) {
//                 rgbTitleLabel.setForeground(currentRgbColor);
//             }
            
//             if (renderSpaceDust) {
//                 int midX = getWidth() / 2;
//                 int midY = getHeight() / 2;
//                 for (SpaceDustParticle dust : starfield) {
//                     dust.accelerate(midX, midY, isFlipModeActive ? 4.5 : 1.5);
//                 }
//             }
            
//             for (int i = laserPulses.size() - 1; i >= 0; i--) {
//                 ClickLaserPulse pulse = laserPulses.get(i);
//                 pulse.expand();
//                 if (pulse.isSpent()) laserPulses.remove(i);
//             }
            
//             if (gameActive) {
//                 repaint();
//             } else {
//                 celebrationPanel.updateCelebrationSimulation();
//                 celebrationPanel.repaint();
//             }
//         });
//         globalEngineTimer.start();

//         mainPanel.add(createLoginPanel(), "LOGIN");
//         mainPanel.add(createGamePanel(), "GAME");
//         mainPanel.add(createSettingsPanel(), "SETTINGS");
        
//         celebrationPanel = new CelebrationPanel();
//         mainPanel.add(celebrationPanel, "CELEBRATION");

//         add(mainPanel);
//         cardLayout.show(mainPanel, "LOGIN");

//         startUniversalAudioPipeline();
//         setVisible(true);
//     }

//     // --- PROCEDURAL ENGINE SOUND DESIGNERS ---
//     private static void playRawBuffer(byte[] buf, int sampleRate) {
//         try {
//             AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
//             SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
//             sdl.open(af, buf.length);
//             sdl.start();
//             sdl.write(buf, 0, buf.length);
//             sdl.drain();
//             sdl.close();
//         } catch (Exception ignored) {}
//     }

//     private void startUniversalAudioPipeline() {
//         runAudioEngine = true;
//         bgmThread = new Thread(() -> {
//             int sampleRate = 11025;
//             AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
//             try {
//                 sharedBgmLine = AudioSystem.getSourceDataLine(af);
//                 sharedBgmLine.open(af, 4096);
//                 sharedBgmLine.start();
//             } catch (Exception ex) { return; }

//             double[][] baseChords = {
//                 {220.0, 261.6, 329.6}, // Am
//                 {174.6, 220.0, 261.6}, // F
//                 {261.6, 329.6, 392.0}, // C
//                 {196.0, 246.9, 293.7}  // G
//             };

//             int chordIdx = 0;
//             long sampleIndex = 0;
//             int chunkSamples = 1024;
//             byte[] outputChunk = new byte[chunkSamples];

//             while (runAudioEngine) {
//                 long chordLengthSamples = (long) ((2.0 * sampleRate) / masterBgmTempoFactor);
//                 int nextChordIdx = (chordIdx + 1) % baseChords.length;
//                 double[] currentChord = baseChords[chordIdx];
//                 double[] nextChord = baseChords[nextChordIdx];

//                 for (int s = 0; s < chunkSamples; s++) {
//                     long currentChordPos = sampleIndex % chordLengthSamples;
//                     double progress = (double) currentChordPos / chordLengthSamples;
//                     double time = (double) sampleIndex / sampleRate;

//                     double currentMix = 0;
//                     for (double freq : currentChord) {
//                         currentMix += Math.sin(2.0 * Math.PI * freq * time);
//                         currentMix += 0.20 * (Math.abs((time * freq) % 1.0 - 0.5) - 0.25);
//                     }
//                     currentMix /= 3.5;

//                     double nextMix = 0;
//                     for (double freq : nextChord) {
//                         nextMix += Math.sin(2.0 * Math.PI * freq * time);
//                         nextMix += 0.20 * (Math.abs((time * freq) % 1.0 - 0.5) - 0.25);
//                     }
//                     nextMix /= 3.5;

//                     double finalMix = (progress > 0.85) 
//                         ? (currentMix * (1.0 - ((progress - 0.85) / 0.15))) + (nextMix * ((progress - 0.85) / 0.15))
//                         : currentMix;

//                     outputChunk[s] = (byte) (finalMix * 127.0 * globalMusicVolume);
//                     sampleIndex++;

//                     if (sampleIndex % chordLengthSamples == 0) {
//                         chordIdx = (chordIdx + 1) % baseChords.length;
//                     }
//                 }
//                 sharedBgmLine.write(outputChunk, 0, chunkSamples);
//                 try { Thread.sleep(6); } catch (InterruptedException e) { break; }
//             }
//         });
//         bgmThread.setDaemon(true);
//         bgmThread.start();
//     }

//     private void triggerBulletLaserAudioFX(boolean isFlip) {
//         new Thread(() -> {
//             int sampleRate = 16000; 
//             int totalSamples = (240 * sampleRate) / 1000;
//             byte[] buf = new byte[totalSamples];
            
//             for (int i = 0; i < buf.length; i++) {
//                 double progress = (double) i / totalSamples;
//                 double time = (double) i / sampleRate;
//                 double currentHz = isFlip ? (350.0 + progress * 950.0) : (1150.0 * (1.0 - progress * 0.80));
//                 double wave = Math.sin(2.0 * Math.PI * currentHz * time);
//                 double envelope = (1.0 - progress);
//                 buf[i] = (byte) (wave * envelope * 127.0 * 0.40);
//             }
//             playRawBuffer(buf, sampleRate);
//         }).start();
//     }

//     private void playMoveMelodyNote(int r, int c) {
//         new Thread(() -> {
//             int sampleRate = 11025;
//             int totalSamples = (190 * sampleRate) / 1000;
//             byte[] buf = new byte[totalSamples];
//             double hz = pianoScale[r][c];
//             for (int i = 0; i < buf.length; i++) {
//                 double time = (double) i / sampleRate;
//                 double wave = Math.sin(2.0 * Math.PI * hz * time) * Math.exp(-4.5 * ((double) i / totalSamples));
//                 buf[i] = (byte) (wave * 127.0 * 0.35);
//             }
//             playRawBuffer(buf, sampleRate);
//         }).start();
//     }

//     private void speakPhoneticPhrase(String phraseType) {
//         new Thread(() -> {
//             globalMusicVolume = 0.02;
//             try { Thread.sleep(80); } catch (InterruptedException ignored) {}

//             int sampleRate = 8000;
//             double[] frequencies = phraseType.equals("WIN") ? new double[]{200, 260, 220, 280} 
//                                  : phraseType.equals("DRAW") ? new double[]{150, 135} 
//                                  : new double[]{140, 160, 120};
//             int syllableLen = phraseType.equals("DRAW") ? 340 : 230;

//             for (double baseHz : frequencies) {
//                 int totalSamples = (syllableLen * sampleRate) / 1000;
//                 byte[] buf = new byte[totalSamples];
//                 for (int i = 0; i < buf.length; i++) {
//                     double time = (double) i / sampleRate;
//                     double v1 = Math.sin(2.0 * Math.PI * baseHz * time);
//                     double v2 = 0.40 * Math.sin(2.0 * Math.PI * (baseHz * 2.0) * time);
//                     double voiceSignal = (v1 + v2) / 1.40;
//                     double envelope = Math.sin(Math.PI * ((double) i / totalSamples)); 
//                     buf[i] = (byte) (voiceSignal * envelope * 127.0 * 0.60);
//                 }
//                 playRawBuffer(buf, sampleRate);
//                 try { Thread.sleep(30); } catch (InterruptedException e) { break; }
//             }
//             globalMusicVolume = 0.11;
//         }).start();
//     }

//     // --- MAIN CONFIGURATION MENU UI ---
//     private JPanel createLoginPanel() {
//         JPanel panel = new JPanel(new GridBagLayout()) {
//             @Override
//             protected void paintComponent(Graphics g) {
//                 super.paintComponent(g);
//                 if (renderSpaceDust) {
//                     Graphics2D g2d = (Graphics2D) g;
//                     g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                     for (SpaceDustParticle particle : starfield) particle.draw(g2d);
//                 }
//             }
//         };
//         panel.setBackground(new Color(10, 10, 14));
//         GridBagConstraints gbc = new GridBagConstraints();
//         gbc.insets = new Insets(8, 14, 8, 14);
//         gbc.fill = GridBagConstraints.HORIZONTAL;

//         rgbTitleLabel = new JLabel("QUANTUM MATRIX", SwingConstants.CENTER);
//         rgbTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
//         gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
//         panel.add(rgbTitleLabel, gbc);

//         JLabel subLabel = new JLabel("Symmetry-Driven Link Control Active", SwingConstants.CENTER);
//         subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
//         subLabel.setForeground(Color.GRAY);
//         gbc.gridy = 1;
//         panel.add(subLabel, gbc);

//         JButton friendModeBtn = new JButton("Offline Friend", drawProceduralIcon(true));
//         JButton botModeBtn = new JButton("Challenge Bot", drawProceduralIcon(false));
//         styleIconButton(friendModeBtn, new Color(46, 204, 113)); 
//         styleIconButton(botModeBtn, new Color(44, 44, 52));

//         gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
//         panel.add(friendModeBtn, gbc);
//         gbc.gridx = 1;
//         panel.add(botModeBtn, gbc);

//         // Link Sync Additions
//         JButton hostLinkBtn = new JButton("🔗 Generate Link");
//         JButton joinLinkBtn = new JButton("📥 Connect Via Link");
//         styleIconButton(hostLinkBtn, new Color(142, 68, 173));
//         styleIconButton(joinLinkBtn, new Color(41, 128, 185));
        
//         gbc.gridy = 3; gbc.gridx = 0;
//         panel.add(hostLinkBtn, gbc);
//         gbc.gridx = 1;
//         panel.add(joinLinkBtn, gbc);

//         JLabel diffLabel = new JLabel("Bot Configuration:");
//         diffLabel.setForeground(Color.GRAY);
//         diffLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
//         gbc.gridx = 0; gbc.gridy = 4;
//         panel.add(diffLabel, gbc);

//         String[] levels = {"Easy", "Medium", "Hard (Unbeatable)"};
//         JComboBox<String> diffDropdown = new JComboBox<>(levels);
//         diffDropdown.setSelectedIndex(1);
//         diffDropdown.setBackground(new Color(44, 44, 52));
//         diffDropdown.setForeground(Color.WHITE);
//         diffDropdown.setEnabled(false);
//         gbc.gridx = 1;
//         panel.add(diffDropdown, gbc);

//         JLabel xLabel = new JLabel("Player X Label:");
//         xLabel.setForeground(Color.WHITE);
//         xLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
//         gbc.gridx = 0; gbc.gridy = 5;
//         panel.add(xLabel, gbc);

//         JTextField xField = new JTextField("Player X", 12);
//         styleTextField(xField);
//         gbc.gridx = 1;
//         panel.add(xField, gbc);

//         JLabel oLabel = new JLabel("Player O Label:");
//         oLabel.setForeground(Color.WHITE);
//         oLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
//         gbc.gridx = 0; gbc.gridy = 6;
//         panel.add(oLabel, gbc);

//         JTextField oField = new JTextField("Player O", 12);
//         styleTextField(oField);
//         gbc.gridx = 1;
//         panel.add(oField, gbc);

//         friendModeBtn.addActionListener(e -> {
//             isBotMode = false; isNetworkGame = false;
//             friendModeBtn.setBackground(new Color(46, 204, 113));
//             botModeBtn.setBackground(new Color(44, 44, 52));
//             hostLinkBtn.setBackground(new Color(44, 44, 52));
//             joinLinkBtn.setBackground(new Color(44, 44, 52));
//             oField.setText("Player O"); oField.setEnabled(true);
//             diffDropdown.setEnabled(false);
//         });

//         botModeBtn.addActionListener(e -> {
//             isBotMode = true; isNetworkGame = false;
//             botModeBtn.setBackground(new Color(52, 152, 219));
//             friendModeBtn.setBackground(new Color(44, 44, 52));
//             hostLinkBtn.setBackground(new Color(44, 44, 52));
//             joinLinkBtn.setBackground(new Color(44, 44, 52));
//             oField.setText("SynthBot🤖"); oField.setEnabled(false);
//             diffDropdown.setEnabled(true);
//         });

//         hostLinkBtn.addActionListener(e -> {
//             isBotMode = false; isNetworkGame = true; amIPlayerX = true;
//             hostLinkBtn.setBackground(new Color(142, 68, 173));
//             friendModeBtn.setBackground(new Color(44, 44, 52));
//             botModeBtn.setBackground(new Color(44, 44, 52));
//             joinLinkBtn.setBackground(new Color(44, 44, 52));
//             oField.setText("Remote Peer"); oField.setEnabled(false);
//             diffDropdown.setEnabled(false);
//             initializeHostSignal();
//         });

//         joinLinkBtn.addActionListener(e -> {
//             isBotMode = false; isNetworkGame = true; amIPlayerX = false;
//             joinLinkBtn.setBackground(new Color(41, 128, 185));
//             friendModeBtn.setBackground(new Color(44, 44, 52));
//             botModeBtn.setBackground(new Color(44, 44, 52));
//             hostLinkBtn.setBackground(new Color(44, 44, 52));
//             xField.setText("Remote Peer"); xField.setEnabled(false);
//             diffDropdown.setEnabled(false);
//             initializeJoinerConnection();
//         });

//         JButton startBtn = new JButton("INITIATE MATRIX ENGAGEMENT");
//         startBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
//         startBtn.setBackground(Color.WHITE);
//         startBtn.setForeground(Color.BLACK);
//         startBtn.setFocusPainted(false);
        
//         startBtn.addActionListener(e -> {
//             if (isNetworkGame && outStream == null) {
//                 JOptionPane.showMessageDialog(this, "Network synchronization incomplete. Secure link handshake first.");
//                 return;
//             }
//             botDifficulty = (String) diffDropdown.getSelectedItem();
//             if (!xField.getText().trim().isEmpty()) playerXName = xField.getText().trim();
//             if (!oField.getText().trim().isEmpty()) playerOName = oField.getText().trim();
            
//             resetGameBoardState();
//             cardLayout.show(mainPanel, "GAME");
//         });

//         gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
//         gbc.insets = new Insets(20, 12, 12, 12);
//         panel.add(startBtn, gbc);

//         return panel;
//     }

//     // --- LINK MATRIX SYNC SUBSYSTEMS ---
//     private void initializeHostSignal() {
//         new Thread(() -> {
//             try {
//                 if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close();
//                 serverSocket = new ServerSocket(59090);
//                 String matchLink = "127.0.0.1:59090";
                
//                 Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(matchLink), null);
//                 JOptionPane.showMessageDialog(this, "Match Link copied to Clipboard!\nShare it with your friend.\nWaiting for connection...");

//                 clientSocket = serverSocket.accept();
//                 outStream = new PrintWriter(clientSocket.getOutputStream(), true);
//                 inStream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                
//                 JOptionPane.showMessageDialog(this, "Friend Linked! Ready to Engage Grid.");
//                 startNetworkListeningEngine();
//             } catch (Exception ex) {
//                 cleanUpNetworkArchitecture();
//             }
//         }).start();
//     }

//     private void initializeJoinerConnection() {
//         String inputLink = JOptionPane.showInputDialog(this, "Paste Friend's Match Link below:", "127.0.0.1:59090");
//         if (inputLink == null || !inputLink.contains(":")) return;

//         new Thread(() -> {
//             try {
//                 String[] segments = inputLink.split(":");
//                 String ip = segments[0].trim();
//                 int port = Integer.parseInt(segments[1].trim());

//                 clientSocket = new Socket(ip, port);
//                 outStream = new PrintWriter(clientSocket.getOutputStream(), true);
//                 inStream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

//                 JOptionPane.showMessageDialog(this, "Successfully connected to host matrix!");
//                 startNetworkListeningEngine();
//             } catch (Exception ex) {
//                 JOptionPane.showMessageDialog(this, "Connection failed. Ensure address/port rules match.");
//                 cleanUpNetworkArchitecture();
//             }
//         }).start();
//     }

//     private void startNetworkListeningEngine() {
//         listenForNetworkMoves = true;
//         new Thread(() -> {
//             try {
//                 while (listenForNetworkMoves && inStream != null) {
//                     String payload = inStream.readLine();
//                     if (payload == null) break;

//                     if (payload.startsWith("MOVE")) {
//                         String[] pieces = payload.split(":");
//                         int r = Integer.parseInt(pieces[1]);
//                         int c = Integer.parseInt(pieces[2]);
//                         boolean isFlip = Boolean.parseBoolean(pieces[3]);
                        
//                         SwingUtilities.invokeLater(() -> executeRemoteMove(r, c, isFlip));
//                     }
//                 }
//             } catch (Exception ex) {
//                 // Handled disconnection state
//             } finally {
//                 cleanUpNetworkArchitecture();
//             }
//         }).start();
//     }

//     private void executeRemoteMove(int r, int c, boolean isFlip) {
//         if (!gameActive) return;
//         if (isFlip) {
//             isFlipModeActive = true;
//             handleCellClick(r, c);
//         } else {
//             isFlipModeActive = false;
//             handleCellClick(r, c);
//         }
//     }

//     private void cleanUpNetworkArchitecture() {
//         listenForNetworkMoves = false;
//         try { if (outStream != null) outStream.close(); } catch(Exception ignored){}
//         try { if (inStream != null) inStream.close(); } catch(Exception ignored){}
//         try { if (clientSocket != null) clientSocket.close(); } catch(Exception ignored){}
//         try { if (serverSocket != null) serverSocket.close(); } catch(Exception ignored){}
//         outStream = null; inStream = null; clientSocket = null; serverSocket = null;
//         isNetworkGame = false;
//     }

//     // --- CYBER MATCH MATRIX CANVAS UI ---
//     private JPanel createGamePanel() {
//         JPanel panel = new JPanel(new BorderLayout()) {
//             @Override
//             protected void paintComponent(Graphics g) {
//                 super.paintComponent(g);
//                 Graphics2D g2d = (Graphics2D) g;
//                 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
//                 if (renderSpaceDust) {
//                     for (SpaceDustParticle dust : starfield) dust.draw(g2d);
//                 }
//                 for (ClickLaserPulse pulse : laserPulses) pulse.draw(g2d);

//                 g2d.setColor(currentRgbColor);
//                 g2d.setStroke(new BasicStroke(3));
//                 g2d.drawRect(6, 6, getWidth() - 13, getHeight() - 13);
//             }
//         };
//         panel.setBackground(new Color(14, 14, 18));

//         JPanel topBar = new JPanel(new BorderLayout());
//         topBar.setBackground(new Color(20, 20, 26));
//         topBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

//         JButton menuBtn = new JButton("⚙️ Settings");
//         menuBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
//         menuBtn.setBackground(new Color(48, 48, 58));
//         menuBtn.setForeground(Color.WHITE);
//         menuBtn.setFocusPainted(false);
//         menuBtn.addActionListener(e -> cardLayout.show(mainPanel, "SETTINGS"));
//         topBar.add(menuBtn, BorderLayout.WEST);

//         statusLabel = new JLabel("", SwingConstants.CENTER);
//         statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
//         statusLabel.setForeground(Color.WHITE);
//         topBar.add(statusLabel, BorderLayout.CENTER);
        
//         JButton homeBtn = new JButton("🏠 Exit");
//         homeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
//         homeBtn.setBackground(new Color(44, 44, 52));
//         homeBtn.setForeground(Color.WHITE);
//         homeBtn.addActionListener(e -> backToHomeMenu());
//         topBar.add(homeBtn, BorderLayout.EAST);
//         panel.add(topBar, BorderLayout.NORTH);

//         JPanel centerGridContainer = new JPanel(new GridBagLayout());
//         centerGridContainer.setOpaque(false);
//         GridBagConstraints mcGbc = new GridBagConstraints();
//         mcGbc.gridx = 0; mcGbc.fill = GridBagConstraints.NONE;

//         JPanel squareOutlineShell = new JPanel(new BorderLayout()) {
//             @Override
//             protected void paintComponent(Graphics g) {
//                 super.paintComponent(g);
//                 Graphics2D g2d = (Graphics2D) g;
//                 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                 g2d.setColor(currentRgbColor);
//                 g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
//                 g2d.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
//             }
//         };
//         squareOutlineShell.setOpaque(false);
//         squareOutlineShell.setPreferredSize(new Dimension(360, 360));
//         squareOutlineShell.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

//         JPanel gridPanel = new JPanel(new GridLayout(3, 3, 12, 12));
//         gridPanel.setOpaque(false);

//         for (int row = 0; row < 3; row++) {
//             for (int col = 0; col < 3; col++) {
//                 JButton padButton = new JButton("") {
//                     @Override
//                     protected void paintComponent(Graphics g) {
//                         Graphics2D g2d = (Graphics2D) g.create();
//                         g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//                         g2d.setColor(getBackground());
//                         g2d.fillRect(0, 0, getWidth(), getHeight());

//                         String txt = getText();
//                         if (!txt.isEmpty()) {
//                             boolean isX = txt.equals("X");
//                             Color c = isX ? new Color(0, 215, 255) : new Color(255, 65, 100);
//                             for (int step = 4; step > 0; step--) {
//                                 g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 35 - (step * 6)));
//                                 g2d.setStroke(new BasicStroke(4 + (step * 3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//                                 drawTokenVectorStyle(g2d, isX, getWidth(), getHeight());
//                             }
//                             g2d.setColor(Color.WHITE);
//                             g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//                             drawTokenVectorStyle(g2d, isX, getWidth(), getHeight());
//                         }
//                         g2d.dispose();
//                     }

//                     private void drawTokenVectorStyle(Graphics2D g2d, boolean isX, int w, int h) {
//                         int inset = 22;
//                         if (isX) {
//                             g2d.drawLine(inset, inset, w - inset, h - inset);
//                             g2d.drawLine(w - inset, inset, inset, h - inset);
//                         } else {
//                             g2d.drawOval(inset, inset, w - (inset * 2), h - (inset * 2));
//                         }
//                     }
//                 };
                
//                 padButton.setBackground(new Color(22, 22, 32, 220));
//                 padButton.setFocusPainted(false);
//                 padButton.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90), 2));
//                 padButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
//                 final int r = row; final int c = col;
//                 padButton.addActionListener(e -> userAttemptCellClick(r, c));
//                 board[row][col] = padButton;
//                 gridPanel.add(padButton);
//             }
//         }
        
//         squareOutlineShell.add(gridPanel, BorderLayout.CENTER);
//         mcGbc.gridy = 0; mcGbc.insets = new Insets(20, 0, 20, 0);
//         centerGridContainer.add(squareOutlineShell, mcGbc);

//         JPanel controlDeck = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
//         controlDeck.setOpaque(false);
        
//         flipAbilityBtn = new JButton("QUANTUM FLIP CHARGED");
//         flipAbilityBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
//         flipAbilityBtn.setPreferredSize(new Dimension(260, 42));
//         flipAbilityBtn.setBackground(new Color(155, 89, 182));
//         flipAbilityBtn.setForeground(Color.WHITE);
//         flipAbilityBtn.setFocusPainted(false);
//         flipAbilityBtn.addActionListener(e -> toggleFlipAbilityMode());
        
//         controlDeck.add(flipAbilityBtn);
//         mcGbc.gridy = 1; mcGbc.insets = new Insets(10, 0, 10, 0);
//         centerGridContainer.add(controlDeck, mcGbc);
        
//         panel.add(centerGridContainer, BorderLayout.CENTER);
//         return panel;
//     }

//     private void userAttemptCellClick(int r, int c) {
//         if (isNetworkGame) {
//             // Verify if it is currently this program instances localized user's turn window
//             if ((xTurn && !amIPlayerX) || (!xTurn && amIPlayerX)) return;
            
//             // Dispatch move packet down pipeline stream
//             if (outStream != null) {
//                 outStream.println("MOVE:" + r + ":" + c + ":" + isFlipModeActive);
//             }
//         }
//         handleCellClick(r, c);
//     }

//     private void handleCellClick(int r, int c) {
//         if (!gameActive) return;

//         JButton cell = board[r][c];
//         Point relativeLoc = cell.getLocationOnScreen();
//         Point rootLoc = mainPanel.getLocationOnScreen();
//         int drawX = relativeLoc.x - rootLoc.x + cell.getWidth() / 2;
//         int drawY = relativeLoc.y - rootLoc.y + cell.getHeight() / 2;

//         if (isFlipModeActive) {
//             if (cell.getText().isEmpty()) return; 
//             boolean currentIsX = cell.getText().equals("X");
//             if ((xTurn && currentIsX) || (!xTurn && !currentIsX)) return; 

//             cell.setText(xTurn ? "X" : "O");
//             laserPulses.add(new ClickLaserPulse(drawX, drawY, xTurn ? new Color(0, 215, 255) : new Color(255, 65, 100)));
//             triggerBulletLaserAudioFX(true);
//             playMoveMelodyNote(r, c);

//             if (xTurn) xHasFlip = false; else oHasFlip = false;
//             isFlipModeActive = false;
            
//             xTurn = !xTurn;
//             updateUIControlsForTurn();
//             evaluatePadState();
//             triggerPostPlayerBotRoutine();
//         } else {
//             if (!cell.getText().equals("")) return;
            
//             laserPulses.add(new ClickLaserPulse(drawX, drawY, xTurn ? new Color(0, 215, 255) : new Color(255, 65, 100)));
//             triggerBulletLaserAudioFX(false);
//             playMoveMelodyNote(r, c);
            
//             cell.setText(xTurn ? "X" : "O");
//             movesCount++;
//             xTurn = !xTurn;
            
//             updateUIControlsForTurn();
//             evaluatePadState();
//             triggerPostPlayerBotRoutine();
//         }
//     }

//     private void triggerPostPlayerBotRoutine() {
//         if (isBotMode && gameActive && !xTurn) {
//             Timer responseTimer = new Timer(380, evt -> processBotDecisionCore());
//             responseTimer.setRepeats(false);
//             responseTimer.start();
//         }
//     }

//     private void toggleFlipAbilityMode() {
//         if (!gameActive || (xTurn && !xHasFlip) || (!xTurn && !oHasFlip)) return;
//         if (isNetworkGame && ((xTurn && !amIPlayerX) || (!xTurn && amIPlayerX))) return; // Locked on opponent's turn
        
//         isFlipModeActive = !isFlipModeActive;
//         if (isFlipModeActive) {
//             flipAbilityBtn.setText("SELECT TARGET TO INVERT");
//             flipAbilityBtn.setBackground(Color.RED);
//         } else {
//             updateUIControlsForTurn();
//         }
//     }

//     private void updateUIControlsForTurn() {
//         String turnName = xTurn ? playerXName : playerOName;
//         String indicator = xTurn ? " (X)" : " (O)";
        
//         if (isNetworkGame) {
//             boolean myTurn = (xTurn && amIPlayerX) || (!xTurn && !amIPlayerX);
//             statusLabel.setText(myTurn ? "Your Turn" + indicator : turnName + "'s Turn" + indicator);
//         } else {
//             statusLabel.setText(turnName + "'s Turn" + indicator);
//         }

//         boolean activeFlipAvailable = xTurn ? xHasFlip : oHasFlip;
//         if (activeFlipAvailable) {
//             flipAbilityBtn.setText("QUANTUM FLIP CHARGED");
//             flipAbilityBtn.setBackground(new Color(155, 89, 182));
//             flipAbilityBtn.setEnabled(true);
//         } else {
//             flipAbilityBtn.setText("FLIP CORE EXHAUSTED");
//             flipAbilityBtn.setBackground(Color.DARK_GRAY);
//             flipAbilityBtn.setEnabled(false);
//         }
//     }

//     // --- SYSTEM CONTROLLER PANEL UI ---
//     private JPanel createSettingsPanel() {
//         JPanel panel = new JPanel(new GridBagLayout()) {
//             @Override
//             protected void paintComponent(Graphics g) {
//                 super.paintComponent(g);
//                 if (renderSpaceDust) {
//                     Graphics2D g2d = (Graphics2D) g;
//                     for (SpaceDustParticle dust : starfield) dust.draw(g2d);
//                 }
//             }
//         };
//         panel.setBackground(new Color(16, 16, 22));
//         GridBagConstraints gbc = new GridBagConstraints();
//         gbc.insets = new Insets(12, 16, 12, 16);
//         gbc.fill = GridBagConstraints.HORIZONTAL;

//         JLabel title = new JLabel("SYSTEM PROFILE", SwingConstants.CENTER);
//         title.setFont(new Font("Segoe UI", Font.BOLD, 26));
//         title.setForeground(Color.WHITE);
//         gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
//         panel.add(title, gbc);

//         JCheckBox particlesChk = new JCheckBox("Render Volumetric Star Trails", renderSpaceDust);
//         particlesChk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//         particlesChk.setForeground(Color.WHITE);
//         particlesChk.setOpaque(false);
//         particlesChk.addActionListener(e -> renderSpaceDust = particlesChk.isSelected());
//         gbc.gridy = 1; gbc.gridwidth = 2;
//         panel.add(particlesChk, gbc);

//         JLabel tempoLabel = new JLabel("Music Pipeline Stream Speed:");
//         tempoLabel.setForeground(Color.LIGHT_GRAY);
//         tempoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
//         gbc.gridy = 2; gbc.gridwidth = 2;
//         panel.add(tempoLabel, gbc);

//         JSlider tempoSlider = new JSlider(50, 175, 100);
//         tempoSlider.setOpaque(false);
//         tempoSlider.addChangeListener(e -> masterBgmTempoFactor = tempoSlider.getValue() / 100.0);
//         gbc.gridy = 3; gbc.gridwidth = 2;
//         panel.add(tempoSlider, gbc);

//         JPanel scoreboard = new JPanel(new GridLayout(1, 2, 10, 0));
//         scoreboard.setOpaque(false);
//         scoreboard.setBorder(BorderFactory.createTitledBorder(
//                 BorderFactory.createLineBorder(Color.GRAY, 1), "STREAK VECTORS", 
//                 TitledBorder.LEADING, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 11), Color.CYAN));
        
//         JLabel scoreX = new JLabel("X Vector: " + playerWinStreak, SwingConstants.CENTER);
//         scoreX.setForeground(Color.WHITE);
//         JLabel scoreO = new JLabel("O Vector: " + botWinStreak, SwingConstants.CENTER);
//         scoreO.setForeground(Color.WHITE);
//         scoreboard.add(scoreX); scoreboard.add(scoreO);
        
//         gbc.gridy = 4; gbc.gridwidth = 2;
//         panel.add(scoreboard, gbc);

//         JButton clearScoreBtn = new JButton("Flush Counter Buffers");
//         clearScoreBtn.setBackground(new Color(192, 57, 43));
//         clearScoreBtn.setForeground(Color.WHITE);
//         clearScoreBtn.addActionListener(e -> {
//             playerWinStreak = 0; botWinStreak = 0;
//             scoreX.setText("X Vector: 0"); scoreO.setText("O Vector: 0");
//         });
//         gbc.gridy = 5; gbc.gridwidth = 2;
//         panel.add(clearScoreBtn, gbc);

//         JButton returnGameBtn = new JButton("RETURN TO GRID");
//         returnGameBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
//         returnGameBtn.setBackground(Color.WHITE);
//         returnGameBtn.setForeground(Color.BLACK);
//         returnGameBtn.addActionListener(e -> {
//             scoreX.setText("X Vector: " + playerWinStreak);
//             scoreO.setText("O Vector: " + botWinStreak);
//             cardLayout.show(mainPanel, "GAME");
//         });
//         gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(30, 16, 12, 16);
//         panel.add(returnGameBtn, gbc);

//         return panel;
//     }

//     // --- ARTIFICIAL INTEL STRATEGY CORE ---
//     private void processBotDecisionCore() {
//         if (!gameActive) return;
//         int targetR = -1, targetC = -1;
//         boolean triggerFlipExecution = false;

//         if (oHasFlip && !botDifficulty.startsWith("Easy")) {
//             for (int r = 0; r < 3; r++) {
//                 for (int c = 0; c < 3; c++) {
//                     if (board[r][c].getText().equals("X")) {
//                         board[r][c].setText("O");
//                         if (inspectWinSequence().equals("O")) {
//                             targetR = r; targetC = c;
//                             triggerFlipExecution = true;
//                         }
//                         board[r][c].setText("X");
//                         if (triggerFlipExecution) break;
//                     }
//                 }
//                 if (triggerFlipExecution) break;
//             }
//         }

//         if (!triggerFlipExecution) {
//             if (botDifficulty.startsWith("Easy")) {
//                 List<Point> options = fetchFreePadPoints();
//                 if (!options.isEmpty()) {
//                     Point p = options.get(new Random().nextInt(options.size()));
//                     targetR = p.x; targetC = p.y;
//                 }
//             } else if (botDifficulty.startsWith("Medium")) {
//                 Point p = scanLineThreats("O"); 
//                 if (p == null) p = scanLineThreats("X"); 
//                 if (p == null && board[1][1].getText().equals("")) p = new Point(1, 1);
//                 if (p == null) {
//                     List<Point> options = fetchFreePadPoints();
//                     if (!options.isEmpty()) p = options.get(new Random().nextInt(options.size()));
//                 }
//                 if (p != null) { targetR = p.x; targetC = p.y; }
//             } else {
//                 int highVal = Integer.MIN_VALUE;
//                 for (int r = 0; r < 3; r++) {
//                     for (int c = 0; c < 3; c++) {
//                         if (board[r][c].getText().equals("")) {
//                             board[r][c].setText("O");
//                             int stepScore = analyzeMinimaxBranch(0, false);
//                             board[r][c].setText("");
//                             if (stepScore > highVal) {
//                                 highVal = stepScore;
//                                 targetR = r; targetC = c;
//                             }
//                         }
//                     }
//                 }
//             }
//         }

//         if (targetR != -1 && targetC != -1) {
//             JButton targetCell = board[targetR][targetC];
//             Point relativeLoc = targetCell.getLocationOnScreen();
//             Point rootLoc = mainPanel.getLocationOnScreen();
//             int pX = relativeLoc.x - rootLoc.x + targetCell.getWidth() / 2;
//             int pY = relativeLoc.y - rootLoc.y + targetCell.getHeight() / 2;

//             laserPulses.add(new ClickLaserPulse(pX, pY, new Color(255, 65, 100)));
//             triggerBulletLaserAudioFX(triggerFlipExecution);
//             playMoveMelodyNote(targetR, targetC);
            
//             if (triggerFlipExecution) {
//                 targetCell.setText("O");
//                 oHasFlip = false;
//             } else {
//                 targetCell.setText("O");
//                 movesCount++;
//             }
            
//             xTurn = !xTurn;
//             updateUIControlsForTurn();
//             evaluatePadState();
//         }
//     }

//     private int analyzeMinimaxBranch(int loopDepth, boolean maximizeState) {
//         String outcome = inspectWinSequence();
//         if (outcome.equals("O")) return 10 - loopDepth;
//         if (outcome.equals("X")) return loopDepth - 10;
//         if (isGridPadsExhausted()) return 0;

//         if (maximizeState) {
//             int alternativeHigh = Integer.MIN_VALUE;
//             for (int r = 0; r < 3; r++) {
//                 for (int c = 0; c < 3; c++) {
//                     if (board[r][c].getText().equals("")) {
//                         board[r][c].setText("O");
//                         alternativeHigh = Math.max(analyzeMinimaxBranch(loopDepth + 1, false), alternativeHigh);
//                         board[r][c].setText("");
//                     }
//                 }
//             }
//             return alternativeHigh;
//         } else {
//             int alternativeLow = Integer.MAX_VALUE;
//             for (int r = 0; r < 3; r++) {
//                 for (int c = 0; c < 3; c++) {
//                     if (board[r][c].getText().equals("")) {
//                         board[r][c].setText("X");
//                         alternativeLow = Math.min(analyzeMinimaxBranch(loopDepth + 1, true), alternativeLow);
//                         board[r][c].setText("");
//                     }
//                 }
//             }
//             return alternativeLow;
//         }
//     }

//     private List<Point> fetchFreePadPoints() {
//         List<Point> list = new ArrayList<>();
//         for (int r = 0; r < 3; r++) {
//             for (int c = 0; c < 3; c++) {
//                 if (board[r][c].getText().equals("")) list.add(new Point(r, c));
//             }
//         }
//         return list;
//     }

//     private Point scanLineThreats(String mark) {
//         for (int i = 0; i < 3; i++) {
//             if (tallyMarks(board[i][0], board[i][1], board[i][2], mark) == 2) return isolateBlankCell(i, 0, i, 1, i, 2);
//             if (tallyMarks(board[0][i], board[1][i], board[2][i], mark) == 2) return isolateBlankCell(0, i, 1, i, 2, i);
//         }
//         if (tallyMarks(board[0][0], board[1][1], board[2][2], mark) == 2) return isolateBlankCell(0, 0, 1, 1, 2, 2);
//         if (tallyMarks(board[0][2], board[1][1], board[2][0], mark) == 2) return isolateBlankCell(0, 2, 1, 1, 2, 0);
//         return null;
//     }

//     private int tallyMarks(JButton b1, JButton b2, JButton b3, String mark) {
//         int m = 0, e = 0;
//         if (b1.getText().equals(mark)) m++; else if (b1.getText().isEmpty()) e++;
//         if (b2.getText().equals(mark)) m++; else if (b2.getText().isEmpty()) e++;
//         if (b3.getText().equals(mark)) m++; else if (b3.getText().isEmpty()) e++;
//         return (m == 2 && e == 1) ? 2 : 0;
//     }

//     private Point isolateBlankCell(int r1, int c1, int r2, int c2, int r3, int c3) {
//         if (board[r1][c1].getText().isEmpty()) return new Point(r1, c1);
//         if (board[r2][c2].getText().isEmpty()) return new Point(r2, c2);
//         return new Point(r3, c3);
//     }

//     private void evaluatePadState() {
//         String victoryToken = inspectWinSequence();
//         if (!victoryToken.equals("")) {
//             concludeMatchWithWinner(victoryToken);
//             return;
//         }
//         if (isGridPadsExhausted()) concludeMatchWithDraw();
//     }

//     private String inspectWinSequence() {
//         for (int i = 0; i < 3; i++) {
//             if (matchTriad(board[i][0], board[i][1], board[i][2])) return board[i][0].getText();
//             if (matchTriad(board[0][i], board[1][i], board[2][i])) return board[0][i].getText();
//         }
//         if (matchTriad(board[0][0], board[1][1], board[2][2])) return board[0][0].getText();
//         if (matchTriad(board[0][2], board[1][1], board[2][0])) return board[0][2].getText();
//         return "";
//     }

//     private boolean matchTriad(JButton b1, JButton b2, JButton b3) {
//         return !b1.getText().isEmpty() && b1.getText().equals(b2.getText()) && b2.getText().equals(b3.getText());
//     }

//     private boolean isGridPadsExhausted() {
//         return movesCount >= 9;
//     }

//     private void concludeMatchWithWinner(String token) {
//         gameActive = false;
//         String winnerName = token.equals("X") ? playerXName : playerOName;
//         if (token.equals("X")) playerWinStreak++; else botWinStreak++;
        
//         celebrationPanel.triggerCelebrationContext("VICTORY FOR " + winnerName.toUpperCase());
//         speakPhoneticPhrase("WIN");
//         cardLayout.show(mainPanel, "CELEBRATION");
//     }

//     private void concludeMatchWithDraw() {
//         gameActive = false;
//         celebrationPanel.triggerCelebrationContext("MATRIX SHIFT DRAW");
//         speakPhoneticPhrase("DRAW");
//         cardLayout.show(mainPanel, "CELEBRATION");
//     }

//     private void backToHomeMenu() {
//         cleanUpNetworkArchitecture();
//         resetGameBoardState();
//         cardLayout.show(mainPanel, "LOGIN");
//     }

//     private void resetGameBoardState() {
//         movesCount = 0;
//         xTurn = true;
//         gameActive = true;
//         xHasFlip = true;
//         oHasFlip = true;
//         isFlipModeActive = false;
        
//         for (int r = 0; r < 3; r++) {
//             for (int c = 0; c < 3; c++) {
//                 board[r][c].setText("");
//             }
//         }
//         updateUIControlsForTurn();
//     }

//     // --- DECORATORS & ICON RENDERS ---
//     private ImageIcon drawProceduralIcon(boolean isFriend) {
//         BufferedImage img = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
//         Graphics2D g = img.createGraphics();
//         g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//         g.setColor(isFriend ? new Color(46, 204, 113) : new Color(52, 152, 219));
//         if (isFriend) {
//             g.fillOval(2, 4, 6, 6); g.fillOval(10, 4, 6, 6);
//         } else {
//             g.fillRect(3, 3, 12, 12);
//         }
//         g.dispose();
//         return new ImageIcon(img);
//     }

//     private void styleIconButton(JButton btn, Color bg) {
//         btn.setBackground(bg);
//         btn.setForeground(Color.WHITE);
//         btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
//         btn.setFocusPainted(false);
//         btn.setBorder(BorderFactory.createLineBorder(bg.darker(), 1));
//     }

//     private void styleTextField(JTextField f) {
//         f.setBackground(new Color(26, 26, 36));
//         f.setForeground(Color.WHITE);
//         f.setCaretColor(Color.CYAN);
//         f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//         f.setBorder(BorderFactory.createCompoundBorder(
//                 BorderFactory.createLineBorder(new Color(70, 70, 90), 1),
//                 BorderFactory.createEmptyBorder(4, 6, 4, 6)));
//     }

//     // --- REALTIME DYNAMIC VECTOR OBJECTS ---
//     private static class SpaceDustParticle {
//         double angle, distance, speed;
//         int size;
//         Color color;

//         SpaceDustParticle(Random r) { reset(r, true); }

//         void reset(Random r, boolean init) {
//             this.angle = r.nextDouble() * Math.PI * 2;
//             this.distance = init ? r.nextInt(300) : 10;
//             this.speed = r.nextDouble() * 2.5 + 1.0;
//             this.size = r.nextInt(2) + 1;
//             this.color = new Color(255, 255, 255, r.nextInt(130) + 70);
//         }

//         void accelerate(int cx, int cy, double multiplier) {
//             distance += speed * multiplier;
//             if (distance > 400) reset(new Random(), false);
//         }

//         void draw(Graphics2D g) {
//             int drawX = (int) (480 / 2 + Math.cos(angle) * distance);
//             int drawY = (int) (720 / 2 + Math.sin(angle) * distance);
//             g.setColor(color);
//             g.fillRect(drawX, drawY, size, size);
//         }
//     }

//     private static class ClickLaserPulse {
//         int x, y, radius = 0;
//         Color color;
//         ClickLaserPulse(int x, int y, Color c) { this.x = x; this.y = y; this.color = c; }
//         void expand() { radius += 6; }
//         boolean isSpent() { return radius > 140; }
//         void draw(Graphics2D g) {
//             int alpha = Math.max(0, 180 - (radius * 180 / 140));
//             g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
//             g.setStroke(new BasicStroke(3));
//             g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
//         }
//     }

//     private class CelebrationPanel extends JPanel {
//         private String bannerText = "";
//         private List<CelebrationParticle> particles = new ArrayList<>();
//         private Random rand = new Random();

//         CelebrationPanel() {
//             setBackground(new Color(8, 8, 12));
//             setLayout(new BorderLayout());

//             JButton continueBtn = new JButton("DISMISS QUANTUM SHIFT");
//             continueBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
//             continueBtn.setBackground(Color.WHITE);
//             continueBtn.setForeground(Color.BLACK);
//             continueBtn.addActionListener(e -> backToHomeMenu());
            
//             JPanel bottomWrapper = new JPanel();
//             bottomWrapper.setOpaque(false);
//             bottomWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 40, 20));
//             bottomWrapper.add(continueBtn);
//             add(bottomWrapper, BorderLayout.SOUTH);
//         }

//         void triggerCelebrationContext(String text) {
//             this.bannerText = text;
//             particles.clear();
//             for (int i = 0; i < 75; i++) particles.add(new CelebrationParticle(240, 250, rand));
//         }

//         void updateCelebrationSimulation() {
//             for (CelebrationParticle p : particles) p.update();
//         }

//         @Override
//         protected void paintComponent(Graphics g) {
//             super.paintComponent(g);
//             Graphics2D g2d = (Graphics2D) g;
//             g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

//             for (CelebrationParticle p : particles) p.draw(g2d);

//             g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
//             FontMetrics fm = g2d.getFontMetrics();
//             int stringWidth = fm.stringWidth(bannerText);
            
//             g2d.setColor(new Color(0, 0, 0, 180));
//             g2d.fillRect(0, 210, getWidth(), 70);

//             g2d.setColor(currentRgbColor);
//             g2d.drawString(bannerText, (getWidth() - stringWidth) / 2, 255);
//         }
//     }

//     private static class CelebrationParticle {
//         double x, y, dx, dy;
//         int life;
//         Color color;
//         CelebrationParticle(int x, int y, Random r) {
//             this.x = x; this.y = y;
//             double angle = r.nextDouble() * Math.PI * 2;
//             double speed = r.nextDouble() * 5 + 2;
//             this.dx = Math.cos(angle) * speed;
//             this.dy = Math.sin(angle) * speed;
//             this.life = r.nextInt(40) + 30;
//             this.color = Color.getHSBColor(r.nextFloat(), 0.9f, 1.0f);
//         }
//         void update() {
//             x += dx; y += dy; dy += 0.07;
//             life--;
//         }
//         void draw(Graphics2D g) {
//             if (life <= 0) return;
//             g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, life * 8)));
//             g.fillRect((int)x, (int)y, 5, 5);
//         }
//     }

//     public static void main(String[] args) {
//         SwingUtilities.invokeLater(TicTacToe::new);
//     }
// }

