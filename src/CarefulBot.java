//A bot that is afraid of going bust. It stops taking cards early and bets small.
public class CarefulBot extends Bot {

   public CarefulBot(String name, int startingChips, int seat) {
      super(name, startingChips, seat);
   }

   @Override
   public String getStyle() {
      return "CAREFUL";
   }

   //Only hits on 12 or less
   @Override
   public boolean wantsToHit(int dealerCard) {
      return getHand().getTotal() <= 12;
   }

   @Override
   public int chooseBet() {
      return BlackjackGame.MIN_BET;
   }
}
