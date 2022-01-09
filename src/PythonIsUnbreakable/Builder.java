package PythonIsUnbreakable;
import battlecode.common.*;
import java.util.Random;

public strictfp class Builder{
    static final Random rng = new Random(6147);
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
    static boolean built = false;
    static void runBuilder(RobotController rc) throws GameActionException{
        RobotInfo[] robots = rc.senseNearbyRobots();
        for (int i = 0;i<robots.length;i++){
            if (robots[i].type == RobotType.ARCHON || robots[i].type == RobotType.WATCHTOWER){
                if (robots[i].location.isAdjacentTo(rc.getLocation())){
                    if (robots[i].health < 1000){
                        if (rc.canRepair(robots[i].location)){
                        rc.repair(robots[i].location);}
                    }else{
                        if (rc.canMutate(robots[i].location)){
                        rc.mutate(robots[i].location);}
                    }

                }else{
                    navi.navi(rc,robots[i].location);
                }
            }
        }
        Direction dir = directions[rng.nextInt(directions.length)];
        if (rc.canBuildRobot(RobotType.WATCHTOWER,dir) && built == false){
            rc.buildRobot(RobotType.WATCHTOWER,dir);
            built = true;
        }
    }

}
