
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Controller {
    
    private HashMap<GameObj, Integer> towerMap;
    private Random rand = new Random();
    private HashMap<Integer, Boolean> duelStarted = new HashMap<>();
    // player, room
    //private Projectile projectile;
    //private Coverage coverage;
    //private Player player1;
    //private Player player2;
    //private Player player3;
    //private Room room;

    /*public Controller() {
        player1 = new Player("player1");
        towerMap.put("player1", 1);
        player2 = new Player("player2");
        towerMap.put("player2", 2);
        player3 = new Player("player3");
        towerMap.put("player3", 3);
    }*/

    public Controller() {
        towerMap = new HashMap<>();

        duelStarted.put(1, false);
        duelStarted.put(2, false);
        duelStarted.put(3, false);
    }

    public void updategame(int ovalX, int ovalY, int ovalWidth, int ovalHeight) {
        ArrayList<GameObj> playerToRemove = new ArrayList<>();
        ArrayList<GameObj> projectileToRemove = new ArrayList<>();
        ArrayList<Projectile> projectileToAdd = new ArrayList<>();

        for (GameObj obj : towerMap.keySet()) {
            if (obj instanceof Player) {
                Player player = (Player) obj;

                checkCollisions(player, projectileToRemove);
                checkDead(player, playerToRemove);
                checkDuel(player);

                if (player.isBot()) {
                    Projectile projectile = updateBot(player);

                    if (projectile != null) {
                        projectileToAdd.add(projectile);
                    }
                }

                if (playerWin(player) && !player.isDead()) {
                    int floor = towerMap.get(player);
                    moveUpRoom(player);
                    duelStarted.put(floor, false);
                }
            }

            if (obj instanceof Projectile) {
                Projectile projectile = (Projectile) obj;
                moveProjectile(projectile);
                checkProjectileBounds(projectile, projectileToRemove, ovalX, ovalY, ovalWidth, ovalHeight);
            }
        }

        for (Projectile proj : projectileToAdd) {
            towerMap.put(proj, towerMap.get(proj.getOwner()));
        }

        for (GameObj obj : playerToRemove) {
            towerMap.remove(obj);
        }

        for (GameObj obj : projectileToRemove) {
            towerMap.remove(obj);
        }
    }

    public boolean playerWin(Player player) {
        int floor = towerMap.get(player);
        int playersOnFloor = 0;

        for  (GameObj obj : towerMap.keySet()) {
            if (obj instanceof Player) {
                Player other = (Player) obj;

                if (towerMap.get(other).equals(floor) && !other.isDead()) {
                    playersOnFloor++;
                }
            }
        }
        return playersOnFloor == 1 && duelStarted.get(floor);
    }

    public void playerLose() {

    }

    private void moveUpRoom(Player player) {
        int currentFloor = towerMap.get(player);

        if (currentFloor < 3) {
            towerMap.put(player, currentFloor + 1);
        }
        else {
            //win screen
        }

    }

    private void checkDuel(Player player) {
        int floor = towerMap.get(player);
        int livingPlayers = 0;

        for  (GameObj obj : towerMap.keySet()) {
            if (obj instanceof Player) {
                Player other = (Player) obj;

                if (!other.isDead() && towerMap.get(other).equals(floor)) {
                    livingPlayers++;
                }
            }
        }
        if (livingPlayers >= 2) {
            duelStarted.put(floor, true);
        }
    }

    private void createPlayer(String name, int floor) {
        Player player = new Player(name, true);
        towerMap.put(player, floor);
    }

    private void checkCollisions(Player player,  ArrayList<GameObj> projectileToRemove) {
        for (GameObj obj : towerMap.keySet()) {
            if (obj instanceof Projectile) {
                Projectile projectile = (Projectile) obj;

                boolean hitX = projectile.getPositionX() < player.getPositionX() + player.getWidth() && projectile.getPositionX() + projectile.getWidth() > player.getPositionX();
                boolean hitY = projectile.getPositionY() < player.getPositionY() + player.getHeight() && projectile.getPositionY() + projectile.getHeight() > player.getPositionY();
                boolean sameFloor = towerMap.get(projectile).equals(towerMap.get(player));
                boolean notOwner = !(player.equals(projectile.getOwner()));

                if (hitX && hitY && sameFloor && notOwner) {
                    player.hit();
                    projectileToRemove.add(projectile);
                }
            }
        }
    }

    private void checkDead(Player player, ArrayList<GameObj> gamObj) {
        if (player.isDead()) {
            gamObj.add(player);
        }
    }

    private Projectile updateBot(Player player) {
        int action = rand.nextInt(9);

        switch (action) {
            case 0:
                player.setPositionX(player.getPositionX() + 7);
                player.setFacingX(1);
                player.setFacingY(0);
                break;
            case 1:
                player.setPositionX(player.getPositionX() - 7);
                player.setFacingX(-1);
                player.setFacingY(0);
                break;
            case 2:
                player.setPositionY(player.getPositionY() + 7);
                player.setFacingY(1);
                player.setFacingX(0);
                break;
            case 3:
                player.setPositionY(player.getPositionY() - 7);
                player.setFacingY(-1);
                player.setFacingX(0);
                break;
            case 4:
                player.setPositionX(player.getPositionX() + 7);
                player.setPositionY(player.getPositionY() + 7);
                player.setFacingX(1);
                player.setFacingY(1);
                break;
            case 5:
                player.setPositionX(player.getPositionX() - 7);
                player.setPositionY(player.getPositionY() + 7);
                player.setFacingX(-1);
                player.setFacingY(1);
                break;
            case 6:
                player.setPositionX(player.getPositionX() + 7);
                player.setPositionY(player.getPositionY() - 7);
                player.setFacingX(1);
                player.setFacingY(-1);
                break;
            case 7:
                player.setPositionX(player.getPositionX() - 7);
                player.setPositionY(player.getPositionY() - 7);
                player.setFacingX(-1);
                player.setFacingY(-1);
                break;
            default:
                return player.shoot();
        }
        return null;
    }

    private void moveProjectile(Projectile projectile) {
        projectile.setPositionX(projectile.getPositionX() + 5 * projectile.getDirectionX());
        projectile.setPositionY(projectile.getPositionY() + 5 * projectile.getDirectionY());
    }

    private void checkProjectileBounds(Projectile projectile, ArrayList<GameObj> projectileToRemove, int ovalX, int ovalY, int ovalWidth, int ovalHeight) {
        int right = ovalX + ovalWidth;
        int bottom = ovalY + ovalHeight;

        if (projectile.getPositionX() + projectile.getWidth() < ovalX || projectile.getPositionX() > right || projectile.getPositionY() + projectile.getHeight() < ovalY || projectile.getPositionY() > bottom) {
            projectileToRemove.add(projectile);
        }
    }

    public HashMap<GameObj, Integer> getMap() {
        return towerMap;
    }
}
