import javax.swing.JOptionPane;

//Starting point of the program
public class Main {
   public static void main(String[] args) {
      String name = JOptionPane.showInputDialog(null, "Enter your name:", "Blackjack", JOptionPane.QUESTION_MESSAGE);

      //Use "Player" if the name is left empty or Cancel is pressed
      if (name == null || name.trim().equals("")) {
         name = "Player";
      }

      GameWindow window = new GameWindow(name.trim());
      window.setVisible(true);
   }
}
