package game;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;

public class PirateOdyssey_GameStart extends JPanel {

    private static final long serialVersionUID = 1L;
    private Image bgImg, charImg, horizonImg;
    private JButton btnPlay, btnSettings, btnExit, btnCharacter, btnHorizonAction;

    private ThemeManager tm = ThemeManager.getInstance();

    public PirateOdyssey_GameStart() {
        setLayout(null);

        if (Characters.selectedCharacter == null) {
            Characters.selectedCharacter = "/game/character_luffy/Standing_luffy.png";
            Characters.selectedName = "LUFFY";
            Characters.selectedPower = "Gomu Gomu No Mi";
        }
        
        if (Horizon.selectedHorizon == null || Horizon.selectedHorizon.equals("NONE")) {
            Horizon.selectedHorizon = "ISLAND";
        }

        btnPlay = styleMenuButton("START ADVENTURE");
        btnSettings = styleMenuButton("SETTINGS");
        btnExit = styleMenuButton("EXIT GAME");
        btnCharacter = createSideActionButton("CHOOSE PIRATE");
        btnHorizonAction = createSideActionButton("CHANGE HORIZON");

        add(btnPlay);
        add(btnSettings);
        add(btnExit);
        add(btnCharacter);
        add(btnHorizonAction);

        // --- UPDATED ACTION LISTENER ---
        btnPlay.addActionListener(e -> {
            MusicManager.getInstance().playBackgroundMusic("/game/bg2.wav");
            navigateTo(new Game());
        });

        btnSettings.addActionListener(e -> navigateTo(new Settings()));
        btnExit.addActionListener(e -> System.exit(0));
        btnCharacter.addActionListener(e -> navigateTo(new Characters()));
        btnHorizonAction.addActionListener(e -> navigateTo(new Horizon()));

        loadBackground("gamestart.png");
        loadCharacter(Characters.selectedCharacter);
        loadHorizonImage(Horizon.selectedHorizon);

        SwingUtilities.invokeLater(this::updateMenuLayout);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) { updateMenuLayout(); }
        });

        // Ensure menu music plays when the menu starts
        MusicManager.getInstance().playBackgroundMusic("/game/bg1.wav");
    }

    private void updateMenuLayout() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        int btnW = 640, btnH = 110, gap = 20;
        int centerX = (w / 2) - (btnW / 2);
        int totalMenuH = (btnH * 3) + (gap * 2);
        int startY = (h / 3) - (totalMenuH / 3);
        btnPlay.setBounds(centerX, startY, btnW, btnH);
        btnSettings.setBounds(centerX, startY + (btnH + gap), btnW, btnH);
        btnExit.setBounds(centerX, startY + 2 * (btnH + gap), btnW, btnH);
        int boxY = h / 6;
        int boxH = 550;
        btnCharacter.setBounds(110, boxY + boxH + 20, 380, 80);
        int rightBoxX = w - 540;
        btnHorizonAction.setBounds(rightBoxX + 50, boxY + boxH + 20, 380, 80);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (bgImg != null) g2.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);
        int boxW = 400, boxH = 550, leftX = 100, rightX = getWidth() - 500, boxY = getHeight() / 6;
        drawSideBox(g2, "MY PIRATE", leftX, boxY, boxW, boxH);
        if (charImg != null) {
            g2.drawImage(charImg, leftX + 40, boxY + 40, boxW - 80, boxH - 150, this);
            g2.setFont(new Font(tm.currentFont, Font.BOLD, 30));
            g2.setColor(Color.WHITE);
            g2.drawString(Characters.selectedName, leftX + (boxW - g2.getFontMetrics().stringWidth(Characters.selectedName))/2, boxY + boxH - 60);
            g2.setFont(new Font(tm.currentFont, Font.BOLD, 18));
            g2.setColor(tm.accentColor);
            g2.drawString(Characters.selectedPower, leftX + (boxW - g2.getFontMetrics().stringWidth(Characters.selectedPower))/2, boxY + boxH - 30);
        }
        drawSideBox(g2, "CURRENT HORIZON", rightX, boxY, boxW, boxH);
        if (horizonImg != null) g2.drawImage(horizonImg, rightX + 25, boxY + 100, 350, 230, this);
        g2.setFont(new Font(tm.currentFont, Font.BOLD, 45));
        g2.setColor(Color.WHITE);
        String hName = Horizon.selectedHorizon;
        g2.drawString(hName, rightX + (boxW - g2.getFontMetrics().stringWidth(hName))/2, boxY + boxH - 100);
        g2.dispose();
    }

    private void drawSideBox(Graphics2D g2, String title, int x, int y, int w, int h) {
        g2.setColor(tm.panelColor); 
        g2.fillRoundRect(x, y, w, h, 30, 30);
        g2.setColor(tm.accentColor); 
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(x, y, w, h, 30, 30);
        int headH = 55;
        g2.setColor(tm.secondaryColor.darker()); 
        g2.fillRoundRect(x + 7, y - 70, w - 10, headH, 15, 15);
        g2.setColor(tm.accentColor);
        g2.drawRoundRect(x + 7, y - 70, w - 10, headH, 15, 15);
        g2.setFont(new Font(tm.currentFont, Font.BOLD, 24));
        g2.setColor(Color.WHITE);
        g2.drawString(title, x + (w - g2.getFontMetrics().stringWidth(title))/2, y + -33);
    }

    private void loadHorizonImage(String name) { URL url = getClass().getResource("/game/" + name.toUpperCase() + ".png"); if (url != null) horizonImg = new ImageIcon(url).getImage(); }
    private void loadCharacter(String file) { URL url = getClass().getResource(file); if (url != null) charImg = new ImageIcon(url).getImage(); }
    private void loadBackground(String file) { URL url = getClass().getResource("/game/" + file); if (url != null) bgImg = new ImageIcon(url).getImage(); }

    private JButton styleMenuButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), arrowW = (int)(h * 0.4);
                Polygon shape = new Polygon();
                shape.addPoint(arrowW, 0); shape.addPoint(w - arrowW, 0);
                shape.addPoint(w, h / 2); shape.addPoint(w - arrowW, h);
                shape.addPoint(arrowW, h); shape.addPoint(0, h / 2);
                Color top = getModel().isRollover() ? tm.primaryColor.brighter() : tm.primaryColor;
                Color bottom = getModel().isRollover() ? tm.secondaryColor.brighter() : tm.secondaryColor;
                g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
                g2.fill(shape);
                g2.setColor(tm.accentColor); g2.setStroke(new BasicStroke(3f)); g2.draw(shape);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 36)); g2.setColor(Color.WHITE);
                g2.drawString(getText(), (w-g2.getFontMetrics().stringWidth(getText()))/2, (h/2)+(g2.getFontMetrics().getAscent()/2)-4);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        return btn;
    }

    private JButton createSideActionButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                Polygon plate = new Polygon();
                int arc = 20;
                plate.addPoint(arc, 0); plate.addPoint(w - arc, 0);
                plate.addPoint(w, h / 2); plate.addPoint(w - arc, h);
                plate.addPoint(arc, h); plate.addPoint(0, h / 2);
                g2.setPaint(new GradientPaint(0, 0, new Color(30, 30, 30), 0, h, Color.BLACK));
                g2.fill(plate);
                g2.setColor(getModel().isRollover() ? tm.accentColor : tm.accentColor.darker());
                g2.draw(plate);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 20)); g2.setColor(getModel().isRollover() ? Color.WHITE : tm.accentColor);
                g2.drawString(getText(), (w - g2.getFontMetrics().stringWidth(getText())) / 2, (h / 2) + (g2.getFontMetrics().getAscent() / 2) - 4);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        return btn;
    }

    private void navigateTo(JPanel panel) {
        MusicManager.getInstance().playSoundEffect("/game/click.wav");
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) { frame.setContentPane(panel); frame.revalidate(); frame.repaint(); }
    }
}