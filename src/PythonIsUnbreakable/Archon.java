package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

public class Archon extends Robot {
    int oldlead = 200;
    int newlead = 200;
    int new26 = 0;
    int old26 = 0;
    boolean builtabuilder = false;
    int soldiers = 0;
    int myarchonnum = 0;

    public Archon(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();

        if (rc.getRoundNum() == 1){
            myarchonnum = rc.readSharedArray(26)+1;
            if (rc.readSharedArray(28) == 0){
                rc.writeSharedArray(28,rc.getID());
            }
            int unbelegt = 11;
            for (int i = 1;i<11;i++){
                int nowarray = rc.readSharedArray(i);
                if (nowarray == 0){
                    unbelegt = i;
                    break;
                }
            }
            MapLocation[] opp = nav.opposite(rc,rc.getLocation());
            for (int i=0;i<3;i++){
                if (unbelegt+i<11){
                    rc.writeSharedArray(unbelegt+i,opp[i].x/60+opp[i].y%60);
                    rc.writeSharedArray(11+(unbelegt+i-1)/2,8*256+8);
                }
            }
        }
        old26 = new26;
        new26 = rc.readSharedArray(26)+myarchonnum;
        rc.writeSharedArray(26,new26);

        oldlead = newlead;
        newlead = rc.getTeamLeadAmount(rc.getTeam());
        MapLocation[] leadpos = rc.senseNearbyLocationsWithLead(RobotType.ARCHON.visionRadiusSquared);
        int lead = 0;
        for (int i = 0;i<leadpos.length;i++){
            lead = lead+rc.senseLead(leadpos[i]);
        }
        int miners = rc.readSharedArray(0);
        if (new26-old26%myarchonnum == 0){
            rc.writeSharedArray(0,0);
            rc.writeSharedArray(27,0);
        }
        // Pick a direction to build in.
        Direction dir = directions[rng.nextInt(directions.length)];

        int soldiersneeded = 0;
        for (int i = 17;i<24;i++){
            soldiersneeded += rc.readSharedArray(i)/256;
            soldiersneeded += rc.readSharedArray(i)%256;
        }
        soldiersneeded = soldiersneeded+10;
        if (rc.readSharedArray(28) == rc.getID() && false){
            MapLocation parkplatz = new MapLocation(0,0);
            boolean kannparken = false;
            for (int i = 1;i<16;i++){
                if (nav.inttopos(rc.readSharedArray(i)).x != 0){
                    parkplatz = nav.inttopos(rc.readSharedArray(i));
                    kannparken = true;
                    break;
                }
            }

            if (rc.getMode() == RobotMode.TURRET){
                if (rc.senseNearbyLocationsWithLead(myloc,34,2).length/2 >= 1){
                    if (rc.canBuildRobot(RobotType.MINER,dir)){rc.buildRobot(RobotType.MINER,dir);}
                }else if (soldiersneeded > soldiers){
                    if (rc.canBuildRobot(RobotType.SOLDIER,dir)){rc.buildRobot(RobotType.SOLDIER,dir);soldiers++;}
                }else if (kannparken){
                    if (myloc.distanceSquaredTo(parkplatz) >= 80 ){
                        if (rc.canTransform()){rc.transform();}
                    }
                }
            }
            if (rc.getMode() == RobotMode.PORTABLE && kannparken){
                if (myloc.distanceSquaredTo(parkplatz) <= 80 ){
                    if (rc.canTransform()){rc.transform();}
                }
                if (parkplatz.x != 0){
                    nav.navigate(parkplatz);
                }
            }
            System.out.println("\n");
        }else{
            if (0.02*rc.getMapWidth()*rc.getMapHeight()/10 >= rc.readSharedArray(0) || (rc.senseNearbyLocationsWithLead(myloc,34,50).length/2 >= 1)){
                if (rc.canBuildRobot(RobotType.MINER,dir)){rc.buildRobot(RobotType.MINER,dir);}
            } else if (builtabuilder == false){
                if (rc.canBuildRobot(RobotType.BUILDER,dir)){rc.buildRobot(RobotType.BUILDER,dir);
                    builtabuilder = true;}
            }else if (soldiersneeded*1.2 > soldiers){
                if (rc.canBuildRobot(RobotType.SOLDIER,dir)){rc.buildRobot(RobotType.SOLDIER,dir);soldiers++;}
            }else{
                RobotInfo[] bots = rc.senseNearbyRobots(myloc,20,rc.getTeam());
                for (RobotInfo bot:bots){
                    if (bot.health < bot.type.health && rc.canRepair(bot.location)){
                        rc.repair(bot.location);
                    }
                }
            }
        }
    }
}
