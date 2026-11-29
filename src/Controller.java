
import java.util.HashMap;

public class Controller {
    
    private HashMap<String, Integer> towerMap = new HashMap(); // player, room
    private Projectile projectile;
    //private Coverage coverage;
    private Player player1;
    private Player player2;
    private Player player3;
    //private Room room;

    public Controller() {
        player1 = new Player("player1");
        towerMap.put("player1", 1);
        player2 = new Player("player2");
        towerMap.put("player2", 2);
        player3 = new Player("player3");
        towerMap.put("player3", 3);
    }

    public void playerWin() {

    }

    public void playerLose() {

    }

    public void moveUpRoom() {

    }

    public void duel() {

    }

    public void createPlayer() {

    }

    public void moveProjectile() {

    }

    public HashMap getMap() {
        return towerMap;
    }
}
