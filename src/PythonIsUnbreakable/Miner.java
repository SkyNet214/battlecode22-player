package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public strictfp class Miner {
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

    static void runMiner(RobotController rc) throws GameActionException {
        int miner = rc.readSharedArray(0);
        rc.writeSharedArray(0,miner+1);
        // Try to mine on squares around us.
        MapLocation lead = new MapLocation(100,100);
        boolean foundlead = false;
        MapLocation[] inview=rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),RobotType.MINER.visionRadiusSquared);
        for (int i=0;i<inview.length ;i++) {
            if (rc.senseLead(inview[i])>1){
                lead = inview[i];
                foundlead = true;
                break;
            }
        }
        if (foundlead == true && rc.getLocation().isAdjacentTo(lead)){
            if (rc.canMineLead(lead)){
                rc.mineLead(lead);
            }
        }else if (rc.senseNearbyRobots(rc.getLocation(), 20, rc.getTeam()).length>=15 && rc.senseLead(rc.getLocation()) == 0){
            rc.disintegrate();
        }else if (foundlead == true ){
            navi.navi(rc,lead);
        }else {
            // Also try to move randomly.
            Direction dir = directions[rng.nextInt(directions.length)];
            if (rc.canMove(dir)) {
                rc.move(dir);
            }
        }
    }
}



