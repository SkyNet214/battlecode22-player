package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public class Miner extends Robot {
    int age = 0;
    MapLocation ziel = null;
    static int not_moved_rounds = 0;
    static MapLocation last_pos = new MapLocation(100,100);
    static boolean low_cooldown = false;
    public Miner(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();
        detect_enemie.detect_enemie(rc);
        int miner = rc.readSharedArray(0);
        rc.writeSharedArray(0,miner+1);
        // Try to mine on squares around us.
        MapLocation lead = new MapLocation(100,100);
        boolean foundlead = false;
        for (int j=1;j<=RobotType.MINER.visionRadiusSquared;j++){
            MapLocation[] inview=rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),j);
            for (int i=0;i<inview.length ;i++) {
                if (rc.senseLead(inview[i])>1){
                    lead = inview[i];
                    foundlead = true;
                    break;
                }
            }
            if (foundlead){
                ziel = null;
                break;
            }
        }
        if (foundlead == true && rc.getLocation().isAdjacentTo(lead)){
            while (rc.canMineLead(lead) && rc.senseLead(lead) > 1){
                rc.mineLead(lead);
            }
        }else if (foundlead == true ){
            nav.navigate(lead);
        }else if (!(ziel == null)){
            if (not_moved_rounds < 5){
                if (rc.getLocation() == ziel){
                    ziel = null;
                }else{
                    nav.navigate(ziel);
                }
            }else{
                int x = ((2*rc.getLocation().x)/rc.getMapWidth())*(rc.getMapWidth()/2)+rng.nextInt(rc.getMapWidth()/2);
                int y = ((2*rc.getLocation().y)/rc.getMapHeight())*(rc.getMapHeight()/2)+rng.nextInt(rc.getMapHeight()/2);
                ziel = new MapLocation(x,y);
                not_moved_rounds = 0;
            }
        }else {
            ziel = nav.opposite(rc,rc.getLocation())[rng.nextInt(3)];
            nav.navigate( ziel);
        }
        if (rc.getMovementCooldownTurns() <= 1){
            low_cooldown = true;
        }else{
            low_cooldown = false;
        }
        age++;
    }

    public void goOutOfTheWay() throws GameActionException {
        RobotInfo allies[] = rc.senseNearbyRobots(rc.getType().visionRadiusSquared, rc.getTeam());
        for (RobotInfo r : allies) {
            if (r.type == RobotType.SOLDIER && myloc.distanceSquaredTo(r.location) < 2) {
                nav.runaway(r.location);
            }
        }
    }
}


