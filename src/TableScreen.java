import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;

//The blackjack table where the game is played.
//It reads the game (BlackjackGame) and moves the card and chip pictures to match it.
public class TableScreen extends Screen {
   //Middle of the betting circle of each seat, left to right (same spots as in table.png)
   public static final int[] SEAT_X = {92, 164, 240, 316, 388};
   public static final int[] SEAT_Y = {168, 196, 206, 196, 168};
   private static final int SHOE_X = 357;      //new cards slide out of the card shoe
   private static final int SHOE_Y = 32;
   private static final int TRAY_X = 120;      //the dealer's chip rack
   private static final int TRAY_Y = 28;
   private static final int CARD_GAP = 14;     //how far apart the cards in a hand are
   private static final int[] CHIP_VALUES = {10, 50, 100, 500, 1000};

   private BlackjackGame game;

   //One picture for every card on the table. The key is the Card object from the game.
   private HashMap<Card, CardSprite> cardSprites = new HashMap<Card, CardSprite>();
   private ArrayList<CardSprite> leavingCards = new ArrayList<CardSprite>();
   private HashMap<Player, ChipStack> betStacks = new HashMap<Player, ChipStack>();
   private ArrayList<ChipStack> movingChips = new ArrayList<ChipStack>();
   private ArrayList<Spark> sparks = new ArrayList<Spark>();

   private int currentBet = 50;   //the bet being built with the chip buttons
   private int lastBet = 50;
   private int shownCoins;        //the coin number counts up or down to the real amount
   private int stepTimer = 0;     //frames to wait before the next game.step()
   private int lastPhase;
   private int stampTimer = 0;    //frames since the round ended (for the result stamps)
   private int tick = 0;
   private String message = "";  //a short warning, for example from InvalidBetException
   private int messageTimer = 0;

   private ChipButton[] chipButtons = new ChipButton[5];
   private Button clearButton = new Button("CLEAR", 310, 247, 50, 18);
   private Button dealButton = new Button("DEAL", 366, 247, 50, 18);
   private Button hitButton = new Button("HIT", 160, 247, 46, 18);
   private Button standButton = new Button("STAND", 212, 247, 56, 18);
   private Button doubleButton = new Button("DOUBLE", 274, 247, 62, 18);
   private Button nextButton = new Button("NEXT ROUND", 196, 247, 88, 18);
   private Button menuButton = new Button("MENU", 428, 247, 44, 18);

   public TableScreen(GamePanel panel, BlackjackGame game) {
      super(panel);
      this.game = game;
      this.shownCoins = game.getHuman().getChips();
      this.lastPhase = game.getPhase();
      for (int i = 0; i < chipButtons.length; i++) {
         chipButtons[i] = new ChipButton(CHIP_VALUES[i], i, 148 + i * 30, 242);
      }
   }

   // =====================================================================
   //  BUTTON ACTIONS
   // =====================================================================
   private void deal() {
      try {
         game.startRound(currentBet);
      } catch (InvalidBetException e) {
         showMessage(e.getMessage());
         return;
      }
      lastBet = currentBet;
      stepTimer = 6;

      //every player's bet slides onto their betting circle
      betStacks.clear();
      movingChips.clear();
      ArrayList<Player> players = game.getPlayers();
      for (int i = 0; i < players.size(); i++) {
         Player p = players.get(i);
         int x = SEAT_X[p.getSeat()];
         int y = SEAT_Y[p.getSeat()];
         ChipStack stack;
         if (p.isBot()) {
            stack = new ChipStack(p.getBet(), x, y + 40);   //from the bot's side of the table
         } else {
            stack = new ChipStack(p.getBet(), 220, 262);    //from your chips at the bottom
         }
         stack.moveTo(x, y + 3);
         betStacks.put(p, stack);
      }
   }

   private void doubleDown() {
      try {
         game.doubleDown();
         betStacks.get(game.getHuman()).setAmount(game.getHuman().getBet());
      } catch (InvalidBetException e) {
         showMessage(e.getMessage());
      }
   }

   private void nextRound() {
      if (game.isGameOver()) {
         panel.setScreen(new GameOverScreen(panel, game));
         return;
      }
      game.nextRound();
      betStacks.clear();
      movingChips.clear();
      currentBet = lastBet;
      int coins = game.getHuman().getChips();
      if (currentBet > coins) {
         currentBet = coins - coins % 10;   //the biggest bet you can still afford
      }
   }

