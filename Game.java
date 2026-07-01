package game;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import javax.swing.*;
import javax.swing.Timer;

public class Game extends JPanel {

    private static final long serialVersionUID = 1L;
    private Image bgImg;

    private Image[] jumpFrames = new Image[5];
    private Image[] runFrames = new Image[5];
    private Image gameOverCharImg;

    private int currentJumpFrame = 0;
    private int currentRunFrame = 0;

    private int charX = 150;
    private int charY = 500;
    private final int GROUND_LEVEL = 500;

    private boolean isJumping = false;
    private boolean isAutoRunning = true;
    private boolean isSpacePressed = false;

    // Horizon Tracking Flags
    private boolean isOceanMode = false;
    private boolean isSkyMode = false;
    private boolean isIslandMode = false;

    private int yVelocity = 0;

    // --- BALANCED SMOOTH PHYSICS ---
    private final int GRAVITY = 5;
    private final int JUMP_STRENGTH = -45;
    private final int FLAPPY_FLAP_STRENGTH = -20;

    // =============================================
    // OCEAN LANE SYSTEM
    // =============================================
    private static final int OCEAN_LANE_COUNT = 3;
    private int[] oceanLaneY = new int[OCEAN_LANE_COUNT];
    private int oceanCurrentLane = 1;
    private int oceanTargetLane  = 1;

    // Smooth lane-slide animation
    private float oceanShipY      = 0f;
    private boolean oceanLaneReady = true;

    // Flash/warning on lane obstacle incoming
    private int[] laneDangerCooldown = new int[OCEAN_LANE_COUNT];

    // --- CHROME DINO STYLE SCORING ---
    private int score = 0;
    private static int highScore = 0;
    private double scoreAccumulator = 0.0;
    private static int highIslandScore = 0;
    private static int highSkyScore = 0;
    private static int highOceanScore = 0;
    private JLabel bestScoreLabel;
    private JLabel currentScoreLabel;

    private JPanel menuOverlay;
    private JPanel startOverlay;

    // Timers
    private Timer gameLoop;
    private Timer repaintTimer;

    // --- OBSTACLE VARIATIONS ---
    private enum ObstacleType {
        BARREL(65, 85, new Color(139, 69, 19)),
        LOG(100, 65, new Color(205, 133, 63)),
        STONE(85, 80, new Color(128, 128, 128)),
        SPIKE(55, 95, new Color(75, 75, 75)),
        PIRATE_PIPE(80, 0, new Color(139, 69, 19)),
        CANNON_PIPE(70, 0, new Color(105, 105, 105)),
        // Ocean obstacles — capped at 65px tall so they fit within a lane
        ROCK(90, 65, new Color(100, 100, 110)),
        CRATE(75, 65, new Color(180, 120, 60)),
        ANCHOR(60, 65, new Color(70, 70, 80)),
        WHIRLPOOL(100, 60, new Color(30, 80, 160)),
        ICEBERG(80, 65, new Color(180, 220, 255));

        final int width, height;
        final Color color;
        ObstacleType(int w, int h, Color c) { this.width = w; this.height = h; this.color = c; }
    }

    private static class ObstacleInstance {
        Rectangle bounds;
        ObstacleType type;
        boolean scored = false;
        int lane = -1;

        ObstacleInstance(Rectangle bounds, ObstacleType type) {
            this.bounds = bounds;
            this.type = type;
        }
        ObstacleInstance(Rectangle bounds, ObstacleType type, int lane) {
            this.bounds = bounds;
            this.type = type;
            this.lane = lane;
        }

        public Shape getHitbox() {
            switch (type) {
                case SPIKE:
                    int[] xp = {bounds.x+2, bounds.x+(bounds.width/2), bounds.x+bounds.width-2};
                    int[] yp = {bounds.y+bounds.height, bounds.y+6, bounds.y+bounds.height};
                    return new Polygon(xp, yp, 3);
                case BARREL: case STONE: case ROCK: case WHIRLPOOL:
                    return new Ellipse2D.Float(bounds.x+4, bounds.y+4, bounds.width-8, bounds.height-8);
                default:
                    return new RoundRectangle2D.Float(bounds.x+4, bounds.y+4, bounds.width-8, bounds.height-8, 12, 12);
            }
        }
    }

    private ArrayList<ObstacleInstance> obstacles = new ArrayList<>();

    private int spawnInterval = 60;
    private int obstacleSpawnTimer = spawnInterval;

    private double gameSpeed = 15.0;
    private Random random = new Random();
    private boolean isGameOver = false;
    private boolean isGameStarted = false;

    private long gameStartTime = 0;
    private boolean canSpawnObstacles = true;

    private ThemeManager tm = ThemeManager.getInstance();

    // ---- lane switch cooldown (frames) ----
    private int laneSwitchCooldown = 0;
    private static final int LANE_SWITCH_COOLDOWN_MAX = 12;

