//Quincy Williams made a projectile class to keep track of projectile functionality and attributes
//This class is used as a key in the tower HashMap and Visuauls so it has a hashCode() which uses the projectile's ID so projectiles can be found
// equals also compares projectile IDs so equal projectiles are treated as the same key
public class Projectile extends GameObj {
    private int directionX;
    private int directionY;
    private boolean active = true;
    private Player owner;
    private String projectileID;

    public Projectile(int x, int y, int width, int height, Player player, int directionX, int directionY) {
        super(x, y, width, height);
        this.owner = player;
        this.directionX = directionX;
        this.directionY = directionY;
        this.projectileID = randomID();
    }

    public int getDirectionX() {
        return directionX;
    }

    public int getDirectionY() {
        return directionY;
    }

    public Player getOwner() {
        return owner;
    }

    @Override
    public int hashCode() {
        return projectileID.hashCode();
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
            Projectile other = (Projectile) obj;
            return projectileID.equals(other.projectileID);
        }
        return false;
    }
}
