import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/*
 * ArtMaker - the art tool for Blackjack. It is NOT part of the game.
 * It paints every picture pixel by pixel with a fixed color palette and saves
 * them as PNG files in the assets folder. The game only loads those PNG files.
 *
 * Run from the OOP_Finals folder:
 *    javac -d build/tools tools/ArtMaker.java
 *    java -cp build/tools ArtMaker
 */
public class ArtMaker {

   // ---------------- palette (every color used in the art) ----------------
   static final Color INK = new Color(0x1a1018);          // outlines
   static final Color FERN = new Color(0x2f7a3a);
   static final Color FERN_DARK = new Color(0x1f5a2c);
   static final Color FERN_LIGHT = new Color(0x5a9a4a);
   static final Color WOOD_DARK = new Color(0x3b2014);
   static final Color WOOD = new Color(0x5e3420);
   static final Color WOOD_LIGHT = new Color(0x8a5230);
   static final Color WOOD_SHINE = new Color(0xb07040);
   static final Color BRASS_DARK = new Color(0x8a6a20);
   static final Color BRASS = new Color(0xc9a040);
   static final Color BRASS_LIGHT = new Color(0xf0d27a);
   static final Color FELT_DEEP = new Color(0x0c3a26);
   static final Color FELT_SHADOW = new Color(0x125234);
   static final Color FELT = new Color(0x1a6b40);
   static final Color FELT_FLECK = new Color(0x20784a);
   static final Color FELT_PRINT = new Color(0xb89a48);
   static final Color FELT_PRINT_DIM = new Color(0x6f8a48);
   static final Color CARD = new Color(0xf4ecd8);
   static final Color CARD_SHADE = new Color(0xdccdae);
   static final Color CARD_TINT = new Color(0xeadcbc);
   static final Color SUIT_RED = new Color(0xc03038);
   static final Color SUIT_RED_SHINE = new Color(0xe8707a);
   static final Color SUIT_BLACK = new Color(0x262030);
   static final Color SUIT_BLACK_SHINE = new Color(0x5a5068);
   static final Color BACK = new Color(0x8c2430);
   static final Color BACK_LINE = new Color(0xa8343e);
   static final Color CHIP_RED = new Color(0xc03038);
   static final Color CHIP_GREEN = new Color(0x2f8a48);
   static final Color CHIP_BLACK = new Color(0x2a2530);
   static final Color CHIP_PURPLE = new Color(0x7040a0);
   static final Color PANEL = new Color(0x22120c);

   static final String DIR = "assets";
   static Font font8;    // Player Sans Mono, 1 font pixel = 1 image pixel at size 8
   static Font fontBold;


   public static void main(String[] args) throws Exception {
      new File(DIR).mkdirs();
      font8 = Font.createFont(Font.TRUETYPE_FONT, new File(DIR + "/fonts/PlayerSansMono8x8-Classic.ttf")).deriveFont(8f);
      fontBold = Font.createFont(Font.TRUETYPE_FONT, new File(DIR + "/fonts/PlayerSansMono8x13-Bold.ttf"));
      save(makeTable(true), "table.png");
      save(makeTable(false), "table_plain.png");   // for the menu screens: no chip tray or card shoe
      save(makeCards(), "cards.png");
      save(makeChips(), "chips.png");
      save(makeSign(), "sign.png");
      save(makePanel(320, 186), "panel.png");
      System.out.println("Art saved in " + DIR);
   }

   // ---------------- small helpers ----------------
   static BufferedImage image(int w, int h) {
      return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
   }

   static void px(BufferedImage img, int x, int y, Color c) {
      if (x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight()) img.setRGB(x, y, c.getRGB());
   }

