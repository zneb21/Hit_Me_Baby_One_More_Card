import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

//Draws text with the pixel font. Every text has a dark 1-pixel shadow so it is easy to read.
public class PixelFont {

   public static int width(Graphics2D g, String text, Font font) {
      g.setFont(font);
      return g.getFontMetrics().stringWidth(text);
   }

   //x = left side of the text, y = the bottom of the letters
   public static void draw(Graphics2D g, String text, int x, int y, Font font, Color color) {
      //no smoothing, so every font pixel is exactly one screen pixel
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
      g.setFont(font);
      g.setColor(Palette.INK);
      g.drawString(text, x + 1, y + 1);
      g.setColor(color);
      g.drawString(text, x, y);
   }

   //Same as draw, but centerX is the middle of the text
   public static void drawCentered(Graphics2D g, String text, int centerX, int y, Font font, Color color) {
      draw(g, text, centerX - width(g, text, font) / 2, y, font, color);
   }
}
