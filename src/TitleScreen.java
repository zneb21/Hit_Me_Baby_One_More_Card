import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

//The first screen: logo, menu buttons, and how many bots sit at the table
public class TitleScreen extends Screen {
   private static int botCount = 2;   //remembered when coming back to the menu

   //where the BLACKJACK sign is, and its size without the outline
   private static final int SIGN_X = 155;
   private static final int SIGN_Y = 66;   //just under the chandelier
   private static final int MENU_X = 240 - MenuButton.WIDTH / 2;
   //bot names on seats 1 and 3 move outward so they never touch the buttons
   private static final int LABEL_NUDGE = 14;
   private static final int SIGN_W = 168;
   private static final int SIGN_H = 36;

   private MenuButton playButton = new MenuButton("PLAY", MENU_X, 118);
   private MenuButton howToButton = new MenuButton("HOW TO PLAY", MENU_X, 140);
   private MenuButton quitButton = new MenuButton("QUIT", MENU_X, 162);
   private Button fewerButton = new Button("<", 280, 247, 18, 18);
   private Button moreButton = new Button(">", 326, 247, 18, 18);

   //A game that is only used to show who would sit where (it is never played)
   private BlackjackGame preview;
   private int tick = 0;

   public TitleScreen(GamePanel panel) {
      super(panel);
      preview = new BlackjackGame("YOU", botCount);
   }

   private void changeBots(int change) {
      botCount = botCount + change;
      if (botCount < 0) {
         botCount = 0;
      }
      if (botCount > 4) {
         botCount = 4;
      }
      preview = new BlackjackGame("YOU", botCount);
   }

   private void startGame() {
      panel.setScreen(new TableScreen(panel, new BlackjackGame("YOU", botCount)));
   }

   @Override
   public void update() {
      tick++;
      fewerButton.setEnabled(botCount > 0);
      moreButton.setEnabled(botCount < 4);
   }

   @Override
   public void draw(Graphics2D g) {
      drawRoom(g);

      //the BLACKJACK sign with its light bulbs
      g.drawImage(Art.getSign(), SIGN_X, SIGN_Y, null);
      drawSignBulbs(g);

      playButton.draw(g, mouseX, mouseY);
      howToButton.draw(g, mouseX, mouseY);
      quitButton.draw(g, mouseX, mouseY);

      //bot chooser in the bottom bar
      PixelFont.draw(g, "BOTS AT THE TABLE", 136, 260, Art.getSmallFont(), Palette.CREAM_DIM);
      fewerButton.draw(g, mouseX, mouseY);
      moreButton.draw(g, mouseX, mouseY);
      PixelFont.drawCentered(g, "" + botCount, 312, 264, Art.getBigFont(), Palette.GOLD);

      //light up the seats that will be used
      ArrayList<Player> players = preview.getPlayers();
      for (int i = 0; i < players.size(); i++) {
         Player p = players.get(i);
         int x = TableScreen.SEAT_X[p.getSeat()];
         int y = TableScreen.SEAT_Y[p.getSeat()];
         new ChipStack(50, x, y + 3).draw(g);
         if (p.isBot()) {
            int labelX = x;
            if (p.getSeat() == 1) {
               labelX = x - LABEL_NUDGE;
            } else if (p.getSeat() == 3) {
               labelX = x + LABEL_NUDGE;
            }
            PixelFont.drawCentered(g, p.getName(), labelX, y - 16, Art.getBoldFont(), Palette.CREAM);
            PixelFont.drawCentered(g, ((Bot) p).getStyle(), labelX, y - 7, Art.getSmallFont(), Palette.GRAY);
         } else {
            PixelFont.drawCentered(g, "YOU", x, y - 10, Art.getBoldFont(), Palette.GOLD);
         }
      }
   }

   //Every 4th bulb on the sign is lit, and the lit ones run around the frame (a "chase").
   //The bulbs sit every 6 pixels: along the top, down the right, along the bottom, up the left.
   private void drawSignBulbs(Graphics2D g) {
      ArrayList<Integer> bulbX = new ArrayList<Integer>();
      ArrayList<Integer> bulbY = new ArrayList<Integer>();
      int left = SIGN_X + 1;    //the sign itself starts 1 pixel in, after the dark outline
      int top = SIGN_Y + 1;
      for (int x = 3; x < SIGN_W - 3; x += 6) {
         bulbX.add(left + x);
         bulbY.add(top + 1);
      }
      for (int y = 9; y < SIGN_H - 6; y += 6) {
         bulbX.add(left + SIGN_W - 3);
         bulbY.add(top + y);
      }
      for (int x = SIGN_W - 7; x >= 3; x -= 6) {
         bulbX.add(left + x);
         bulbY.add(top + SIGN_H - 3);
      }
      for (int y = SIGN_H - 9; y >= 9; y -= 6) {
         bulbX.add(left + 1);
         bulbY.add(top + y);
      }

      int step = tick / 6;
      for (int i = 0; i < bulbX.size(); i++) {
         if ((i + step) % 4 == 0) {
            int x = bulbX.get(i);
            int y = bulbY.get(i);
            g.setColor(new Color(255, 220, 140, 60));
            g.fillRect(x - 1, y - 1, 4, 4);   //a small glow around the bulb
            g.setColor(Palette.FLAME_HOT);
            g.fillRect(x, y, 2, 2);
         }
      }
   }

   @Override
   public void click(int x, int y) {
      if (playButton.isClicked(x, y)) {
         startGame();
      } else if (howToButton.isClicked(x, y)) {
         panel.setScreen(new HowToScreen(panel));
      } else if (quitButton.isClicked(x, y)) {
         System.exit(0);
      } else if (fewerButton.isClicked(x, y)) {
         changeBots(-1);
      } else if (moreButton.isClicked(x, y)) {
         changeBots(1);
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
         startGame();
      } else if (keyCode == KeyEvent.VK_LEFT) {
         changeBots(-1);
      } else if (keyCode == KeyEvent.VK_RIGHT) {
         changeBots(1);
      } else if (keyCode == KeyEvent.VK_ESCAPE) {
         System.exit(0);
      }
   }
}
