public class Projectile extends GameObj {
    private int directionX;
    private int directionY;
    private boolean active = true;
    private Player owner;

    public Projectile(int x, int y, int width, int height, Player player, int directionX, int directionY) {
        super(x, y, width, height);
        this.owner = player;
        this.directionX = directionX;
        this.directionY = directionY;
    }

    public int getDirectionX() {
        return directionX;
    }
    public int getDirectionY() {
        return directionY;
    }


    public Projectile() {

    }

    public void destroy() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public Player getOwner() {
        return owner;
    }
}
