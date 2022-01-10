package PythonIsUnbreakable;
import battlecode.common.*;

<<<<<<< HEAD
public strictfp class Watchtower {
    static void runWatchtower(RobotController rc) throws GameActionException{
=======
public class Watchtower extends Robot {
    public Watchtower(RobotController rc) {
        super(rc);

    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();
>>>>>>> 220d413f71bd86a1afe0bfa5a19c1c13e2c18229
        detect_enemie.detect_enemie(rc);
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
<<<<<<< HEAD
                    }}
=======
                        }}
>>>>>>> 220d413f71bd86a1afe0bfa5a19c1c13e2c18229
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
        }
    }
}
