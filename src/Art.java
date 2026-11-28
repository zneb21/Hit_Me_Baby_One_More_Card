import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

//Loads the pictures and fonts from the assets folder, once, when the game starts.
//The pictures were made with tools/ArtMaker.java.
public class Art {
   public static BufferedImage table;
   public static BufferedImage tablePlain;   //the same table without the printed rules (for menus)
   public static BufferedImage cards;
   public static BufferedImage chips;
   public static BufferedImage logo;
   public static BufferedImage sign;         //the BLACKJACK marquee on the title screen
   public static BufferedImage panel;

   public static Font small;   //body text (8 px, 1 font pixel = 1 screen pixel)
   public static Font bold;    //buttons and labels
   public static Font big;     //big titles (twice the size)

   public static final int CARD_WIDTH = 24;
   public static final int CARD_HEIGHT = 32;
   private static final String RANKS = "A 2 3 4 5 6 7 8 9 10 J Q K";

   public static void load() throws Exception {
      table = ImageIO.read(open("table.png"));
      tablePlain = ImageIO.read(open("table_plain.png"));
      cards = ImageIO.read(open("cards.png"));
      chips = ImageIO.read(open("chips.png"));
      logo = ImageIO.read(open("logo.png"));
      sign = ImageIO.read(open("sign.png"));
      panel = ImageIO.read(open("panel.png"));
      small = Font.createFont(Font.TRUETYPE_FONT, open("fonts/PlayerSansMono8x8-Classic.ttf")).deriveFont(8f);
      Font boldFont = Font.createFont(Font.TRUETYPE_FONT, open("fonts/PlayerSansMono8x13-Bold.ttf"));
      bold = boldFont.deriveFont(8f);
      big = boldFont.deriveFont(16f);
   }

   //Finds a file in the assets folder. Works when running from the project folder,
   //from the src folder, or from inside the .jar file.
   private static InputStream open(String name) throws Exception {
      String[] folders = {"assets/", "../assets/"};
      for (int i = 0; i < folders.length; i++) {
         File file = new File(folders[i] + name);
         if (file.exists()) {
            return new java.io.FileInputStream(file);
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
      String[] ranks = RANKS.split(" ");
      int column = 0;
      for (int i = 0; i < ranks.length; i++) {
         if (ranks[i].equals(card.getRank())) {
            column = i;
         }
      }
      int row = 0;
      if (card.getSuit().equals("Hearts")) {
         row = 1;
      } else if (card.getSuit().equals("Diamonds")) {
         row = 2;
      } else if (card.getSuit().equals("Clubs")) {
         row = 3;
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
