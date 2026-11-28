import java.util.Random;

//A computer player. This one plays a normal, sensible game.
//CarefulBot and RiskyBot extend this class and change how they decide.
public class Bot extends Player {
   private static Random random = new Random();

   public Bot(String name, int startingChips, int seat) {
      super(name, startingChips, seat);
   }

   @Override
   public boolean isBot() {
      return true;
   }

   //The word shown under the bot's name on the menu
   public String getStyle() {
      return "NORMAL";
   }

   //Should the bot take another card? dealerCard = value of the dealer's face-up card
   public boolean wantsToHit(int dealerCard) {
      int total = getHand().getTotal();
      if (total >= 17) {
         return false;
      }
      //the dealer often busts when showing a 2 to 6, so stand on 12 or more
      if (total >= 12 && dealerCard >= 2 && dealerCard <= 6) {
         return false;
      }
      return true;
   }

   //How much the bot bets this round: one of the chip values it can afford
   public int chooseBet() {
      int[] choices = {10, 10, 50, 50, 100};
      int amount = choices[random.nextInt(choices.length)];
      if (amount > getChips()) {
         amount = BlackjackGame.MIN_BET;
      }
      return amount;
   }
}
