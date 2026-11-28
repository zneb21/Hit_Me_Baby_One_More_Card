import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

//The rules on a wooden board, one page at a time. Each page shows pictures
//(cards, buttons, keys and result stamps) instead of long paragraphs.
public class HowToScreen extends Screen {
   private static final String[] TITLES = {"THE GOAL", "CARD VALUES", "YOUR TURN", "THE TABLE", "PAYOUTS"};
   private static final int BOARD_X = 80;
   private static final int BOARD_Y = 30;

   private int page = 0;
   private ArrowButton backArrow = new ArrowButton(false, 54, 108);
   private ArrowButton nextArrow = new ArrowButton(true, 406, 108);
   private Button menuButton = new Button("MENU", 212, 247, 56, 18);

   public HowToScreen(GamePanel panel) {
      super(panel);
   }

   @Override
   public void update() {
      backArrow.setEnabled(page > 0);
      nextArrow.setEnabled(page < TITLES.length - 1);
   }

   @Override
   public void draw(Graphics2D g) {
      drawDimmedTable(g);
      g.drawImage(Art.panel, BOARD_X, BOARD_Y, null);
      PixelFont.drawCentered(g, TITLES[page], 240, BOARD_Y + 28, Art.big, Palette.GOLD);

      if (page == 0) {
         drawGoalPage(g);
      } else if (page == 1) {
         drawCardsPage(g);
      } else if (page == 2) {
         drawTurnPage(g);
      } else if (page == 3) {
         drawTablePage(g);
      } else {
         drawPayoutPage(g);
      }

      //page dots
      for (int i = 0; i < TITLES.length; i++) {
         if (i == page) {
            g.setColor(Palette.GOLD);
         } else {
            g.setColor(Palette.BRASS_DARK);
         }
         g.fillRect(240 - TITLES.length * 5 + i * 10, BOARD_Y + 170, 6, 3);
      }

      backArrow.draw(g, mouseX, mouseY);
      nextArrow.draw(g, mouseX, mouseY);
      menuButton.draw(g, mouseX, mouseY);
      PixelFont.drawCentered(g, (page + 1) + " / " + TITLES.length, 240, 238, Art.small, Palette.GRAY);
   }

   // ---------------- the pages ----------------

   //An example: the dealer has 17, you have 19, so you win
   private void drawGoalPage(Graphics2D g) {
      PixelFont.draw(g, "DEALER", 104, 88, Art.bold, Palette.CREAM_DIM);
      drawCard(g, "10", "Spades", 168, 70);
      drawCard(g, "7", "Hearts", 182, 70);
      PixelFont.draw(g, "= 17", 214, 90, Art.bold, Palette.CREAM);

      PixelFont.draw(g, "YOU", 104, 126, Art.bold, Palette.GOLD);
      drawCard(g, "K", "Diamonds", 168, 108);
      drawCard(g, "9", "Clubs", 182, 108);
      PixelFont.draw(g, "= 19", 214, 128, Art.bold, Palette.CREAM);
      drawStamp(g, "WIN", Palette.GREEN, 270, 115, 48);

      drawBullet(g, "CLOSEST TO 21 WINS", Palette.GOLD, 104, 160);
      drawBullet(g, "OVER 21 = BUST, YOU LOSE", Palette.RED, 104, 172);
      drawBullet(g, "SAME TOTAL = PUSH, BET BACK", Palette.CREAM_DIM, 104, 184);
   }

   private void drawCardsPage(Graphics2D g) {
      String[] ranks = {"4", "10", "Q", "A"};
      String[] suits = {"Clubs", "Diamonds", "Spades", "Hearts"};
      String[] values = {"4", "10", "10", "1 OR 11"};
      for (int i = 0; i < ranks.length; i++) {
         int centerX = 126 + i * 76;
         drawCard(g, ranks[i], suits[i], centerX - 12, 68);
         PixelFont.drawCentered(g, values[i], centerX, 114, Art.bold, Palette.GOLD);
      }
      drawDottedLine(g, 104, 124, 272);

      drawCard(g, "A", "Spades", 112, 134);
      drawCard(g, "K", "Hearts", 126, 134);
      PixelFont.draw(g, "=", 160, 154, Art.bold, Palette.CREAM);
      drawStamp(g, "BLACKJACK", Palette.GOLD, 176, 141, 90);
      PixelFont.draw(g, "ON YOUR FIRST TWO CARDS", 176, 168, Art.small, Palette.CREAM);
      PixelFont.draw(g, "PAYS 3 TO 2", 176, 180, Art.small, Palette.GOLD);
   }

   private void drawTurnPage(Graphics2D g) {
      String[] buttons = {"HIT", "STAND", "DOUBLE"};
      String[] keys = {"H", "S", "D"};
      String[] meanings = {"TAKE ONE MORE CARD", "KEEP YOUR HAND", "2X BET + ONE CARD"};
      for (int i = 0; i < buttons.length; i++) {
         int y = 70 + i * 24;
         new Button(buttons[i], 104, y, 58, 16).draw(g, -1, -1);
         drawKey(g, keys[i], 172, y + 2);
         PixelFont.draw(g, meanings[i], 194, y + 11, Art.small, Palette.CREAM);
      }
      drawDottedLine(g, 104, 146, 272);
      drawKey(g, "SPACE", 104, 154);
      PixelFont.draw(g, "DEAL / NEXT ROUND", 164, 163, Art.small, Palette.CREAM);
      drawKey(g, "ESC", 104, 172);
      PixelFont.draw(g, "BACK TO THE MENU", 164, 181, Art.small, Palette.CREAM);
   }

