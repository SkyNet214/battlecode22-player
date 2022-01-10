package PythonIsUnbreakable;
import battlecode.common.*;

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
}
