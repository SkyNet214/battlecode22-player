package PythonIsUnbreakable;
import battlecode.common.*;

import java.util.Map;

public class Builder extends Robot {
    boolean built = false;
    MapLocation nearestEdge;

    public Builder(RobotController rc) {
        super(rc);

    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();


        /*
        nearestEdge = getNearestMapCorner();
        if (rc.getLocation().isAdjacentTo(nearestEdge)) {
            if (rc.getTeamLeadAmount(rc.getTeam()) > 800) {
                tryBuild(rc.getLocation().directionTo(nearestEdge), RobotType.LABORATORY);
            }
        } else {
            nav.navigate(nearestEdge);
        }
        */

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

    MapLocation getNearestMapCorner() {
        int mapWidth = rc.getMapWidth();
        int mapHeight = rc.getMapHeight();
        MapLocation loc = rc.getLocation();
        MapLocation[] corners = {
                new MapLocation(0,0),
                new MapLocation(mapWidth, 0),
                new MapLocation(0, mapHeight),
                new MapLocation(mapWidth, mapHeight)
        };
        MapLocation nearest = corners[0];
        for (int i = 1; i < 4; i++) {
            if (loc.distanceSquaredTo(corners[i]) < loc.distanceSquaredTo(nearest)) {
                nearest = corners[i];
            }
        }
        return nearest;
    }
}