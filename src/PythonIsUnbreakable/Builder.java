package PythonIsUnbreakable;
import battlecode.common.*;
import java.util.Random;

<<<<<<< HEAD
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

=======
public class Builder extends Robot {
    boolean built = false;

    public Builder(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();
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
                    nav.navigate(robots[i].location);
                }
            }
        }
        Direction dir = directions[rng.nextInt(directions.length)];
        if (rc.canBuildRobot(RobotType.WATCHTOWER,dir) && built == false){
            rc.buildRobot(RobotType.WATCHTOWER,dir);
            built = true;
        }
    }
>>>>>>> 220d413f71bd86a1afe0bfa5a19c1c13e2c18229
}
