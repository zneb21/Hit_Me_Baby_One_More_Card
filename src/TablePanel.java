import java.awt.*;
import java.util.ArrayList;
import javax.swing.JPanel;

//Draws the blackjack table: the felt, the dealer's cards, the player's cards and the message
public class TablePanel extends JPanel {
   private static final int WIDTH = 900;
   private static final int HEIGHT = 540;
   private static final int CARD_WIDTH = 72;
   private static final int CARD_HEIGHT = 100;
   private static final int CARD_GAP = 38;   //how far apart the cards in a hand are

   //Colors of the table
   private static final Color WOOD = new Color(58, 36, 22);
   private static final Color FELT = new Color(31, 90, 61);
   private static final Color FELT_LINE = new Color(24, 74, 50);
   private static final Color PRINT = new Color(214, 190, 120, 140);   //gold print on the felt
   private static final Color CREAM = new Color(239, 230, 207);
   private static final Color CARD_FACE = new Color(248, 244, 233);
   private static final Color CARD_EDGE = new Color(180, 170, 148);
   private static final Color CARD_RED = new Color(176, 36, 44);
   private static final Color CARD_BLACK = new Color(34, 34, 38);
   private static final Color CARD_BACK = new Color(122, 31, 36);

   private BlackjackGame game;

   public TablePanel(BlackjackGame game) {
      this.game = game;
      setPreferredSize(new Dimension(WIDTH, HEIGHT));
   }

   @Override
   protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D g2 = (Graphics2D) g;

      //Makes the edges of shapes and text smooth
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

      drawTable(g2);

      Dealer dealer = game.getDealer();
      Player player = game.getPlayer();

      //Dealer at the top
      drawLabel(g2, "Dealer", dealer, 50);
      drawHand(g2, dealer.getHand(), 64);

      //Message in the middle
      g2.setColor(CREAM);
      g2.setFont(new Font("Georgia", Font.ITALIC, 22));
      drawCentered(g2, game.getMessage(), 300);

      //Player at the bottom
      drawHand(g2, player.getHand(), 340);
      drawLabel(g2, player.getName(), player, 472);

      if (player.getBet() > 0) {
         drawBetChip(g2, player.getBet(), 290, 390);
      }
   }

   //The wooden rail, the green felt and the rules printed on it
   private void drawTable(Graphics2D g2) {
      g2.setColor(WOOD);
      g2.fillRect(0, 0, WIDTH, HEIGHT);

      g2.setColor(FELT);
      g2.fillRoundRect(16, 16, WIDTH - 32, HEIGHT - 32, 60, 60);
      g2.setColor(FELT_LINE);
      g2.setStroke(new BasicStroke(2));
      g2.drawRoundRect(26, 26, WIDTH - 52, HEIGHT - 52, 50, 50);

      //Curved line and the table rules, like the print on a real table
      g2.setColor(PRINT);
      g2.drawArc(150, -90, 600, 340, 200, 140);
      g2.setFont(new Font("Georgia", Font.BOLD, 17));
      drawCentered(g2, "BLACKJACK PAYS 3 TO 2", 205);
      g2.setFont(new Font("Georgia", Font.PLAIN, 13));
      drawCentered(g2, "Dealer must stand on 17", 228);
      g2.setStroke(new BasicStroke(1));
   }

   //Name and score, for example "Dealer   10 + ?"
   private void drawLabel(Graphics2D g2, String name, Participant person, int y) {
      String text = name;
      if (person.getHand().size() > 0) {
         text = name + "   " + person.getScoreText();   //getScoreText() is different for Player and Dealer
      }
      g2.setColor(CREAM);
      g2.setFont(new Font("Georgia", Font.PLAIN, 16));
      drawCentered(g2, text, y);
   }

   //Draws all the cards of a hand, centered on the table
   private void drawHand(Graphics2D g2, Hand hand, int y) {
      ArrayList<Card> cards = hand.getCards();
      if (cards.size() == 0) {
         return;
      }
      int handWidth = CARD_WIDTH + (cards.size() - 1) * CARD_GAP;
      int x = (WIDTH - handWidth) / 2;

      for (int i = 0; i < cards.size(); i++) {
         Card card = cards.get(i);
         if (card.isFaceUp()) {
            drawCard(g2, card, x, y);
         } else {
            drawCardBack(g2, x, y);
         }
         x = x + CARD_GAP;
      }
   }

   private void drawCard(Graphics2D g2, Card card, int x, int y) {
      drawCardShape(g2, x, y, CARD_FACE);

      if (card.isRed()) {
         g2.setColor(CARD_RED);
      } else {
         g2.setColor(CARD_BLACK);
      }

      //Rank and small suit in the top-left corner
      g2.setFont(new Font("Georgia", Font.BOLD, 19));
      g2.drawString(card.getRank(), x + 7, y + 22);
      g2.setFont(new Font("Serif", Font.PLAIN, 16));
      g2.drawString(card.getSymbol(), x + 8, y + 39);

      //Big suit in the middle
      g2.setFont(new Font("Serif", Font.PLAIN, 42));
      FontMetrics fm = g2.getFontMetrics();
      int symbolX = x + (CARD_WIDTH - fm.stringWidth(card.getSymbol())) / 2;
      g2.drawString(card.getSymbol(), symbolX, y + 78);
   }

   private void drawCardBack(Graphics2D g2, int x, int y) {
      drawCardShape(g2, x, y, CARD_BACK);

      //Thin frame and a pattern of small dots
      g2.setColor(CREAM);
      g2.drawRoundRect(x + 5, y + 5, CARD_WIDTH - 11, CARD_HEIGHT - 11, 6, 6);
      for (int row = 0; row < 8; row++) {
         for (int col = 0; col < 5; col++) {
            g2.fillOval(x + 13 + col * 11, y + 13 + row * 11, 3, 3);
         }
      }
   }

   //A rounded card with a soft shadow under it
   private void drawCardShape(Graphics2D g2, int x, int y, Color color) {
      g2.setColor(new Color(0, 0, 0, 60));
      g2.fillRoundRect(x + 2, y + 3, CARD_WIDTH, CARD_HEIGHT, 10, 10);
      g2.setColor(color);
      g2.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 10, 10);
      g2.setColor(CARD_EDGE);
      g2.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 10, 10);
   }

   //A red casino chip with the bet amount on it
   private void drawBetChip(Graphics2D g2, int amount, int centerX, int centerY) {
      int size = 54;
      int x = centerX - size / 2;
      int y = centerY - size / 2;

      g2.setColor(new Color(0, 0, 0, 60));
      g2.fillOval(x + 2, y + 3, size, size);
      g2.setColor(new Color(168, 38, 43));
      g2.fillOval(x, y, size, size);
      g2.setColor(CREAM);
      g2.setStroke(new BasicStroke(3));
      g2.drawOval(x + 6, y + 6, size - 12, size - 12);
      g2.setStroke(new BasicStroke(1));

      g2.setFont(new Font("Georgia", Font.BOLD, 15));
      FontMetrics fm = g2.getFontMetrics();
      String text = "" + amount;
      g2.drawString(text, centerX - fm.stringWidth(text) / 2, centerY + 5);
   }

   //Draws text in the middle of the table at height y
   private void drawCentered(Graphics2D g2, String text, int y) {
      FontMetrics fm = g2.getFontMetrics();
      int x = (WIDTH - fm.stringWidth(text)) / 2;
      g2.drawString(text, x, y);
   }
}
