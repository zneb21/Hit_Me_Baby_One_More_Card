import java.util.ArrayList;
import java.util.Collections;

//A standard deck of 52 cards
public class Deck {
   private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
   private static final String[] SUITS = {"Spades", "Hearts", "Diamonds", "Clubs"};

   private ArrayList<Card> cards = new ArrayList<Card>();

   public Deck() {
      reset();
   }

   //Put all 52 cards back and shuffle them
   public void reset() {
      cards.clear();
      for (int s = 0; s < SUITS.length; s++) {
         for (int r = 0; r < RANKS.length; r++) {
            cards.add(new Card(RANKS[r], SUITS[s]));
         }
      }
      Collections.shuffle(cards);
   }

   //Take the top card. If the deck is empty, start a new one first.
   public Card drawCard() {
      if (cards.size() == 0) {
         reset();
      }
      return cards.remove(0);
   }

   public int cardsLeft() {
      return cards.size();
   }
}
