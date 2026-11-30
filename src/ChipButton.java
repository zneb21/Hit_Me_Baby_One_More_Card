import java.awt.Color;
import java.awt.Graphics2D;

//A betting chip that works like a button. It looks like a chip instead of a wooden box.
public class ChipButton extends Button {
   private int value;
   private int chipNumber;   //which chip picture to use (0 = 10, 1 = 50 ... 4 = 1K)

   public ChipButton(int value, int chipNumber, int x, int y) {
      super("" + value, x, y, 26, 26);
      this.value = value;
      this.chipNumber = chipNumber;
   }

   public int getValue() {
      return value;
   }

   //Draws the chip picture. It lifts up a little when the mouse is over it.
   @Override
   public void draw(Graphics2D g, int mouseX, int mouseY) {
      int lift = 0;
      if (isEnabled() && contains(mouseX, mouseY)) {
         lift = 2;
      }
      g.setColor(Palette.INK);
      g.fillOval(x + 2, y + 4, 24, 24);   //shadow
      g.drawImage(Art.bigChip(chipNumber), x, y - lift, null);
      if (!isEnabled()) {
         g.setColor(new Color(26, 16, 24, 150));   //darken chips you cannot afford
         g.fillOval(x, y, 26, 26);
      }
   }
}
