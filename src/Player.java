
import java.util.Random;

public class Player extends GameObj {
    
    private String playerName;
    private String playerID;
    public int health = 3;
    public boolean bot;
    public int facingX = 1;
    public int facingY = 0;

    public Player(int positionX, int positionY, int width, int height, String playerName, String playerID) {
        super(positionX, positionY, width, height);

        this.playerName = playerName;
        this.playerID = playerID;
    }

    public Player(String playerName, Boolean botCheck) {
        super(randomPosition(), randomPosition(), 25, 25);

        this.playerName = playerName;
        this.bot = botCheck;
        this.playerID = randomID();
    }

    public Player() {
        super(randomPosition(), randomPosition(), 25, 25);

        this.playerName = "UnnamedPlayer";
        this.playerID = randomID();
    }

    private static int randomPosition() {
        Random random = new Random();
        return random.nextInt(-3, 3);
    }

    private static String randomID() {
        Random random = new Random();
        return String.valueOf(random.nextInt());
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