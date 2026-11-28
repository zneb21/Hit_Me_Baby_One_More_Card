import java.awt.Color;
import java.awt.Graphics2D;

//One tiny piece of a sparkle burst (shown on a win or a blackjack)
public class Spark {
   private float x;
   private float y;
   private float speedX;
   private float speedY;
   private int life;   //frames left before it disappears
   private Color color;

   public Spark(float x, float y, float speedX, float speedY, int life, Color color) {
      this.x = x;
      this.y = y;
      this.speedX = speedX;
      this.speedY = speedY;
      this.life = life;
      this.color = color;
   }

   public boolean isDead() {
      return life <= 0;
   }

   public void update() {
      x = x + speedX;
      y = y + speedY;
      speedY = speedY + 0.06f;   //gravity pulls it down
      life--;
   }

   public void draw(Graphics2D g) {
      g.setColor(color);
      if (life > 20) {
         g.fillRect(Math.round(x), Math.round(y), 2, 2);   //big at first
      } else {
         g.fillRect(Math.round(x), Math.round(y), 1, 1);   //then small
      }
   }
}
