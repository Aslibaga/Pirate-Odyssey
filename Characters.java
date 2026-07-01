package game;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.net.URL;

public class Characters extends JPanel {

    private static final long serialVersionUID = 1L;
    private Image bgImg;
    public static String selectedCharacter = null, selectedName = "NONE", selectedPower = "NONE";
	public static long currentBounty;
    private ThemeManager tm = ThemeManager.getInstance();

    public Characters() {
        setLayout(null);
        setOpaque(false); 
        loadBackground("/game/gamestart.png");

        // --- TITLE ---
        JLabel title = createStyledTitle("CHOOSE PIRATE");
        title.setBounds(100, 50, 800, 100); 
        title.setFont(new Font(tm.currentFont, Font.BOLD, 60));
        add(title);

        // --- SELECT BUTTON ---
        JButton btnConfirm = createStyledButton("SELECT PIRATE");
        btnConfirm.setBounds(100, 850, 380, 90);
        add(btnConfirm);

        // --- BACK BUTTON ---
        JButton btnBack = createStyledButton("BACK");
        btnBack.setBounds(50, 70, 180, 60);
        add(btnBack);

        // --- SCROLLABLE CONTENT ---
        JPanel scrollContent = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                for (int i = 0; i < 10; i++) {
                    drawCharacterBox(g2, 50 + (i * 400), 20, 320, 530);
                }
                g2.dispose();
            }
        };
        scrollContent.setOpaque(false);
        scrollContent.setPreferredSize(new Dimension(3970, 600));

        // Character setups
        setupCharacter(scrollContent, "LUFFY", "Gomu Gomu No Mi", "/game/character_luffy/Standing_luffy.png", 60, "/game/luffy_sound.wav");
        setupCharacter(scrollContent, "ZORO", "Three Sword Style", "/game/character_zoro/standing_zoro.png", 460, "/game/zoro_sound.wav");
        setupCharacter(scrollContent, "NAMI", "Weatheria", "/game/character_nami/nami_standing.png", 860, "/game/nami_sound.wav");
        setupCharacter(scrollContent, "SANJI", "Black Leg Style", "/game/character_sanji/sanji_standing.png", 1260, "/game/sanji_sound.wav");
        setupCharacter(scrollContent, "USSOP", "Skilled Sniper", "/game/character_ussop/ussop_standing.png", 1660, "/game/ussop_sound.wav");
        setupCharacter(scrollContent, "ROBIN", "Sprout Duplicate Body", "/game/character_robin/robin_standing.png", 2060, "/game/robin_sound.wav");
        setupCharacter(scrollContent, "CHOPPER", "Kung Fu Point", "/game/character_chopper/chopper_standing.png", 2460, "/game/chopper_sound.wav");
        setupCharacter(scrollContent, "FRANKY", "Missile Launchers", "/game/character_franky/franky_standing.png", 2860, "/game/franky_sound.wav");
        setupCharacter(scrollContent, "BROOK", "Requiem La Vande Roll", "/game/character_brook/brook_standing.png", 3260, "/game/brook_sound.wav");
        setupCharacter(scrollContent, "JINBE", "Fish-Man Karate", "/game/character_jinbe/jinbe_standing.png", 3660, "/game/jinbe_sound.wav");
        
        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBounds(0, 200, 1920, 600);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        
        scrollPane.getHorizontalScrollBar().setUnitIncrement(25);
        customizeScrollBar(scrollPane.getHorizontalScrollBar());
        add(scrollPane);

        // --- LISTENERS ---
        btnConfirm.addActionListener(e -> { 
            if (selectedCharacter == null) {
                showStyledMessage("Please choose a pirate first!", "NO SELECTION");
            } else {
                // CHANGE THIS:
                MusicManager.getInstance().stopAllSoundEffects(); 
                MusicManager.getInstance().playSoundEffect("/game/click.wav"); 
                navigateToMainMenu(); 
            }
        });

        // Inside btnBack listener
        btnBack.addActionListener(e -> { 
            // CHANGE THIS:
            MusicManager.getInstance().stopAllSoundEffects(); 
            MusicManager.getInstance().playSoundEffect("/game/click.wav"); 
            navigateToMainMenu(); 
        });

        MusicManager.getInstance().playBackgroundMusic("/game/bg1.wav");
    }

    /**
     * HORIZON STYLE MESSAGE DIALOG
     * Blocks the screen until 'OK' is clicked.
     */
    private void showStyledMessage(String text, String title) {
        JLabel msgLabel = new JLabel(text);
        msgLabel.setFont(new Font(tm.currentFont, Font.BOLD, 20));
        msgLabel.setForeground(tm.accentColor);
        
        // Match Horizon.java UI Manager settings
        UIManager.put("OptionPane.background", tm.panelColor);
        UIManager.put("Panel.background", tm.panelColor);
        UIManager.put("Button.background", tm.primaryColor);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font(tm.currentFont, Font.BOLD, 14));

        JOptionPane.showMessageDialog(this, msgLabel, title, JOptionPane.PLAIN_MESSAGE);
    }

    private void setupCharacter(JPanel panel, String name, String power, String imgPath, int xOffset, String soundPath) {
        JLabel nameLabel = createInfoLabel(name, 35, Color.WHITE);
        nameLabel.setBounds(xOffset + 10, 40, 300, 50);
        panel.add(nameLabel);
        
        JButton btn = createCharacterSelectButton(imgPath);
        btn.setBounds(xOffset + 10, 60, 300, 400);
        btn.addActionListener(e -> {
            MusicManager.getInstance().playSoundEffect(soundPath);
            selectedCharacter = imgPath; 
            selectedName = name; 
            selectedPower = power;
            showStyledMessage(name.toUpperCase() + " IS READY FOR ADVENTURE!", "PIRATE SELECTED");
        });
        panel.add(btn);
        
        JLabel powerLabel = createInfoLabel(power, 24, tm.accentColor);
        powerLabel.setBounds(xOffset + 10, 470, 300, 40);
        panel.add(powerLabel);
    }

    private void navigateToMainMenu() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) { 
            frame.setContentPane(new PirateOdyssey_GameStart()); 
            frame.revalidate(); 
            frame.repaint(); 
        }
    }

    @Override protected void paintComponent(Graphics g) { 
        super.paintComponent(g); 
        if (bgImg != null) g.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this); 
        g.setColor(tm.secondaryColor.darker()); g.fillRect(0, 30, getWidth(), 140);
        g.setColor(tm.accentColor); g.drawLine(0, 30, getWidth(), 30); g.drawLine(0, 170, getWidth(), 170);
    }

    private void drawCharacterBox(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(tm.panelColor); g2.fillRoundRect(x, y, w, h, 30, 30);
        g2.setColor(tm.accentColor); g2.setStroke(new BasicStroke(3.5f)); g2.drawRoundRect(x, y, w, h, 30, 30);
    }

    private JLabel createInfoLabel(String text, int fontSize, Color textColor) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font(tm.currentFont, Font.BOLD, fontSize));
        label.setForeground(textColor);
        return label;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), arrowW = (int)(h * 0.4);
                Polygon shape = new Polygon();
                shape.addPoint(arrowW, 0); shape.addPoint(w - arrowW, 0);
                shape.addPoint(w, h / 2); shape.addPoint(w - arrowW, h);
                shape.addPoint(arrowW, h); shape.addPoint(0, h / 2);
                g2.setPaint(new GradientPaint(0, 0, tm.primaryColor, 0, h, tm.secondaryColor));
                g2.fill(shape); g2.setColor(tm.accentColor); g2.setStroke(new BasicStroke(3f)); g2.draw(shape);
                g2.setFont(getFont()); g2.setColor(Color.WHITE);
                g2.drawString(getText(), (w-g2.getFontMetrics().stringWidth(getText()))/2, (h/2)+(g2.getFontMetrics().getAscent()/2)-4);
                g2.dispose();
            }
        };
        btn.setFont(new Font(tm.currentFont, Font.BOLD, 22));
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        return btn;
    }

    private JLabel createStyledTitle(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void loadBackground(String file) { URL url = getClass().getResource(file); if (url != null) bgImg = new ImageIcon(url).getImage(); }
    
    private JButton createCharacterSelectButton(String imgPath) {
        URL url = getClass().getResource(imgPath);
        ImageIcon icon = (url != null) ? new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(250, 350, Image.SCALE_SMOOTH)) : null;
        JButton btn = new JButton(icon); 
        btn.setContentAreaFilled(false); 
        btn.setBorderPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void customizeScrollBar(JScrollBar bar) {
        bar.setUI(new BasicScrollBarUI() { 
            @Override protected void configureScrollBarColors() { 
                this.thumbColor = tm.accentColor; 
                this.trackColor = new Color(0, 0, 0, 50); 
            } 
        });
    }
}