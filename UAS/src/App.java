import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.FlowLayout;

public class App {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Halo Swing");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(360, 140);

            JPanel panel = new JPanel(new FlowLayout());
            JLabel label = new JLabel("Nama:");
            JTextField input = new JTextField(16);
            JButton button = new JButton("Sapa");
            JLabel output = new JLabel("");

            button.addActionListener(e -> output.setText("Halo, " + input.getText().trim() + "!"));

            panel.add(label);
            panel.add(input);
            panel.add(button);
            panel.add(output);

            frame.add(panel);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
