//Quincy Williams made the controller class to monitor the games backend logic including things like winning and dying or creating players. it also keeps track of movement for objects.
// This class uses a HashMap to store GameObj which can be players or projectiles and the floor they are currently on
// The HashMap uses each object's hashCode to determine where its stored and found.
// this is important because we check often for players and projectiles interacting on the same floor.
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Controller {
    
    private HashMap<GameObj, Integer> towerMap;
    private Random rand = new Random();
    private HashMap<Integer, Boolean> duelStarted = new HashMap<>();
    private Player humanPlayer;
    private int floor3Wins = 0;
    private boolean spawnFloor3 = false;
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

    public void updateGame(int ovalX, int ovalY, int ovalWidth, int ovalHeight) {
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
                    Projectile projectile = updateBot(player, ovalX, ovalY, ovalWidth, ovalHeight);

                    if (projectile != null) {
                        projectileToAdd.add(projectile);
                    }
                }

                if (playerWin(player) && !player.isDead()) {
                    int floor = towerMap.get(player);

                    if (floor == 3 && player == humanPlayer) {
                        floor3Wins++;
                        spawnFloor3 = true;
                    }
                    else {
                        System.out.println(player.getPlayerName() + " won floor" + floor + " and is moving up");
                        moveUpRoom(player);
                    }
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

        if (spawnFloor3) {
            createPlayer("Floor3Bot", 3, true);
            spawnFloor3 = false;
        }
    }

    public Player getHumanPlayer() {
        return humanPlayer;
    }

    public int getFloor3Wins() {
        return floor3Wins;
    }

    public void playerShoot(Player player) {
        Projectile projectile = player.shoot();
        towerMap.put(projectile, towerMap.get(projectile.getOwner()));
    }

    private boolean playerWin(Player player) {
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

    /*public void playerLose() {

    }*/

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

    public void createPlayer(String name, int floor, boolean bot) {
        Player player = new Player(name, bot);
        towerMap.put(player, floor);

        if (!bot) {
            humanPlayer = player;
        }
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
            System.out.println("Player " + player.getPlayerName() + " is dead");
            gamObj.add(player);
        }
    }

    private Projectile updateBot(Player player, int ovalX, int ovalY, int ovalWidth, int ovalHeight) {
        int action = rand.nextInt(9);

        int newX = player.getPositionX();
        int newY = player.getPositionY();

        switch (action) {
            case 0:
                newX += 7;
                player.setFacingX(1);
                player.setFacingY(0);
                break;
            case 1:
                newX -= 7;
                player.setFacingX(-1);
                player.setFacingY(0);
                break;
            case 2:
                newY += 7;
                player.setFacingY(1);
                player.setFacingX(0);
                break;
            case 3:
                newY -= 7;
                player.setFacingY(-1);
                player.setFacingX(0);
                break;
            case 4:
                newX += 7;
                newY += 7;
                player.setFacingX(1);
                player.setFacingY(1);
                break;
            case 5:
                newX -= 7;
                newY += 7;
                player.setFacingX(-1);
                player.setFacingY(1);
                break;
            case 6:
                newX += 7;
                newY -= 7;
                player.setFacingX(1);
                player.setFacingY(-1);
                break;
            case 7:
                newX -= 7;
                newY -= 7;
                player.setFacingX(-1);
                player.setFacingY(-1);
                break;
            default:
                return player.shoot();
        }

        int right = ovalX + ovalWidth;
        int bottom = ovalY + ovalHeight;

        if (newX >= ovalX && newX + player.getWidth() <= right && newY >= ovalY && newY + player.getHeight() <= bottom) {

            player.setPositionX(newX);
            player.setPositionY(newY);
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
