import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

//Starting point of the program: loads the art and opens the window
public class Main {
   public static void main(String[] args) {
      try {
         Art.load();
      } catch (Exception e) {
         JOptionPane.showMessageDialog(null, "Could not load the game art.\n" + e.getMessage());
         return;
      }

      //Make the window 3 times the game's size, or smaller if it does not fit on the screen
      //(the usable area is the screen without the taskbar)
      Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
      int scale = 3;
      while (scale > 1 && (GamePanel.WIDTH * scale + 40 > area.width || GamePanel.HEIGHT * scale + 80 > area.height)) {
         scale--;
      }

      GamePanel panel = new GamePanel();
      panel.setPreferredSize(new Dimension(GamePanel.WIDTH * scale, GamePanel.HEIGHT * scale));

      JFrame window = new JFrame("Hit Me Baby, One More Card!");
      window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      window.add(panel);
      window.pack();
      //put the window in the middle of the usable area
      int left = area.x + (area.width - window.getWidth()) / 2;
      int top = area.y + (area.height - window.getHeight()) / 2;
      window.setLocation(left, top);
      window.setVisible(true);
      panel.requestFocusInWindow();
   }
}
