import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

//The moving light in the room: the lamp over the table, the candle and the glowing dust.
//Every screen draws this on top of the table picture.
public class Ambience {
   private static final int DUST_COUNT = 18;
   private static final int CANDLE_X = 46;   //where the candle is on the side table
   private static final int CANDLE_Y = 212;

   private Random random = new Random();
   private int tick = 0;
   private float[] dustX = new float[DUST_COUNT];
   private float[] dustY = new float[DUST_COUNT];
   private float[] dustSpeed = new float[DUST_COUNT];

   public Ambience() {
      for (int i = 0; i < DUST_COUNT; i++) {
         dustX[i] = 90 + random.nextInt(300);
         dustY[i] = 30 + random.nextInt(180);
         dustSpeed[i] = 0.05f + random.nextFloat() * 0.1f;
      }
   }

   public void update() {
      tick++;
      //dust floats slowly up and starts again at the bottom
      for (int i = 0; i < DUST_COUNT; i++) {
         dustY[i] = dustY[i] - dustSpeed[i];
         dustX[i] = dustX[i] + (float) Math.sin((tick + i * 40) * 0.02) * 0.1f;
         if (dustY[i] < 20) {
            dustY[i] = 215;
            dustX[i] = 90 + random.nextInt(300);
         }
      }
   }

   public void draw(Graphics2D g) {
      drawLampLight(g);
      drawCandle(g);
      drawDust(g);
   }

   //Four see-through rings, one inside the other. Where they overlap the felt gets
   //brighter in steps, like light in pixel art. They grow and shrink a little (flicker).
   private void drawLampLight(Graphics2D g) {
      int flicker = (int) Math.round(Math.sin(tick * 0.07) + Math.sin(tick * 0.23) * 0.5);
      g.setColor(new Color(255, 214, 140, 12));
      for (int i = 0; i < 4; i++) {
         int rx = 206 - i * 40 + flicker;
         int ry = 104 - i * 20 + flicker;
         g.fillOval(240 - rx, 118 - ry, rx * 2, ry * 2);
      }
   }

   private void drawCandle(Graphics2D g) {
      int x = CANDLE_X;
      int y = CANDLE_Y;
      //soft glow around the flame
      int glow = 7 + (tick / 5) % 2;
      g.setColor(new Color(255, 200, 110, 28));
      g.fillOval(x - glow, y - glow - 2, glow * 2, glow * 2);
      g.fillOval(x - 4, y - 6, 8, 8);
      //the flame is 2 or 3 pixels tall and changes every few frames
      int height = 2 + random.nextInt(2);
      if (tick % 4 != 0) {
         height = 2;
      }
      g.setColor(Palette.FLAME_EDGE);
      g.fillRect(x, y - 1, 1, 1);
      g.setColor(Palette.FLAME);
      g.fillRect(x, y - height, 1, height - 1);
      g.setColor(Palette.FLAME_HOT);
      g.fillRect(x, y - height, 1, 1);
   }

   //Small glowing specks that twinkle while they float in the lamp light
   private void drawDust(Graphics2D g) {
      for (int i = 0; i < DUST_COUNT; i++) {
         int brightness = (int) (90 + 80 * Math.sin(tick * 0.05 + i));
         if (brightness < 0) {
            brightness = 0;
         }
         g.setColor(new Color(255, 230, 150, brightness));
         g.fillRect(Math.round(dustX[i]), Math.round(dustY[i]), 1, 1);
      }
   }
}
