package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public strictfp class detect_enemie {
    static void detect_enemie(RobotController rc) throws GameActionException{
        int radius = rc.getType().actionRadiusSquared;
        Team opponent = rc.getTeam().opponent();
        Team own = rc.getTeam();
        RobotInfo[] enemies = rc.senseNearbyRobots(radius, opponent);
        RobotInfo[] friends = rc.senseNearbyRobots(radius, own);
        MapLocation pos = rc.getLocation();
        if (enemies.length > friends.length){
            boolean isgood = true;
            int unbelegt = 11;
            for (int i = 1;i<11;i++){
                int nowarray = rc.readSharedArray(i);
                if (!(nowarray == 0)){
                    if (new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(pos) <= 100){
                        isgood = false;
                    }
                } else {
                    if (unbelegt == 11){
                        unbelegt = i;
                    }
                }
            }
            if ((isgood == true) && (unbelegt < 11)){
                rc.writeSharedArray(unbelegt,pos.x*60+pos.y);
                if (unbelegt%2 == 1){
                    rc.writeSharedArray(11+unbelegt/2,rc.readSharedArray(11+unbelegt/2)-rc.readSharedArray(11+unbelegt/2)%256);
                } else {
                    rc.writeSharedArray(11+unbelegt/2,rc.readSharedArray(11+unbelegt/2)%256);
                }
            } 
        } else {
            for (int i=1;i<11;i++){
                int z = rc.readSharedArray(i);
                MapLocation ziel = new MapLocation(z/60,z%60);
                if (ziel.distanceSquaredTo(pos) < 5){
                    rc.writeSharedArray(i,0);
                }
            }
        }
    }
}
