package PythonIsUnbreakable;
import battlecode.common.*;

import java.util.Map;
import java.util.Random;

public class Robot {
    RobotController rc;
    Navigation nav;
    MapLocation myloc; // aktuelle eigene Position/MapLocation; wird jede Runde aktualisiert
    MapLocation home;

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

    /**
     * A random number generator.
     * We will use this RNG to make some random moves. The Random class is provided by the java.util.Random
     * import at the top of this file. Here, we *seed* the RNG with a constant number (6147); this makes sure
     * we get the same sequence of numbers every time this code is run. This is very useful for debugging!
     */
    static final Random rng = new Random(6147);

    public Robot(RobotController rc) {
        this.rc = rc;
        this.nav = new Navigation(rc);
        for (RobotInfo rb : rc.senseNearbyRobots(2, rc.getTeam())) {
            if (rb.type == RobotType.ARCHON) {
                home = rb.location;
            }
        }
    }

    public void takeTurn() throws GameActionException {
        myloc = rc.getLocation();
    }

    boolean tryBuild(Direction dir, RobotType type) throws GameActionException {
        if (rc.isActionReady()) {
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.rotateLeft()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.rotateRight()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.rotateLeft().rotateLeft()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.rotateRight().rotateRight()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.opposite().rotateRight()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.opposite().rotateLeft()); return true; }
            if (rc.canBuildRobot(type, dir)) { rc.buildRobot(type, dir.opposite()); return true; }
        } return false;
    }
}