import java.awt.Graphics2D;

//A pile of chips for one bet. It slides to its target spot, like the cards do.
public class ChipStack {
   private static final int[] VALUES = {1000, 500, 100, 50, 10};
   private static final int[] PICTURES = {4, 3, 2, 1, 0};   //chip picture for each value
   private static final int MAX_CHIPS = 10;      //a pile never gets taller than this
   private static final float SLIDE = 0.15f;     //each frame the pile moves this part of the way to its target

   private int amount;
   private float x;
   private float y;
   private int targetX;
   private int targetY;
   private boolean removeWhenArrived;   //used when the dealer takes the chips away

   public ChipStack(int amount, int startX, int startY) {
      this.amount = amount;
      this.x = startX;
      this.y = startY;
      this.targetX = startX;
      this.targetY = startY;
      this.removeWhenArrived = false;
   }

   public void setAmount(int amount) {
      this.amount = amount;
   }

   public void moveTo(int newX, int newY) {
      targetX = newX;
      targetY = newY;
   }

   public void moveAway(int newX, int newY) {
      moveTo(newX, newY);
      removeWhenArrived = true;
   }

   public boolean isFinished() {
      boolean arrived = Math.abs(targetX - x) < 1 && Math.abs(targetY - y) < 1;
      return removeWhenArrived && arrived;
   }

   public void update() {
      x = x + (targetX - x) * SLIDE;
      y = y + (targetY - y) * SLIDE;
   }

   //Breaks the amount into chips (biggest at the bottom) and draws them in a pile.
   //(x, y) is the middle of the bottom chip.
   public void draw(Graphics2D g) {
      int left = amount;
      int count = 0;
      int baseX = Math.round(x) - 5;
      int baseY = Math.round(y) - 9;
      g.setColor(Palette.FELT_DEEP);
      g.fillOval(baseX - 1, baseY + 6, 13, 5);   //shadow
      for (int i = 0; i < VALUES.length; i++) {
         while (left >= VALUES[i] && count < MAX_CHIPS) {
            g.drawImage(Art.smallChip(PICTURES[i]), baseX, baseY - count * 2, null);
            left = left - VALUES[i];
            count++;
         }
      }
   }
}