   private void addToBet(int value) {
      if (currentBet + value <= game.getHuman().getChips()) {
         currentBet = currentBet + value;
      }
   }

   private void showMessage(String text) {
      message = text;
      messageTimer = 150;
   }

   // =====================================================================
   //  UPDATE (every frame)
   // =====================================================================
   @Override
   public void update() {
      tick++;
      if (messageTimer > 0) {
         messageTimer--;
      }
      updateCoinCounter();

      //When the game is waiting for a bot, the dealer, or the deal, take one step now and then
      int phase = game.getPhase();
      boolean botOrDealer = phase == BlackjackGame.DEALING || phase == BlackjackGame.DEALER_TURN
         || (phase == BlackjackGame.PLAYER_TURNS && !game.isHumanTurn());
      if (botOrDealer) {
         stepTimer--;
         if (stepTimer <= 0) {
            game.step();
            if (phase == BlackjackGame.DEALING) {
               stepTimer = 9;
            } else if (phase == BlackjackGame.DEALER_TURN) {
               stepTimer = 32;
            } else {
               stepTimer = 26;
            }
         }
      }

      if (game.getPhase() != lastPhase) {
         if (game.getPhase() == BlackjackGame.ROUND_OVER) {
            roundEnded();
         }
         lastPhase = game.getPhase();
      }
      if (game.getPhase() == BlackjackGame.ROUND_OVER) {
         stampTimer++;
      }

      syncCards();
      updateMovingThings();
      updateButtons();
   }

   private void updateCoinCounter() {
      int real = game.getHuman().getChips();
      int difference = real - shownCoins;
      int change = Math.abs(difference) / 6;
      if (change < 1) {
         change = 1;
      }
      if (difference > 0) {
         shownCoins = shownCoins + Math.min(change, difference);
      } else if (difference < 0) {
         shownCoins = shownCoins - Math.min(change, -difference);
      }
   }

   //Makes sure there is a picture for every card in the game, and moves it to its spot
   private void syncCards() {
      HashMap<Card, CardSprite> stillUsed = new HashMap<Card, CardSprite>();

      ArrayList<Card> dealerCards = game.getDealer().getHand().getCards();
      for (int i = 0; i < dealerCards.size(); i++) {
         placeCard(dealerCards.get(i), handX(240, dealerCards.size(), i), 26, stillUsed);
      }
      ArrayList<Player> players = game.getPlayers();
      for (int p = 0; p < players.size(); p++) {
         Player player = players.get(p);
         ArrayList<Card> cards = player.getHand().getCards();
         for (int i = 0; i < cards.size(); i++) {
            placeCard(cards.get(i), handX(SEAT_X[player.getSeat()], cards.size(), i), SEAT_Y[player.getSeat()] - 52, stillUsed);
         }
      }

      //cards from the last round slide off the table
      for (Card card : cardSprites.keySet()) {
         if (!stillUsed.containsKey(card)) {
            CardSprite old = cardSprites.get(card);
            old.moveTo(-40, 60);
            leavingCards.add(old);
         }
      }
      cardSprites = stillUsed;
   }

   private void placeCard(Card card, int x, int y, HashMap<Card, CardSprite> stillUsed) {
      CardSprite sprite = cardSprites.get(card);
      if (sprite == null) {
         sprite = new CardSprite(card, SHOE_X, SHOE_Y);   //a new card starts at the shoe
      }
      sprite.moveTo(x, y);
      stillUsed.put(card, sprite);
   }

   //Left side of card number 'index' in a hand that is centered on centerX
   private int handX(int centerX, int cardCount, int index) {
      int handWidth = Art.CARD_WIDTH + (cardCount - 1) * CARD_GAP;
      return centerX - handWidth / 2 + index * CARD_GAP;
   }

