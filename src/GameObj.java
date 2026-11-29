import java.util.Random;

//Quincy Williams abstract parent class for Player and Projectile class to allow them to both serve as keys in a hashmap
//parent class for objects used as keys in the game's main HashMap
public abstract class GameObj {

    protected int positionX;
    protected int positionY;
    protected int width;
    protected int height;

    GameObj(int positionX, int positionY, int width, int height) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.width = width;
        this.height = height;
    }

    GameObj() {

    }

    public int getPositionX() {
        return positionX;
    }

    public int getPositionY() {
        return positionY;
    }


    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setPositionX(int positionX) {
        this.positionX = positionX;
    }

    public void setPositionY(int positionY) {
        this.positionY = positionY;
    }

    protected String randomID() {
        Random random = new Random();
        return String.valueOf(random.nextInt());
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

}