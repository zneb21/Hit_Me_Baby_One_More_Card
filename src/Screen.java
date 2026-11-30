import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

//One screen of the game (title, how to play, table, game over).
//It is abstract: every screen must say how it updates and how it draws itself.
public abstract class Screen {
   protected GamePanel panel;
   protected int mouseX = -1;
   protected int mouseY = -1;

   public Screen(GamePanel panel) {
      this.panel = panel;
   }

   public void setMouse(int x, int y) {
      mouseX = x;
      mouseY = y;
   }

   //Called 60 times a second to move things
   public abstract void update();

   //Called 60 times a second to draw the screen
   public abstract void draw(Graphics2D g);

   //Called when the mouse is clicked. Screens override this if they have buttons.
   public void click(int x, int y) {
   }

   //Called when a key is pressed. Screens override this if they use the keyboard.
   public void keyPressed(int keyCode) {
   }

   //The hotel room with the empty table (no chip rack or card shoe) and its moving lights
   protected void drawRoom(Graphics2D g) {
      g.drawImage(Art.getTablePlain(), 0, 0, null);
      panel.getAmbience().draw(g);
   }

   // ---------------- drawing helpers used by more than one screen ----------------

   //A small label in a dark box with a brass border, like the score next to a name.
   //Returns how wide the box is, so the next label can go after it.
   protected int drawTag(Graphics2D g, String text, int x, int y, Color color, Font font) {
      int width = PixelFont.width(g, text, font) + 6;
      g.setColor(Palette.FELT_DEEP);
      g.fillRect(x, y, width, 11);
      g.setColor(Palette.BRASS_DARK);
      g.drawRect(x, y, width - 1, 10);
      PixelFont.draw(g, text, x + 3, y + 9, font, color);
      return width;
   }

   //A result stamp (WIN, LOSE, PUSH...): a dark box with a colored border and the word in the middle
   protected void drawStamp(Graphics2D g, String text, Color color, int x, int y, int width) {
      g.setColor(Palette.INK);
      g.fillRect(x, y, width, 14);
      g.setColor(color);
      g.drawRect(x + 1, y + 1, width - 3, 11);
      PixelFont.drawCentered(g, text, x + width / 2, y + 10, Art.getBoldFont(), color);
   }

   //A line of small dots, one every 3 pixels
   protected void drawDottedLine(Graphics2D g, int x, int y, int length) {
      g.setColor(Palette.BRASS_DARK);
      for (int i = 0; i < length; i = i + 3) {
         g.fillRect(x + i, y, 1, 1);
      }
   }

   //Shared by the How to Play and Game Over screens: the room with a dark layer on top
   protected void drawDimmedTable(Graphics2D g) {
      drawRoom(g);
      g.setColor(new Color(26, 16, 24, 130));
      g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
   }
}
