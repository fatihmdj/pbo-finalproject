package com.watchlist.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Pure Java Swing Pastel Candy-Pop Theme Utilities.
 * Zero external libraries required (100% java.awt & javax.swing).
 */
public final class UITheme {
    private UITheme() {}

    // Core Pastel Palette
    public static final Color BG_CREAM = new Color(255, 251, 245);       // #FFFBF5
    public static final Color BG_WHITE = new Color(255, 255, 255);       // #FFFFFF
    public static final Color BG_SUBTLE = new Color(255, 247, 237);      // #FFF7ED
    public static final Color BG_HOVER_ROW = new Color(255, 241, 242);   // #FFF1F2
    public static final Color BG_SELECTED_ROW = new Color(252, 231, 243); // #FCE7F3

    // Typography Colors
    public static final Color TEXT_DARK = new Color(30, 27, 75);         // #1E1B4B
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // #64748B
    public static final Color BORDER_SOFT = new Color(243, 232, 255);    // #F3E8FF
    public static final Color BORDER_WARM = new Color(254, 215, 170);    // #FED7AA

    // Accent Candy Colors
    public static final Color PINK_BG = new Color(255, 228, 230);        // #FFE4E6
    public static final Color PINK_BORDER = new Color(254, 205, 211);    // #FECDD3
    public static final Color PINK_ACCENT = new Color(244, 63, 94);      // #F43F5E
    public static final Color PINK_DARK = new Color(190, 18, 60);        // #BE123C

    public static final Color SKY_BG = new Color(224, 242, 254);         // #E0F2FE
    public static final Color SKY_BORDER = new Color(186, 230, 253);     // #BAE6FD
    public static final Color SKY_ACCENT = new Color(14, 165, 233);      // #0EA5E9
    public static final Color SKY_DARK = new Color(3, 105, 161);         // #0369A1

    public static final Color MINT_BG = new Color(220, 252, 231);        // #DCFCE7
    public static final Color MINT_BORDER = new Color(187, 247, 208);    // #BBF7D0
    public static final Color MINT_ACCENT = new Color(34, 197, 94);      // #22C55E
    public static final Color MINT_DARK = new Color(21, 128, 61);        // #15803D

    public static final Color LEMON_BG = new Color(254, 249, 195);       // #FEF9C3
    public static final Color LEMON_BORDER = new Color(254, 240, 138);   // #FEF08A
    public static final Color LEMON_ACCENT = new Color(245, 158, 11);    // #F59E0B
    public static final Color LEMON_DARK = new Color(161, 98, 7);        // #A16207

    public static final Color LAVENDER_BG = new Color(243, 232, 255);    // #F3E8FF
    public static final Color LAVENDER_BORDER = new Color(233, 213, 255);// #E9D5FF
    public static final Color LAVENDER_ACCENT = new Color(139, 92, 246); // #8B5CF6
    public static final Color LAVENDER_DARK = new Color(109, 40, 217);   // #6D28D9

    public static final Color PEACH_BG = new Color(255, 237, 213);       // #FFEDD5
    public static final Color PEACH_BORDER = new Color(254, 215, 170);   // #FED7AA
    public static final Color PEACH_DARK = new Color(194, 65, 12);       // #C2410C

