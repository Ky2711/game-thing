/* Katharine Leaver
The GUI class controls what is displayed to the screen. GridBagConstraints is used to more easily position elements. */
//Quincy Williams Just connected it to Controller class most was Katharine
//Uses a seperate HashMap to keep track of the visual representation that is associated with each gameObj
// this is usefull so a gameObj is associated with a visual version of itself.
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.*;

public class GUI {

    private Controller controller = new Controller();
    private LevelPanel floorScreen1;
    private LevelPanel floorScreen2;
    private LevelPanel floorScreen3;
    private boolean moveRight;
    private boolean moveLeft;
    private boolean moveUp;
    private boolean moveDown;
    private Timer movementTimer;
    private HashMap<GameObj, JLabel> visuals = new HashMap<>();
    private Timer gameTimer;
    private boolean gameStarted = false;
    private JLabel playerHealthLabel = new JLabel();
    private JLabel botHealthLabel = new JLabel();

    public GUI() {

        JFrame frame = new JFrame("Wizard Tower Game");

        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // so you don't have to manually exit every time

        // referenced https://www.geeksforgeeks.org/java/java-awt-cardlayout-class/

        CardLayout cardLayout = new CardLayout();
        JPanel cardPanel = new JPanel(cardLayout); // in using cardLayout, cardPanel holds all the different panels / "screens"
        // that represent different rooms.

        JPanel startScreen = new JPanel(new GridBagLayout()); // needs a layout so it
        JPanel deathScreen = new JPanel(new GridBagLayout());
        JLabel deathLabel = new JLabel();
        floorScreen1 = new LevelPanel(controller); // won't just ignore setBounds()
        // GridBagLayout (+constraints) is one that is pretty simple to use because you just have to change the insets
        // or x and y position for restraints for each object you draw and attach those constraints as an argument
        // also I had to make a custom class that extends JPanel for levels to draw to the panel instead of the screen
        // so it would display properly lol
        floorScreen2 = new LevelPanel(controller);
        floorScreen3 = new LevelPanel(controller);
        deathScreen.add(deathLabel);

        cardPanel.add(startScreen, "StartScreen");
        cardPanel.add(floorScreen1, "Floor1");
        cardPanel.add(floorScreen2, "Floor2");
        cardPanel.add(floorScreen3, "Floor3");
        cardPanel.add(deathScreen, "DeathScreen");

        GridBagConstraints position = new GridBagConstraints();

        // Start Screen Setup

        JButton startButton = new JButton("Start");
        position.gridx = 0;
        position.gridy = 0;
        startScreen.add(startButton, position);

        ActionListener click = new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                gameStarted = true;
                cardLayout.show(cardPanel, "Floor1");
                cardPanel.revalidate(); // makes sure elements are laid out correctly with GridBagLayout
                cardPanel.repaint(); // redraws elements
            }

        };

        startButton.addActionListener(click);

        // Floor 1 Screen Setup
        // TODO add NPC player elements + temp projectile element to floorScreen1
        // referenced https://mkyong.com/swing/java-swing-draw-shapes-dynamically-example/

        JButton exitButton = new JButton("Exit to Menu");
        exitButton.setBounds(10, 10, 120, 30);
        floorScreen1.add(exitButton);


        ActionListener click2 = new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                gameStarted = false;
                cardLayout.show(cardPanel, "StartScreen");
                cardPanel.revalidate();
                cardPanel.repaint();
            }

        };

        exitButton.addActionListener(click2);

        controller.createPlayer("Player", 1, false);
        controller.createPlayer("Bot1", 1, true);
        controller.createPlayer("Bot2", 2, true);
        controller.createPlayer("Bot3", 3, true);

        setUpControls(cardPanel);



        frame.add(cardPanel);

        gameTimer = new Timer(50, e -> {
            if (gameStarted) {
                controller.updateGame(floorScreen1.getOvalX(), floorScreen1.getOvalY(), 300, 200);
                updateVisuals();


                Player humanPlayer = controller.getHumanPlayer();

                if (humanPlayer.isDead()) {

                    gameStarted = false;

                    deathLabel.setText("You died! Floor 3 duels won: " + controller.getFloor3Wins());

                    cardLayout.show(cardPanel, "DeathScreen");

                    return;
                }

                if (humanPlayer != null && controller.getMap().containsKey(humanPlayer)) {
                    int floor = controller.getMap().get(humanPlayer);

                    if (floor == 1) {
                        cardLayout.show(cardPanel, "Floor1");
                    } else if (floor == 2) {
                        cardLayout.show(cardPanel, "Floor2");
                    } else if (floor == 3) {
                        cardLayout.show(cardPanel, "Floor3");
                    }
                }
            }
        });

        gameTimer.start();

        frame.setVisible(true);

        cardLayout.show(cardPanel, "StartScreen");

    }

    private void updateVisuals() {

        for (GameObj obj : controller.getMap().keySet()) {

            int floor = controller.getMap().get(obj);
            LevelPanel panel = getFloorPanel(floor);

            if (!visuals.containsKey(obj)) {

                JLabel visual = createVisual(obj);

                visual.setSize(obj.getWidth(), obj.getHeight());
                visual.setLocation(obj.getPositionX(), obj.getPositionY());

                panel.add(visual);
                visuals.put(obj, visual);
            }

            JLabel visual = visuals.get(obj);

            if (visual.getParent() != panel) {

                if (visual.getParent() != null) {
                    visual.getParent().remove(visual);
                }
                panel.add(visual);
            }

            visual.setLocation(obj.getPositionX(), obj.getPositionY());
        }

        ArrayList<GameObj> visualsToRemove = new ArrayList<>();

        for (GameObj obj : visuals.keySet()) {

            if (!controller.getMap().containsKey(obj)) {

                JLabel visual = visuals.get(obj);

                floorScreen1.remove(visual);
                floorScreen2.remove(visual);
                floorScreen3.remove(visual);

                visualsToRemove.add(obj);
            }
        }

        for (GameObj obj : visualsToRemove) {
            visuals.remove(obj);
        }

        floorScreen1.repaint();
        floorScreen2.repaint();
        floorScreen3.repaint();
    }

    private LevelPanel getFloorPanel(int floor) {

        if (floor == 1) {
            return floorScreen1;
        }
        else if (floor == 2) {
            return floorScreen2;
        }
        else {
            return floorScreen3;
        }
    }

    private JLabel createVisual(GameObj obj) {

        JLabel visual = new JLabel();

        if (obj instanceof Projectile) {
            visual.setOpaque(true);
            visual.setBackground(Color.RED);
        }

        if (obj instanceof Player) {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/Wizard.png"));
            // Getting the image this way prevents the debugger from not being able to find it...
            Image wizard = icon.getImage();
            Image scaledImage = wizard.getScaledInstance(25, 25, Image.SCALE_SMOOTH);
            ImageIcon smallWizard = new ImageIcon(scaledImage);
            return new JLabel(smallWizard);
        }

        return visual;
    }

    private void setUpControls(JPanel cardPanel) {

        Player player = controller.getHumanPlayer();

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed RIGHT"), "rightPressed");

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released RIGHT"), "rightReleased");

        cardPanel.getActionMap().put("rightPressed", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveRight = true;
            }
        });

        cardPanel.getActionMap().put("rightReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveRight = false;
            }
        });

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed LEFT"), "leftPressed");

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released LEFT"), "leftReleased");

        cardPanel.getActionMap().put("leftPressed", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveLeft = true;
            }
        });

        cardPanel.getActionMap().put("leftReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveLeft = false;
            }
        });

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed UP"), "upPressed");

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released UP"), "upReleased");

        cardPanel.getActionMap().put("upPressed", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveUp = true;
            }
        });

        cardPanel.getActionMap().put("upReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveUp = false;
            }
        });

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed DOWN"), "downPressed");

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released DOWN"), "downReleased");

        cardPanel.getActionMap().put("downPressed", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveDown = true;
            }
        });

        cardPanel.getActionMap().put("downReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                moveDown = false;
            }
        });

        cardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "shoot");

        cardPanel.getActionMap().put("shoot", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                controller.playerShoot(player);
            }
        });

        movementTimer = new Timer(50, e -> {

            if (!gameStarted || player.isDead() || !controller.getMap().containsKey(player)) {
                return;
            }
            int newX = player.getPositionX();
            int newY = player.getPositionY();
            int facingX = 0;
            int facingY = 0;

            if (moveRight) {
                newX += 7;
                facingX = 1;
            }

            if (moveLeft) {
                newX -= 7;
                facingX = -1;
            }

            if (moveUp) {
                newY -= 7;
                facingY = -1;
            }

            if (moveDown) {
                newY += 7;
                facingY = 1;
            }

            LevelPanel currentFloor = getFloorPanel(controller.getMap().get(player));

            if (currentFloor.canMoveTo(newX, newY)) {
                player.setPositionX(newX);
                player.setPositionY(newY);

                if (facingX != 0 || facingY != 0) {
                    player.setFacingX(facingX);
                    player.setFacingY(facingY);
                }
            }
        });

        movementTimer.start();
    }
}