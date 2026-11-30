import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

//A card picture on the table. It slides toward its target spot and flips over
//when the card is turned face up.
public class CardSprite {
   private static final float SLIDE = 0.25f;   //each frame the card moves a quarter of the way to its target
   private static final int FLIP_FRAMES = 12;  //a flip takes 12 frames; the picture swaps in the middle

   private Card card;
   private float x;
   private float y;
   private int targetX;
   private int targetY;
   private boolean showingFace;   //which side is drawn right now
   private int flipTimer;         //counts down while the card is flipping

   public CardSprite(Card card, int startX, int startY) {
      this.card = card;
      this.x = startX;
      this.y = startY;
      this.targetX = startX;
      this.targetY = startY;
      this.showingFace = card.isFaceUp();
      this.flipTimer = 0;
   }

   public Card getCard() {
      return card;
   }

   public void moveTo(int newX, int newY) {
      targetX = newX;
      targetY = newY;
   }

   public boolean hasArrived() {
      return Math.abs(targetX - x) < 1 && Math.abs(targetY - y) < 1;
   }

   public void update() {
      //move a quarter of the way to the target each frame, so it slows down at the end
      x = x + (targetX - x) * SLIDE;
      y = y + (targetY - y) * SLIDE;

      //start flipping when the card was turned over in the game
      if (flipTimer == 0 && card.isFaceUp() != showingFace) {
         flipTimer = FLIP_FRAMES;
      }
      if (flipTimer > 0) {
         flipTimer--;
         if (flipTimer == FLIP_FRAMES / 2) {
            showingFace = card.isFaceUp();   //halfway: swap to the other side
         }
      }
   }

   public void draw(Graphics2D g) {
      //while flipping, the card gets thin and then wide again
      int width = Art.CARD_WIDTH;
      if (flipTimer > 0) {
         int half = FLIP_FRAMES / 2;
         width = Art.CARD_WIDTH * Math.abs(flipTimer - half) / half;
      }
      int drawX = Math.round(x) + (Art.CARD_WIDTH - width) / 2;
      int drawY = Math.round(y);
      if (width < 2) {
         return;
      }

      BufferedImage picture = Art.cardBack();
      if (showingFace) {
         picture = Art.card(card);
      }
      g.setColor(Palette.FELT_DEEP);
      g.fillRect(drawX + 1, drawY + 2, width - 1, Art.CARD_HEIGHT - 1);   //shadow on the felt
      g.drawImage(picture, drawX, drawY, width, Art.CARD_HEIGHT, null);
   }
}
