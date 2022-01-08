package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

public class Archon extends Robot {
     int oldlead = 200;
     int newlead = 200;

     public Archon(RobotController rc) {
         super(rc);
     }

     public void takeTurn() throws GameActionException {
         super.takeTurn();
        oldlead = newlead;
        newlead = rc.getTeamLeadAmount(rc.getTeam());
        if (rc.getRoundNum() == 1){

            rc.writeSharedArray(1,nav.opposite(rc,rc.getLocation()).x/60+nav.opposite(rc,rc.getLocation()).y%60);
        }
        int miners = rc.readSharedArray(0);
        rc.writeSharedArray(0,0);
        // Pick a direction to build in.
        Direction dir = Util.randomDirection();
        boolean buildsoldier = false;
        for (int i = 1;i<11;i++){
            if (rc.readSharedArray(i)!=0){
                buildsoldier=true;
            }
        }
        if (newlead - oldlead < newlead*0.01 || newlead - oldlead < 3){
            if (rc.canBuildRobot(RobotType.MINER,dir)){rc.buildRobot(RobotType.MINER,dir);}
        } else {
            if (rc.canBuildRobot(RobotType.SOLDIER,dir)){rc.buildRobot(RobotType.SOLDIER,dir);}
        }
    }
}


