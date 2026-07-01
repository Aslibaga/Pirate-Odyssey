package game;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Standalone Game Menu Overlay
 * Responsive to ThemeManager for unified styling.
 */
public class Game_Menu extends JPanel {

    private static final long serialVersionUID = 1L;
    private ThemeManager tm = ThemeManager.getInstance();

    public Game_Menu() {
        setLayout(null);
        setOpaque(false); // Allows the game background to show through
        createMenuOverlay();
    }

    private void createMenuOverlay() {
        JPanel menuOverlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Semi-transparent box using theme panel color
                g2.setColor(tm.panelColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Dynamic Accent Border
                g2.setColor(tm.accentColor);
                g2.setStroke(new BasicStroke(5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                
                // "PAUSED" Text with theme font
                g2.setFont(new Font(tm.currentFont, Font.BOLD, 40));
                g2.setColor(Color.WHITE);
                
                FontMetrics fm = g2.getFontMetrics();
                String title = "PAUSED";
                int tx = (getWidth() - fm.stringWidth(title)) / 2;
                g2.drawString(title, tx, 60);
                
                g2.dispose();
            }
        };
        
        menuOverlay.setLayout(null);
        menuOverlay.setOpaque(false);
        menuOverlay.setBounds(400, 200, 400, 450);
        
        // --- BUTTONS ---
        JButton btnResume = createStyledButton("RESUME");
        btnResume.setBounds(50, 100, 300, 70);
        btnResume.addActionListener(e -> {
            MusicManager.getInstance().playSoundEffect("/game/click.wav");
            // Logic to hide overlay or resume game goes here
        });

        JButton btnHome = createStyledButton("QUIT TO MENU");
        btnHome.setBounds(50, 200, 300, 70);
        btnHome.addActionListener(e -> {
            MusicManager.getInstance().playSoundEffect("/game/click.wav");
            navigateToMainMenu();
        });

        menuOverlay.add(btnResume);
        menuOverlay.add(btnHome);
        
        add(menuOverlay);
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
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h / 2) + (fm.getAscent() / 2) - 4;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(new Font(tm.currentFont, Font.BOLD, 20));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }

    private void navigateToMainMenu() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            frame.setContentPane(new PirateOdyssey_GameStart());
            frame.revalidate();
            frame.repaint();
        }
    }
}