   private void drawTablePage(Graphics2D g) {
      PixelFont.draw(g, "DEALER", 104, 76, Art.bold, Palette.GOLD);
      PixelFont.draw(g, "DRAWS ON 16, STANDS ON 17", 104, 88, Art.small, Palette.CREAM);

      PixelFont.draw(g, "BOTS", 104, 108, Art.bold, Palette.GOLD);
      String[] names = {"RUBY", "OTTO", "MAE", "JUNO"};
      String[] styles = {"CAREFUL", "RISKY", "NORMAL", "RISKY"};
      String[] meanings = {"STOPS AT 13", "DRAWS TO 18", "PLAYS SMART", "DRAWS TO 18"};
      for (int i = 0; i < names.length; i++) {
         int y = 114 + i * 15;
         PixelFont.draw(g, names[i], 104, y + 10, Art.bold, Palette.CREAM);
         Color color = Palette.CREAM_DIM;
         if (styles[i].equals("CAREFUL")) {
            color = Palette.GREEN;
         } else if (styles[i].equals("RISKY")) {
            color = Palette.RED;
         }
         drawStamp(g, styles[i], color, 148, y, 66);
         PixelFont.draw(g, meanings[i], 222, y + 10, Art.small, Palette.CREAM_DIM);
      }
   }

   private void drawPayoutPage(Graphics2D g) {
      String[] results = {"WIN", "BLACKJACK", "PUSH", "BUST"};
      Color[] colors = {Palette.GREEN, Palette.GOLD, Palette.CREAM_DIM, Palette.RED};
      String[] changes = {"+50", "+75", "BACK", "-50"};
      for (int i = 0; i < results.length; i++) {
         int y = 68 + i * 22;
         drawStamp(g, results[i], colors[i], 104, y, 90);
         PixelFont.draw(g, "BET 50", 214, y + 10, Art.small, Palette.CREAM_DIM);
         drawArrowRight(g, 270, y + 6);
         PixelFont.draw(g, changes[i], 288, y + 10, Art.bold, colors[i]);
      }
      g.drawImage(Art.smallChip(4), 104, 162, null);
      PixelFont.draw(g, "START: 500   SMALLEST BET: 10", 118, 171, Art.small, Palette.CREAM);
   }

   // ---------------- small drawing helpers ----------------

   private void drawCard(Graphics2D g, String rank, String suit, int x, int y) {
      g.setColor(Palette.INK);
      g.fillRect(x + 1, y + 2, Art.CARD_WIDTH - 1, Art.CARD_HEIGHT - 1);
      g.drawImage(Art.card(new Card(rank, suit)), x, y, null);
   }

   //A result stamp like the ones on the table
   private void drawStamp(Graphics2D g, String text, Color color, int x, int y, int width) {
      g.setColor(Palette.INK);
      g.fillRect(x, y, width, 14);
      g.setColor(color);
      g.drawRect(x + 1, y + 1, width - 3, 11);
      PixelFont.drawCentered(g, text, x + width / 2, y + 10, Art.bold, color);
   }

   //A keyboard key
   private void drawKey(Graphics2D g, String text, int x, int y) {
      int width = PixelFont.width(g, text, Art.small) + 8;
      g.setColor(Palette.INK);
      g.fillRect(x - 1, y - 1, width + 2, 14);
      g.setColor(Palette.CREAM_DIM);
      g.fillRect(x, y, width, 12);
      g.setColor(Palette.CREAM);
      g.fillRect(x, y, width, 1);
      g.setColor(Palette.GRAY);
      g.fillRect(x, y + 10, width, 2);
      g.setColor(Palette.INK);
      g.setFont(Art.small);
      g.drawString(text, x + 4, y + 9);
   }

   private void drawBullet(Graphics2D g, String text, Color color, int x, int y) {
      g.setColor(color);
      g.fillRect(x, y - 5, 4, 4);
      PixelFont.draw(g, text, x + 10, y, Art.small, Palette.CREAM);
   }

   private void drawDottedLine(Graphics2D g, int x, int y, int length) {
      g.setColor(Palette.BRASS_DARK);
      for (int i = 0; i < length; i = i + 3) {
         g.fillRect(x + i, y, 1, 1);
      }
   }

   private void drawArrowRight(Graphics2D g, int x, int y) {
      g.setColor(Palette.BRASS);
      g.fillRect(x, y, 8, 1);
      g.fillRect(x + 6, y - 2, 1, 5);
      g.fillRect(x + 7, y - 1, 1, 3);
   }

   // ---------------- input ----------------

   @Override
   public void click(int x, int y) {
      if (backArrow.isClicked(x, y)) {
         page--;
      } else if (nextArrow.isClicked(x, y)) {
         page++;
      } else if (menuButton.isClicked(x, y)) {
         panel.setScreen(new TitleScreen(panel));
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (keyCode == KeyEvent.VK_LEFT && page > 0) {
         page--;
      } else if ((keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_SPACE) && page < TITLES.length - 1) {
         page++;
      } else if (keyCode == KeyEvent.VK_ESCAPE) {
         panel.setScreen(new TitleScreen(panel));
      }
   }
}
