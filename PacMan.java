import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import javax.swing.*;

public class PacMan extends JPanel implements ActionListener, KeyListener {
    class Block {
        int x;
        int y;
        int width;
        int height;
        Image image;
        Image normalImage;

        int startX;
        int startY;
        char direction = 'U'; // U D L R
        int velocityX = 0;
        int velocityY = 0;

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;
            this.normalImage = image;
        }

        void updateDirection(char direction) {
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();
            this.x += this.velocityX;
            this.y += this.velocityY;
            for (Block wall : walls) {
                if (collision(this, wall)) {
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }
        }

        void updateVelocity() {
            if (this.direction == 'U') {
                this.velocityX = 0;
                this.velocityY = -tileSize/4;
            }
            else if (this.direction == 'D') {
                this.velocityX = 0;
                this.velocityY = tileSize/4;
            }
            else if (this.direction == 'L') {
                this.velocityX = -tileSize/4;
                this.velocityY = 0;
            }
            else if (this.direction == 'R') {
                this.velocityX = tileSize/4;
                this.velocityY = 0;
            }
        }

        void reset() {
            this.x = this.startX;
            this.y = this.startY;
        }
    }

    protected int rowCount = 21;
    protected int columnCount = 19;
    protected int tileSize = 32;
    protected int boardWidth = columnCount * tileSize;
    protected int boardHeight = rowCount * tileSize;

    protected Image wallImage;
    protected Image blueGhostImage;
    protected Image orangeGhostImage;
    protected Image pinkGhostImage;
    protected Image redGhostImage;

    protected Image pacmanUpImage;
    protected Image pacmanDownImage;
    protected Image pacmanLeftImage;
    protected Image pacmanRightImage;

