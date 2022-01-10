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

     public Miner(RobotController rc) {
         super(rc);
     }

<<<<<<< HEAD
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
             if (rc.getLocation() == ziel){
                 ziel = null;
             }else{
                 nav.navigate(ziel);
             }
         }else {
             ziel = nav.opposite(rc,rc.getLocation())[rng.nextInt(3)];
             nav.navigate(ziel);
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
=======
    static MapLocation ziel = null;

    static void runMiner(RobotController rc) throws GameActionException {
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
            navi.navi(rc,lead);
        }else if (!(ziel == null)){
            if (rc.getLocation() == ziel){
                ziel = null;
            }else{
                navi.navi(rc,ziel);
            }
        }else {
            ziel = navi.opposite(rc,rc.getLocation())[rng.nextInt(3)];
            navi.navi(rc, ziel);
        }
        age++;
>>>>>>> main
    }
}



