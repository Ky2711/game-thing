/* Katharine Leaver
The LevelPanel class extends JPanel and serves as a custom panel for level screens.
Originally this also worked with GUI to draw players, but the way we drew players to the screen changed.
 */
//Quincy also did some connection changes to make it work with controller. mostly katherine.
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.geom.Ellipse2D;
import javax.swing.*;

public class LevelPanel extends JPanel {


    private Ellipse2D.Double oval;
    private boolean moveRight;
    private boolean moveLeft;
    private boolean moveUp;
    private boolean moveDown;
    private Timer movementTimer;
    private int ovalX;
    private int ovalY;
    private Controller controller;

    public LevelPanel(Controller controller) {

        super(null);
        this.controller = controller;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        ovalX = (this.getWidth() - 300) / 2;
        ovalY = (this.getHeight() - 200) / 2;

        drawTowerFloor(g, ovalX, ovalY);
    }

    public void drawTowerFloor(Graphics g, int x, int y) {

        Graphics2D g2d = (Graphics2D) g;
        this.oval = new Ellipse2D.Double(x, y, 300, 200);

        g2d.setColor(Color.GRAY);
        g2d.fill(oval);

    }

    /*public void drawNPCPlayer(GridBagConstraints position) {

        ImageIcon icon = new ImageIcon(getClass().getResource("/images/Wizard.png"));
        // Getting the image this way prevents the debugger from not being able to find it...
        Image wizard = icon.getImage();
        Image scaledImage = wizard.getScaledInstance(25, 25, Image.SCALE_SMOOTH);
        ImageIcon smallWizard = new ImageIcon(scaledImage);
        this.npcChar = new JLabel(smallWizard);

        add(npcChar, position);

    }*/

    /*public void drawPlayer(GridBagConstraints position) {

        ImageIcon icon = new ImageIcon(getClass().getResource("/images/Idle_2.png"));
        Image wizard = icon.getImage();
        Image scaledImage = wizard.getScaledInstance(25, 25, Image.SCALE_SMOOTH);
        ImageIcon smallWizard = new ImageIcon(scaledImage);
        this.wizardChar = new JLabel(smallWizard);

        add(wizardChar, position);

        setUpControls();
    }*/

    /* public void drawProjectile(Graphics g) {
        // TODO
    }*/

    public boolean canMoveTo(int newX, int newY) {
        if (oval == null) {
            return false;
        }

        int hitboxWidth = 20;
        int hitboxHeight = 30;

        int hitboxX = newX + 15;
        int hitboxY = newY + 10;
        return oval.contains(hitboxX, hitboxY, hitboxWidth, hitboxHeight);
    }

    public int getOvalX() {
        return ovalX;
    }

    public int getOvalY() {
        return ovalY;
    }
}