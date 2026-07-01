package game;

import java.awt.Graphics2D;

import javax.swing.JPanel;

import game.Player;

/*
 * =========================================================
 * HORIZON MODE INTERFACE
 * =========================================================
 *
 * This interface is used by:
 *
 * - SkyMode.java
 * - OceanMode.java
 * - IslandMode.java
 *
 * Each horizon mode must:
 *
 * 1. UPDATE GAME LOGIC
 *    - physics
 *    - obstacles
 *    - movement
 *    - collisions
 *    - animation updates
 *
 * 2. RENDER GRAPHICS
 *    - backgrounds
 *    - obstacles
 *    - player
 *    - effects
 *
 * =========================================================
 */

public interface HorizonMode {

    /*
     * =====================================================
     * UPDATE GAME LOGIC
     * =====================================================
     *
     * This runs every frame inside the game loop.
     *
     * Example:
     * - gravity
     * - jumping
     * - obstacle movement
     * - collision checking
     * - score updates
     *
     * =====================================================
     */
    void update(Player player);

    /*
     * =====================================================
     * RENDER EVERYTHING
     * =====================================================
     *
     * This draws:
     * - background
     * - obstacles
     * - player
     * - effects
     * - decorations
     *
     * =====================================================
     */
    void render(Graphics2D g2, JPanel panel);
}

