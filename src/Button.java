import java.awt.Color;
import java.awt.Graphics2D;

//A wooden button with a label. Screens check contains() when the mouse is clicked.
public class Button {
   protected int x;
   protected int y;
   protected int width;
   protected int height;
   private String label;
   private boolean enabled;

   public Button(String label, int x, int y, int width, int height) {
      this.label = label;
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.enabled = true;
   }

   public String getLabel() {
      return label;
   }

   public void setLabel(String label) {
      this.label = label;
   }

   public boolean isEnabled() {
      return enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   //Is the point (px, py) on this button?
   public boolean contains(int px, int py) {
      return px >= x && px < x + width && py >= y && py < y + height;
   }

   //Was the button clicked? Disabled buttons cannot be clicked.
   public boolean isClicked(int px, int py) {
      return enabled && contains(px, py);
   }

   //Draws the button. The mouse position is used for the hover look.
   public void draw(Graphics2D g, int mouseX, int mouseY) {
      boolean hover = enabled && contains(mouseX, mouseY);
      Color face = Palette.WOOD;
      Color text = Palette.CREAM;
      if (hover) {
         face = Palette.WOOD_LIGHT;
         text = Palette.GOLD;
      }
      if (!enabled) {
         face = Palette.WOOD_DARK;
         text = Palette.GRAY;
      }

      g.setColor(Palette.INK);
      g.fillRect(x - 1, y - 1, width + 2, height + 2);       //outline
      g.setColor(face);
      g.fillRect(x, y, width, height);
      g.setColor(Palette.WOOD_LIGHT);
      g.fillRect(x, y, width, 1);                             //light top edge
      if (hover) {
         g.setColor(Palette.GOLD);
         g.fillRect(x, y, width, 1);
      }
      g.setColor(Palette.WOOD_DARK);
      g.fillRect(x, y + height - 2, width, 2);                //dark bottom edge

      PixelFont.drawCentered(g, label, x + width / 2, y + height / 2 + 3, Art.getBoldFont(), text);
   }
}
