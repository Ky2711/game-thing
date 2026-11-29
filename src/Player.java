// Quincy Williams made a player class to keep track of player functions and attributes for the game
//This class is used as a key in the tower HashMap and Visuauls so it has a hashCode() which uses the player's ID so players can be found
// equals also compares player IDs so equal players are treated as the same key
import java.util.Random;

public class Player extends GameObj {
    
    private String playerName;
    private String playerID;
    public int health = 3;
    public boolean bot;
    public int facingX = 1;
    public int facingY = 0;

    public Player(String playerName, Boolean botCheck) {
        super(randomPositionX(), randomPositionY(), 25, 25);

        this.playerName = playerName;
        this.bot = botCheck;
        this.playerID = randomID();
    }

    public Player() {
        super(randomPositionX(), randomPositionY(), 25, 25);

        this.playerName = "UnnamedPlayer";
        this.playerID = randomID();
    }

    private static int randomPositionX() {
        Random random = new Random();
        return random.nextInt(160, 315);
    }

    private static int randomPositionY() {
        Random random = new Random();
        return random.nextInt(200, 280);
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getPlayerID() {
        return playerID;
    }

    public int getHealth() {
        return health;
    }

    public void setFacingX(int facingX) {
        this.facingX = facingX;
    }

    public void setFacingY(int facingY) {
        this.facingY = facingY;
    }

    public boolean isBot() {
        return bot;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public void setPlayerID(String playerID) {
        this.playerID = playerID;
    }

    public Projectile shoot() {
        return new Projectile(getPositionX(), getPositionY(), 10, 10, this, facingX, facingY);
    }

    public void hit() {
        if (health > 0) {
            health--;
        }
    }

    public boolean isDead() {
        return health <= 0;
    }

    @Override
    public int hashCode() {
        return playerID.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null) {
            return false;
        }

        if (this.getClass() == obj.getClass()) {
            Player other = (Player) obj;
            return playerID.equals(other.playerID);
        }

        return false;
    }
}