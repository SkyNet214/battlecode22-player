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
        for (int i=32;i<37;i++){
            MapLocation should_be_an_archon = inttopos(rc.readSharedArray(i));
            if (rc.canSenseLocation(should_be_an_archon) && (rc.senseRobotAtLocation(should_be_an_archon)==null || !(rc.senseRobotAtLocation(should_be_an_archon).type == RobotType.ARCHON))){
                rc.writeSharedArray(i,0);
            }
        }
        int radius = rc.getType().visionRadiusSquared;
        Team opponent = rc.getTeam().opponent();
        Team own = rc.getTeam();
        RobotInfo[] enemies = rc.senseNearbyRobots(radius, opponent);
        RobotInfo[] friends = rc.senseNearbyRobots(radius, own);
        if (enemies.length > friends.length){
            int x_enemie = 0;
            int y_enemie = 0;
            for (int i=0;i<enemies.length;i++){
                x_enemie = x_enemie + enemies[i].location.x;
                y_enemie = y_enemie + enemies[i].location.y;
            }
            x_enemie = x_enemie/enemies.length;
            y_enemie = y_enemie/enemies.length;
            MapLocation pos = new MapLocation(x_enemie,y_enemie);
            boolean isgood = true;
            int unbelegt = 11;
            for (int i = 1;i<17;i++){
                int nowarray = rc.readSharedArray(i);
                if (!(nowarray == 0)){
                    if (inttopos(nowarray).distanceSquaredTo(pos) <= 50){
                        isgood = false;
                    }
                } else {
                    unbelegt = i;
                    break;
                }
            }
            if ((isgood == true) && (unbelegt < 17)){
                rc.writeSharedArray(unbelegt,postoint(pos));
                if (unbelegt%2 == 1){
                    rc.writeSharedArray(17+(unbelegt-1)/2,rc.readSharedArray(17+(unbelegt-1)/2)-rc.readSharedArray(17+(unbelegt-1)/2)%256+16*enemies.length);
                } else {
                    rc.writeSharedArray(17+(unbelegt-1)/2,rc.readSharedArray(17+(unbelegt-1)/2)%256+16*enemies.length*256);
                }
            } 
        } else {
            if (enemies.length == 0){
                MapLocation pos = rc.getLocation();
                for (int i=1;i<17;i++){
                    int z = rc.readSharedArray(i);
                    MapLocation ziel = inttopos(z);
                    if (ziel.distanceSquaredTo(pos) < 5){
                        rc.writeSharedArray(i,0);
                    }
                }
            }
        }
        for (RobotInfo bot : enemies){
            if (bot.type == RobotType.ARCHON){
                boolean notrecorded = true;
                int free = 0;
                for (int i = 32;i<37;i++){
                    if (rc.readSharedArray(i) == 0 && free == 0){
                        free = i;
                    }
                    if (inttopos(rc.readSharedArray(i)) == bot.location){
                        notrecorded = false;
                    }
                }
                if (notrecorded == true){
                    rc.writeSharedArray(free,postoint(bot.location));
                }
            }
        }
    }

    static int postoint(MapLocation pos){
        return pos.x*60+pos.y;
    }
    static MapLocation inttopos(int integer){
        return new MapLocation(integer/60,integer%60);
    }


}
