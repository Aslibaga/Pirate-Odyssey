package game;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PirateOdyssey_Intro extends JFrame {

    private static final long serialVersionUID = 1L;
    private BackgroundPanel contentPane;
    private JButton btnStart;
    private URL btnImgURL;

    // FLICKER VARIABLES
    private Timer flickerTimer;
    private boolean isTextVisible = true;
    private final Color TEXT_COLOR = new Color(138, 217, 255);

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                PirateOdyssey_Intro frame = new PirateOdyssey_Intro();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public PirateOdyssey_Intro() {
        setTitle("Pirate Odyssey");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1936, 1095);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        contentPane = new BackgroundPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        btnStart = new JButton("Tap To Start");
        btnImgURL = getClass().getResource("placeholder.png");

        btnStart.setFont(new Font("SimSun-ExtG", Font.BOLD, 20));
        btnStart.setForeground(TEXT_COLOR);
        btnStart.setHorizontalTextPosition(SwingConstants.CENTER);
        btnStart.setVerticalTextPosition(SwingConstants.TOP);
        btnStart.setBorderPainted(false);
        btnStart.setContentAreaFilled(false);
        btnStart.setFocusPainted(false);
        btnStart.setOpaque(false);
        btnStart.setCursor(new Cursor(Cursor.HAND_CURSOR));

        startFlicker();

        btnStart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                flickerTimer.stop();
                btnStart.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnStart.setForeground(TEXT_COLOR);
                flickerTimer.start();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // FIXED: Use MusicManager for SFX
                MusicManager.getInstance().playSoundEffect("/game/click.wav");
                flickerTimer.stop(); 

                // Transition to Menu - Music continues playing automatically
                PirateOdyssey_GameStart nextPanel = new PirateOdyssey_GameStart();
                getContentPane().removeAll();
                setContentPane(nextPanel);
                revalidate();
                repaint();
            }
        });

        contentPane.add(btnStart);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getContentPane() == contentPane) {
                    updateUIElements();
                }
            }
        });

        // FIXED: Start background music via Manager
        MusicManager.getInstance().playBackgroundMusic("/game/bg1.wav");
    }

    private void startFlicker() {
        flickerTimer = new Timer(500, e -> {
            isTextVisible = !isTextVisible;
            btnStart.setForeground(isTextVisible ? TEXT_COLOR : new Color(0, 0, 0, 0));
        });
        flickerTimer.start();
    }

    private void updateUIElements() {
        int winW = contentPane.getWidth();
        int winH = contentPane.getHeight();
        if (winW <= 0 || winH <= 0) return;

        int bWidth = (int)(winW * 0.5);
        int bHeight = (int)(bWidth * 0.75);
        int x = (winW - bWidth) / 2;
        int y = (int)(winH * 0.55);

        btnStart.setBounds(x, y, bWidth, bHeight);

        if (btnImgURL != null) {
            ImageIcon icon = new ImageIcon(btnImgURL);
            Image scaled = icon.getImage().getScaledInstance(bWidth, bHeight, Image.SCALE_SMOOTH);
            btnStart.setIcon(new ImageIcon(scaled));
        }

        int fontSize = Math.max(16, bHeight / 12);
        btnStart.setFont(new Font("SimSun-ExtG", Font.BOLD, fontSize));
        btnStart.setIconTextGap((int)(bHeight * -0.48));
    }

    class BackgroundPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private Image bgImg;

        public BackgroundPanel() {
            URL bgURL = getClass().getResource("mybackground.gif");
            if (bgURL != null) bgImg = new ImageIcon(bgURL).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImg != null) g.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);
        }
    }
}