    public Game() {
        setLayout(null);
        setFocusable(true);
        requestFocusInWindow();

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing())
                requestFocusInWindow();
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isInputEnabled || isGameOver) return;
                int k = e.getKeyCode();

                if (!isGameStarted || (menuOverlay != null && menuOverlay.isVisible())) return;

                // ---- OCEAN LANE SWITCHING ----
                if (isOceanMode) {
                    if ((k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) && laneSwitchCooldown == 0) {
                        if (oceanTargetLane > 0) {
                            oceanTargetLane--;
                            laneSwitchCooldown = LANE_SWITCH_COOLDOWN_MAX;
                            MusicManager.getInstance().playSoundEffect("/game/ship_sound.wav");
                        }
                    } else if ((k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) && laneSwitchCooldown == 0) {
                        if (oceanTargetLane < OCEAN_LANE_COUNT - 1) {
                            oceanTargetLane++;
                            laneSwitchCooldown = LANE_SWITCH_COOLDOWN_MAX;
                            MusicManager.getInstance().playSoundEffect("/game/ship_sound.wav");
                        }
                    }
                    return; // no space-bar jump in ocean
                }

                // ---- SKY / ISLAND SPACE ----
                if (k == KeyEvent.VK_SPACE) {
                    isSpacePressed = true;
                    if (isSkyMode) {
                        isJumping = true;
                        yVelocity = FLAPPY_FLAP_STRENGTH;
                        MusicManager.getInstance().playSoundEffect("/game/balloon_sound.wav");
                    } 
                    else if (!isJumping) {
                        isJumping = true;
                        yVelocity = JUMP_STRENGTH;
                        MusicManager.getInstance().playSoundEffect("/game/jump_sound.wav");
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) isSpacePressed = false;
            }
        });

        loadSelectedHorizon(Horizon.selectedHorizon);
        loadJumpAnimation();
        loadRunAnimation();
        loadGameOverImage();

        if (isSkyMode) charY = 300;
        else charY = GROUND_LEVEL;

        oceanShipY = GROUND_LEVEL;

        // --- CORE GAMEPLAY LOGIC TIMER ---
        gameLoop = new Timer(45, e -> {
            long timeSinceStart = System.currentTimeMillis() - gameStartTime;
            if (timeSinceStart < 200) return;
            if (!isGameStarted) return;
            if (isGameOver && !isSkyMode && !isOceanMode) return;
            if (isGameOver && (isSkyMode || isOceanMode)) {
                canSpawnObstacles = false;
            } else if (menuOverlay != null && menuOverlay.isVisible()) {
                return;
            }

            // =============================================
            // ISLAND MODE
            // =============================================
            if (isIslandMode) {
                long elapsed = System.currentTimeMillis() - gameStartTime;
                double timeInSeconds = elapsed / 1000.0;
                double progress = Math.min(1.0, timeInSeconds / 120.0);
                int baseSpawnInterval = (int)(65 - (progress * 45));
                int jitter = random.nextInt(10) - 5;
                spawnInterval = Math.max(15, baseSpawnInterval + jitter);
                double scoreGainRate = (gameSpeed / 15.0) * 1.2;
                scoreAccumulator += scoreGainRate;
                gameSpeed = 15.0 + (timeInSeconds * 0.35);
                if (gameSpeed > 38.0) gameSpeed = 38.0;
                if (scoreAccumulator >= 1.0) {
                    score += (int) scoreAccumulator;
                    scoreAccumulator %= 1.0;
                    updateScoreDisplay();
                }
                if (canSpawnObstacles) {
                    obstacleSpawnTimer++;
                    if (obstacleSpawnTimer >= spawnInterval) {
                        ObstacleType type = ObstacleType.values()[random.nextInt(4)];
                        int obsY = (GROUND_LEVEL + 350) - type.height;
                        obstacles.add(new ObstacleInstance(new Rectangle(getWidth() + 50, obsY, type.width, type.height), type));
                        obstacleSpawnTimer = 0;
                    }
                }
            }
            // =============================================
            // SKY MODE
            // =============================================
            else if (isSkyMode) {
                for (ObstacleInstance current : obstacles) {
                    if (!current.scored && current.bounds.x + current.bounds.width < charX) {
                        score += 1; current.scored = true; updateScoreDisplay();
                    }
                }
                if (canSpawnObstacles) {
                    obstacleSpawnTimer++;
                    if (obstacleSpawnTimer >= spawnInterval) {
                        int gap = 280, pipeWidth = 70, minPipeHeight = 50;
                        int randomY = minPipeHeight + random.nextInt(getHeight() - gap - (minPipeHeight * 2));
                        ObstacleType pipeType = random.nextBoolean() ? ObstacleType.PIRATE_PIPE : ObstacleType.CANNON_PIPE;
                        ObstacleInstance top = new ObstacleInstance(new Rectangle(getWidth()+50, 0, pipeWidth, randomY), pipeType);
                        top.scored = true;
                        ObstacleInstance bot = new ObstacleInstance(new Rectangle(getWidth()+50, randomY+gap, pipeWidth, getHeight()-randomY-gap), pipeType);
                        obstacles.add(top); obstacles.add(bot);
                        obstacleSpawnTimer = 0;
                    }
                }
            }
            // =============================================
            // OCEAN LANE MODE
            // =============================================
            else if (isOceanMode) {
                computeOceanLanes();

                for (ObstacleInstance current : obstacles) {
                    if (!current.scored && current.bounds.x + current.bounds.width < charX) {
                        score += 1; current.scored = true; updateScoreDisplay();
                    }
                }

                long elapsed = System.currentTimeMillis() - gameStartTime;
                double timeInSeconds = elapsed / 1000.0;
                double progress = Math.min(1.0, timeInSeconds / 120.0);
                int baseSpawnInterval = (int)(70 - (progress * 48));
                int jitter = random.nextInt(8) - 4;
                spawnInterval = Math.max(18, baseSpawnInterval + jitter);
                gameSpeed = 15.0 + (timeInSeconds * 0.35);
                if (gameSpeed > 38.0) gameSpeed = 38.0;

                if (laneSwitchCooldown > 0) laneSwitchCooldown--;

                // Smooth ship Y lerp toward target lane
                float targetY = oceanLaneY[oceanTargetLane];
                oceanShipY += (targetY - oceanShipY) * 0.22f;
                if (Math.abs(oceanShipY - targetY) < 1f) {
                    oceanShipY = targetY;
                    oceanCurrentLane = oceanTargetLane;
                }

                // Danger warning: scan for obstacles approaching within 300px
                for (int l = 0; l < OCEAN_LANE_COUNT; l++) laneDangerCooldown[l] = Math.max(0, laneDangerCooldown[l]-1);
                for (ObstacleInstance obs : obstacles) {
                    if (obs.lane >= 0 && obs.bounds.x > charX && obs.bounds.x - charX < 320) {
                        laneDangerCooldown[obs.lane] = 6;
                    }
                }

                if (canSpawnObstacles) {
                    obstacleSpawnTimer++;
                    if (obstacleSpawnTimer >= spawnInterval) {
                        spawnOceanObstacle();
                        obstacleSpawnTimer = 0;
                    }
                }

                // -----------------------------------------------
                // OCEAN COLLISION — pixel-tight, any contact = game over
                // shipRenderY matches drawCharacter exactly: oceanShipY - height/2
                // -----------------------------------------------
                if (!isGameOver) {
                    int shipRenderH = 160;
                    int shipRenderW = 240;
                    // Match the draw position used in drawCharacter()
                    int shipRenderY = (int) oceanShipY - shipRenderH / 2;

                    // Tight hitbox: only trim ~12% to account for sprite transparency edges
                    int padX = (int)(shipRenderW * 0.12);
                    int padY = (int)(shipRenderH * 0.12);
                    Rectangle shipHitbox = new Rectangle(
                        charX + padX,
                        shipRenderY + padY,
                        shipRenderW - 2 * padX,
                        shipRenderH - 2 * padY
                    );

                    for (ObstacleInstance obs : obstacles) {
                        if (obs.lane < 0) continue;
                        if (shipHitbox.intersects(obs.bounds)) {
                            handleGameOver();
                            return;
                        }
                    }
                }
            }

            // Move all obstacles
            Iterator<ObstacleInstance> it = obstacles.iterator();
            while (it.hasNext()) {
                ObstacleInstance cur = it.next();
                cur.bounds.x -= (int) gameSpeed;
                if (cur.bounds.x + cur.bounds.width < 0) it.remove();
            }

            // --- CHARACTER PHYSICS (non-ocean) ---
            if (isSkyMode) {
                yVelocity += 2;
                charY += yVelocity;
                if (isSpacePressed) { yVelocity = FLAPPY_FLAP_STRENGTH; isSpacePressed = false; }
                if (charY >= getHeight() - 100) { handleGameOver(); return; }
                Rectangle charBounds = new Rectangle(charX+50, charY+100, 60, 60);
                for (ObstacleInstance obs : obstacles) {
                    if (charBounds.intersects(obs.bounds)) { handleGameOver(); return; }
                }
                currentRunFrame = (yVelocity < 0) ? 1 : 0;
            } else if (!isOceanMode) {
                // ISLAND
                if (isJumping) {
                    charY += yVelocity;
                    yVelocity += GRAVITY;
                    if (yVelocity < -20) currentJumpFrame = 0;
                    else if (yVelocity < -5) currentJumpFrame = 1;
                    else if (yVelocity < 5) currentJumpFrame = 2;
                    else if (yVelocity < 20) currentJumpFrame = 3;
                    else currentJumpFrame = 4;
                    if (charY >= GROUND_LEVEL) { charY = GROUND_LEVEL; isJumping = false; yVelocity = 0; currentJumpFrame = 0; }
                }
                if (isAutoRunning && !isJumping) currentRunFrame = (currentRunFrame + 1) % 5;
            }

            if (isOceanMode) currentRunFrame = (currentRunFrame + 1) % 5;

            // --- COLLISION: ISLAND MODE ---
            if (isIslandMode) {
                Image currentFrame = isGameOver ? gameOverCharImg : (isJumping ? jumpFrames[currentJumpFrame] : runFrames[currentRunFrame]);
                int targetHeight = 350, targetWidth = 250;
                if (currentFrame != null) {
                    int iw = currentFrame.getWidth(this), ih = currentFrame.getHeight(this);
                    if (iw > 0 && ih > 0) targetWidth = (int)(targetHeight * ((double)iw/ih));
                }
                int padX = (int)(targetWidth * 0.38), padY2 = (int)(targetHeight * 0.22);
                Rectangle charBounds = new Rectangle(charX+padX, charY+padY2, targetWidth-(2*padX), targetHeight-padY2-15);
                Area charArea = new Area(charBounds);
                for (ObstacleInstance cur : obstacles) {
                    Area oa = new Area(cur.getHitbox());
                    oa.intersect(charArea);
                    if (!oa.isEmpty()) { handleGameOver(); return; }
                }
            }
        });
        gameLoop.start();

        repaintTimer = new Timer(15, e -> repaint());
        repaintTimer.start();

        createMenuOverlay();

        JButton btnMenu = createMenuButton();
        btnMenu.setBounds(30, 70, 60, 60);
        add(btnMenu);
        btnMenu.addActionListener(e -> togglePauseMenu());

        bestScoreLabel = createScoreLabel("BEST SCORE: 0");
        bestScoreLabel.setBounds(560, 80, 360, 80);
        add(bestScoreLabel);
        currentScoreLabel = createScoreLabel("SCORE: 0");
        currentScoreLabel.setBounds(940, 80, 300, 80);
        add(currentScoreLabel);
        updateScoreDisplay();
        SwingUtilities.invokeLater(this::createStartOverlay);
        // bg2.wav is already playing from PirateOdyssey_GameStart — do NOT override it here
    }

    // ---------------------------------------------------------
    // Compute the 3 lane Y positions based on panel height.
    // ---------------------------------------------------------
    private void computeOceanLanes() {
        int h = getHeight();
        oceanLaneY[0] = (int)(h * 0.38);
        oceanLaneY[1] = (int)(h * 0.56);
        oceanLaneY[2] = (int)(h * 0.74);

        if (oceanShipY < 10) oceanShipY = oceanLaneY[1];
    }

    // ---------------------------------------------------------
    // Spawn one ocean lane obstacle.
    // ---------------------------------------------------------
    private void spawnOceanObstacle() {
        ObstacleType[] oceanTypes = {
            ObstacleType.ROCK, ObstacleType.CRATE, ObstacleType.ANCHOR,
            ObstacleType.WHIRLPOOL, ObstacleType.ICEBERG
        };
        ObstacleType type = oceanTypes[random.nextInt(oceanTypes.length)];

        int obsHeight = Math.min(type.height, 65);

        int lanesToBlock = (gameSpeed > 24 && random.nextInt(3) == 0) ? 2 : 1;
        int startLane = random.nextInt(OCEAN_LANE_COUNT - lanesToBlock + 1);

        for (int i = 0; i < lanesToBlock; i++) {
            int lane = startLane + i;
            int laneY = oceanLaneY[lane];
            int obsY = laneY - obsHeight / 2;
            ObstacleInstance obs = new ObstacleInstance(
                new Rectangle(getWidth() + 50, obsY, type.width, obsHeight),
                type, lane
            );
            obstacles.add(obs);
        }
    }

    // ---------------------------------------------------------
    private void updateScoreDisplay() {
        if (isIslandMode) {
            if (score > highIslandScore) highIslandScore = score;
            bestScoreLabel.setText("BEST SCORE: " + String.format("%05d", highIslandScore));
            currentScoreLabel.setText("SCORE: " + String.format("%05d", score));
        } else if (isOceanMode) {
            if (score > highOceanScore) highOceanScore = score;
            bestScoreLabel.setText("BEST SCORE: " + highOceanScore);
            currentScoreLabel.setText("SCORE: " + score);
        } else {
            if (score > highSkyScore) highSkyScore = score;
            bestScoreLabel.setText("BEST SCORE: " + highSkyScore);
            currentScoreLabel.setText("SCORE: " + score);
        }
    }

    private void loadSelectedHorizon(String horizonName) {
        String upper = (horizonName != null) ? horizonName.toUpperCase() : "OCEAN";
        isOceanMode  = upper.equals("OCEAN");
        isSkyMode    = upper.equals("SKY");
        isIslandMode = upper.equals("ISLAND");
        String path = "/game/" + upper + ".png";
        URL url = getClass().getResource(path);
        bgImg = (url != null) ? new ImageIcon(url).getImage()
                              : new ImageIcon(getClass().getResource("/game/gamestart.png")).getImage();
    }

    private boolean isInputEnabled = false;

    private void startGame() {
        isGameStarted = true;
        isInputEnabled = false;
        isSpacePressed = false;
        Timer inputDelay = new Timer(300, e -> isInputEnabled = true);
        inputDelay.setRepeats(false);
        inputDelay.start();
        gameStartTime = System.currentTimeMillis();
        canSpawnObstacles = true;

        if (isOceanMode) {
            computeOceanLanes();
            oceanCurrentLane = 1;
            oceanTargetLane  = 1;
            oceanShipY = oceanLaneY[1];
            laneSwitchCooldown = 0;
        }

        if (startOverlay != null) startOverlay.setVisible(false);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(
            new KeyEvent(this, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, KeyEvent.CHAR_UNDEFINED)
        );
        requestFocusInWindow();
    }

    private void handleGameOver() {
        MusicManager.getInstance().playSoundEffect("/game/gameover_sound.wav");
        isGameOver = true;
        repaint();
        MusicManager.getInstance().playSoundEffect("/game/gameover.wav");

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(parentWindow, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setUndecorated(true);
        dlg.setSize(520, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setBackground(new Color(0,0,0,0));

        JPanel content = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(tm.panelColor.getRed(), tm.panelColor.getGreen(), tm.panelColor.getBlue(), 245));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),35,35);
                g2.setColor(tm.accentColor);
                g2.setStroke(new BasicStroke(6f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,35,35);

                g2.setFont(new Font(tm.currentFont, Font.BOLD, 42));
                g2.setColor(new Color(231,76,60));
                String title = "GAME OVER";
                g2.drawString(title, (getWidth()-g2.getFontMetrics().stringWidth(title))/2, 80);

                g2.setFont(new Font(tm.currentFont, Font.PLAIN, 24));
                g2.setColor(Color.WHITE);
                String ls = "YOUR SCORE: " + score;
                g2.drawString(ls, (getWidth()-g2.getFontMetrics().stringWidth(ls))/2, 145);

                g2.setFont(new Font(tm.currentFont, Font.ITALIC, 18));
                g2.setColor(Color.LIGHT_GRAY);
                String lp = "Do you want to clear another voyage?";
                g2.drawString(lp, (getWidth()-g2.getFontMetrics().stringWidth(lp))/2, 195);
                g2.dispose();
            }
        };
        content.setLayout(null);
        dlg.setContentPane(content);

        JButton btnPlay = createStyledButton("PLAY AGAIN");
        btnPlay.setBounds(40, 245, 210, 75);
        content.add(btnPlay);
        btnPlay.addActionListener(e -> { dlg.dispose(); resetGame(); });

        JButton btnHome = createStyledButton("HOME");
        btnHome.setBounds(270, 245, 210, 75);
        content.add(btnHome);
        btnHome.addActionListener(e -> { dlg.dispose(); navigateHome(); });

        dlg.setVisible(true);
    }

    private void resetGame() {
        score = 0; scoreAccumulator = 0.0;
        charY = isSkyMode ? 300 : GROUND_LEVEL;
        isJumping = false; yVelocity = 0;
        currentJumpFrame = 0; currentRunFrame = 0;
        isSpacePressed = false; isGameOver = false;
        obstacles.clear();
        spawnInterval = 60; obstacleSpawnTimer = spawnInterval;
        gameSpeed = 15.0; canSpawnObstacles = true;
        oceanCurrentLane = 1; oceanTargetLane = 1;
        laneSwitchCooldown = 0;
        if (getHeight() > 0) { computeOceanLanes(); oceanShipY = oceanLaneY[1]; }
        updateScoreDisplay();
        if (menuOverlay != null) menuOverlay.setVisible(false);
        isGameStarted = false;
        if (startOverlay != null) startOverlay.setVisible(true);
        requestFocusInWindow();
    }

    private void createStartOverlay() {
        if (startOverlay != null) remove(startOverlay);
        startOverlay = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(tm.panelColor.getRed(), tm.panelColor.getGreen(), tm.panelColor.getBlue(), 235));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),35,35);
                g2.setColor(tm.accentColor);
                g2.setStroke(new BasicStroke(5f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,35,35);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 40));
                g2.setColor(Color.WHITE);
                String line1 = "READY, PIRATE?";
                g2.drawString(line1, (getWidth()-g2.getFontMetrics().stringWidth(line1))/2, 80);

                if (isOceanMode) {
                    g2.setFont(new Font(tm.currentFont, Font.BOLD, 18));
                    g2.setColor(new Color(255, 220, 80));
                    String hint = "A/D and left/right arrow to Switch Lanes";
                    g2.drawString(hint, (getWidth()-g2.getFontMetrics().stringWidth(hint))/2, 115);
                    g2.setFont(new Font(tm.currentFont, Font.PLAIN, 16));
                    g2.setColor(Color.LIGHT_GRAY);
                    String sub = "3 lanes to dodge obstacles coming your way";
                    g2.drawString(sub, (getWidth()-g2.getFontMetrics().stringWidth(sub))/2, 145);
                } else {
                    g2.setFont(new Font(tm.currentFont, Font.PLAIN, 20));
                    g2.setColor(Color.LIGHT_GRAY);
                    String line2 = "Select an action below to proceed:";
                    g2.drawString(line2, (getWidth()-g2.getFontMetrics().stringWidth(line2))/2, 130);
                }
                g2.dispose();
            }
        };
        startOverlay.setLayout(null);
        int pW=500, pH=320, pX=(getWidth()-pW)/2, pY=(getHeight()-pH)/2;
        startOverlay.setBounds(pX, pY, pW, pH);
        add(startOverlay);

        JButton btnPlay = createStyledButton("PLAY");
        btnPlay.setBounds(40, 205, 200, 75); startOverlay.add(btnPlay);
        btnPlay.addActionListener(e -> { MusicManager.getInstance().playSoundEffect("/game/click.wav"); startGame(); });
        btnPlay.setFocusable(false);

        JButton btnHomeAction = createStyledButton("HOME");
        btnHomeAction.setBounds(260, 205, 200, 75); startOverlay.add(btnHomeAction);
        btnHomeAction.addActionListener(e -> navigateHome());
        revalidate(); repaint();
    }

    private void togglePauseMenu() {
        if (!isGameStarted || isGameOver) return;
        MusicManager.getInstance().playSoundEffect("/game/click.wav");
        menuOverlay.setVisible(!menuOverlay.isVisible());
        if (!menuOverlay.isVisible()) requestFocusInWindow();
    }

    private void navigateHome() {
        gameLoop.stop(); repaintTimer.stop();
        // Restore menu music when going back to the home screen
        MusicManager.getInstance().playBackgroundMusic("/game/bg1.wav");
        MusicManager.getInstance().playSoundEffect("/game/click.wav");
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            frame.setContentPane(new PirateOdyssey_GameStart());
            frame.revalidate(); frame.repaint();
        }
    }

    // =========================================================
    // PAINT
    // =========================================================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (bgImg != null) g2.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);

        if (isIslandMode)      renderIsland(g2);
        else if (isSkyMode)    renderSky(g2);
        else if (isOceanMode)  renderOcean(g2);

        g2.dispose();
    }

    private void renderIsland(Graphics2D g2) {
        for (ObstacleInstance cur : obstacles) {
            if (!cur.scored && cur.bounds.x + cur.bounds.width < charX) {
                score += 1; cur.scored = true; updateScoreDisplay();
            }
            Rectangle obs = cur.bounds;
            g2.setColor(cur.type.color);
            switch (cur.type) {
                case BARREL:
                    g2.fillRoundRect(obs.x,obs.y,obs.width,obs.height,10,10);
                    g2.setColor(new Color(100,50,0));
                    g2.fillRect(obs.x,obs.y+15,obs.width,10);
                    g2.fillRect(obs.x,obs.y+obs.height-25,obs.width,10); break;
                case SPIKE:
                    int[] xp={obs.x,obs.x+(obs.width/2),obs.x+obs.width};
                    int[] yp={obs.y+obs.height,obs.y,obs.y+obs.height};
                    g2.fillPolygon(xp,yp,3); break;
                case STONE: g2.fillOval(obs.x,obs.y,obs.width,obs.height); break;
                default: g2.fillRoundRect(obs.x,obs.y,obs.width,obs.height,20,20); break;
            }
        }
        drawCharacter(g2);
        drawHUD(g2);
    }

    private void renderSky(Graphics2D g2) {
        for (ObstacleInstance cur : obstacles) {
            drawPipes(g2, cur, cur.bounds);
        }
        drawCharacter(g2);
        drawHUD(g2);
    }

    private void renderOcean(Graphics2D g2) {
        computeOceanLanes();

        // Draw lane guide lines
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8,12}, 0));
        for (int l = 0; l < OCEAN_LANE_COUNT; l++) {
            int lY = oceanLaneY[l];
            // Danger flash
            if (laneDangerCooldown[l] > 0) {
                float alpha = (laneDangerCooldown[l] / 6f) * 0.35f;
                g2.setColor(new Color(1f, 0.2f, 0.1f, alpha));
                g2.fillRect(0, lY - 45, getWidth(), 90);
            }
            Color lc = (l == oceanTargetLane)
                ? new Color(255, 220, 80, 90)
                : new Color(255, 255, 255, 40);
            g2.setColor(lc);
            g2.drawLine(0, lY, getWidth(), lY);
        }
        g2.setStroke(new BasicStroke(1f));

        // Lane indicator dots on left
        for (int l = 0; l < OCEAN_LANE_COUNT; l++) {
            int lY = oceanLaneY[l];
            boolean active = (l == oceanTargetLane);
            g2.setColor(active ? new Color(255,220,80,200) : new Color(255,255,255,70));
            g2.fillOval(charX - 30, lY - 8, 16, 16);
        }

        // Obstacles
        for (ObstacleInstance cur : obstacles) {
            Rectangle obs = cur.bounds;
            g2.setColor(cur.type.color);
            switch (cur.type) {
                case ROCK:
                    g2.fillOval(obs.x, obs.y, obs.width, obs.height);
                    g2.setColor(cur.type.color.darker());
                    g2.fillOval(obs.x+8, obs.y+8, obs.width/2, obs.height/2);
                    if (obs.x - charX < 260 && obs.x > charX) {
                        g2.setColor(new Color(255,80,30, 60));
                        g2.fillOval(obs.x-8, obs.y-8, obs.width+16, obs.height+16);
                    }
                    break;
                case CRATE:
                    g2.fillRoundRect(obs.x,obs.y,obs.width,obs.height,8,8);
                    g2.setColor(new Color(120,70,20));
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(obs.x+5,obs.y+5,obs.x+obs.width-5,obs.y+obs.height-5);
                    g2.drawLine(obs.x+obs.width-5,obs.y+5,obs.x+5,obs.y+obs.height-5);
                    g2.drawRect(obs.x+2,obs.y+2,obs.width-4,obs.height-4);
                    g2.setStroke(new BasicStroke(1f)); break;
                case ANCHOR:
                    g2.setColor(new Color(70,70,80));
                    g2.fillRoundRect(obs.x+obs.width/2-7,obs.y,14,obs.height,6,6);
                    g2.fillRoundRect(obs.x,obs.y+20,obs.width,14,6,6);
                    g2.setColor(new Color(50,50,60));
                    g2.fillOval(obs.x+obs.width/2-12,obs.y-5,24,24);
                    g2.setColor(cur.type.color.brighter());
                    g2.fillOval(obs.x+obs.width/2-7,obs.y,14,14); break;
                case WHIRLPOOL:
                    long t = System.currentTimeMillis();
                    for (int ring = 3; ring >= 0; ring--) {
                        float phase = ((t / 120f) + ring * 0.5f) % 6.28f;
                        int offset = (int)(Math.sin(phase) * 5);
                        int alpha = 180 - ring * 35;
                        g2.setColor(new Color(30, 80+ring*20, 200, Math.max(0,alpha)));
                        int pad = ring * 10 + offset;
                        g2.fillOval(obs.x+pad/2, obs.y+pad/4, obs.width-pad, obs.height-pad/2);
                    }
                    g2.setColor(new Color(255,255,255,100));
                    g2.drawOval(obs.x+2,obs.y+2,obs.width-4,obs.height-4); break;
                case ICEBERG:
                    int[] ix = {obs.x+obs.width/2, obs.x+obs.width-5, obs.x+5};
                    int[] iy = {obs.y, obs.y+obs.height, obs.y+obs.height};
                    g2.setColor(new Color(200,235,255));
                    g2.fillPolygon(ix,iy,3);
                    g2.setColor(new Color(150,200,240));
                    int[] ix2 = {obs.x+obs.width/2, obs.x+obs.width/2+20, obs.x+obs.width/2-20};
                    int[] iy2 = {obs.y+10, obs.y+obs.height-10, obs.y+obs.height-10};
                    g2.fillPolygon(ix2,iy2,3);
                    g2.setColor(new Color(100,160,220));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawPolygon(ix,iy,3);
                    g2.setStroke(new BasicStroke(1f)); break;
                default:
                    g2.fillRoundRect(obs.x,obs.y,obs.width,obs.height,12,12); break;
            }
        }

        drawCharacter(g2);

        // Lane switch arrow hint
        if (laneSwitchCooldown > 0) {
            g2.setColor(new Color(255,220,80,(int)(laneSwitchCooldown * 18)));
            g2.setFont(new Font(tm.currentFont, Font.BOLD, 28));
            String arrow = (oceanTargetLane > oceanCurrentLane) ? "▼" : "▲";
            g2.drawString(arrow, charX + 10, (int)oceanShipY - 10);
        }

        drawHUD(g2);

        // HUD lane indicator bar
        if (isGameStarted) {
            int barX = 200, barY = 55, cellW = 44, cellH = 44, gap = 10;
            for (int l = 0; l < OCEAN_LANE_COUNT; l++) {
                int cx = barX + l*(cellW+gap);
                if (l == oceanTargetLane) {
                    g2.setColor(new Color(255,220,80,220));
                    g2.fillRoundRect(cx, barY, cellW, cellH, 10, 10);
                    g2.setColor(new Color(200,150,0));
                } else {
                    g2.setColor(new Color(255,255,255,60));
                    g2.fillRoundRect(cx, barY, cellW, cellH, 10, 10);
                    g2.setColor(new Color(255,255,255,120));
                }
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(cx, barY, cellW, cellH, 10, 10);
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 18));
                g2.setColor(l == oceanTargetLane ? Color.BLACK : new Color(255,255,255,160));
                String lbl = String.valueOf(l+1);
                g2.drawString(lbl, cx + (cellW - g2.getFontMetrics().stringWidth(lbl))/2, barY + cellH/2 + 7);
            }
            g2.setFont(new Font(tm.currentFont, Font.PLAIN, 13));
            g2.setColor(new Color(255,255,255,130));
            g2.drawString("◄ A/← ", barX - 58, barY + cellH/2 + 7);
            g2.drawString("D/► ►", barX + OCEAN_LANE_COUNT*(cellW+gap) + 4, barY + cellH/2 + 7);
        }
    }

    // ---------------------------------------------------------
    private void drawCharacter(Graphics2D g2) {
        Image frameToDraw;

        if (isOceanMode) {
            frameToDraw = runFrames[currentRunFrame];
        } else if (isGameOver) {
            frameToDraw = (!isSkyMode && gameOverCharImg != null) ? gameOverCharImg : runFrames[0];
        } else if (isJumping && !isSkyMode) {
            frameToDraw = jumpFrames[currentJumpFrame];
        } else {
            frameToDraw = runFrames[currentRunFrame];
        }

        if (frameToDraw == null) return;

        int targetHeight, targetWidth, drawY = charY, drawX = charX;

        if (isSkyMode) {
            targetWidth = 140; targetHeight = 140;
            drawY = charY + 100; drawX = charX + 30;
        } else if (isOceanMode) {
            targetHeight = 160; targetWidth = 240;
            drawY = (int)oceanShipY - targetHeight / 2;
        } else {
            targetHeight = 350; targetWidth = 250;
        }

        int iw = frameToDraw.getWidth(this), ih = frameToDraw.getHeight(this);
        if (iw > 0 && ih > 0) targetWidth = (int)(targetHeight * ((double)iw/ih));

        g2.drawImage(frameToDraw, drawX, drawY, targetWidth, targetHeight, this);
    }

    private void drawHUD(Graphics2D g2) {
        
    }

    private void loadJumpAnimation() {
        String folder = "character_luffy", prefix = "luffy_jump";
        if (Characters.selectedName != null) {
            String lower = Characters.selectedName.toLowerCase();
            folder = "character_" + lower; prefix = lower + "_jump";
        }
        for (int i = 0; i < 5; i++) {
            URL url = getClass().getResource("/game/" + folder + "/jumping/" + prefix + "(" + i + ").png");
            if (url != null) jumpFrames[i] = new ImageIcon(url).getImage();
        }
    }

    private void loadRunAnimation() {
        String folder = "character_luffy", prefix = "luffy_running";
        if (Characters.selectedName != null) {
            String lower = Characters.selectedName.toLowerCase();
            folder = "character_" + lower; prefix = lower + "_running";
        }
        String charBase = prefix.split("_")[0];

        if (isOceanMode) {
            String shipPath = "/game/" + folder + "/ship/" + charBase + "_ship.png";
            URL shipUrl = getClass().getResource(shipPath);
            if (shipUrl != null) {
                Image img = new ImageIcon(shipUrl).getImage();
                for (int i = 0; i < 5; i++) runFrames[i] = img;
            }
            for (int i = 0; i < 5; i++) {
                URL u = getClass().getResource("/game/" + folder + "/ship/" + charBase + "_ship(" + i + ").png");
                if (u != null) runFrames[i] = new ImageIcon(u).getImage();
            }
        } else if (isSkyMode) {
            for (int i = 0; i < 5; i++) {
                URL u = getClass().getResource("/game/" + folder + "/balloon/" + charBase + "_balloon(" + i + ").png");
                if (u != null) { runFrames[i] = new ImageIcon(u).getImage(); continue; }
                URL fb = getClass().getResource("/game/" + folder + "/balloon/" + charBase + "_balloon.png");
                if (fb != null) runFrames[i] = new ImageIcon(fb).getImage();
            }
        } else {
            for (int i = 0; i < 5; i++) {
                URL u = getClass().getResource("/game/" + folder + "/running/" + prefix + "(" + i + ").png");
                if (u != null) runFrames[i] = new ImageIcon(u).getImage();
            }
        }
    }

    private void loadGameOverImage() {
        String folder = "character_luffy";
        if (Characters.selectedName != null) folder = "character_" + Characters.selectedName.toLowerCase();
        URL url = getClass().getResource("/game/" + folder + "/gameover.png");
        if (url != null) { gameOverCharImg = new ImageIcon(url).getImage(); return; }
        URL fb = getClass().getResource("/game/character_luffy/gameover.png");
        if (fb != null) gameOverCharImg = new ImageIcon(fb).getImage();
    }

    private JLabel createScoreLabel(String defaultText) {
        JLabel label = new JLabel(defaultText, SwingConstants.RIGHT) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Font font = getFont(); String text = getText();
                int tw = g2.getFontMetrics(font).stringWidth(text);
                int x = getWidth()-tw-10, y = g2.getFontMetrics(font).getAscent();
                g2.setFont(font); g2.setColor(Color.BLACK);
                for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) if(i!=0||j!=0) g2.drawString(text,x+i,y+j);
                g2.setColor(Color.WHITE); g2.drawString(text,x,y); g2.dispose();
            }
        };
        label.setFont(new Font(tm.currentFont, Font.BOLD, 36));
        return label;
    }

    private void createMenuOverlay() {
        menuOverlay = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(tm.panelColor);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),30,30);
                g2.setColor(tm.accentColor); g2.setStroke(new BasicStroke(5f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,30,30);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 40));
                g2.setColor(Color.WHITE);
                String t="PAUSED"; g2.drawString(t,(getWidth()-g2.getFontMetrics().stringWidth(t))/2,60);
                g2.dispose();
            }
        };
        menuOverlay.setLayout(null);
        menuOverlay.setBounds(440,200,400,450);
        menuOverlay.setVisible(false);
        add(menuOverlay);

        JButton btnResume = createStyledButton("RESUME");
        btnResume.setBounds(80,100,240,70); menuOverlay.add(btnResume);
        btnResume.addActionListener(e -> togglePauseMenu());

        JButton btnRestart = createStyledButton("RESTART");
        btnRestart.setBounds(80,190,240,70); menuOverlay.add(btnRestart);
        btnRestart.addActionListener(e -> { MusicManager.getInstance().playSoundEffect("/game/click.wav"); resetGame(); });

        JButton btnHome = createStyledButton("HOME");
        btnHome.setBounds(80,280,240,70); menuOverlay.add(btnHome);
        btnHome.addActionListener(e -> navigateHome());
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight(),aw=(int)(h*0.4);
                Polygon s=new Polygon();
                s.addPoint(aw,0); s.addPoint(w-aw,0); s.addPoint(w,h/2);
                s.addPoint(w-aw,h); s.addPoint(aw,h); s.addPoint(0,h/2);
                Color top = getModel().isRollover() ? tm.primaryColor.brighter() : tm.primaryColor;
                g2.setPaint(new GradientPaint(0,0,top,0,h,tm.secondaryColor));
                g2.fill(s); g2.setColor(tm.accentColor); g2.draw(s);
                g2.setFont(getFont()); g2.setColor(Color.WHITE);
                g2.drawString(getText(),(w-g2.getFontMetrics().stringWidth(getText()))/2,(h/2)+(g2.getFontMetrics().getAscent()/2)-4);
                g2.dispose();
            }
        };
        btn.setFont(new Font(tm.currentFont, Font.BOLD, 22));
        btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        return btn;
    }

    private JButton createMenuButton() {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(tm.primaryColor); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(tm.accentColor); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(4f));
                g2.drawLine(15,18,45,18); g2.drawLine(15,30,45,30); g2.drawLine(15,42,45,42);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        return btn;
    }

    private void drawPipes(Graphics2D g2, ObstacleInstance cur, Rectangle obs) {
        if (cur.type == ObstacleType.PIRATE_PIPE) {
            g2.setColor(new Color(139,69,19));
            g2.fillRoundRect(obs.x,obs.y,obs.width,obs.height,10,10);
            g2.setColor(new Color(60,60,60));
            g2.fillRect(obs.x,obs.y+15,obs.width,10);
            g2.fillRect(obs.x,obs.y+obs.height-25,obs.width,10);
        } else if (cur.type == ObstacleType.CANNON_PIPE) {
            g2.setColor(new Color(80,80,80));
            g2.fillRect(obs.x,obs.y,obs.width,obs.height);
            g2.setColor(new Color(120,120,120));
            g2.fillRect(obs.x,obs.y,8,obs.height);
            g2.setColor(cur.type.color.darker());
            g2.fillRect(obs.x-5,obs.y+(cur.bounds.y==0?obs.height-20:0),obs.width+10,20);
        }
    }
}