   static void rect(BufferedImage img, int x, int y, int w, int h, Color c) {
      for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) px(img, x + i, y + j, c);
   }

   static boolean filled(BufferedImage img, int x, int y) {
      if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) return false;
      return (img.getRGB(x, y) >>> 24) != 0;
   }

   // draws a sprite written as text rows: '#' = color, '+' = shine color
   static void sprite(BufferedImage img, String[] rows, int x, int y, Color c, Color shine) {
      for (int j = 0; j < rows.length; j++) {
         for (int i = 0; i < rows[j].length(); i++) {
            char ch = rows[j].charAt(i);
            if (ch == '#') px(img, x + i, y + j, c);
            if (ch == '+') px(img, x + i, y + j, shine);
         }
      }
   }

   // text with no anti-aliasing, so every font pixel lands on one image pixel
   static void text(BufferedImage img, String s, int x, int baseline, Font f, Color c) {
      Graphics2D g = img.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
      g.setFont(f);
      g.setColor(c);
      g.drawString(s, x, baseline);
      g.dispose();
   }

   static int textWidth(String s, Font f) {
      Graphics2D g = image(1, 1).createGraphics();
      g.setFont(f);
      return g.getFontMetrics().stringWidth(s);
   }

   static void save(BufferedImage img, String name) throws Exception {
      ImageIO.write(img, "png", new File(DIR, name));
   }

   // =====================================================================
   //  TABLE: hotel scene, half-moon table, rail, felt, bet circles, HUD bar
   // =====================================================================
   static final int CX = 240, TOP = 106, MID = 128, RX = 206, RY = 100, RAIL = 11;
   static final int APRON = 7;   // the front edge of the table you see below the rail, in pixels

   // is (x, y) inside the table shape shrunk by 'inset' pixels?
   static boolean inTable(int x, int y, int inset) {
      double dx = x + 0.5 - CX;
      double rx = RX - inset;
      if (y + 0.5 < TOP + inset) return false;
      if (y + 0.5 <= MID) {
         // straight part with rounded top corners
         int r = Math.max(4, 22 - inset);
         if (Math.abs(dx) > rx) return false;
         double cy = TOP + inset + r;
         double cxr = rx - r;
         if (y + 0.5 < cy && Math.abs(dx) > cxr) {
            double ex = Math.abs(dx) - cxr, ey = cy - (y + 0.5);
            return ex * ex + ey * ey <= r * r;
         }
         return true;
      }
      double ry = RY - inset;
      double ex = dx / rx, ey = (y + 0.5 - MID) / ry;
      return ex * ex + ey * ey <= 1;
   }

   static BufferedImage makeTable(boolean withTrayAndShoe) {
      BufferedImage img = image(480, 270);
      Random rnd = new Random(21);

      // the 1920s hotel casino around the table
      drawDecoHotel(img);

      // the table stands on the floor, so it throws a shadow down and a little to the right
      for (int y = 0; y < 270; y++) for (int x = 0; x < 480; x++) {
         if (inTable(x, y, 0) || inTable(x, y - APRON, 0)) continue;
         if (inTable(x - 3, y - APRON - 3, 0)) {
            px(img, x, y, mix(new Color(img.getRGB(x, y)), Color.BLACK, 0.55f));   // dark core of the shadow
         } else if (inTable(x - 4, y - APRON - 7, 0)) {
            px(img, x, y, mix(new Color(img.getRGB(x, y)), Color.BLACK, 0.3f));    // softer outer edge
         }
      }

      // the front edge of the table (its apron) seen below the rail: dark wood with a brass trim
      for (int y = 0; y < 270; y++) for (int x = 0; x < 480; x++) {
         if (inTable(x, y, 0)) continue;
         int depth = 0;                                          // how far below the rail this pixel is
         while (depth < APRON && !inTable(x, y - depth - 1, 0)) depth++;
         if (depth >= APRON) continue;
         Color c = WOOD_DARK;
         if (depth == 0) c = WOOD;                               // the top of the apron catches some light
         if (depth == 2) c = BRASS_DARK;                         // a thin brass trim
         if (depth == APRON - 1) c = INK;                        // the bottom edge
         if ((x % 28 == 0) && depth > 2 && depth < APRON - 1) c = mix(WOOD_DARK, Color.BLACK, 0.4f);   // panel joints
         px(img, x, y, c);
      }

      // wooden rail
      for (int y = 0; y < 270; y++) {
         for (int x = 0; x < 480; x++) {
            if (!inTable(x, y, 0)) continue;
            if (inTable(x, y, RAIL)) continue;
            Color c = WOOD;
            if (!inTable(x, y, 1)) c = INK;                          // outer outline
            else if (!inTable(x, y, 3) && inTable(x, y + 2, 0) == false) c = WOOD_DARK;   // underside
            else if (!inTable(x, y, 3)) c = WOOD_LIGHT;              // rounded top edge
            else if (!inTable(x, y, 4)) c = WOOD_SHINE;              // shine line
            else if (inTable(x, y, RAIL - 1)) c = WOOD_DARK;         // inner lip
            px(img, x, y, c);
         }
      }
      // wood grain: short dark streaks along the rail
      for (int i = 0; i < 260; i++) {
         int x = rnd.nextInt(480), y = rnd.nextInt(270);
         if (inTable(x, y, 5) && !inTable(x, y, RAIL - 2) && inTable(x + 3, y, 5) && !inTable(x + 3, y, RAIL - 2)) {
            rect(img, x, y, 2 + rnd.nextInt(3), 1, WOOD_DARK);
         }
      }

      // felt, with a darker band under the rail and a sparse woven fleck
      for (int y = 0; y < 270; y++) {
         for (int x = 0; x < 480; x++) {
            if (!inTable(x, y, RAIL)) continue;
            Color c = FELT;
            if (!inTable(x, y, RAIL + 1)) c = FELT_DEEP;
            else if (!inTable(x, y, RAIL + 3)) c = FELT_SHADOW;
            else if ((x * 7 + y * 13) % 17 == 0 || (x * 11 + y * 5) % 23 == 0) c = FELT_FLECK;
            px(img, x, y, c);
         }
      }

      // brass studs along the middle of the rail
      for (int a = 0; a <= 180; a += 9) {
         double rad = Math.toRadians(a);
         int x = (int) Math.round(CX + (RX - RAIL / 2.0) * Math.cos(rad));
         int y = (int) Math.round(MID + (RY - RAIL / 2.0) * Math.sin(rad));
         stud(img, x, y);
      }
      for (int x = CX - RX + 26; x <= CX + RX - 26; x += 22) stud(img, x, TOP + RAIL / 2);
      for (int y = TOP + 30; y < MID; y += 22) {
         stud(img, CX - RX + RAIL / 2, y);
         stud(img, CX + RX - RAIL / 2 - 1, y);
      }

      // betting circles for the 5 seats
      int[][] seats = seatSpots();
      for (int i = 0; i < seats.length; i++) ring(img, seats[i][0], seats[i][1], 11, 6);

      // dealer chip tray (left) and card shoe (right)
      if (withTrayAndShoe) {
         chipTray(img, 134, 118);
         shoe(img, 318, 118);
      }

      // HUD bar at the bottom
      rect(img, 0, 240, 480, 30, PANEL);
      rect(img, 0, 240, 480, 1, BRASS_DARK);
      rect(img, 0, 241, 480, 1, BRASS);
      rect(img, 0, 242, 480, 1, WOOD_DARK);
      return img;
   }

   // center of each bet circle, left to right (also used by the game)
   static int[][] seatSpots() {
      return new int[][]{{96, 180}, {168, 202}, {240, 208}, {312, 202}, {384, 180}};
   }

   // =====================================================================
   //  HOTEL CASINO SCENES. The wall fills y 0 to 103, the floor runs from y 104
   //  down to the bottom bar. The game animates the lights on top.
   // =====================================================================
   static final int WALL_END = 104;
   static final Color[] NIGHT = {new Color(0x0b1026), new Color(0x10183a), new Color(0x162250)};
   static final Color TOWER = new Color(0x0b1022);
   static final Color LIT = new Color(0xf0c060);

   // darker in two clear steps toward the bottom corners, so the table stays the focus
   static Color corners(Color c, int x, int y) {
      double ex = (x - 240) / 260.0, ey = (y - 150) / 120.0;
      double d = ex * ex + ey * ey;
      if (d > 1.35) return mix(c, Color.BLACK, 0.35f);
      if (d > 1.0) return mix(c, Color.BLACK, 0.18f);
      return c;
   }

   // ---------------------------------------------------------------------
   //  1920s GRAND HOTEL (Art Deco): black lacquer and gold
   // ---------------------------------------------------------------------
   static final Color LACQUER = new Color(0x16121c);
   static final Color LACQUER_LINE = new Color(0x1d1826);
   static final Color[] MARBLE = {new Color(0x1b1a23), new Color(0x22202b)};
   static final Color MARBLE_VEIN = new Color(0x2e2b38);
   static final Color GROUT = new Color(0x3a2e1c);
   static final Color DOOR = new Color(0x4a3618);

   static void drawDecoHotel(BufferedImage img) {
      // wall: black lacquer with fine vertical lines
      for (int y = 0; y < WALL_END; y++) {
         for (int x = 0; x < 480; x++) px(img, x, y, (x % 12 == 0) ? LACQUER_LINE : LACQUER);
      }
      // a zigzag frieze along the ceiling
      rect(img, 0, 0, 480, 10, INK);
      for (int x = 0; x < 480; x++) {
         int zy = 2 + Math.abs((x % 10) - 5);
         px(img, x, zy, BRASS);
         px(img, x, zy + 1, BRASS_DARK);
      }
      rect(img, 0, 9, 480, 1, BRASS_DARK);
      rect(img, 0, 10, 480, 1, INK);

      decoWindow(img, 52, 22, 56, 74);
      decoWindow(img, 372, 22, 56, 74);
      sunburst(img, 240, WALL_END, 68);
      elevator(img, 124, 42);
      elevator(img, 324, 42);
      int[] pilasters = {12, 116, 358, 462};
      for (int i = 0; i < pilasters.length; i++) pilaster(img, pilasters[i]);

      // black marble skirting with a gold line
      rect(img, 0, 96, 480, 1, BRASS);
      rect(img, 0, 97, 480, 7, new Color(0x0e0c12));
      rect(img, 0, WALL_END - 1, 480, 1, INK);

      // the floor: big polished black marble tiles, thin gold joints, a few long veins
      for (int y = WALL_END; y < 240; y++) {
         for (int x = 0; x < 480; x++) {
            int tx = (x + (((y - WALL_END) / 20) % 2) * 20) / 40, ty = (y - WALL_END) / 20;
            Color c = MARBLE[(tx + ty) % 2];
            if ((y - WALL_END) % 20 == 0 || (x + (((y - WALL_END) / 20) % 2) * 20) % 40 == 0) c = GROUT;
            px(img, x, y, corners(c, x, y));
         }
      }
      Random v = new Random(3);
      for (int i = 0; i < 10; i++) {
         int x = v.nextInt(480), y = WALL_END + 4 + v.nextInt(130), len = 10 + v.nextInt(16);
         for (int k = 0; k < len; k++) {
            int vx = x + k, vy = y + (k / 3) + (k % 7 == 0 ? 1 : 0);
            if (vy < 240 && vx < 480 && (new Color(img.getRGB(vx, vy))).equals(GROUT) == false) px(img, vx, vy, corners(MARBLE_VEIN, vx, vy));
         }
      }

      // the candles light up the wall around the chandelier: two soft steps of warm light
      for (int y = 11; y < 96; y++) {
         for (int x = 170; x < 310; x++) {
            double d = Math.hypot((x - 240) / 1.4, y - 42);
            if (d < 26) px(img, x, y, mix(new Color(img.getRGB(x, y)), BRASS_LIGHT, 0.12f));
            else if (d < 40) px(img, x, y, mix(new Color(img.getRGB(x, y)), BRASS_LIGHT, 0.06f));
         }
      }
      chandelier(img, 240);
      pottedPlant(img, 26, 110);
      pottedPlant(img, 454, 110);
   }

   // a tall arched window with a night city of stepped towers behind it
   static void decoWindow(BufferedImage img, int x, int y, int w, int h) {
      int r = w / 2, cx = x + r, archY = y + r;
      for (int j = y - 3; j < y + h + 3; j++) {
         for (int i = x - 3; i < x + w + 3; i++) {
            double d = (j < archY) ? Math.hypot(i + 0.5 - cx, j + 0.5 - archY) : Math.abs(i + 0.5 - cx);
            if (d > r + 3) continue;
            Color c;
            if (d > r + 2) c = INK;
            else if (d > r) c = (i < cx) ? BRASS : BRASS_DARK;                 // gold frame, lit from the left
            else {
               int band = Math.min(2, (j - y) * 3 / h);
               c = NIGHT[band];
            }
            if (j >= y + h) c = (d <= r + 2) ? BRASS_DARK : INK;              // sill
            px(img, i, j, c);
         }
      }
      // stepped towers with lit windows
      Random t = new Random(x);
      int bx = x;
      while (bx < x + w) {
         int bw = 6 + t.nextInt(6), bh = 16 + t.nextInt(26);
         int top = y + h - bh;
         rect(img, bx, top, Math.min(bw, x + w - bx), bh, TOWER);
         rect(img, bx + 2, top - 3, Math.max(1, Math.min(bw - 4, x + w - bx - 2)), 3, TOWER);    // a stepped top
         if (t.nextInt(3) == 0) rect(img, bx + bw / 2, top - 9, 1, 6, TOWER);                   // a spire
         for (int wy = top + 2; wy < y + h - 1; wy += 3) {
            for (int wx = bx + 1; wx < Math.min(bx + bw - 1, x + w); wx += 2) {
               if (t.nextInt(3) == 0) px(img, wx, wy, LIT);
            }
         }
         bx += bw + 1;
      }
      // window bars: one down the middle, one across, and thin rays in the arch
      rect(img, cx, y, 1, h, BRASS_DARK);
      rect(img, x, y + h * 2 / 3, w, 1, BRASS_DARK);
      for (int a = 200; a <= 340; a += 35) {
         double rad = Math.toRadians(a);
         for (int k = 3; k < r; k++) px(img, cx + (int) Math.round(Math.cos(rad) * k), archY + (int) Math.round(Math.sin(rad) * k), BRASS_DARK);
      }
   }

   // the big gold sunburst behind the dealer: thin rays and rings on black
   static void sunburst(BufferedImage img, int cx, int base, int r) {
      for (int y = base - r - 2; y < base; y++) {
         for (int x = cx - r - 2; x <= cx + r + 2; x++) {
            double d = Math.hypot(x + 0.5 - cx, y + 0.5 - base);
            if (d > r + 2) continue;
            double a = Math.toDegrees(Math.atan2(base - y - 0.5, x + 0.5 - cx));   // 0 to 180
            Color c = INK;
            if (d > r) c = (x < cx) ? BRASS : BRASS_DARK;                     // outer ring
            else if (d > r - 2) c = INK;
            else if (Math.abs(d - 44) < 1) c = BRASS_DARK;                     // middle ring
            else if (d < 16) c = (d > 14) ? BRASS : BRASS_DARK;               // the hub
            else if (Math.abs(a % 12 - 6) > 5) c = (d < 44) ? BRASS : BRASS_DARK;   // the rays
            else c = LACQUER;
            px(img, x, y, c);
         }
      }
   }

   // a brass elevator door with an arched floor dial above it (the game moves the needle)
   static void elevator(BufferedImage img, int x, int y) {
      int w = 32, h = WALL_END - 8 - y;
      rect(img, x - 1, y - 1, w + 2, h + 1, INK);
      rect(img, x, y, w, h, BRASS_DARK);
      rect(img, x, y, w, 1, BRASS);
      rect(img, x, y, 1, h, BRASS);
      rect(img, x + 3, y + 3, w - 6, h - 3, INK);
      for (int side = 0; side < 2; side++) {
         int dx = x + 4 + side * 12;
         rect(img, dx, y + 4, 12, h - 4, DOOR);
         rect(img, dx, y + 4, 1, h - 4, BRASS_DARK);
         for (int k = 0; k < 4; k++) {                          // chevrons on each door
            int cy = y + 10 + k * 9;
            for (int i = 0; i < 6; i++) {
               px(img, dx + 2 + i, cy + i / 2, BRASS);
               px(img, dx + 9 - i, cy + i / 2, BRASS);
            }
         }
      }
      rect(img, x + 15, y + 4, 2, h - 4, INK);                  // the gap between the doors
      // the dial: a half circle with tick marks
      int cx = x + w / 2, cy = y - 3;
      for (int j = cy - 11; j <= cy; j++) {
         for (int i = cx - 11; i <= cx + 11; i++) {
            double d = Math.hypot(i - cx, j - cy);
            if (d > 10.5) continue;
            px(img, i, j, d > 9.5 ? BRASS : (d > 8.5 ? INK : new Color(0x2a2016)));
         }
      }
      for (int a = 190; a <= 350; a += 32) {
         double rad = Math.toRadians(a);
         px(img, cx + (int) Math.round(Math.cos(rad) * 7), cy + (int) Math.round(Math.sin(rad) * 7), BRASS_LIGHT);
      }
   }

   // a flat gold column with a stepped top
   static void pilaster(BufferedImage img, int x) {
      rect(img, x - 6, 12, 13, 2, BRASS);
      rect(img, x - 5, 14, 11, 2, BRASS_DARK);
      rect(img, x - 4, 16, 9, 2, BRASS);
      rect(img, x - 4, 18, 9, 78, BRASS_DARK);
      rect(img, x - 4, 18, 1, 78, BRASS);
      rect(img, x + 4, 18, 1, 78, INK);
      rect(img, x, 20, 1, 74, BRASS);
   }

   // a feathery palm in a black lacquer urn with gold flutes, standing against the wall
   static void pottedPlant(BufferedImage img, int cx, int base) {
      int top = base - 22;                                       // the top of the urn
      // fronds: {angle from straight up in degrees, length}, back fronds first
      int[][] fronds = {{-24, 54}, {26, 56}, {-52, 42}, {54, 42}, {-6, 60}, {8, 58}};
      // the palm is painted on its own see-through layer first, so we can give it a dark outline afterwards
      BufferedImage leaves = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
      for (int f = 0; f < fronds.length; f++) {
         double a = Math.toRadians(fronds[f][0]);
         int len = fronds[f][1];
         int side = (fronds[f][0] < 0) ? -1 : 1;
         int lastX = cx, lastY = top;
         for (int s = 0; s <= len; s++) {
            double t = s / (double) len;
            // the frond goes up along its angle, then arches over and hangs down
            int x = cx + (int) Math.round(Math.sin(a) * len * t + side * t * t * 6);
            int y = top - (int) Math.round(Math.cos(a) * len * t) + (int) Math.round(t * t * len * (0.12 + Math.abs(Math.sin(a)) * 0.45));
            px(leaves, x, y, FERN_DARK);                         // the stem
            // a pair of leaflets every few pixels, both hanging down a little, shorter near the tip
            if (s > 6 && s % 3 == 0) {
               double dx = x - lastX, dy = y - lastY;
               double d = Math.max(1, Math.hypot(dx, dy));
               dx = dx / d; dy = dy / d;
               int leafLen = (int) Math.round(2 + 4 * (1 - t));
               for (int pair = 0; pair < 2; pair++) {
                  double nx = -dy, ny = dx;                      // straight out from the stem
                  if (pair == 1) { nx = dy; ny = -dx; }
                  boolean upperLeaf = ny < 0;
                  nx = nx - dx * 0.5;                            // slant back toward the pot
                  ny = ny - dy * 0.5 + 0.7;                      // and droop
                  double n = Math.hypot(nx, ny);
                  Color c = FERN_DARK;
                  if (upperLeaf) c = (side < 0) ? FERN_LIGHT : FERN;   // the light comes from the top-left
                  for (int k = 1; k <= leafLen; k++) {
                     px(leaves, x + (int) Math.round(nx / n * k), y + (int) Math.round(ny / n * k), c);
                  }
               }
            }
            lastX = x; lastY = y;
         }
      }
      pasteWithOutline(img, leaves);
      // shadow on the floor
      for (int i = -9; i < 11; i++) {
         for (int j = 1; j < 3; j++) px(img, cx + i, base + j, mix(new Color(img.getRGB(cx + i, base + j)), Color.BLACK, 0.5f));
      }
      // the urn: a gold rim, a black body that gets narrower, gold flutes, and a stepped gold foot
      rect(img, cx - 10, top, 21, 3, INK);
      rect(img, cx - 9, top + 1, 19, 1, BRASS);
      for (int j = 3; j < 17; j++) {
         int half = 8 - (j - 3) / 4;
         for (int i = -half; i <= half; i++) {
            Color c = new Color(0x141018);
            if ((i + 30) % 3 == 0) c = BRASS_DARK;               // the flutes
            if (i == -half + 1) c = BRASS;                       // light on the left edge
            if (i == -half || i == half) c = INK;
            px(img, cx + i, top + j, c);
         }
      }
      rect(img, cx - 6, top + 17, 13, 2, BRASS);
      rect(img, cx - 6, top + 18, 13, 1, BRASS_DARK);
      rect(img, cx - 8, top + 19, 17, 2, BRASS_DARK);
      rect(img, cx - 8, top + 19, 17, 1, BRASS);
      rect(img, cx - 9, top + 21, 19, 1, INK);
   }

   // the chandelier over the dealer: chain, a brass ring with candles, crystal drops
   // two tiers of candles (the game draws the flames): 3 on top, 7 below
   static final int CHANDELIER_TOP_Y = 28, CHANDELIER_LOW_Y = 46;
   static final int TOP_GAP = 11, LOW_GAP = 12;                   // space between the candles
   static final Color CRYSTAL = new Color(0xd8e2f0);

   // the chandelier is painted on its own see-through layer, then pasted with a dark outline
   // so it stands out from the gold wall behind it
   static void chandelier(BufferedImage img, int cx) {
      BufferedImage layer = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
      chandelierParts(layer, cx);
      pasteWithOutline(img, layer);
   }

   static void chandelierParts(BufferedImage img, int cx) {
      // a ceiling rose and the chain
      rect(img, cx - 6, 9, 13, 2, BRASS_DARK);
      rect(img, cx - 4, 11, 9, 1, BRASS);
      for (int y = 12; y < 20; y++) px(img, cx, y, (y % 3 == 0) ? BRASS : BRASS_DARK);
      // the centre stem with two round knobs
      rect(img, cx - 1, 20, 3, 40, BRASS_DARK);
      rect(img, cx - 1, 20, 1, 40, BRASS);
      disc(img, cx, 36, 3.5, BRASS_DARK);
      disc(img, cx - 1, 35, 1.5, BRASS_LIGHT);
      disc(img, cx, 54, 4.5, BRASS_DARK);
      disc(img, cx - 1, 53, 2, BRASS);
      // the two rings, seen a little from below so they are flat ovals
      goldOval(img, cx, CHANDELIER_TOP_Y + 4, TOP_GAP + 6, 2);
      goldOval(img, cx, CHANDELIER_LOW_Y + 4, LOW_GAP * 3 + 3, 3);
      // crystal swags hanging between the candles of the lower ring, and drops under each candle
      for (int i = -LOW_GAP * 3; i <= LOW_GAP * 3; i++) {
         int sag = (int) Math.round(Math.sin(((i + LOW_GAP * 3) % LOW_GAP) / (double) LOW_GAP * Math.PI) * 3);
         if (i % 2 == 0) px(img, cx + i, CHANDELIER_LOW_Y + 9 + sag, CRYSTAL);
      }
      for (int k = -3; k <= 3; k++) {
         int x = cx + k * LOW_GAP;
         int len = 4 + (3 - Math.abs(k));
         rect(img, x, CHANDELIER_LOW_Y + 8, 1, len, CRYSTAL);
         px(img, x, CHANDELIER_LOW_Y + 8 + len, CARD);
      }
      for (int k = -2; k <= 2; k++) {                            // small drops under the top ring
         rect(img, cx + k * 7, CHANDELIER_TOP_Y + 8, 1, 3, CRYSTAL);
         px(img, cx + k * 7, CHANDELIER_TOP_Y + 11, CARD);
      }
      rect(img, cx, 59, 1, 4, CRYSTAL);                          // the big drop at the bottom
      disc(img, cx, 64, 1.5, CARD);
      // curved gold arms from the stem out to each candle
      for (int k = -3; k <= 3; k++) arm(img, cx, cx + k * LOW_GAP, CHANDELIER_LOW_Y + 6);
      for (int k = -1; k <= 1; k++) arm(img, cx, cx + k * TOP_GAP, CHANDELIER_TOP_Y + 6);
      // candles
      for (int k = -1; k <= 1; k++) candle(img, cx + k * TOP_GAP, CHANDELIER_TOP_Y);
      for (int k = -3; k <= 3; k++) candle(img, cx + k * LOW_GAP, CHANDELIER_LOW_Y);
   }

   // copy every painted pixel of a see-through layer onto the picture,
   // and put a dark pixel next to it wherever the layer is empty (an outline)
   static void pasteWithOutline(BufferedImage img, BufferedImage layer) {
      for (int y = 1; y < img.getHeight() - 1; y++) {
         for (int x = 1; x < img.getWidth() - 1; x++) {
            if (layer.getRGB(x, y) != 0) {
               px(img, x, y, new Color(layer.getRGB(x, y)));
            } else if (layer.getRGB(x - 1, y) != 0 || layer.getRGB(x + 1, y) != 0 || layer.getRGB(x, y - 1) != 0 || layer.getRGB(x, y + 1) != 0) {
               px(img, x, y, INK);
            }
         }
      }
   }

   // a flat gold oval: the front edge bright, the back edge dark
   static void goldOval(BufferedImage img, int cx, int cy, int rx, int ry) {
      for (int i = -rx; i <= rx; i++) {
         int dy = (int) Math.round(Math.sqrt(Math.max(0, 1 - (i / (double) rx) * (i / (double) rx))) * ry);
         px(img, cx + i, cy - dy, BRASS_DARK);
         Color front = BRASS;
         if (i < 0 && i > -rx / 2) front = BRASS_LIGHT;            // a shine on the left of the front edge
         px(img, cx + i, cy + dy, front);
         px(img, cx + i, cy + dy + 1, BRASS);
         px(img, cx + i, cy + dy + 2, BRASS_DARK);
      }
   }

   // one chandelier arm: it dips down from the stem and curls up into the candle's cup
   static void arm(BufferedImage img, int fromX, int toX, int cupY) {
      int dist = Math.abs(toX - fromX);
      for (int s = 0; s <= dist; s++) {
         double t = s / (double) Math.max(1, dist);
         int x = fromX + (int) Math.round((toX - fromX) * t);
         int y = cupY + 2 + (int) Math.round(Math.sin(t * Math.PI) * 4) - (int) Math.round(t * 2);
         px(img, x, y, BRASS);
         px(img, x, y + 1, BRASS_DARK);
      }
   }

   // one white candle standing in a small gold cup; base is the y of the wick
   static void candle(BufferedImage img, int x, int base) {
      rect(img, x, base + 1, 2, 4, CARD);
      rect(img, x + 1, base + 1, 1, 4, CARD_SHADE);
      rect(img, x - 1, base + 5, 4, 1, BRASS_LIGHT);
      px(img, x, base, INK);
   }

   // filled circle helper (used for the floor props)
   static void disc(BufferedImage img, int cx, int cy, double r, Color c) {
      for (int y = (int) (cy - r - 1); y <= cy + r + 1; y++) {
         for (int x = (int) (cx - r - 1); x <= cx + r + 1; x++) {
            if (Math.hypot(x + 0.5 - cx - 0.5, y + 0.5 - cy - 0.5) <= r) px(img, x, y, c);
         }
      }
   }

   static void stud(BufferedImage img, int x, int y) {
      px(img, x, y - 1, BRASS_DARK);
      px(img, x - 1, y, BRASS_DARK);
      px(img, x, y, BRASS);
      px(img, x + 1, y, BRASS_DARK);
      px(img, x, y + 1, INK);
      px(img, x - 1, y - 1, BRASS_LIGHT);
   }

   // a thin brass ellipse ring (top-down betting circle)
   static void ring(BufferedImage img, int cx, int cy, int rx, int ry) {
      for (int y = cy - ry - 1; y <= cy + ry + 1; y++) {
         for (int x = cx - rx - 1; x <= cx + rx + 1; x++) {
            double ex = (x + 0.5 - cx) / rx, ey = (y + 0.5 - cy) / ry;
            double ex2 = (x + 0.5 - cx) / (rx - 1.2), ey2 = (y + 0.5 - cy) / (ry - 1.2);
            boolean in = ex * ex + ey * ey <= 1, inner = ex2 * ex2 + ey2 * ey2 <= 1;
            if (in && !inner) px(img, x, y, (y < cy) ? FELT_PRINT_DIM : FELT_PRINT);
         }
      }
   }

   // the dealer's brass chip rack with one stack per chip value (groupmate's design)
   static void chipTray(BufferedImage img, int x0, int y0) {
      int w = 48, h = 22;
      Graphics2D g = img.createGraphics();
      g.setColor(FELT_DEEP); g.fillRect(x0 + 1, y0 + 2, w, h);              // shadow
      g.setColor(new Color(120, 82, 24)); g.fillRect(x0, y0, w, h);        // brass body
      g.setColor(new Color(34, 20, 10)); g.fillRect(x0 + 1, y0 + 1, w - 2, h - 2);   // recess
      int[] heights = {5, 4, 6, 3, 4};
      for (int i = 0; i < 5; i++) chipStack(g, x0 + 2 + i * 9, y0 + h - 1, heights[i], i);
      g.setColor(new Color(34, 20, 10));
      for (int i = 1; i < 5; i++) g.fillRect(x0 + 1 + i * 9, y0 + 1, 1, 2);   // slot dividers
      g.setColor(new Color(190, 140, 40)); g.fillRect(x0, y0 + h - 3, w, 3);  // front lip
      g.setColor(new Color(245, 205, 90)); g.fillRect(x0, y0 + h - 3, w, 1);
      g.setColor(new Color(240, 190, 60)); g.drawRect(x0, y0, w - 1, h - 1);
      g.dispose();
   }

   // The card shoe, seen from slightly above like the chips: you see its top and its front.
   // A wooden box with brass trim, the deck lying inside, a brass weight holding the cards,
   // and the top card sliding out of a notch in the front.
   static void shoe(BufferedImage img, int x, int y) {
      int w = 34, top = 15, front = 6;          // the top face is 15 px deep, the front face 6 px tall
      int h = top + front;

      // soft shadow on the felt, under the front and right side
      rect(img, x + 2, y + h, w - 1, 2, FELT_DEEP);
      rect(img, x + w, y + 3, 2, h - 1, FELT_DEEP);

      // outline of the whole box
      rect(img, x - 1, y - 1, w + 2, h + 2, INK);

      // top face: wooden rim, lit from the top-left
      rect(img, x, y, w, top, WOOD);
      rect(img, x, y, w, 1, WOOD_SHINE);
      rect(img, x, y + 1, 1, top - 1, WOOD_LIGHT);
      rect(img, x + w - 1, y + 1, 1, top - 1, WOOD_DARK);

      // the opening, and the deck lying in it, darker because it sits in the box's shade
      rect(img, x + 3, y + 2, w - 6, top - 3, INK);
      Color deck = mix(BACK, Color.BLACK, 0.35f), deckLine = mix(BACK_LINE, Color.BLACK, 0.35f);
      for (int j = y + 3; j < y + top - 1; j++) {
         for (int i = x + 4; i < x + w - 4; i++) {
            Color c = deck;
            if (((i - x) + (j - y)) % 4 == 0 || ((i - x) - (j - y) + 64) % 4 == 0) c = deckLine;
            px(img, i, j, c);
         }
      }
      rect(img, x + 4, y + 3, 1, top - 4, CARD_SHADE);              // card edges showing on the left
      rect(img, x + w - 5, y + 3, 1, top - 4, mix(CARD_SHADE, Color.BLACK, 0.3f));   // and on the right, in shade

      // brass weight bar across the back, holding the cards down
      rect(img, x + 4, y + 3, w - 8, 3, BRASS);
      rect(img, x + 4, y + 3, w - 8, 1, BRASS_LIGHT);
      rect(img, x + 4, y + 6, w - 8, 1, BRASS_DARK);
      rect(img, x + w / 2 - 2, y + 4, 4, 1, BRASS_DARK);     // a small handle in the middle

      // front face: darker wood with a brass strip along the top edge
      rect(img, x, y + top, w, front, WOOD_DARK);
      rect(img, x, y + top, w, 1, BRASS);
      rect(img, x, y + top, 1, 1, BRASS_LIGHT);
      px(img, x + 2, y + top + 3, BRASS_DARK);               // screw heads at the corners
      px(img, x + w - 3, y + top + 3, BRASS_DARK);

      // the next card sliding out through a notch in the front, sticking out onto the felt
      int cx = x + w / 2 - 6, cw = 12, cardTop = y + top - 3, cardBottom = y + h + 5;
      rect(img, cx + 1, cardBottom + 1, cw, 1, FELT_DEEP);    // the card's shadow on the felt
      rect(img, cx - 1, cardTop, cw + 2, cardBottom - cardTop + 1, INK);
      rect(img, cx, cardTop, cw, cardBottom - cardTop, CARD);
      for (int j = cardTop + 1; j < cardBottom - 1; j++) {
         for (int i = cx + 1; i < cx + cw - 1; i++) {
            Color c = BACK;
            if (((i - cx) + (j - y)) % 4 == 0 || ((i - cx) - (j - y) + 64) % 4 == 0) c = BACK_LINE;
            px(img, i, j, c);
         }
      }
      rect(img, cx, cardBottom - 1, cw, 1, CARD_SHADE);      // the card's lower edge, in shade
      rect(img, x, y + top, cx - x - 1, 1, BRASS);           // the brass strip runs up to the notch
      rect(img, cx + cw + 1, y + top, x + w - cx - cw - 1, 1, BRASS);
   }

   // =====================================================================
   //  CARDS: 13 ranks x 4 suits, plus the back. Each card is 24 x 32.
   // =====================================================================
   static final int CW = 24, CH = 32;

   static final String[][] SUIT_SMALL = {
      {"...#...", "..###..", ".#####.", "#######", ".##.##.", "...#...", "..###.."},   // spades
      {".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#..."},   // hearts
      {"...#...", "..###..", ".#####.", "#######", ".#####.", "..###..", "...#..."},   // diamonds
      {"..###..", "..###..", "##.#.##", "#######", "##.#.##", "...#...", "..###.."}    // clubs
   };

   static final String[][] SUIT_BIG = {
      {".....#.....", "....###....", "...#####...", "..##+####..", ".##+######.", "###########",
         "###########", ".####.####.", ".....#.....", "....###....", "...#####..."},
      {".###...###.", "#+###.#####", "#+#########", "###########", "###########", ".#########.",
         "..#######..", "...#####...", "....###....", ".....#.....", "..........."},
      {".....#.....", "....###....", "...#+###...", "..#+#####..", ".#########.", "###########",
         ".#########.", "..#######..", "...#####...", "....###....", ".....#....."},
      {"....###....", "...#+###...", "...#####...", ".##.###.##.", "#+#########", "###########",
         ".##..#..##.", ".....#.....", "....###....", "...#####...", "..........."}
   };

   static final String[] CROWN = {"#.#.#", "#####", "#####"};
   static final String[] TIARA = {"..#..", ".###.", "#####"};
   static final String[] FEATHER = {".###.", "#####", "#...."};   // the Jack's cap
   static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

   static BufferedImage makeCards() {
      BufferedImage img = image(CW * 13, CH * 5);
      for (int s = 0; s < 4; s++) {
         for (int r = 0; r < 13; r++) {
            drawCardFace(img, r * CW, s * CH, r, s);
         }
      }
      drawCardBack(img, 0, 4 * CH);
      return img;
   }

   static void cardShape(BufferedImage img, int x, int y, Color fill) {
      for (int j = 0; j < CH; j++) {
         for (int i = 0; i < CW; i++) {
            boolean corner = (i == 0 || i == CW - 1) && (j == 0 || j == CH - 1);
            if (corner) continue;
            boolean edge = i == 0 || j == 0 || i == CW - 1 || j == CH - 1;
            px(img, x + i, y + j, edge ? INK : fill);
         }
      }
   }

   static void drawCardFace(BufferedImage img, int x, int y, int rank, int suit) {
      cardShape(img, x, y, CARD);
      rect(img, x + 1, y + CH - 2, CW - 2, 1, CARD_SHADE);     // bottom edge shade
      rect(img, x + CW - 2, y + 1, 1, CH - 2, CARD_SHADE);     // right edge shade
      boolean red = suit == 1 || suit == 2;
      Color c = red ? SUIT_RED : SUIT_BLACK;
      Color shine = red ? SUIT_RED_SHINE : SUIT_BLACK_SHINE;

      // rank and small suit in the corner (this part stays visible when cards overlap)
      if (rank == 9) {
         // "10" is too wide in a monospace font, so the two digits are drawn closer together
         text(img, "1", x + 1, y + 9, font8, c);
         text(img, "0", x + 7, y + 9, font8, c);
      } else {
         text(img, RANKS[rank], x + 2, y + 9, font8, c);
      }
      sprite(img, SUIT_SMALL[suit], x + 2, y + 11, c, c);

      if (rank >= 10) {
         // face card: a little framed portrait with the suit and a headpiece
         int fx = x + 9, fy = y + 11, fw = 13, fh = 18;
         rect(img, fx, fy, fw, fh, c);
         rect(img, fx + 1, fy + 1, fw - 2, fh - 2, CARD);
         rect(img, fx + 2, fy + 2, fw - 4, fh - 4, CARD_TINT);
         String[] hat = rank == 12 ? CROWN : (rank == 11 ? TIARA : FEATHER);
         sprite(img, hat, fx + 4, fy + 3, BRASS_DARK, BRASS_DARK);
         sprite(img, SUIT_SMALL[suit], fx + 3, fy + 8, c, c);
      } else {
         sprite(img, SUIT_BIG[suit], x + 10, y + 17, c, shine);
      }
   }

   static void drawCardBack(BufferedImage img, int x, int y) {
      cardShape(img, x, y, BACK);
      rect(img, x + 2, y + 2, CW - 4, 1, CARD);
      rect(img, x + 2, y + CH - 3, CW - 4, 1, CARD);
      rect(img, x + 2, y + 2, 1, CH - 4, CARD);
      rect(img, x + CW - 3, y + 2, 1, CH - 4, CARD);
      for (int j = 4; j < CH - 4; j++) {
         for (int i = 4; i < CW - 4; i++) {
            if ((i + j) % 4 == 0 || (i - j + 64) % 4 == 0) px(img, x + i, y + j, BACK_LINE);
         }
      }
      sprite(img, SUIT_SMALL[2], x + CW / 2 - 3, y + CH / 2 - 3, CARD, CARD);
   }

   // =====================================================================
   //  CHIPS: row 0 = small stack chips (14 x 10), row 1 = big button chips (24 x 24)
   //  order: 5 red, 25 green, 100 black, 500 purple
   // =====================================================================
   static final String[] DIGITS = {
      "###", "#.#", "#.#", "#.#", "###",   // 0
      ".#.", "##.", ".#.", ".#.", "###",   // 1
      "##.", "..#", ".#.", "#..", "###",   // 2
      "##.", "..#", ".#.", "..#", "##.",   // 3
      "#.#", "#.#", "###", "..#", "..#",   // 4
      "###", "#..", "##.", "..#", "##.",   // 5
      ".##", "#..", "###", "#.#", "###",   // 6
      "###", "..#", ".#.", ".#.", ".#.",   // 7
      "###", "#.#", "###", "#.#", "###",   // 8
      "###", "#.#", "###", "..#", "##."    // 9
   };

   // the groupmate's chip colors: ring, face, ink (label), spot (edge notches)
   // order: 10 blue, 50 red, 100 green, 500 purple, 1K gold
   static final Color[] CHIP_RING = {new Color(70, 120, 220), new Color(210, 50, 60), new Color(40, 150, 70), new Color(110, 60, 160), new Color(240, 190, 50)};
   static final Color[] CHIP_FACE = {new Color(230, 235, 250), new Color(250, 225, 225), new Color(220, 245, 225), new Color(235, 220, 250), new Color(255, 240, 180)};
   static final Color[] CHIP_INK = {new Color(30, 50, 120), new Color(130, 20, 30), new Color(20, 90, 40), new Color(70, 30, 110), new Color(120, 80, 10)};
   static final Color[] CHIP_SPOT = {Color.WHITE, Color.WHITE, Color.WHITE, Color.WHITE, new Color(90, 55, 10)};
   static final String[] CHIP_LABEL = {"10", "50", "100", "500", "1K"};
   static final String[] LETTER_K = {"#.#", "##.", "#..", "##.", "#.#"};

   // chips.png: row 0 = one stack chip per value (10 x 10), row 1 = big button chips (26 x 26)
   static BufferedImage makeChips() {
      BufferedImage img = image(26 * 5, 10 + 26);
      Graphics2D g = img.createGraphics();
      for (int i = 0; i < 5; i++) {
         chipStack(g, i * 26 + 1, 9, 1, i);
         buttonChip(g, img, i * 26 + 13, 10 + 13, i);
      }
      g.dispose();
      return img;
   }

   static Color mix(Color a, Color b, float t) {
      return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
         (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
   }

   // a stack of n chips seen from a slight angle (groupmate's chipStack design)
   static void chipStack(Graphics2D g, int x, int bottom, int n, int chip) {
      int w = 8, eh = 4, t = 2;
      Color out = new Color(10, 6, 4), side = mix(CHIP_RING[chip], Color.BLACK, 0.35f), dash = CHIP_SPOT[chip];
      for (int i = 0; i < n; i++) {
         int y = bottom - eh - t - i * t;
         g.setColor(out);
         g.fillOval(x - 1, y - 1, w + 2, eh + 2); g.fillOval(x - 1, y + t - 1, w + 2, eh + 2); g.fillRect(x - 1, y + eh / 2, w + 2, t);
         g.setColor(side); g.fillOval(x, y + t, w, eh); g.fillRect(x, y + eh / 2, w, t);
         g.setColor(CHIP_RING[chip]); g.fillRect(x + 1, y + eh, w - 2, t);
         g.setColor(dash); g.fillRect(x + 3, y + eh, 2, t);
         g.setColor(CHIP_RING[chip]); g.fillOval(x, y, w, eh);
         g.setColor(CHIP_FACE[chip]); g.fillOval(x + 2, y + 1, w - 4, eh - 2);
         g.setColor(dash);
         g.fillRect(x + 3, y, 2, 1); g.fillRect(x, y + 1, 1, eh - 2); g.fillRect(x + w - 1, y + 1, 1, eh - 2);
      }
   }

   // a round poker chip for the bet buttons (groupmate's drawChip design)
   static void buttonChip(Graphics2D g, BufferedImage img, int cx, int cy, int chip) {
      int r = 12;
      g.setColor(new Color(15, 8, 4)); g.fillOval(cx - r - 1, cy - r - 1, 2 * r + 2, 2 * r + 2);
      g.setColor(CHIP_RING[chip]); g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
      g.setColor(CHIP_SPOT[chip]);
      for (int k = 0; k < 8; k++) {
         double a = k * Math.PI / 4;
         int px = (int) Math.round(cx + Math.cos(a) * 11), py = (int) Math.round(cy + Math.sin(a) * 11);
         int sz = (k % 2 == 0) ? 3 : 2;
         g.fillRect(px - sz / 2, py - sz / 2, sz, sz);
      }
      g.setColor(mix(CHIP_RING[chip], Color.BLACK, 0.35f)); g.fillOval(cx - 10, cy - 10, 20, 20);
      g.setColor(CHIP_FACE[chip]); g.fillOval(cx - 9, cy - 9, 18, 18);
      // value in tiny 3x5 digits, centered
      String label = CHIP_LABEL[chip];
      int w = label.length() * 4 - 1;
      int lx = cx - w / 2, ly = cy - 2;
      for (int k = 0; k < label.length(); k++) {
         char ch = label.charAt(k);
         String[] glyph = LETTER_K;
         if (ch != 'K') {
            int d = ch - '0';
            glyph = new String[]{DIGITS[d * 5], DIGITS[d * 5 + 1], DIGITS[d * 5 + 2], DIGITS[d * 5 + 3], DIGITS[d * 5 + 4]};
         }
         sprite(img, glyph, lx + k * 4, ly, CHIP_INK[chip], CHIP_INK[chip]);
      }
   }

   // =====================================================================
   //  SIGN: the BLACKJACK marquee for the title screen. Brass frame, dark board,
   //  unlit bulbs every 6 px on the frame (the game lights them), the logo inside.
   //  The image is 170 x 38: a 1 px dark outline around a 168 x 36 sign.
   // =====================================================================
   static final Color SIGN_BOARD = new Color(0x2a1018);

   static BufferedImage makeSign() {
      int w = 168, h = 36;
      BufferedImage img = image(w + 2, h + 2);
      int x = 1, y = 1;
      rect(img, 0, 0, w + 2, h + 2, INK);
      rect(img, x, y, w, h, BRASS);
      rect(img, x, y, w, 1, BRASS_LIGHT);
      rect(img, x, y + h - 1, w, 1, BRASS_DARK);
      rect(img, x + 4, y + 4, w - 8, h - 8, INK);
      rect(img, x + 5, y + 5, w - 10, h - 10, SIGN_BOARD);
      for (int bx = x + 3; bx < x + w - 3; bx += 6) {
         rect(img, bx, y + 1, 2, 2, BRASS_DARK);
         rect(img, bx, y + h - 3, 2, 2, BRASS_DARK);
      }
      for (int by = y + 9; by < y + h - 6; by += 6) {
         rect(img, x + 1, by, 2, 2, BRASS_DARK);
         rect(img, x + w - 3, by, 2, 2, BRASS_DARK);
      }
      BufferedImage logo = makeLogo();
      int lx = x + (w - logo.getWidth()) / 2, ly = y + (h - logo.getHeight()) / 2;
      for (int j = 0; j < logo.getHeight(); j++) {
         for (int i = 0; i < logo.getWidth(); i++) {
            if (filled(logo, i, j)) img.setRGB(lx + i, ly + j, logo.getRGB(i, j));
         }
      }
      return img;
   }

   // =====================================================================
   //  PANEL: a framed board (wood frame, brass corners, dark felt inside)
   //  used by the How to Play and Game Over screens
   // =====================================================================
   static BufferedImage makePanel(int w, int h) {
      BufferedImage img = image(w, h);
      rect(img, 0, 0, w, h, INK);
      rect(img, 1, 1, w - 2, h - 2, WOOD_DARK);
      rect(img, 2, 2, w - 4, h - 4, WOOD);
      rect(img, 2, 2, w - 4, 1, WOOD_SHINE);             // light from above
      rect(img, 2, 3, 1, h - 5, WOOD_LIGHT);
      rect(img, 2, h - 3, w - 4, 1, WOOD_DARK);
      // wood grain
      Random rnd = new Random(5);
      for (int i = 0; i < 70; i++) {
         int x = 4 + rnd.nextInt(w - 12), y = 3 + rnd.nextInt(h - 6);
         boolean onFrame = y < 7 || y > h - 8 || x < 7 || x > w - 8;
         if (onFrame) rect(img, x, y, 2 + rnd.nextInt(3), 1, WOOD_DARK);
      }
      // felt inside
      rect(img, 7, 7, w - 14, h - 14, INK);
      for (int y = 8; y < h - 8; y++) {
         for (int x = 8; x < w - 8; x++) {
            Color c = FELT_SHADOW;
            if ((x * 7 + y * 13) % 17 == 0) c = FELT;
            if (y < 10) c = FELT_DEEP;                    // shadow under the top frame
            px(img, x, y, c);
         }
      }
      // thin brass line printed inside the felt
      rect(img, 11, 12, w - 22, 1, BRASS_DARK);
      rect(img, 11, h - 13, w - 22, 1, BRASS_DARK);
      rect(img, 11, 12, 1, h - 24, BRASS_DARK);
      rect(img, w - 12, 12, 1, h - 24, BRASS_DARK);
      // brass corner plates
      int[][] corners = {{1, 1}, {w - 9, 1}, {1, h - 9}, {w - 9, h - 9}};
      for (int i = 0; i < corners.length; i++) {
         int cx = corners[i][0], cy = corners[i][1];
         rect(img, cx, cy, 8, 8, INK);
         rect(img, cx + 1, cy + 1, 6, 6, BRASS);
         rect(img, cx + 1, cy + 1, 6, 1, BRASS_LIGHT);
         rect(img, cx + 1, cy + 6, 6, 1, BRASS_DARK);
         px(img, cx + 3, cy + 3, BRASS_DARK);             // screw
         px(img, cx + 4, cy + 4, BRASS_DARK);
      }
      return img;
   }

   // =====================================================================
   //  LOGO: "BLACKJACK" in the bold font at 2x, brass bands, ink outline, shadow
   // =====================================================================
   static BufferedImage makeLogo() {
      String word = "BLACKJACK";
      Font f = fontBold.deriveFont(16f);
      int w = textWidth(word, f) + 6, h = 22;
      BufferedImage letters = image(w, h);
      text(letters, word, 2, 16, f, Color.WHITE);

      BufferedImage img = image(w, h + 2);
      // shadow
      for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
         if (filled(letters, x, y)) px(img, x + 1, y + 2, INK);
      }
      // outline
      for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
         if (filled(letters, x, y)) continue;
         if (filled(letters, x - 1, y) || filled(letters, x + 1, y) || filled(letters, x, y - 1) || filled(letters, x, y + 1)) px(img, x, y, INK);
      }
      // letters in brass bands: light on top, darker toward the bottom
      int top = h, bottom = 0;
      for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (filled(letters, x, y)) { top = Math.min(top, y); bottom = Math.max(bottom, y); }
      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            if (!filled(letters, x, y)) continue;
            int band = (y - top) * 4 / (bottom - top + 1);
            Color c = BRASS_LIGHT;
            if (band == 1) c = BRASS_LIGHT;
            if (band == 2) c = BRASS;
            if (band == 3) c = BRASS_DARK;
            if (y == top) c = CARD;
            px(img, x, y, c);
         }
      }
      return img;
   }
}
