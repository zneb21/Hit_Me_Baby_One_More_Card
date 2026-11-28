import java.util.ArrayList;

//The cards that a player or the dealer is holding
public class Hand {
   private ArrayList<Card> cards = new ArrayList<Card>();

   public void addCard(Card card) {
      cards.add(card);
   }

   //Returns a copy, so code outside this class cannot change the hand
   public ArrayList<Card> getCards() {
      return new ArrayList<Card>(cards);
   }

   public int size() {
      return cards.size();
   }

   public void clear() {
      cards.clear();
   }

   //Total of every card
   public int getTotal() {
      return calculateTotal(false);
   }

   //Total of the cards that are face up only (used for the dealer)
   public int getVisibleTotal() {
      return calculateTotal(true);
   }

   private int calculateTotal(boolean onlyFaceUp) {
      int total = 0;
      int aces = 0;

      for (int i = 0; i < cards.size(); i++) {
         Card card = cards.get(i);
         if (onlyFaceUp && !card.isFaceUp()) {
            continue;
         }
         total = total + card.getValue();
         if (card.isAce()) {
            aces++;
         }
      }

      //An Ace counts as 1 instead of 11 if 11 would make the hand go over 21
      while (total > 21 && aces > 0) {
         total = total - 10;
         aces--;
      }
      return total;
   }

   public boolean isBust() {
      return getTotal() > 21;
   }

   //21 with the first two cards
   public boolean isBlackjack() {
      return cards.size() == 2 && getTotal() == 21;
   }

   public boolean hasHiddenCard() {
      for (int i = 0; i < cards.size(); i++) {
         if (!cards.get(i).isFaceUp()) {
            return true;
         }
      }
      return false;
   }

   public void showAllCards() {
      for (int i = 0; i < cards.size(); i++) {
         cards.get(i).setFaceUp(true);
      }
   }
}
