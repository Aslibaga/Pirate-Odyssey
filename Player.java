package game;

import java.awt.*;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class Player {

    // PLAYER POSITION
    private int x = 150;
    private int y = 600; // Updated to match ground level

    // PHYSICS
    private int velocity = 0;

    // STATES
    private boolean dead = false;
    private boolean jumping = false;
    private boolean spacePressed = false; // Added missing field

    // CURRENT MODE
    private String horizon;

    // ANIMATION FRAMES
    private Image[] runFrames = new Image[5];
    private Image[] jumpFrames = new Image[5];
    private Image gameOverImg;

    // CURRENT FRAME INDEX
    private int currentRunFrame = 0;
    private int currentJumpFrame = 0;

    // ANIMATION TIMER
    private long lastAnimationTime = 0;
    private final int ANIMATION_DELAY = 90;

    // CHARACTER NAME
    private String characterName;

    public Player(String characterName, String horizon) {
        this.characterName = characterName;
        this.horizon = horizon;
        loadRunAnimation();
        loadJumpAnimation();
        loadGameOverImage();
    }

    private void loadRunAnimation() {
        String lower = characterName.toLowerCase();
        for (int i = 0; i < 5; i++) {
            String path = "/game/character_" + lower + "/" + (horizon.equalsIgnoreCase("OCEAN") ? "ship/" : (horizon.equalsIgnoreCase("SKY") ? "balloon/" : "running/")) + lower + (horizon.equalsIgnoreCase("OCEAN") ? "_ship(" : (horizon.equalsIgnoreCase("SKY") ? "_balloon(" : "_running(")) + i + ").png";
            URL url = getClass().getResource(path);
            if (url != null) runFrames[i] = new ImageIcon(url).getImage();
        }
    }

    private void loadJumpAnimation() {
        String lower = characterName.toLowerCase();
        for (int i = 0; i < 5; i++) {
            String path = "/game/character_" + lower + "/jumping/" + lower + "_jump(" + i + ").png";
            URL url = getClass().getResource(path);
            if (url != null) jumpFrames[i] = new ImageIcon(url).getImage();
        }
    }

    private void loadGameOverImage() {
        String path = "/game/character_" + characterName.toLowerCase() + "/gameover.png";
        URL url = getClass().getResource(path);
        if (url != null) gameOverImg = new ImageIcon(url).getImage();
    }

    public void updateAnimation() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastAnimationTime >= ANIMATION_DELAY) {
            lastAnimationTime = currentTime;
            currentRunFrame = (currentRunFrame + 1) % 5;
            currentJumpFrame = (currentJumpFrame + 1) % 5;
        }
    }

    public void render(Graphics2D g2, JPanel panel, int width, int height) {
        Image currentImage = dead ? gameOverImg : (jumping && !horizon.equalsIgnoreCase("SKY") && !horizon.equalsIgnoreCase("OCEAN") ? jumpFrames[currentJumpFrame] : runFrames[currentRunFrame]);
        if (currentImage != null) {
            g2.drawImage(currentImage, x, y - 160, width, height, panel);
        }
    }

    // Dynamic Collision Box
    public Rectangle getBounds(int width, int height) {
        return new Rectangle(x + 50, y - 110, width - 100, height - 100);
    }

    // Physics
    public void applyGravity(int gravity) { velocity += gravity; }
    public void moveY(int amount) { y += amount; }
    public void updateGroundPhysics() {
        moveY(velocity);
        if (y >= 600) { y = 600; velocity = 0; jumping = false; }
    }

    // Getters and Setters
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getVelocity() { return velocity; }
    public void setVelocity(int velocity) { this.velocity = velocity; }
    public boolean isDead() { return dead; }
    public void setDead(boolean dead) { this.dead = dead; }
    public boolean isJumping() { return jumping; }
    public void setJumping(boolean jumping) { this.jumping = jumping; }
    public boolean isSpacePressed() { return spacePressed; }
    public void setSpacePressed(boolean spacePressed) { this.spacePressed = spacePressed; }
}