    //X = wall, O = skip, P = pac man, ' ' = food
    //Ghosts: b = blue, o = orange, p = pink, r = red
    String[][] maps = {

        // MAP 1
        {
            "XXXXXXXXXXXXXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "X   B   bpo   B   X",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X     P     X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
        },

        // MAP 2
        {
            "XXXXXXXXXXXXXXXXXXX",
            "XP     B   B     X",
            "X XXXXXXX XXXXXXX X",
            "X                 X",
            "X XXX XXXXXXX XXX X",
            "X                 X",
            "X XXXXX X X XXXXX X",
            "X       X X       X",
            "XXXXX XXrXX XXXXXXX",
            "X     bpo         X",
            "XXXXX XXXXX XXXXXXX",
            "X                 X",
            "X XXXXX X X XXXXX X",
            "X       X X       X",
            "X XXX XXXXXXX XXX X",
            "X                 X",
            "X XXXXXXX XXXXXXX X",
            "X      B          X",
            "X XXXXXXXXXXXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
        }
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block pacman;

    HashSet<Block> powerFoods;
    Image scaredGhostImage;
    boolean powerMode = false;
    Timer powerTimer;

    Timer gameLoop;
    boolean paused = false;
    char[] directions = {'U', 'D', 'L', 'R'}; //up down left right
    Random random = new Random();
    int score = 0;
    int lives = 3;
    int highScore = 0;
    int currentMap = 0;
    boolean gameOver = false;

    PacMan(int selectedMap) {
        this.currentMap = selectedMap;
        
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        //load images
        wallImage = new ImageIcon(getClass().getResource("/Images/wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("/Images/blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("/Images/orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("/Images/pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("/Images/redGhost.png")).getImage();
        scaredGhostImage = new ImageIcon(getClass().getResource("/Images/scaredGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("/Images/pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("/Images/pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("/Images/pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("/Images/pacmanRight.png")).getImage();

        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
        //how long it takes to start timer, milliseconds gone between frames
        gameLoop = new Timer(50, this); //20fps (1000/50)
        gameLoop.start();

    }

    public void loadMap() {
        powerFoods = new HashSet<Block>();
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String row = maps[currentMap][r];
                char tileMapChar = row.charAt(c);

                int x = c*tileSize;
                int y = r*tileSize;

                if (tileMapChar == 'X') { //block wall
                    Block wall = new Block(wallImage, x, y, tileSize, tileSize);
                    walls.add(wall);
                }
                else if (tileMapChar == 'b') { //blue ghost
                    Block ghost = new Block(blueGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'o') { //orange ghost
                    Block ghost = new Block(orangeGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'p') { //pink ghost
                    Block ghost = new Block(pinkGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'r') { //red ghost
                    Block ghost = new Block(redGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'P') { //pacman
                    pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize);
                }
                else if (tileMapChar == ' ') { //food
                    Block food = new Block(null, x + 14, y + 14, 4, 4);
                    foods.add(food);
                }
                else if (tileMapChar == 'B') { //power food
                    Block powerFood = new Block(null, x + 8, y + 8, 16, 16);
                    powerFoods.add(powerFood);
                }
            }
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);

        for (Block ghost : ghosts) {
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        for (Block wall : walls) {
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

        g.setColor(Color.WHITE);
        for (Block food : foods) {
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        // Draw power foods
        g.setColor(Color.CYAN);
        for (Block powerFood : powerFoods) {
            g.fillRect(powerFood.x, powerFood.y, powerFood.width, powerFood.height);
        }

        //score
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf(score), tileSize/2, tileSize/2);
        }
        else {
            g.drawString(
                "x" + lives +
                " Score: " + score +
                " High Score: " + highScore,
                tileSize/2,
                tileSize/2
            );
        }
    }

    public void move() {
        pacman.x += pacman.velocityX;
        pacman.y += pacman.velocityY;

        //check wall collisions
        for (Block wall : walls) {
            if (collision(pacman, wall)) {
                pacman.x -= pacman.velocityX;
                pacman.y -= pacman.velocityY;
                break;
            }
        }

        //check ghost collisions
        for (Block ghost : ghosts) {
            if (collision(ghost, pacman)) {
                // POWER MODE → Eat ghost
                if (powerMode) {
                    score += 50;
                    ghost.reset();
                    continue;
                }
                lives -= 1;
                if (lives == 0) {
                    gameOver = true;
                    boolean newHighScore = false;
                    // Check for high score
                    if (score > highScore) {
                        highScore = score;
                        newHighScore = true;
                    }
                    String message;
                    if (newHighScore) {
                        message = "🎉 You have created a new high score!\n"
                                + "New High Score: " + highScore;
                    } else {
                        message = "Game Over\n"
                                + "Score: " + score + "\n"
                                + "High Score: " + highScore;
                    }

                    int choice = JOptionPane.showOptionDialog(
                        this,
                        message,
                        "Game Over",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        new String[]{"Restart", "Main Menu"},
                        "Restart"
                    );

                    if (choice == 0 || choice == -1) { // Restart
                        loadMap();
                        resetPositions();
                        lives = 3;
                        score = 0;
                        gameOver = false;
                        paused = false;
                        gameLoop.start();
                        return;
                    }
                    else if (choice == 1) { // Main Menu
                        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                        GameMenu menu = new GameMenu();
                        topFrame.dispose();
                        return;
                    }
                }
                JOptionPane.showMessageDialog(null, "You lost a life! \n Lives Remaining: " + lives+" \n Score: " + score);
                resetPositions();
            }

            if (ghost.y == tileSize*9 && ghost.direction != 'U' && ghost.direction != 'D') {
                ghost.updateDirection('U');
            }
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;
            for (Block wall : walls) {
                if (collision(ghost, wall) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                }
            }
        }

        //check food collision
        Block foodEaten = null;
        for (Block food : foods) {
            if (collision(pacman, food)) {
                foodEaten = food;
                score += 10;
            }
        }
        foods.remove(foodEaten);

        Block powerFoodEaten = null;
        for (Block powerFood : powerFoods) {
            if (collision(pacman, powerFood)) {
                powerFoodEaten = powerFood;
                powerMode = true;
                // Turn ghosts blue
                for (Block ghost : ghosts) {
                    ghost.image = scaredGhostImage;
                }
                // Reset timer if already running
                if (powerTimer != null && powerTimer.isRunning()) {
                    powerTimer.stop();
                }
                // Power lasts 8 seconds
                powerTimer = new Timer(8000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        powerMode = false;
                        // Restore ghost images
                        for (Block ghost : ghosts) {
                            ghost.image = ghost.normalImage;
                        }
                        powerTimer.stop();
                    }
                });
                powerTimer.setRepeats(false);
                powerTimer.start();
                break;
            }
        }

        powerFoods.remove(powerFoodEaten);

        if (foods.isEmpty()) {
            JOptionPane.showMessageDialog(null, "You won! \n Final Score: " + score);
            loadMap();
            resetPositions();
        }
    }

    public boolean collision(Block a, Block b) {
        return  a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    public void resetPositions() {
        pacman.reset();
        pacman.velocityX = 0;
        pacman.velocityY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!paused) {
            move();
        }
        repaint();
        if (gameOver) {
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver) {
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            gameOver = false;
            gameLoop.start();
        }
        // System.out.println("KeyEvent: " + e.getKeyCode());
        if (e.getKeyCode() == KeyEvent.VK_UP) {
            pacman.updateDirection('U');
        }
        else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            pacman.updateDirection('D');
        }
        else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            pacman.updateDirection('L');
        }
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            pacman.updateDirection('R');
        }
        else if(e.getKeyCode() == KeyEvent.VK_ESCAPE) {

            paused = true;
            gameLoop.stop();

            int choice = JOptionPane.showOptionDialog(
                this,
                "Game Paused\n Lives Remaining: " + lives+ "\n Score: " + score,
                "Pause Menu ",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Resume", "Restart", "Main Menu"},
                "Resume"
            );

            if (choice == 0 || choice ==-1) {
                paused = false;
                gameLoop.start();
            } else if (choice == 1) {
                loadMap();
                resetPositions();
                lives = 3;
                score = 0;
                paused = false;
                gameLoop.start();
            } else if (choice == 2) {
                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                GameMenu menu = new GameMenu();
                topFrame.dispose();
            }
        }

        if (pacman.direction == 'U') {
            pacman.image = pacmanUpImage;
        }
        else if (pacman.direction == 'D') {
            pacman.image = pacmanDownImage;
        }
        else if (pacman.direction == 'L') {
            pacman.image = pacmanLeftImage;
        }
        else if (pacman.direction == 'R') {
            pacman.image = pacmanRightImage;
        }
    }

    
}
