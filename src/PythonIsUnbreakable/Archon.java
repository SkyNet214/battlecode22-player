package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

public class Archon extends Robot {
    int oldlead = 200;
    int newlead = 200;
    int newminer = 0;
    int oldminer = 0;
    int newsoldier = 0;
    int oldsoldier = 0;
    int newnotusedsoldier = 0;
    int oldnotusedsoldier = 0;
    int new26 = 0;
    int old26 = 0;
    boolean builtabuilder = false;
    int soldiers = 0;
    int myarchonnum = 0;
    boolean dont_know_sym = true;
    int sym = 4;

    public Archon(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();

        if (rc.getRoundNum() == 1){
            myarchonnum = rc.readSharedArray(26)+1;
            if (rc.readSharedArray(28) == 0){
                rc.writeSharedArray(28,rc.getID());
                rc.writeSharedArray(31,7);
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
                if (unbelegt+i<17){
                    rc.writeSharedArray(unbelegt+i,opp[i].x/60+opp[i].y%60);
                    rc.writeSharedArray(17+(unbelegt+i-1)/2,8*256+8);
                }
            }
        }
        if (dont_know_sym){
            int symmetries = rc.readSharedArray(31);
            if (symmetries==1){//horizontal
                sym = 0;
                MapLocation opp = nav.opposite(rc,rc.getLocation())[2];
                int pos_in_array;
                switch (myarchonnum){
                    case 1: pos_in_array = 32;
                    case 2: pos_in_array = 33;
                    case 4: pos_in_array = 34;
                    case 8: pos_in_array = 35;
                    default: pos_in_array = 63;
                }
                rc.writeSharedArray(pos_in_array,nav.postoint(opp));
                dont_know_sym = false;
            }else if(symmetries==2){//vertical
                sym = 1;
                MapLocation opp = nav.opposite(rc,rc.getLocation())[1];
                int pos_in_array;
                switch (myarchonnum){
                    case 1: pos_in_array = 32;
                    case 2: pos_in_array = 33;
                    case 4: pos_in_array = 34;
                    case 8: pos_in_array = 35;
                    default: pos_in_array = 63;
                }
                rc.writeSharedArray(pos_in_array,nav.postoint(opp));
                dont_know_sym = false;
            }else if(symmetries==4){//rotational
                sym = 2;
                MapLocation opp = nav.opposite(rc,rc.getLocation())[0];
                int pos_in_array;
                switch (myarchonnum){
                    case 1: pos_in_array = 32;
                    case 2: pos_in_array = 33;
                    case 4: pos_in_array = 34;
                    case 8: pos_in_array = 35;
                    default: pos_in_array = 63;
                }
                rc.writeSharedArray(pos_in_array,nav.postoint(opp));
                dont_know_sym = false;
            }else{
                nav.wich_symmetrie();
            }
        }

        old26 = new26;
        new26 = rc.readSharedArray(26)+myarchonnum;
        oldminer = newminer;
        newminer = rc.readSharedArray(0);
        oldsoldier = newsoldier;
        newsoldier = rc.readSharedArray(27);
        oldnotusedsoldier = newnotusedsoldier;
        newnotusedsoldier = rc.readSharedArray(29);
        rc.writeSharedArray(26,new26);

        oldlead = newlead;
        newlead = rc.getTeamLeadAmount(rc.getTeam());
        MapLocation[] leadpos = rc.senseNearbyLocationsWithLead(RobotType.ARCHON.visionRadiusSquared);
        int lead = 0;
        for (int i = 0;i<leadpos.length;i++){
            lead = lead+rc.senseLead(leadpos[i]);
        }
        int not_used_soldiers = (newnotusedsoldier-oldnotusedsoldier)%(65536);
        if ((new26-old26)%myarchonnum == 0){
            int soldiers_go_to_pos = rc.readSharedArray(25);
            rc.writeSharedArray(25,0);
            int powers_of_2 = 1;
            for (int i=1;i<=16;i++){
                if ((!(rc.readSharedArray(i)==0)) && ((soldiers_go_to_pos/powers_of_2)%2==0)){
                    if (i%2==0 && (rc.readSharedArray(17+(i-1)/2)/256) == 0){
                        rc.writeSharedArray(17+(i-1)/2,rc.readSharedArray(17+(i-1)/2)+256*(not_used_soldiers/2));
                        not_used_soldiers = not_used_soldiers-(not_used_soldiers/2);
                    }else if (i%2==1 && (rc.readSharedArray(17+(i-1)/2)%256) == 0){
                        rc.writeSharedArray(17+(i-1)/2,rc.readSharedArray(17+(i-1)/2)+(not_used_soldiers/2));
                        not_used_soldiers = not_used_soldiers-(not_used_soldiers/2);
                    }
                }
                powers_of_2 = powers_of_2*2;
            }
            if (not_used_soldiers>=32){
                for (int i=1;i<=16;i++){
                    if (!(rc.readSharedArray(i)==0)){
                        if (i%2==0){
                            rc.writeSharedArray(17+(i-1)/2,rc.readSharedArray(17+(i-1)/2)+256*((not_used_soldiers-16)/16));
                        }else{
                            rc.writeSharedArray(17+(i-1)/2,rc.readSharedArray(17+(i-1)/2)+((not_used_soldiers-16)/16));
                        }
                    }
                }
            }
            int neadlead = rc.readSharedArray(37);
            for (int i=1;i<16;i=i*2){
                if ((neadlead/i)%2==1 && ((new26-old26)/i)%2==0){
                    neadlead = neadlead - i;
                }
            }
            rc.writeSharedArray(37,neadlead);
        }
        // Pick a direction to build in.
        Direction dir = directions[rng.nextInt(directions.length)];

        int soldiersneeded = 0;
        for (int i = 17;i<24;i++){
            soldiersneeded += rc.readSharedArray(i)/256;
            soldiersneeded += rc.readSharedArray(i)%256;
        }
        soldiersneeded = soldiersneeded+10;
        RobotInfo[] nearby_robots = rc.senseNearbyRobots();
        int nearby_miners = 0;
        int nearby_enemies = 0;
        Team own_team = rc.getTeam();
        for (int i = 0;i<nearby_robots.length;i++){
            if (!(own_team==nearby_robots[i].team)){
                nearby_enemies++;
            }else{
                if (nearby_robots[i].type == RobotType.MINER){
                    nearby_miners++;
                }
            }
        }
        int need_lead = rc.readSharedArray(37);
        boolean should_build = true;
        if (nearby_enemies == 0){
            if ((need_lead/myarchonnum)%2==1){
                rc.writeSharedArray(37,need_lead-myarchonnum);
            }
            if (need_lead>myarchonnum && rc.getTeamLeadAmount(rc.getTeam()) < 150){
                should_build = false;
            }
        }else{
            if ((need_lead/myarchonnum)%2==0){
                rc.writeSharedArray(37,need_lead+myarchonnum);
            }
        }
            
        if (rc.readSharedArray(28) == rc.getID() && rc.getMapHeight() >= 30 && rc.getMapWidth() >= 30 && false){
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
                if (soldiersneeded > soldiers){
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
            if ((0.02*rc.getMapWidth()*rc.getMapHeight()/100 - (newminer-oldminer)%(65536) > soldiersneeded -(newnotusedsoldier-oldnotusedsoldier)%(65536) || lead/(nearby_miners+1) > 40) && nearby_enemies == 0 && should_build){
                if (rc.canBuildRobot(RobotType.MINER,dir) && should_build){rc.buildRobot(RobotType.MINER,dir);}
            } else if (builtabuilder == false && nearby_enemies == 0 && should_build){
                if (rc.canBuildRobot(RobotType.BUILDER,dir)){rc.buildRobot(RobotType.BUILDER,dir);
                    builtabuilder = true;}
            }else if ((soldiersneeded*1.2 > (newnotusedsoldier-oldnotusedsoldier)%(65536) || !(nearby_enemies == 0)) && should_build){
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
