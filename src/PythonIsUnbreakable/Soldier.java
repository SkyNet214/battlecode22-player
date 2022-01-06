package PythonIsUnbreakable;
import battlecode.common.*;

public class Soldier extends Robot {
    public Soldier(RobotController rc) {
        super(rc);

    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();
        // Try to attack someone
        int radius = rc.getType().actionRadiusSquared;
        Team opponent = rc.getTeam().opponent();
        RobotInfo[] enemies = rc.senseNearbyRobots(radius, opponent);
        if (enemies.length > 0) {
            MapLocation toAttack = enemies[0].location;
            boolean isgood = true;
            for (int i = 1;i<11;i++){
                int nowarray = rc.readSharedArray(i);
                if (new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(toAttack) <= 100 ){
                    isgood = false;
                }
            }
            if (isgood == true){
                rc.writeSharedArray(1,toAttack.x*60+toAttack.y);
            }
            if (rc.canAttack(toAttack)) {
                rc.attack(toAttack);
            }
        }else{
            int smallest = 10000;
            MapLocation gotopos = null;
            for (int i = 1;i<11;i++){
                int nowarray = rc.readSharedArray(i);
                if (nowarray != 0 && new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation()) <= smallest){
                    smallest = new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation());
                    gotopos = new MapLocation(nowarray/60,nowarray%60);
                }
            }
            if (gotopos != null){
                if (rc.canMove(rc.getLocation().directionTo(gotopos))) {
                    rc.move(rc.getLocation().directionTo(gotopos));
                }
            }
        }

        // Also try to move randomly.
        Direction dir = directions[rng.nextInt(directions.length)];
        if (rc.canMove(dir)) {
            rc.move(dir);
            System.out.println("I moved!");
        }
    }
}
