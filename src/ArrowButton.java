import java.awt.Color;
import java.awt.Graphics2D;

//A big pixel arrow (left or right) that works like a button. Used to turn the pages.
public class ArrowButton extends Button {
   private boolean pointsRight;

   public ArrowButton(boolean pointsRight, int x, int y) {
      super("", x, y, 20, 30);
      this.pointsRight = pointsRight;
   }

   //Draws the arrow as a triangle made of pixel rows. It moves a little when the mouse is on it.
   @Override
   public void draw(Graphics2D g, int mouseX, int mouseY) {
      if (!isEnabled()) {
         return;   //no arrow on the first or the last page
      }
      boolean hover = contains(mouseX, mouseY);
      Color color = Palette.BRASS;
      int nudge = 0;
      if (hover) {
         color = Palette.GOLD;
         nudge = 2;
      }
      int middle = y + height / 2;
      for (int row = 0; row < 11; row++) {
         int length = 11 - row;   //each row is shorter, which makes a triangle
         for (int side = -1; side <= 1; side = side + 2) {
            int rowY = middle + side * row;
            int startX;
            if (pointsRight) {
               startX = x + 4 + nudge;
            } else {
               startX = x + 16 - length - nudge;
            }
            g.setColor(Palette.INK);
            g.fillRect(startX - 1, rowY, length + 2, 1);
            g.setColor(color);
            g.fillRect(startX, rowY, length, 1);
         }
      }
   }
}
