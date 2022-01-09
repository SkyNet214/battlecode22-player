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
    static boolean builtabuilder = false;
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
        MapLocation[] leadpos = rc.senseNearbyLocationsWithLead(RobotType.ARCHON.visionRadiusSquared);
        int lead = 0;
        for (int i = 0;i<leadpos.length;i++){
            lead = lead+rc.senseLead(leadpos[i]);
        }
        if (rc.getRoundNum() == 1){
            int unbelegt = 11;
            for (int i = 1;i<11;i++){
                int nowarray = rc.readSharedArray(i);
                if (nowarray == 0){
                    unbelegt = i;
                    break;
                }
            }
            MapLocation[] opp = navi.opposite(rc,rc.getLocation());
            for (int i=0;i<3;i++){
                if (unbelegt+i<11){
                    rc.writeSharedArray(unbelegt+i,opp[i].x/60+opp[i].y%60);
                    rc.writeSharedArray(11+(unbelegt+i-1)/2,8*256+8);
                }
            }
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
        if (newlead < 10000 && (newlead - oldlead < newlead*0.01 || newlead - oldlead < 3 || lead>= 50)){
            if (rc.canBuildRobot(RobotType.MINER,dir)){rc.buildRobot(RobotType.MINER,dir);}
        } else if (builtabuilder = false){
            if (rc.canBuildRobot(RobotType.BUILDER,dir)){rc.buildRobot(RobotType.BUILDER,dir);
            builtabuilder = true;}
        }else{
            if (rc.canBuildRobot(RobotType.SOLDIER,dir)){rc.buildRobot(RobotType.SOLDIER,dir);}
        }
    }
}


