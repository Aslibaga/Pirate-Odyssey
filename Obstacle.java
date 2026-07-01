package game;

import java.awt.*;

public class Obstacle {

    // =========================================
    // POSITION
    // =========================================
    private int x;

    private int y;

    // =========================================
    // TYPE
    // =========================================
    private ObstacleType type;

    // =========================================
    // CONSTRUCTOR
    // =========================================
    public Obstacle(
            int x,
            int y,
            ObstacleType type
    ) {

        this.x = x;

        this.y = y;

        this.type = type;
    }

    // =========================================
    // MOVE
    // =========================================
    public void move(int speed) {

        x -= speed;
    }

    // =========================================
    // RENDER
    // =========================================
    public void render(Graphics2D g2) {

        g2.setColor(type.color);

        // SPIKE
        if (type == ObstacleType.SPIKE) {

            int[] xPoints = {
                    x,
                    x + type.width / 2,
                    x + type.width
            };

            int[] yPoints = {
                    y + type.height,
                    y,
                    y + type.height
            };

            g2.fillPolygon(
                    xPoints,
                    yPoints,
                    3
            );

            g2.setColor(Color.BLACK);

            g2.setStroke(
                    new BasicStroke(3f)
            );

            g2.drawPolygon(
                    xPoints,
                    yPoints,
                    3
            );
        }

        // OTHER OBSTACLES
        else {

            g2.fillRoundRect(
                    x,
                    y,
                    type.width,
                    type.height,
                    12,
                    12
            );

            g2.setColor(Color.BLACK);

            g2.setStroke(
                    new BasicStroke(3f)
            );

            g2.drawRoundRect(
                    x,
                    y,
                    type.width,
                    type.height,
                    12,
                    12
            );
        }
    }

    // =========================================
    // GET BOUNDS
    // =========================================
    public Rectangle getBounds() {

        return new Rectangle(
                x,
                y,
                type.width,
                type.height
        );
    }

    // =========================================
    // GETTERS
    // =========================================
    public int getX() {

        return x;
    }

    public int getY() {

        return y;
    }

    public int getWidth() {

        return type.width;
    }

    public int getHeight() {

        return type.height;
    }

    public ObstacleType getType() {

        return type;
    }
}