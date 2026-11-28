import java.awt.Color;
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

   //Shared by the menu screens: the table, the room light, and a dark layer on top
   protected void drawDimmedTable(Graphics2D g) {
      g.drawImage(Art.tablePlain, 0, 0, null);
      panel.getAmbience().draw(g);
      g.setColor(new Color(26, 16, 24, 130));
      g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
   }
}