   private void updateMovingThings() {
      for (CardSprite sprite : cardSprites.values()) {
         sprite.update();
      }
      for (int i = leavingCards.size() - 1; i >= 0; i--) {
         leavingCards.get(i).update();
         if (leavingCards.get(i).hasArrived()) {
            leavingCards.remove(i);
         }
      }
      for (ChipStack stack : betStacks.values()) {
         stack.update();
      }
      for (int i = movingChips.size() - 1; i >= 0; i--) {
         movingChips.get(i).update();
         if (movingChips.get(i).isFinished()) {
            movingChips.remove(i);
         }
      }
      for (int i = sparks.size() - 1; i >= 0; i--) {
         sparks.get(i).update();
         if (sparks.get(i).isDead()) {
            sparks.remove(i);
         }
      }
   }

   //The round just ended: chips go to the dealer or come back with winnings
   private void roundEnded() {
      stampTimer = 0;
      ArrayList<Player> players = game.getPlayers();
      for (int i = 0; i < players.size(); i++) {
         Player p = players.get(i);
         String result = p.getResult();
         int x = SEAT_X[p.getSeat()];
         int y = SEAT_Y[p.getSeat()];
         ChipStack stack = betStacks.get(p);

         if (result.equals("LOSE") || result.equals("BUST")) {
            stack.moveAway(TRAY_X, TRAY_Y);   //the dealer takes the bet
            betStacks.remove(p);
            movingChips.add(stack);
         } else if (result.equals("WIN") || result.equals("BLACKJACK")) {
            int winnings = p.getBet();
            if (result.equals("BLACKJACK")) {
               winnings = p.getBet() * 3 / 2;
            }
            ChipStack payout = new ChipStack(winnings, TRAY_X, TRAY_Y);
            payout.moveTo(x + 12, y + 3);   //the dealer pays next to the bet
            movingChips.add(payout);
         }
      }

      Player human = game.getHuman();
      if (human.getResult().equals("BLACKJACK")) {
         burst(SEAT_X[2], SEAT_Y[2] - 40, 70);
      } else if (human.getResult().equals("WIN")) {
         burst(SEAT_X[2], SEAT_Y[2] - 40, 30);
      }
   }

   //A burst of little sparks flying up and falling down
   private void burst(int x, int y, int count) {
      Color[] colors = {Palette.GOLD, Palette.CREAM, Palette.BRASS, Palette.FLAME};
      for (int i = 0; i < count; i++) {
         double angle = Math.random() * Math.PI * 2;
         double speed = 0.5 + Math.random() * 1.8;
         float speedX = (float) (Math.cos(angle) * speed);
         float speedY = (float) (Math.sin(angle) * speed - 1.2);
         sparks.add(new Spark(x, y, speedX, speedY, 30 + (int) (Math.random() * 30), colors[i % colors.length]));
      }
   }

   private void updateButtons() {
      int coins = game.getHuman().getChips();
      for (int i = 0; i < chipButtons.length; i++) {
         chipButtons[i].setEnabled(currentBet + chipButtons[i].getValue() <= coins);
      }
      clearButton.setEnabled(currentBet > 0);
      dealButton.setEnabled(currentBet >= BlackjackGame.MIN_BET);
      doubleButton.setEnabled(game.canDoubleDown());
      if (game.isGameOver()) {
         nextButton.setLabel("RESULTS");
      } else {
         nextButton.setLabel("NEXT ROUND");
      }
   }

   // =====================================================================
   //  DRAW (every frame)
   // =====================================================================
   @Override
   public void draw(Graphics2D g) {
      g.drawImage(Art.table, 0, 0, null);
      panel.getAmbience().draw(g);

      for (int i = 0; i < leavingCards.size(); i++) {
         leavingCards.get(i).draw(g);
      }
      drawDealer(g);
      ArrayList<Player> players = game.getPlayers();
      for (int i = 0; i < players.size(); i++) {
         drawPlayer(g, players.get(i));
      }
      for (int i = 0; i < movingChips.size(); i++) {
         movingChips.get(i).draw(g);
      }
      if (game.getPhase() == BlackjackGame.ROUND_OVER) {
         for (int i = 0; i < players.size(); i++) {
            drawStamp(g, players.get(i), i);
         }
      }
      for (int i = 0; i < sparks.size(); i++) {
         sparks.get(i).draw(g);
      }
      if (messageTimer > 0) {
         drawMessage(g);
      }
      drawBottomBar(g);
   }

