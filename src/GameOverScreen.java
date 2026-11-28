import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

//Shown when the player runs out of coins: the stats of the game and the last rounds
public class GameOverScreen extends Screen {
   private BlackjackGame game;
   private int botCount;
   private Button againButton = new Button("TRY AGAIN", 168, 247, 80, 18);
   private Button menuButton = new Button("MENU", 254, 247, 58, 18);
   private int tick = 0;

   public GameOverScreen(GamePanel panel, BlackjackGame game) {
      super(panel);
      this.game = game;
      this.botCount = game.getPlayers().size() - 1;
   }

   @Override
   public void update() {
      tick++;
   }

   @Override
   public void draw(Graphics2D g) {
      drawDimmedTable(g);
      int boardX = 80;
      int boardY = 30;
      g.drawImage(Art.panel, boardX, boardY, null);

      //the title slides down when the screen opens
      int drop = 0;
      if (tick < 20) {
         drop = (20 - tick) / 2;
      }
      PixelFont.drawCentered(g, "OUT OF COINS", 240, boardY + 32 - drop, Art.big, Palette.RED);
      PixelFont.drawCentered(g, "The house wins this time.", 240, boardY + 46, Art.small, Palette.CREAM_DIM);

      //stats
      int left = boardX + 40;
      int right = boardX + 280;
      drawStat(g, "ROUNDS PLAYED", "" + game.getRoundNumber(), left, right, boardY + 66);
      drawStat(g, "WINS", "" + game.getWins(), left, right, boardY + 78);
      drawStat(g, "LOSSES", "" + game.getLosses(), left, right, boardY + 90);
      drawStat(g, "PUSHES", "" + game.getPushes(), left, right, boardY + 102);
      drawStat(g, "MOST COINS", "" + game.getBestChips(), left, right, boardY + 114);

      //the last 6 rounds as small colored tags
      PixelFont.draw(g, "LAST ROUNDS", left, boardY + 134, Art.small, Palette.CREAM_DIM);
      ArrayList<RoundResult> history = game.getHistory();
      int start = history.size() - 6;
      if (start < 0) {
         start = 0;
      }
      int x = left;
      for (int i = start; i < history.size(); i++) {
         RoundResult r = history.get(i);
         Color color = Palette.GRAY;
         if (r.isWin()) {
            color = Palette.GREEN;
         } else if (r.isLoss()) {
            color = Palette.RED;
         }
         String text = r.getResult();
         int w = PixelFont.width(g, text, Art.small) + 6;
         g.setColor(Palette.FELT_DEEP);
         g.fillRect(x, boardY + 140, w, 12);
         g.setColor(color);
         g.drawRect(x, boardY + 140, w - 1, 11);
         PixelFont.draw(g, text, x + 3, boardY + 149, Art.small, color);
         x = x + w + 3;
      }

      againButton.draw(g, mouseX, mouseY);
      menuButton.draw(g, mouseX, mouseY);
   }

   //"WINS ........ 5"
   private void drawStat(Graphics2D g, String name, String value, int left, int right, int y) {
      PixelFont.draw(g, name, left, y, Art.small, Palette.CREAM);
      int valueWidth = PixelFont.width(g, value, Art.bold);
      PixelFont.draw(g, value, right - valueWidth, y, Art.bold, Palette.GOLD);
      g.setColor(Palette.BRASS_DARK);
      int dotsStart = left + PixelFont.width(g, name, Art.small) + 4;
      for (int dx = dotsStart; dx < right - valueWidth - 4; dx = dx + 3) {
         g.fillRect(dx, y - 1, 1, 1);
      }
   }

   @Override
   public void click(int x, int y) {
      if (againButton.isClicked(x, y)) {
         panel.setScreen(new TableScreen(panel, new BlackjackGame("YOU", botCount)));
      } else if (menuButton.isClicked(x, y)) {
         panel.setScreen(new TitleScreen(panel));
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) {
         panel.setScreen(new TableScreen(panel, new BlackjackGame("YOU", botCount)));
      } else if (keyCode == KeyEvent.VK_ESCAPE) {
         panel.setScreen(new TitleScreen(panel));
      }
   }
}
