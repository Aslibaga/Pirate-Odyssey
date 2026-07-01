package game;

import java.awt.Color;

public class ThemeManager {
    private static ThemeManager instance;

    public Color primaryColor = new Color(0, 102, 255);   
    public Color secondaryColor = new Color(0, 51, 204); 
    public Color accentColor = new Color(0, 255, 255);    
    public Color panelColor = new Color(0, 0, 0, 180);    
    public String currentFont = "SimSun-ExtG"; // Default

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        if (instance == null) instance = new ThemeManager();
        return instance;
    }

    // Themes now only update colors, leaving font alone
    public void updateTheme(Color prim, Color sec, Color acc, Color pan) {
        this.primaryColor = prim;
        this.secondaryColor = sec;
        this.accentColor = acc;
        this.panelColor = pan;
    }

    public void setFont(String fontName) {
        this.currentFont = fontName;
    }
}