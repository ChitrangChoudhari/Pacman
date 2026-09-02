import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GameMenu extends JFrame implements ActionListener {
    int selectedMap = 0;
    JButton startBtn, optionsBtn, exitBtn;
    JLabel title;
    PacMan pg = new PacMan(selectedMap);
    

    public GameMenu() {
        
        // Frame settings
        setTitle("Game Main Menu");
        setSize(pg.boardWidth, pg.boardHeight);
        setLocationRelativeTo(null); // center on screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panel
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.BLACK);

        
        

        // Title Label
        title = new JLabel("Pacman");
        title.setBounds(250, 100, 200, 100);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        panel.add(title);

        // Start Button
        startBtn = new JButton("Start Game");
        startBtn.setBounds(200, 200, 200, 50);
        startBtn.addActionListener(this);
        panel.add(startBtn);

        //Map Selector
        String[] mapOptions = {"Map 1", "Map 2"};
        JComboBox<String> mapSelector = new JComboBox<>(mapOptions);
        mapSelector.setBounds(200, 270, 200, 40);
        mapSelector.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedMap = mapSelector.getSelectedIndex();
            }
        });
        panel.add(mapSelector);

        // // Options Button
        // optionsBtn = new JButton("Options");
        // optionsBtn.setBounds(200, 270, 200, 50);
        // optionsBtn.addActionListener(this);
        // panel.add(optionsBtn);

        // Exit Button
        exitBtn = new JButton("Exit");
        exitBtn.setBounds(200, 340, 200, 50);
        exitBtn.addActionListener(this);
        panel.add(exitBtn);

        add(panel);
        setVisible(true);
    }

    // Button Actions
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startBtn) {
            try {
                game();
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } 
        else if (e.getSource() == optionsBtn) {
            JOptionPane.showMessageDialog(this, "Options Menu");
        } 
        else if (e.getSource() == exitBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to exit?", 
                "Exit", 
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }
    public void game(){
        JFrame frame = new JFrame("Pac Man");
        frame.setSize(pg.boardWidth, pg.boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(pg);
        frame.pack();
        pg.requestFocus();
        frame.setVisible(true);

    }

    public static void main(String[] args) {
        new GameMenu();
    }
}