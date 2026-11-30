import java.awt.Color;
import java.awt.Graphics2D;

//A bigger button for the main menu: wood with a brass frame.
//When the mouse is on it, the frame turns gold and a small spade appears on each side.
public class MenuButton extends Button {
   //a 5 x 5 spade, '#' = a pixel
   private static final String[] SPADE = {"..#..", ".###.", "#####", "..#..", ".###."};
   private int tick = 0;   //makes the spades move a little

   public static final int WIDTH = 124;

   public MenuButton(String label, int x, int y) {
      super(label, x, y, WIDTH, 20);
   }

   @Override
   public void draw(Graphics2D g, int mouseX, int mouseY) {
      tick++;
      boolean hover = isEnabled() && contains(mouseX, mouseY);
      Color frame = Palette.BRASS_DARK;
      Color face = Palette.WOOD;
      Color text = Palette.CREAM;
      if (hover) {
         frame = Palette.GOLD;
         face = Palette.WOOD_LIGHT;
         text = Palette.GOLD;
      }

      g.setColor(Palette.INK);
      g.fillRect(x - 2, y - 2, width + 4, height + 4);      //dark outline
      g.setColor(frame);
      g.fillRect(x - 1, y - 1, width + 2, height + 2);      //brass frame
      g.setColor(face);
      g.fillRect(x, y, width, height);                      //wood face
      g.setColor(Palette.WOOD_LIGHT);
      g.fillRect(x, y, width, 1);                           //light top edge
      g.setColor(Palette.WOOD_DARK);
      g.fillRect(x, y + height - 3, width, 3);              //dark bottom edge

      PixelFont.drawCentered(g, getLabel(), x + width / 2, y + height / 2 + 3, Art.getBoldFont(), text);

      if (hover) {
         int move = (tick / 10) % 2;   //the spades step in and out
         drawSpade(g, x + 10 + move, y + height / 2 - 3);
         drawSpade(g, x + width - 15 - move, y + height / 2 - 3);
      }
   }

   private void drawSpade(Graphics2D g, int left, int top) {
      for (int row = 0; row < SPADE.length; row++) {
         for (int col = 0; col < SPADE[row].length(); col++) {
            if (SPADE[row].charAt(col) == '#') {
               g.setColor(Palette.INK);
               g.fillRect(left + col + 1, top + row + 1, 1, 1);   //shadow
               g.setColor(Palette.GOLD);
               g.fillRect(left + col, top + row, 1, 1);
            }
         }
      }
   }
}
