//The person playing the game
public class Player extends Participant {
   private int chips;
   private int bet;

   public Player(String name, int startingChips) {
      super(name);
      this.chips = startingChips;
      this.bet = 0;
   }

   public int getChips() {
      return chips;
   }

   public int getBet() {
      return bet;
   }

   //Take the bet out of the player's chips. Throws an exception if the bet is not allowed.
   public void placeBet(int amount) throws InvalidBetException {
      if (amount <= 0) {
         throw new InvalidBetException("Place a bet first by clicking the chips.");
      }
      if (amount > chips) {
         throw new InvalidBetException("You only have " + chips + " chips.");
      }
      chips = chips - amount;
      bet = amount;
   }

   //Double down: pay the same bet again
   public void doubleBet() throws InvalidBetException {
      if (bet > chips) {
         throw new InvalidBetException("You need " + bet + " more chips to double down.");
      }
      chips = chips - bet;
      bet = bet * 2;
   }

   //Add the winnings at the end of a round (this already includes the bet given back)
   public void collect(int amount) {
      chips = chips + amount;
   }

   public void resetChips(int amount) {
      chips = amount;
      bet = 0;
   }

   //The player can keep hitting while the total is under 21
   @Override
   public boolean canHit() {
      return getHand().getTotal() < 21;
   }
}
