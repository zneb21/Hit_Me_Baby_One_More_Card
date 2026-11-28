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
   static final Color CARPET_DARK = new Color(0x2a0e16);
   static final Color CARPET = new Color(0x3c1420);
   static final Color CARPET_LINE = new Color(0x4e1c28);
   static final Color CARPET_DOT = new Color(0x7a5a2a);
   static final Color CARPET_TEAL = new Color(0x1d4a4c);
   static final Color DRINK = new Color(0xd08a2a);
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
      save(makeTable(false), "table_plain.png");   //for the menu screens: no printed rules
      save(makeCards(), "cards.png");
      save(makeChips(), "chips.png");
      save(makeLogo(), "logo.png");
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
   //  TABLE: carpet, half-moon table, rail, felt, print, bet circles, HUD bar
   // =====================================================================
   static final int CX = 240, TOP = 10, MID = 112, RX = 222, RY = 116, RAIL = 11;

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

   static BufferedImage makeTable(boolean withPrint) {
      BufferedImage img = image(480, 270);
      Random rnd = new Random(21);

      // casino carpet: a diamond lattice with a small medallion in every diamond
      for (int y = 0; y < 270; y++) {
         for (int x = 0; x < 480; x++) {
            px(img, x, y, carpetColor(x, y));
         }
      }

      // a cocktail side table (bottom left) and a potted fern (bottom right)
      sideTable(img, SIDE_TABLE_X, SIDE_TABLE_Y);
      fern(img, 436, 214, rnd);

      // table shadow on the carpet (2 px down)
      for (int y = 0; y < 270; y++) for (int x = 0; x < 480; x++) {
         if (!inTable(x, y, 0) && inTable(x, y - 3, 0)) px(img, x, y, CARPET_DARK);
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

      // printed arc and table rules
      for (int a = 20; a <= 160 && withPrint; a++) {
         double rad = Math.toRadians(a);
         int x = (int) Math.round(CX + 150 * Math.cos(rad));
         int y = (int) Math.round(30 + 82 * Math.sin(rad));
         if (a % 3 != 0) px(img, x, y, FELT_PRINT);
      }
      if (withPrint) {
         String line1 = "BLACKJACK PAYS 3 TO 2";
         text(img, line1, CX - textWidth(line1, font8) / 2, 92, font8, FELT_PRINT);
         String line2 = "DEALER STANDS ON 17";
         text(img, line2, CX - textWidth(line2, font8) / 2, 104, font8, FELT_PRINT_DIM);
      }

      // betting circles for the 5 seats
      int[][] seats = seatSpots();
      for (int i = 0; i < seats.length; i++) ring(img, seats[i][0], seats[i][1], 11, 6);

      // dealer chip tray (left) and card shoe (right)
      chipTray(img, 96, 15);
      shoe(img, 352, 24);

      // HUD bar at the bottom
      rect(img, 0, 240, 480, 30, PANEL);
      rect(img, 0, 240, 480, 1, BRASS_DARK);
      rect(img, 0, 241, 480, 1, BRASS);
      rect(img, 0, 242, 480, 1, WOOD_DARK);
      return img;
   }

   // center of each bet circle, left to right (also used by the game)
   static int[][] seatSpots() {
      return new int[][]{{92, 168}, {164, 196}, {240, 206}, {316, 196}, {388, 168}};
   }

   // the side table candle sits here; the game draws the flickering flame on top
   static final int SIDE_TABLE_X = 46, SIDE_TABLE_Y = 212;

   static Color carpetColor(int x, int y) {
      // darker toward the edges of the room so the table stays the focus
      double ex = (x - 240) / 300.0, ey = (y - 125) / 190.0;
      boolean dim = ex * ex + ey * ey > 1.0;
      int tx = x % 32, ty = y % 32;
      // distance to the nearest diamond center (16,0) or (0,16) of the tile
      int mx1 = Math.abs(tx - 16), my1 = Math.min(ty, 32 - ty);
      int mx2 = Math.min(tx, 32 - tx), my2 = Math.abs(ty - 16);
      int m = Math.min(mx1 + my1, mx2 + my2);
      // distance to the nearest lattice crossing (0,0) or (16,16)
      int cx1 = Math.min(tx, 32 - tx) + Math.min(ty, 32 - ty);
      int cx2 = Math.abs(tx - 16) + Math.abs(ty - 16);
      int cross = Math.min(cx1, cx2);
      boolean line = (tx + ty) % 32 == 0 || (tx - ty + 32) % 32 == 0;

      if (cross <= 1) return dim ? CARPET_LINE : CARPET_DOT;
      if (line) return dim ? CARPET : CARPET_LINE;
      if (m == 0) return dim ? CARPET_LINE : BRASS_DARK;
      if (m == 2) return dim ? CARPET_DARK : CARPET_TEAL;
      if (m == 4 && (tx % 16 == 0 || ty % 16 == 0)) return dim ? CARPET_LINE : CARPET_DOT;
      return dim ? CARPET_DARK : CARPET;
   }

   // filled circle helper (used for the floor props)
   static void disc(BufferedImage img, int cx, int cy, double r, Color c) {
      for (int y = (int) (cy - r - 1); y <= cy + r + 1; y++) {
         for (int x = (int) (cx - r - 1); x <= cx + r + 1; x++) {
            if (Math.hypot(x + 0.5 - cx - 0.5, y + 0.5 - cy - 0.5) <= r) px(img, x, y, c);
         }
      }
   }

   static void sideTable(BufferedImage img, int cx, int cy) {
      disc(img, cx + 2, cy + 3, 18, CARPET_DARK);        // shadow
      disc(img, cx, cy, 18, INK);
      disc(img, cx, cy, 17, WOOD_DARK);
      disc(img, cx, cy, 15.5, WOOD);
      // light on the top-left of the round top
      for (int y = cy - 17; y <= cy + 17; y++) {
         for (int x = cx - 17; x <= cx + 17; x++) {
            double d = Math.hypot(x - cx, y - cy);
            if (d > 13.5 && d <= 15.5 && (x - cx) + (y - cy) < -8) px(img, x, y, WOOD_LIGHT);
         }
      }
      disc(img, cx, cy, 12, BRASS_DARK);                  // brass inlay ring
      disc(img, cx, cy, 11, WOOD);
      // two glasses with a drink
      glass(img, cx - 7, cy - 5);
      glass(img, cx + 6, cy + 4);
      // candle holder and candle (the flame is animated by the game)
      disc(img, cx, cy + 1, 3.5, BRASS);
      disc(img, cx, cy + 1, 2, CARD);
      px(img, cx - 1, cy, BRASS_LIGHT);
   }

   static void glass(BufferedImage img, int cx, int cy) {
      disc(img, cx, cy, 3.5, INK);
      disc(img, cx, cy, 2.8, CARD_SHADE);
      disc(img, cx, cy, 1.8, DRINK);
      px(img, cx - 1, cy - 1, CARD);
   }

   static void fern(BufferedImage img, int cx, int cy, Random rnd) {
      disc(img, cx + 2, cy + 3, 12, CARPET_DARK);        // shadow
      disc(img, cx, cy, 12, INK);
      disc(img, cx, cy, 11, BRASS_DARK);                  // brass planter
      disc(img, cx, cy, 10, BRASS);
      disc(img, cx, cy, 8.5, WOOD_DARK);                  // soil
      // a round leafy bush seen from above: dark leaf clumps, lit from the top-left
      int by = cy - 2;
      for (int k = 0; k < 10; k++) {
         double a = Math.toRadians(k * 36 + 15);
         disc(img, cx + (int) Math.round(Math.cos(a) * 8), by + (int) Math.round(Math.sin(a) * 7), 4.5, INK);
      }
      for (int k = 0; k < 10; k++) {
         double a = Math.toRadians(k * 36 + 15);
         disc(img, cx + (int) Math.round(Math.cos(a) * 8), by + (int) Math.round(Math.sin(a) * 7), 3.8, FERN_DARK);
      }
      disc(img, cx, by, 7, FERN_DARK);
      for (int k = 0; k < 10; k++) {
         double a = Math.toRadians(k * 36 + 15);
         disc(img, cx + (int) Math.round(Math.cos(a) * 8) - 1, by + (int) Math.round(Math.sin(a) * 7) - 1, 2.5, FERN);
      }
      disc(img, cx - 1, by - 1, 4.5, FERN);
      for (int k = 0; k < 10; k++) {
         double a = Math.toRadians(k * 36 + 15);
         if (Math.cos(a) + Math.sin(a) < 0.3) {
            px(img, cx + (int) Math.round(Math.cos(a) * 8) - 2, by + (int) Math.round(Math.sin(a) * 7) - 2, FERN_LIGHT);
         }
      }
      disc(img, cx - 2, by - 2, 1.5, FERN_LIGHT);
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
      // a few loose chips beside the rack
      g.setColor(FELT_DEEP); g.fillOval(x0 + 56, y0 + 15, 26, 5);
      chipStack(g, x0 + 58, y0 + 19, 4, 0);
      chipStack(g, x0 + 68, y0 + 20, 3, 1);
      chipStack(g, x0 + 50, y0 + 21, 1, 2);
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
