package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public strictfp class Soldier {
    static final Random rng = new Random(6147);

    /** Array containing all the possible movement directions. */
    static final Direction[] directions = {
            Direction.NORTH,
            Direction.NORTHEAST,
            Direction.EAST,
            Direction.SOUTHEAST,
            Direction.SOUTH,
            Direction.SOUTHWEST,
            Direction.WEST,
            Direction.NORTHWEST,
    };

    static void runSoldier(RobotController rc) throws GameActionException {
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
                navi.navi(rc,gotopos);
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




