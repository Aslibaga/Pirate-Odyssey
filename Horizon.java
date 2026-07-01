package game;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;

public class Horizon extends JPanel {

    private static final long serialVersionUID = 1L;
    private Image bgImg;
    
    // FIXED: Default selection initialized to "ISLAND"
    public static String selectedHorizon = "ISLAND"; 
    
    private ThemeManager tm = ThemeManager.getInstance();

    public Horizon() {
        setLayout(null);
        setOpaque(false);
        loadBackground("/game/gamestart.png");

        JButton btnBack = createStyledButton("BACK");
        btnBack.setBounds(30, 70, 160, 60);
        add(btnBack);
        btnBack.addActionListener(e -> {
            MusicManager.getInstance().playSoundEffect("/game/click.wav");
            navigateToMenu();
        });

        JLabel lblTitle = createStyledLabel("SELECT HORIZON", 60);
        lblTitle.setBounds(0, 50, 1920, 100); 
        add(lblTitle);

        addHorizonOption("ISLAND", "/game/island.png", 180, 320);
        addHorizonOption("OCEAN", "/game/ocean.png", 710, 320);
        addHorizonOption("SKY", "/game/sky.png", 1240, 320);

        JButton btnSelectHorizon = createStyledButton("SELECT HORIZON");
        btnSelectHorizon.setBounds(100, 850, 400, 90);
        add(btnSelectHorizon);
        
        btnSelectHorizon.addActionListener(e -> {
            if (selectedHorizon.equals("NONE")) {
                showStyledMessage("Please choose a destination first!", "ALERT");
            } else {
                MusicManager.getInstance().playSoundEffect("/game/click.wav");
                navigateToMenu();
            }
        });

        MusicManager.getInstance().playBackgroundMusic("/game/bg1.wav");
    }

    private void addHorizonOption(String name, String imgPath, int x, int y) {
        JPanel container = new JPanel(null);
        container.setBounds(x, y, 500, 400);
        container.setOpaque(false);

        JLabel nameLabel = createStyledLabel(name, 30);
        nameLabel.setBounds(0, 0, 500, 60);
        container.add(nameLabel);

        URL imgURL = getClass().getResource(imgPath);
        ImageIcon icon = null;
        if (imgURL != null) {
            Image scaledImg = new ImageIcon(imgURL).getImage().getScaledInstance(450, 280, Image.SCALE_SMOOTH);
            icon = new ImageIcon(scaledImg);
        }

        JButton boxBtn = new JButton(icon);
        boxBtn.setBounds(25, 70, 450, 280); 
        boxBtn.setContentAreaFilled(false);
        boxBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boxBtn.setBorder(BorderFactory.createLineBorder(tm.accentColor, 6));
        
        boxBtn.addActionListener(e -> {
            MusicManager.getInstance().playSoundEffect("/game/click.wav");
            selectedHorizon = name;
            showStyledMessage("SETTING SAIL FOR: " + selectedHorizon, "DESTINATION SET");
        });
        
        container.add(boxBtn);
        add(container);
    }

    private void showStyledMessage(String text, String title) {
        JLabel msgLabel = new JLabel(text);
        msgLabel.setFont(new Font(tm.currentFont, Font.BOLD, 20));
        msgLabel.setForeground(tm.accentColor);
        UIManager.put("OptionPane.background", tm.panelColor);
        UIManager.put("Panel.background", tm.panelColor);
        UIManager.put("Button.background", tm.primaryColor);
        UIManager.put("Button.foreground", Color.WHITE);
        JOptionPane.showMessageDialog(this, msgLabel, title, JOptionPane.PLAIN_MESSAGE);
    }

    private void navigateToMenu() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            frame.setContentPane(new PirateOdyssey_GameStart());
            frame.revalidate();
            frame.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (bgImg != null) g2.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);
        g2.setColor(tm.panelColor); 
        g2.fillRect(0, 30, getWidth(), 140);
        g2.setColor(tm.accentColor);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(0, 30, getWidth(), 30);
        g2.drawLine(0, 170, getWidth(), 170);
        drawDecorativeBox(g2, 180, 320, 500, 380);
        drawDecorativeBox(g2, 710, 320, 500, 380);
        drawDecorativeBox(g2, 1240, 320, 500, 380);
        g2.dispose();
    }

    private void drawDecorativeBox(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(tm.panelColor);
        g2.fillRoundRect(x, y, w, h, 30, 30);
        g2.setColor(tm.accentColor);
        g2.setStroke(new BasicStroke(3.5f));
        g2.drawRoundRect(x, y, w, h, 30, 30);
    }

    private JLabel createStyledLabel(String text, int fontSize) {
        return new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(new Font(tm.currentFont, Font.BOLD, fontSize));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = fm.getAscent() + (getHeight() - fm.getHeight()) / 2;
                g2.setColor(Color.BLACK);
                for(int i=-2; i<=2; i++) for(int j=-2; j<=2; j++) if(i!=0 || j!=0) g2.drawString(getText(), x+i, y+j);
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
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
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h / 2) + (fm.getAscent() / 2) - 4);
                g2.dispose();
            }
        };
        btn.setFont(new Font(tm.currentFont, Font.BOLD, 22));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }

    private void loadBackground(String file) { 
        URL url = getClass().getResource(file); 
        if (url != null) bgImg = new ImageIcon(url).getImage(); 
    }
}