import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.imageio.ImageIO;

//Loads the pictures and fonts from the assets folder, once, when the game starts.
//The pictures were made with tools/ArtMaker.java.
public class Art {
   //private, so no other class can replace a picture by mistake; they use the getters below
   private static BufferedImage table;
   private static BufferedImage tablePlain;   //the same table without the chip rack and card shoe (for menus)
   private static BufferedImage cards;
   private static BufferedImage chips;
   private static BufferedImage sign;         //the BLACKJACK marquee on the title screen
   private static BufferedImage panel;

   private static Font small;   //body text (8 px, 1 font pixel = 1 screen pixel)
   private static Font bold;    //buttons and labels
   private static Font big;     //big titles (twice the size)

   public static final int CARD_WIDTH = 24;
   public static final int CARD_HEIGHT = 32;
   //the order of the ranks across the card sheet, and of the suits down it
   private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
   private static final String[] SUITS = {"Spades", "Hearts", "Diamonds", "Clubs"};

   public static void load() throws Exception {
      table = ImageIO.read(open("table.png"));
      tablePlain = ImageIO.read(open("table_plain.png"));
      cards = ImageIO.read(open("cards.png"));
      chips = ImageIO.read(open("chips.png"));
      sign = ImageIO.read(open("sign.png"));
      panel = ImageIO.read(open("panel.png"));
      small = Font.createFont(Font.TRUETYPE_FONT, open("fonts/PlayerSansMono8x8-Classic.ttf")).deriveFont(8f);
      Font boldFont = Font.createFont(Font.TRUETYPE_FONT, open("fonts/PlayerSansMono8x13-Bold.ttf"));
      bold = boldFont.deriveFont(8f);
      big = boldFont.deriveFont(16f);
   }

   // ---------------- getters ----------------
   public static BufferedImage getTable() {
      return table;
   }

   public static BufferedImage getTablePlain() {
      return tablePlain;
   }

   public static BufferedImage getSign() {
      return sign;
   }

   public static BufferedImage getPanel() {
      return panel;
   }

   public static Font getSmallFont() {
      return small;
   }

   public static Font getBoldFont() {
      return bold;
   }

   public static Font getBigFont() {
      return big;
   }

   //Finds a file in the assets folder. Works when running from the project folder,
   //from the src folder, or from inside the .jar file.
   private static InputStream open(String name) throws Exception {
      String[] folders = {"assets/", "../assets/"};
      for (int i = 0; i < folders.length; i++) {
         File file = new File(folders[i] + name);
         if (file.exists()) {
            return new FileInputStream(file);
         }
      }
      InputStream inJar = Art.class.getResourceAsStream("/assets/" + name);
      if (inJar == null) {
         throw new Exception("Missing file: assets/" + name);
      }
      return inJar;
   }

   //The picture of one card from the card sheet (13 ranks across, 4 suits down)
   public static BufferedImage card(Card card) {
      if (!card.isFaceUp()) {
         return cardBack();
      }
      int column = 0;
      for (int i = 0; i < RANKS.length; i++) {
         if (RANKS[i].equals(card.getRank())) {
            column = i;
         }
      }
      int row = 0;
      for (int i = 0; i < SUITS.length; i++) {
         if (SUITS[i].equals(card.getSuit())) {
            row = i;
         }
      }
      return cards.getSubimage(column * CARD_WIDTH, row * CARD_HEIGHT, CARD_WIDTH, CARD_HEIGHT);
   }

   public static BufferedImage cardBack() {
      return cards.getSubimage(0, 4 * CARD_HEIGHT, CARD_WIDTH, CARD_HEIGHT);
   }

   //chip number 0 to 4 = 10, 50, 100, 500, 1K
   public static BufferedImage bigChip(int number) {
      return chips.getSubimage(number * 26, 10, 26, 26);
   }

   public static BufferedImage smallChip(int number) {
      return chips.getSubimage(number * 26, 0, 10, 10);
   }
}
