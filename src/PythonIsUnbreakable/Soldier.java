package PythonIsUnbreakable;

import battlecode.common.*;
import java.util.Random;

public class Soldier extends Robot {

    MapLocation gotopos = null;
    int pos_in_array = 0;
    static boolean ordered_another = false;
    static int old_health = 50;
    public Soldier(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        detect_enemie.detect_enemie(rc);

        int soldier = rc.readSharedArray(27);
        rc.writeSharedArray(27,(soldier+1)%(65536));

        if (gotopos == null){
            int not_used_soldiers = rc.readSharedArray(29)+1;
            rc.writeSharedArray(29,not_used_soldiers%(65536));
        }

        // Try to attack someone
        int radius = rc.getType().actionRadiusSquared;
        Team opponent = rc.getTeam().opponent();
        RobotInfo[] enemies = rc.senseNearbyRobots(radius, opponent);
        if (enemies.length > 0) {
            boolean military = false;
            MapLocation toAttack = enemies[0].location;
            float part_of_max_health = 1.0F;
            for (int i = 0; i < enemies.length; i++) {
                if (enemies[i].type == RobotType.ARCHON) {
                    if (rc.canAttack(enemies[i].location)){
                        rc.attack(enemies[i].location);
                    }
                }else { if (enemies[i].type == RobotType.SOLDIER || enemies[i].type == RobotType.WATCHTOWER) {
                    if (!military) {
                        military = true;
                        toAttack = enemies[i].location;
                        part_of_max_health = enemies[i].health/enemies[i].type.health;
                    }else{
                        if (part_of_max_health > enemies[i].health/enemies[i].type.health){
                            toAttack = enemies[i].location;
                            part_of_max_health = enemies[i].health/enemies[i].type.health;
                        }}
                }
                    if (!military){
                        if (part_of_max_health > enemies[i].health/enemies[i].type.health) {
                            toAttack = enemies[i].location;
                            part_of_max_health = enemies[i].health / enemies[i].type.health;
                        }
                    }
                }
            }
            if (rc.canAttack(toAttack)) {
                rc.attack(toAttack);
            }
        }else{
            boolean new_goal = false;
            if (gotopos == null){
                new_goal = true;
                int smallest = 10000;
                for (int i = 1;i<17;i++){
                    int nowarray = rc.readSharedArray(i);
                    if (i%2 == 1){
                        int kommen = rc.readSharedArray(17+(i-1)/2)%256;
                        if (kommen > 0 && nowarray != 0 && new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation()) <= smallest){
                            smallest = new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation());
                            gotopos = new MapLocation(nowarray/60,nowarray%60);
                            pos_in_array = i;
                        }
                    } else {
                        int kommen = rc.readSharedArray(17+(i-1)/2)/256;
                        if (kommen > 0 && nowarray != 0 && new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation()) <= smallest){
                            smallest = new MapLocation(nowarray/60,nowarray%60).distanceSquaredTo(rc.getLocation());
                            gotopos = new MapLocation(nowarray/60,nowarray%60);
                            pos_in_array = i;
                        }
                    }
                }
            }
            if (gotopos != null && gotopos.distanceSquaredTo(rc.getLocation())>10){
                nav.navigate(gotopos);
                if (new_goal){
                    if (pos_in_array%2 == 1){
                        rc.writeSharedArray(17+(pos_in_array-1)/2,rc.readSharedArray(17+(pos_in_array-1)/2)-1);
                    }else {
                        rc.writeSharedArray(17+(pos_in_array-1)/2,rc.readSharedArray(17+(pos_in_array-1)/2)-256);
                    }
                }
                if (rc.readSharedArray(pos_in_array) == 0){
                    gotopos = null;
                    pos_in_array = 0;
                    ordered_another = false;
                }else if ((rc.readSharedArray(25)/(Math.pow(2,pos_in_array-1)))%2 == 0){
                    rc.writeSharedArray(25,rc.readSharedArray(25)+(int)Math.pow(2,pos_in_array-1));
                }
            }
        }
        if (gotopos != null && 2.5*rc.getHealth() < old_health && !ordered_another){
            ordered_another = true;
            rc.writeSharedArray(17+(pos_in_array-1)/2,rc.readSharedArray(17+(pos_in_array-1)/2)+1);
        }
        old_health = rc.getHealth();
        radius = rc.getType().visionRadiusSquared;
        enemies = rc.senseNearbyRobots(radius, opponent);
        if (enemies.length >0){
            int n_north = 0;
            int n_northeast = 0;
            int n_east = 0;
            int n_southeast = 0;
            int n_south = 0;
            int n_southwest = 0;
            int n_west = 0;
            int n_northwest = 0;
            for (int i=0; i<enemies.length;i++){
                Direction to_enemie = rc.getLocation().directionTo(enemies[i].location);
                if (to_enemie == Direction.NORTH){
                    n_north++;
                } else if (to_enemie == Direction.NORTHEAST){
                    n_northeast ++;
                } else if (to_enemie == Direction.EAST){
                    n_east ++;
                } else if (to_enemie == Direction.SOUTHEAST){
                    n_southeast ++;
                } else if (to_enemie == Direction.SOUTH){
                    n_south ++;
                } else if (to_enemie == Direction.SOUTHWEST){
                    n_southwest ++;
                } else if (to_enemie == Direction.WEST){
                    n_west ++;
                } else{
                    n_northwest ++;
                }
            }
            int[] array_how_oft = {n_north,n_northeast,n_east,n_southeast,n_south,n_southwest,n_west,n_northwest};
            int most_enemies = 0;
            for (int i=0;i<8;i++){
                if (rc.onTheMap(rc.getLocation().subtract(directions[i]))){
                if (rc.senseRobotAtLocation(rc.getLocation().subtract(directions[i]))==null){
                    if (array_how_oft[i] > array_how_oft[most_enemies]){
                        most_enemies = i;
                    }
                }}
            }
            if (rc.canMove(directions[most_enemies])){
                rc.move(directions[most_enemies]);
            }
        } else {
            int closest = Integer.MAX_VALUE;
            RobotInfo closestbot = null;
            for (RobotInfo bot : rc.senseNearbyRobots(20, rc.getTeam())) {
                if (bot.location.distanceSquaredTo(rc.getLocation()) <= closest) {
                    closest = bot.location.distanceSquaredTo(rc.getLocation());
                    closestbot = bot;
                }
            }
            if (closestbot != null){
                nav.runaway(closestbot.location);
            }else{
                MapLocation ziel = nav.opposite(rc,rc.getLocation())[rng.nextInt(3)];
                nav.navigate(ziel);
            }
        }
    }
}



