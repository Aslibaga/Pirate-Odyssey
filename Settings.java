package game;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;

public class Settings extends JPanel {
    private static final long serialVersionUID = 1L;
    private Image bgImg;
    private float musicVol = 0.7f;
    private float sfxVol = 0.8f;
    private ThemeManager tm = ThemeManager.getInstance();
    private MusicManager mm = MusicManager.getInstance();

    public Settings() {
        setLayout(null);
        loadBackground("/game/gamestart.png");

        // --- TITLE ---
        JLabel title = new JLabel("SETTINGS", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 60));
                String text = getText();
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = fm.getAscent();
                
                g2.setColor(Color.BLACK);
                for (int i = -3; i <= 3; i++) {
                    for (int j = -3; j <= 3; j++) {
                        if (i != 0 || j != 0) g2.drawString(text, x + i, y + j);
                    }
                }
                g2.setColor(Color.WHITE);
                g2.drawString(text, x, y);
                g2.dispose();
            }
        };
        title.setBounds(0, 60, 1920, 100); 
        add(title);

        int boxW = 850, boxH = 500;
        int boxX = (1920 - boxW) / 2;
        int boxY = 250;

        // --- VOLUME CONTROLS ---
        addSettingLabel("MUSIC VOLUME", boxX + 60, boxY + 60);
        JSlider musicSlider = createCustomSlider(0, 100, (int)(musicVol * 100));
        musicSlider.setBounds(boxX + 400, boxY + 65, 380, 30);
        musicSlider.addChangeListener(e -> {
            musicVol = musicSlider.getValue() / 100f;
            mm.setBackgroundVolume(musicVol);
        });
        add(musicSlider);

        addSettingLabel("SFX VOLUME", boxX + 60, boxY + 130);
        JSlider sfxSlider = createCustomSlider(0, 100, (int)(sfxVol * 100));
        sfxSlider.setBounds(boxX + 400, boxY + 135, 380, 30);
        sfxSlider.addChangeListener(e -> sfxVol = sfxSlider.getValue() / 100f);
        add(sfxSlider);

        // --- THEME SELECTION ---
        addSettingLabel("COLOR PALLETE", boxX + 60, boxY + 200);
        int themeStartX = boxX + 400, themeY = boxY + 205, gap = 65;

        add(createThemeBtn(new Color(0, 102, 255), themeStartX, themeY, () -> 
            updateDesign(new Color(0, 102, 255), new Color(0, 51, 204), new Color(0, 255, 255), new Color(0, 10, 40, 180))));
        add(createThemeBtn(new Color(200, 0, 0), themeStartX + gap, themeY, () -> 
            updateDesign(new Color(220, 20, 60), new Color(139, 0, 0), new Color(255, 215, 0), new Color(50, 0, 0, 190))));
        add(createThemeBtn(new Color(147, 112, 219), themeStartX + gap * 2, themeY, () -> 
            updateDesign(new Color(147, 112, 219), new Color(75, 0, 130), new Color(230, 190, 255), new Color(40, 0, 60, 190))));
        add(createThemeBtn(new Color(255, 215, 0), themeStartX + gap * 3, themeY, () -> 
            updateDesign(new Color(255, 215, 0), new Color(184, 134, 11), new Color(255, 255, 200), new Color(60, 50, 0, 190))));
        add(createThemeBtn(new Color(50, 205, 50), themeStartX + gap * 4, themeY, () -> 
            updateDesign(new Color(50, 205, 50), new Color(0, 100, 0), new Color(200, 255, 200), new Color(0, 40, 0, 190))));
        add(createThemeBtn(new Color(255, 105, 180), themeStartX + gap * 5, themeY, () -> 
            updateDesign(new Color(255, 105, 180), new Color(199, 21, 133), new Color(255, 200, 230), new Color(60, 0, 30, 190))));

        // --- FONT SELECTION ---
        addSettingLabel("FONT STYLE", boxX + 60, boxY + 290);
        String[] fonts = {
        		"SimSun-ExtG", "Cinzel", "Old English Text MT", "Blackadder ITC", 
        		"Georgia", "Castellar", "Impact", "Consolas", "Papyrus", "Verdana",
        	    "Castellar", "Engravers MT", "Impact", 
        	    "Copperplate Gothic Bold", "Felix Titling", 
        	    "Perpetua Titling MT"
        	};
        JComboBox<String> fontBox = new JComboBox<>(fonts);
        fontBox.setBounds(boxX + 400, boxY + 290, 380, 45);
        fontBox.setSelectedItem(tm.currentFont);
        fontBox.addActionListener(e -> {
            tm.setFont((String) fontBox.getSelectedItem());
            mm.playSoundEffect("/game/click.wav");
            repaint();
        });
        add(fontBox);

        // --- BACK BUTTON ---
        JButton btnBack = createStyledButton("BACK");
        btnBack.setBounds(50, 70, 180, 60);
        btnBack.addActionListener(e -> {
            mm.playSoundEffect("/game/click.wav");
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            frame.setContentPane(new PirateOdyssey_GameStart());
            frame.revalidate();
        });
        add(btnBack);

        // Ensure music is playing (Manager handles the overlap check)
        mm.playBackgroundMusic("/game/bg1.wav");
    }

    private void updateDesign(Color prim, Color sec, Color accent, Color panel) {
        tm.updateTheme(prim, sec, accent, panel);
        mm.playSoundEffect("/game/click.wav");
        repaint();
    }

    private void addSettingLabel(String text, int x, int y) {
        JLabel label = new JLabel(text) {
            @Override
            public void paintComponent(Graphics g) {
                setFont(new Font(tm.currentFont, Font.BOLD, 28));
                super.paintComponent(g);
            }
        };
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, 320, 40);
        add(label);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        if (bgImg != null) g2.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);
        
        int boxW = 850, boxH = 480;
        int boxX = (getWidth() - boxW) / 2;
        int boxY = 250;

        g2.setColor(tm.panelColor); 
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 30, 30);
        g2.setColor(tm.accentColor);
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 30, 30);
        
        g2.setColor(tm.secondaryColor.darker()); 
        g2.fillRect(0, 30, getWidth(), 140);
        g2.setColor(tm.accentColor);
        g2.drawLine(0, 30, getWidth(), 30);
        g2.drawLine(0, 170, getWidth(), 170);
        g2.dispose();
    }

    private JSlider createCustomSlider(int min, int max, int val) {
        JSlider slider = new JSlider(min, max, val);
        slider.setOpaque(false);
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRoundRect(trackRect.x, trackRect.y + 10, trackRect.width, 10, 5, 5);
                g2.setColor(tm.accentColor);
                int fillWidth = (int) (trackRect.width * (slider.getValue() / 100.0));
                g2.fillRect(trackRect.x, trackRect.y + 10, fillWidth, 10);
            }
            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillOval(thumbRect.x, thumbRect.y + 5, 18, 18);
                g2.setColor(tm.accentColor);
                g2.drawOval(thumbRect.x, thumbRect.y + 5, 18, 18);
            }
        });
        return slider;
    }

    private JButton createStyledButton(String text) {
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
                g2.setPaint(new GradientPaint(0, 0, top, 0, h, tm.secondaryColor));
                g2.fill(shape);
                g2.setColor(tm.accentColor);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(shape);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 25));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), (w-fm.stringWidth(getText()))/2, (h/2)+(fm.getAscent()/2)-4);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createThemeBtn(Color c, int x, int y, Runnable action) {
        JButton btn = new JButton();
        btn.setBounds(x, y, 42, 42); btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c_comp) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c); g2.fillOval(0, 0, 38, 38);
                g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(2f)); g2.drawOval(0, 0, 38, 38);
                g2.dispose();
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void loadBackground(String path) { 
        URL url = getClass().getResource(path); 
        if (url != null) bgImg = new ImageIcon(url).getImage(); 
    }
}