   private void drawDealer(Graphics2D g) {
      Dealer dealer = game.getDealer();
      drawCards(g, dealer.getHand());
      if (dealer.getHand().size() > 0) {
         String text = "DEALER  " + dealer.getScoreText();   //Dealer hides the face-down card here
         Color color = Palette.CREAM;
         if (dealer.getHand().isBust()) {
            text = "DEALER BUST";
            color = Palette.RED;
         } else if (dealer.getHand().isBlackjack() && !dealer.getHand().hasHiddenCard()) {
            text = "DEALER BLACKJACK";
            color = Palette.GOLD;
         }
         PixelFont.drawCentered(g, text, 240, 70, Art.bold, color);
      }
   }

   private void drawPlayer(Graphics2D g, Player p) {
      int x = SEAT_X[p.getSeat()];
      int y = SEAT_Y[p.getSeat()];

      //bet: the chips on the circle, or the bet you are building right now
      ChipStack stack = betStacks.get(p);
      if (stack != null) {
         stack.draw(g);
      } else if (p == game.getHuman() && game.getPhase() == BlackjackGame.BETTING && currentBet > 0) {
         new ChipStack(currentBet, x, y + 3).draw(g);
      }

      //name, in gold for you; a bouncing arrow shows whose turn it is
      Color nameColor = Palette.CREAM_DIM;
      if (!p.isBot()) {
         nameColor = Palette.GOLD;
      }
      //before the deal the name sits just above the betting circle; with cards it moves above them
      int nameY = y - 56;
      if (p.getHand().size() == 0) {
         nameY = y - 12;
      }
      PixelFont.drawCentered(g, p.getName(), x, nameY, Art.bold, nameColor);
      if (game.getCurrentPlayer() == p) {
         int bob = (int) Math.round(Math.sin(tick * 0.15) * 1.5);
         drawArrow(g, x, nameY - 14 + bob);
      }

      drawCards(g, p.getHand());

      //the hand total in a small badge next to the name
      if (p.getHand().size() > 0) {
         String total = "" + p.getHand().getTotal();
         Color color = Palette.CREAM;
         if (p.getHand().isBust()) {
            color = Palette.RED;
         } else if (p.getHand().getTotal() == 21) {
            color = Palette.GOLD;
         }
         int badgeX = x + PixelFont.width(g, p.getName(), Art.bold) / 2 + 4;
         drawBadge(g, total, badgeX, nameY - 9, color);
      }
   }

   private void drawCards(Graphics2D g, Hand hand) {
      ArrayList<Card> cards = hand.getCards();
      for (int i = 0; i < cards.size(); i++) {
         CardSprite sprite = cardSprites.get(cards.get(i));
         if (sprite != null) {
            sprite.draw(g);
         }
      }
   }

   private void drawBadge(Graphics2D g, String text, int x, int y, Color color) {
      int w = PixelFont.width(g, text, Art.bold) + 5;
      g.setColor(Palette.FELT_DEEP);
      g.fillRect(x, y, w, 11);
      g.setColor(Palette.BRASS_DARK);
      g.drawRect(x, y, w - 1, 10);
      PixelFont.draw(g, text, x + 3, y + 9, Art.bold, color);
   }

   private void drawArrow(Graphics2D g, int x, int y) {
      g.setColor(Palette.INK);
      g.fillRect(x - 3, y - 1, 7, 1);
      g.setColor(Palette.GOLD);
      g.fillRect(x - 2, y, 5, 1);
      g.fillRect(x - 1, y + 1, 3, 1);
      g.fillRect(x, y + 2, 1, 1);
   }

   //The result of a player's hand, dropping onto the table one seat after another
   private void drawStamp(Graphics2D g, Player p, int order) {
      int age = stampTimer - order * 8;
      if (age < 0 || p.getResult().equals("")) {
         return;
      }
      int drop = 0;
      if (age < 6) {
         drop = 6 - age;
      }
      String text = p.getResult();
      Color color = Palette.RED;
      if (text.equals("WIN")) {
         color = Palette.GREEN;
      } else if (text.equals("BLACKJACK")) {
         color = Palette.GOLD;
      } else if (text.equals("PUSH")) {
         color = Palette.CREAM_DIM;
      }
      int x = SEAT_X[p.getSeat()];
      int y = SEAT_Y[p.getSeat()] - 10 - drop;
      int w = PixelFont.width(g, text, Art.bold) + 10;
      g.setColor(Palette.INK);
      g.fillRect(x - w / 2 - 1, y - 8, w + 2, 15);
      g.setColor(color);
      g.drawRect(x - w / 2, y - 7, w - 1, 12);
      PixelFont.drawCentered(g, text, x, y + 3, Art.bold, color);
   }

