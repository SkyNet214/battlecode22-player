package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public strictfp class Archon {
    static final Random rng = new Random(6147);
    static int oldlead = 200;
    static int newlead = 200;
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

    static void runArchon(RobotController rc) throws GameActionException {
        oldlead = newlead;
        newlead = rc.getTeamLeadAmount(rc.getTeam());
        if (rc.getRoundNum() == 1){

            rc.writeSharedArray(1,navi.opposite(rc,rc.getLocation()).x/60+navi.opposite(rc,rc.getLocation()).y%60);
        }
        int miners = rc.readSharedArray(0);
        rc.writeSharedArray(0,0);
        // Pick a direction to build in.
        Direction dir = directions[rng.nextInt(directions.length)];
        boolean buildsoldier = false;
        for (int i = 1;i<11;i++){
            if (rc.readSharedArray(i)!=0){
                buildsoldier=true;
            }
        }
        if (newlead - oldlead < newlead*0.01 || newlead - oldlead < 3){
            if (rc.canBuildRobot(RobotType.MINER,dir)){rc.buildRobot(RobotType.MINER,dir);}
        } else {
            if (rc.canBuildRobot(RobotType.SOLDIER,dir)){rc.buildRobot(RobotType.SOLDIER,dir);}
        }
    }
}