    // Fonts
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.BOLD, 11);
    public static final Font FONT_METRIC = new Font("SansSerif", Font.BOLD, 19);

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", BG_CREAM);
        UIManager.put("OptionPane.background", BG_CREAM);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("TextField.background", BG_WHITE);
        UIManager.put("TextField.foreground", TEXT_DARK);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextArea.background", BG_WHITE);
        UIManager.put("TextArea.foreground", TEXT_DARK);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.background", BG_WHITE);
        UIManager.put("ComboBox.foreground", TEXT_DARK);
        UIManager.put("ComboBox.font", FONT_BOLD);
        UIManager.put("Spinner.background", BG_WHITE);
        UIManager.put("Spinner.foreground", TEXT_DARK);
        UIManager.put("CheckBox.background", BG_CREAM);
        UIManager.put("CheckBox.foreground", TEXT_DARK);
        UIManager.put("CheckBox.font", FONT_BOLD);
        UIManager.put("MenuBar.background", BG_WHITE);
        UIManager.put("MenuBar.foreground", TEXT_DARK);
        UIManager.put("Menu.foreground", TEXT_DARK);
        UIManager.put("Menu.font", FONT_BOLD);
        UIManager.put("MenuItem.background", BG_WHITE);
        UIManager.put("MenuItem.foreground", TEXT_DARK);
        UIManager.put("MenuItem.font", FONT_BODY);
        UIManager.put("ToolTip.background", LEMON_BG);
        UIManager.put("ToolTip.foreground", TEXT_DARK);
    }

    /**
     * Rounded Pastel Card Container
     */
    public static class RoundedPanel extends JPanel {
        private final Color fillColor;
        private final Color borderColor;
        private final int radius;

        public RoundedPanel(Color fillColor, Color borderColor, int radius) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // Subtle neo-pop bottom shadow
            g2.setColor(new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 110));
            g2.fill(new RoundRectangle2D.Double(1, 3, w - 2, h - 3, radius, radius));

            // Main card fill
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 3, radius, radius));

            // Border
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, w - 2.5, h - 4.5, radius, radius));
            g2.dispose();

            super.paintComponent(g);
        }
    }

    /**
     * Playful Rounded Pill Button
     */
    public static class PillButton extends JButton {
        private Color baseBg;
        private Color hoverBg;
        private Color borderColor;
        private final int radius;
        private boolean hovered = false;

        public PillButton(String text, Color bg, Color fg, Color border) {
            this(text, bg, fg, border, 18);
        }

        public PillButton(String text, Color bg, Color fg, Color border, int radius) {
            super(text);
            this.baseBg = bg;
            this.borderColor = border;
            this.hoverBg = darken(bg, 0.06f);
            this.radius = radius;

            setForeground(fg);
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(6, 14, 6, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setPalette(Color bg, Color fg, Color border) {
            this.baseBg = bg;
            this.hoverBg = darken(bg, 0.06f);
            this.borderColor = border;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            Color fill = !isEnabled() ? new Color(241, 245, 249) : (hovered ? hoverBg : baseBg);
            Color bdr = !isEnabled() ? new Color(226, 232, 240) : borderColor;

            // Bottom pop lip
            if (isEnabled() && !getModel().isPressed()) {
                g2.setColor(bdr);
                g2.fill(new RoundRectangle2D.Double(0, 2, w - 1, h - 2, radius, radius));
            }

            int yOffset = (isEnabled() && getModel().isPressed()) ? 2 : 0;
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, yOffset, w - 1, h - 3, radius, radius));

            g2.setColor(bdr);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(new RoundRectangle2D.Double(0.6, yOffset + 0.6, w - 2.2, h - 4.2, radius, radius));
            g2.dispose();

            super.paintComponent(g);
        }
    }

    /**
     * Rounded Input Field Border
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(BG_WHITE);
        field.setCaretColor(PINK_ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(LAVENDER_BORDER, 14, 1),
                new EmptyBorder(5, 10, 5, 10)
        ));
    }

    public static Border createRoundedCardBorder(Color borderColor, int radius, int padV, int padH) {
        return BorderFactory.createCompoundBorder(
                new RoundedLineBorder(borderColor, radius, 1),
                new EmptyBorder(padV, padH, padV, padH)
        );
    }

    public static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;

        public RoundedLineBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1.5, height - 1.5, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 6, 4, 6);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = 6;
            insets.top = insets.bottom = 4;
            return insets;
        }
    }

    public static Color darken(Color c, float fraction) {
        int r = Math.max(0, (int) (c.getRed() * (1 - fraction)));
        int g = Math.max(0, (int) (c.getGreen() * (1 - fraction)));
        int b = Math.max(0, (int) (c.getBlue() * (1 - fraction)));
        return new Color(r, g, b, c.getAlpha());
    }
}