   private void drawMessage(Graphics2D g) {
      int w = PixelFont.width(g, message, Art.small) + 12;
      g.setColor(Palette.INK);
      g.fillRect(240 - w / 2, 116, w, 15);
      g.setColor(Palette.RED);
      g.drawRect(240 - w / 2, 116, w - 1, 14);
      PixelFont.drawCentered(g, message, 240, 127, Art.small, Palette.CREAM);
   }

   private void drawBottomBar(Graphics2D g) {
      //coins and bet on the left
      g.drawImage(Art.smallChip(4), 8, 245, null);
      PixelFont.draw(g, "" + shownCoins, 22, 254, Art.bold, Palette.GOLD);
      int bet = currentBet;
      if (game.getPhase() != BlackjackGame.BETTING) {
         bet = game.getHuman().getBet();
      }
      PixelFont.draw(g, "BET " + bet, 8, 265, Art.small, Palette.CREAM_DIM);

      int phase = game.getPhase();
      if (phase == BlackjackGame.BETTING) {
         for (int i = 0; i < chipButtons.length; i++) {
            chipButtons[i].draw(g, mouseX, mouseY);
         }
         clearButton.draw(g, mouseX, mouseY);
         dealButton.draw(g, mouseX, mouseY);
      } else if (game.isHumanTurn()) {
         hitButton.draw(g, mouseX, mouseY);
         standButton.draw(g, mouseX, mouseY);
         doubleButton.draw(g, mouseX, mouseY);
      } else if (phase == BlackjackGame.ROUND_OVER) {
         nextButton.draw(g, mouseX, mouseY);
      } else {
         PixelFont.drawCentered(g, statusText(), 240, 259, Art.small, Palette.CREAM_DIM);
      }
      menuButton.draw(g, mouseX, mouseY);
   }

   //What is happening while you wait
   private String statusText() {
      int phase = game.getPhase();
      if (phase == BlackjackGame.DEALING) {
         return "DEALING...";
      }
      if (phase == BlackjackGame.DEALER_TURN) {
         return "DEALER'S TURN";
      }
      Player current = game.getCurrentPlayer();
      if (current != null) {
         return current.getName() + " IS THINKING...";
      }
      return "";
   }

   // =====================================================================
   //  INPUT
   // =====================================================================
   @Override
   public void click(int x, int y) {
      int phase = game.getPhase();
      if (menuButton.isClicked(x, y)) {
         panel.setScreen(new TitleScreen(panel));
         return;
      }
      if (phase == BlackjackGame.BETTING) {
         for (int i = 0; i < chipButtons.length; i++) {
            if (chipButtons[i].isClicked(x, y)) {
               addToBet(chipButtons[i].getValue());
            }
         }
         if (clearButton.isClicked(x, y)) {
            currentBet = 0;
         } else if (dealButton.isClicked(x, y)) {
            deal();
         }
      } else if (game.isHumanTurn()) {
         if (hitButton.isClicked(x, y)) {
            game.hit();
         } else if (standButton.isClicked(x, y)) {
            game.stand();
         } else if (doubleButton.isClicked(x, y)) {
            doubleDown();
         }
      } else if (phase == BlackjackGame.ROUND_OVER && nextButton.isClicked(x, y)) {
         nextRound();
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      int phase = game.getPhase();
      if (keyCode == KeyEvent.VK_ESCAPE) {
         panel.setScreen(new TitleScreen(panel));
      } else if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) {
         if (phase == BlackjackGame.BETTING) {
            deal();
         } else if (phase == BlackjackGame.ROUND_OVER) {
            nextRound();
         }
      } else if (keyCode == KeyEvent.VK_H) {
         game.hit();
      } else if (keyCode == KeyEvent.VK_S) {
         game.stand();
      } else if (keyCode == KeyEvent.VK_D && game.canDoubleDown()) {
         doubleDown();
      }
   }
}
