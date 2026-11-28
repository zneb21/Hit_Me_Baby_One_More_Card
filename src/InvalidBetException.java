//Custom exception for the betting rules (bet of 0, or more than the player has)
public class InvalidBetException extends Exception {

   public InvalidBetException(String message) {
      super(message);
   }
}
