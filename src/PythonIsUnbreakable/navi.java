package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public strictfp class navi {
    static void navi(RobotController rc,MapLocation pos) throws GameActionException{
        if (rc.canMove(rc.getLocation().directionTo(pos))) {
            rc.move(rc.getLocation().directionTo(pos));
        }
    }
    static MapLocation[] opposite(RobotController rc,MapLocation pos) throws GameActionException{
        MapLocation[] opp = {new MapLocation(rc.getMapWidth()-pos.x,rc.getMapHeight()-pos.y),new MapLocation(pos.x,rc.getMapHeight()-pos.y),new MapLocation(rc.getMapWidth()-pos.x,pos.y)};
        return opp;
    }
}




