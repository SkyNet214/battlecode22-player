package PythonIsUnbreakable;
import battlecode.common.*;
import java.util.*;

public class Miner extends Robot {
    public Miner(RobotController rc) {
        super(rc);

    }


    public void takeTurn() throws GameActionException {
        super.takeTurn();
        ArrayList<MapLocation> lead= new ArrayList<>();
        MapLocation inVision[] = rc.getAllLocationsWithinRadiusSquared(rc.getLocation(), rc.getType().visionRadiusSquared);
        for (int i = 0; i<inVision.length; i++) {
            if (rc.senseLead(inVision[i]) > 1) {
                lead.add(inVision[i]);
            }
        }
        if (lead.size() > 0) {
            lead.sort((o1, o2) -> {
                MapLocation myloc = rc.getLocation();
                if (myloc.distanceSquaredTo(o1) < myloc.distanceSquaredTo(o2)) {
                    return -1;
                } else if (myloc.distanceSquaredTo(o1) > myloc.distanceSquaredTo(o2)) {
                    return 1;
                } else {
                    return 0;
                }
            });
            MapLocation nearestLead = lead.get(0);
            if (rc.canMineLead(nearestLead) && rc.getLocation().isAdjacentTo(nearestLead)) {
                rc.mineLead(nearestLead);
            } else {
                rc.move(rc.getLocation().directionTo(nearestLead));
            }
        } else {
            // Also try to move randomly.
            Direction dir = directions[rng.nextInt(directions.length)];
            if (rc.canMove(dir)) {
                rc.move(dir);
            }
        }

    }
}
