package PythonIsUnbreakable;
import battlecode.common.*;

public class Archon extends Robot {
    public Archon(RobotController rc) {
        super(rc);

    }


    public void takeTurn() throws GameActionException {
        super.takeTurn();
        int miners = rc.readSharedArray(0);
        rc.writeSharedArray(0,0);
        // Pick a direction to build in.
        Direction dir = directions[rng.nextInt(directions.length)];
        if (rng.nextBoolean()) {
            // Let's try to build a miner.
            rc.setIndicatorString("Trying to build a miner");
            if (rc.canBuildRobot(RobotType.MINER, dir) && miners< 30) {
                rc.buildRobot(RobotType.MINER, dir);
            }
        } else {
            // Let's try to build a soldier.
            rc.setIndicatorString("Trying to build a soldier");
            if (rc.canBuildRobot(RobotType.SOLDIER, dir)) {
                rc.buildRobot(RobotType.SOLDIER, dir);
            }
        }
    }
}
