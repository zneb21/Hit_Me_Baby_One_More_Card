import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

//The moving things in the hotel: the chandelier candles, the crystal glints,
//the elevator dials, the warm light on the table and the glowing dust.
//Every screen draws this on top of the table picture.
public class Ambience {
   private static final int DUST_COUNT = 16;

   //the chandelier hangs over the dealer (same spots as in tools/ArtMaker.java)
   private static final int CHANDELIER_X = 240;
   private static final int TOP_CANDLE_Y = 28;    //wick height of the 3 top candles
   private static final int LOW_CANDLE_Y = 46;    //wick height of the 7 lower candles
   private static final int TOP_GAP = 11;         //space between the candles
   private static final int LOW_GAP = 12;
   private static final int CRYSTAL_Y = 55;       //where the crystal drops hang

   //the two elevator dials above the elevator doors
   private static final int[] DIAL_X = {140, 340};
   private static final int DIAL_Y = 39;
   private static final int NEEDLE_LENGTH = 6;

   private Random random = new Random();
   private int tick = 0;
   private float[] dustX = new float[DUST_COUNT];
   private float[] dustY = new float[DUST_COUNT];
   private float[] dustSpeed = new float[DUST_COUNT];

   //each elevator needle points at a floor; it moves slowly to a new floor now and then
   private double[] needleAngle = {230, 300};
   private double[] needleTarget = {230, 300};

   //a crystal that shines for a moment (-1 = none)
   private int glintX = -1;
   private int glintTimer = 0;

   public Ambience() {
      for (int i = 0; i < DUST_COUNT; i++) {
         dustX[i] = 100 + random.nextInt(280);
         dustY[i] = 110 + random.nextInt(105);
         dustSpeed[i] = 0.05f + random.nextFloat() * 0.1f;
      }
   }

   public void update() {
      tick++;
      //dust floats slowly up through the light and starts again at the bottom
      for (int i = 0; i < DUST_COUNT; i++) {
         dustY[i] = dustY[i] - dustSpeed[i];
         dustX[i] = dustX[i] + (float) Math.sin((tick + i * 40) * 0.02) * 0.1f;
         if (dustY[i] < 110) {
            dustY[i] = 215;
            dustX[i] = 100 + random.nextInt(280);
         }
      }

      //elevators: sometimes pick a new floor, then turn the needle a little each frame
      for (int i = 0; i < 2; i++) {
         if (random.nextInt(400) == 0) {
            needleTarget[i] = 195 + random.nextInt(6) * 30;   //6 floors from left (195) to right (345)
         }
         if (needleAngle[i] < needleTarget[i]) {
            needleAngle[i] = Math.min(needleTarget[i], needleAngle[i] + 0.5);
         } else if (needleAngle[i] > needleTarget[i]) {
            needleAngle[i] = Math.max(needleTarget[i], needleAngle[i] - 0.5);
         }
      }

      //now and then one crystal on the chandelier catches the light
      if (glintTimer > 0) {
         glintTimer--;
      } else if (random.nextInt(90) == 0) {
         glintX = CHANDELIER_X + (random.nextInt(7) - 3) * LOW_GAP;
         glintTimer = 12;
      }
   }

   public void draw(Graphics2D g) {
      drawTableLight(g);
      drawChandelier(g);
      drawNeedles(g);
      drawDust(g);
   }

   //Four see-through ovals, one inside the other. Where they overlap the felt gets
   //brighter in steps, like light in pixel art. They grow and shrink a little (flicker).
   private void drawTableLight(Graphics2D g) {
      int flicker = (int) Math.round(Math.sin(tick * 0.07) + Math.sin(tick * 0.23) * 0.5);
      g.setColor(new Color(255, 214, 140, 12));
      for (int i = 0; i < 4; i++) {
         int rx = 180 - i * 36 + flicker;
         int ry = 70 - i * 14 + flicker;
         g.fillOval(240 - rx, 165 - ry, rx * 2, ry * 2);
      }
   }

   private void drawChandelier(Graphics2D g) {
      for (int k = -1; k <= 1; k++) {
         drawFlame(g, CHANDELIER_X + k * TOP_GAP, TOP_CANDLE_Y, k + 1);
      }
      for (int k = -3; k <= 3; k++) {
         drawFlame(g, CHANDELIER_X + k * LOW_GAP, LOW_CANDLE_Y, k + 5);
      }
      if (glintTimer > 0) {
         //a small white cross that fades in and out
         int size = 1;
         if (glintTimer > 3 && glintTimer < 9) {
            size = 2;
         }
         g.setColor(Palette.CREAM);
         g.fillRect(glintX - size, CRYSTAL_Y, size * 2 + 1, 1);
         g.fillRect(glintX, CRYSTAL_Y - size, 1, size * 2 + 1);
      }
   }

   //One candle flame on top of the wick at (x, y). Every flame flickers on its own
   //because 'number' shifts its timing.
   private void drawFlame(Graphics2D g, int x, int y, int number) {
      g.setColor(new Color(255, 214, 140, 18));   //soft glow
      g.fillOval(x - 3, y - 5, 7, 7);
      int height = 2;
      if ((tick / 6 + number * 7) % 5 == 0) {
         height = 3;
      }
      g.setColor(Palette.FLAME);
      g.fillRect(x, y - height, 1, height);
      g.setColor(Palette.FLAME_HOT);
      g.fillRect(x, y - height, 1, 1);
   }

   //A thin gold line from the middle of each dial, pointing at the floor the elevator is on
   private void drawNeedles(Graphics2D g) {
      g.setColor(Palette.FLAME_HOT);
      for (int i = 0; i < 2; i++) {
         double angle = Math.toRadians(needleAngle[i]);
         for (int k = 0; k <= NEEDLE_LENGTH; k++) {
            int x = DIAL_X[i] + (int) Math.round(Math.cos(angle) * k);
            int y = DIAL_Y + (int) Math.round(Math.sin(angle) * k);
            g.fillRect(x, y, 1, 1);
         }
      }
   }

   //Small glowing specks that twinkle while they float in the table light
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
