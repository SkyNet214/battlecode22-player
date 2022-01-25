package PythonIsUnbreakable;
import battlecode.common.*;

public class Navigation {
    RobotController rc;
    Direction scoutDir;
    double passabilityLimit = 0.1;
    int failed = 0; // number of failed attempts to move exactly in given direction

    public Navigation(RobotController r) {
        rc = r;
        scoutDir = Util.randomDirection();
    }

    /**
     * Attempts to move in a given direction.
     *
     * @param dir The intended direction of movement
     * @return true if a move was performed
     * @throws GameActionException
     */

    public boolean tryMove(Direction dir) throws GameActionException{
        if (rc.canMove(dir)) {
            rc.move(dir);
            return true;
        } else {
            return false;
        }
    }

    public Direction rotate(Direction dir,int grade) {
        int pos = -1;
        for(int i = 0; i < Util.directions.length; i++) {
            if(Util.directions[i] == dir) {
                pos = i;
                break;
            }
        }
        return Util.directions[(pos+grade)%8];
    }


    void wich_symmetrie() throws GameActionException{
        MapLocation myloc = rc.getLocation();
        boolean horizontal_possible = true;
        boolean vertical_possible = true;
        boolean rotational_possible = true;
        MapLocation[] opp = opposite(rc,myloc);
        int r = rc.senseRubble(myloc);
        if (rc.canSenseLocation(opp[0]) && !(rc.senseRubble(opp[0]) == r)){
            rotational_possible = false;
        }
        if (rc.canSenseLocation(opp[1]) && !(rc.senseRubble(opp[1]) == r)){
            vertical_possible = false;
        }
        if (rc.canSenseLocation(opp[2]) && !(rc.senseRubble(opp[2]) == r)){
            horizontal_possible = false;
        }
        boolean[] possible = {horizontal_possible,vertical_possible,rotational_possible};
        int x = rc.readSharedArray(31);
        int sub = 0;
        int powers_of_2 = 1;
        for (int i=0;i<3;i++){
            if (x%2==1 && !possible[i]){
                sub = sub + powers_of_2;
            }
            x = x/2;
            powers_of_2 = powers_of_2 * 2;
        }
        if (sub>0){
            rc.writeSharedArray(31,rc.readSharedArray(31)-sub);
        }
    }

    boolean navigate4(MapLocation loc) throws GameActionException{
        if (loc.x<0||loc.x>=rc.getMapWidth()||loc.y<0||loc.y>=rc.getMapHeight()){
            return false;
        }
        MapLocation myloc = rc.getLocation();
        float[][] rubble = {{0F,0F,0F,0F,0F},{0F,0F,0F,0F,0F},{0F,0F,0F,0F,0F},{0F,0F,0F,0F,0F},{0F,0F,0F,0F,0F}};
        int start_distance = myloc.distanceSquaredTo(loc);
        float base_cooldown = rc.getType().movementCooldown;
        for (int dx=-2;dx<=2;dx++){
            for (int dy=-2;dy<=2;dy++){
                MapLocation pos = new MapLocation(myloc.x+dx, myloc.y+dy);
                if (rc.canSenseLocation(pos)){
                    rubble[dx+2][dy+2] = rc.senseRubble(pos)/10F;
                }else{
                    rubble[dx+2][dy+2] = 1000000000000000000F;
                }
            }
        }
        float most_efficiant = -1000F;
        int w = 0;
        for (int d1=0;d1<8;d1++){
            int x = 2+Util.directions[d1].getDeltaX();
            int y = 2+Util.directions[d1].getDeltaY();
            int cooldown1 = 0 + (int)((1F+(rubble[x])[y])*base_cooldown);
            MapLocation p1 = myloc.add(Util.directions[d1]);
            if (rc.onTheMap(p1)){
                if (rc.senseRobotAtLocation(p1)==null && rc.canSenseLocation(p1)){
                    if (d1%2 == 0){
                        for (int a=-1;a<=1;a++){
                            int d2 = d1 + a;
                            if (d2>7){
                                d2 = d2 - 8;
                            }else if (d2<0){
                                d2 = d2 + 8;
                            }
                            int p1_2 = x+Util.directions[d2].getDeltaX();
                            int p2_2 = y+Util.directions[d2].getDeltaY();
                            int cooldown2;
                            MapLocation p2;
                            if (p1.equals(loc)){
                                cooldown2 = cooldown1;
                                p2 = p1;
                            }else{
                                cooldown2 = cooldown1 + (int)((1F+(rubble[p1_2])[p2_2])*base_cooldown);
                                p2 = p1.add(Util.directions[d2]);
                            }
                            if (most_efficiant<((float)((start_distance-loc.distanceSquaredTo(p2)))/((float)cooldown2)) && rc.canSenseLocation(p2)){
                                w = d1;
                                most_efficiant = ((float)((start_distance-loc.distanceSquaredTo(p2)))/((float)cooldown2));
                            }
                        }
                    }else{
                        for (int a=-2;a<=2;a++){
                            int d2 = d1 + a;
                            if (d2>7){
                                d2 = d2 - 8;
                            }else if (d2<0){
                                d2 = d2 + 8;
                            }
                            int p1_2 = x+Util.directions[d2].getDeltaX();
                            int p2_2 = y+Util.directions[d2].getDeltaY();
                            int cooldown2;
                            MapLocation p2;
                            if (p1.equals(loc)){
                                cooldown2 = cooldown1;
                                p2 = p1;
                            }else{
                                cooldown2 = cooldown1 + (int)((1F+(rubble[p1_2])[p2_2])*base_cooldown);
                                p2 = p1.add(Util.directions[d2]);
                            }
                            if (most_efficiant<((float)((start_distance-loc.distanceSquaredTo(p2)))/((float)cooldown2)) && rc.canSenseLocation(p2)){
                                w = d1;
                                most_efficiant = ((float)((start_distance-loc.distanceSquaredTo(p2)))/((float)cooldown2));
                            }
                        }
                    }
                }
            }
        }
        if (most_efficiant>=0){
            return tryMove(Util.directions[w]);
        }else{
            return false;
        }
    }

    boolean navigate3(MapLocation loc) throws GameActionException{
        MapLocation myloc = rc.getLocation();
        if (myloc == loc) {
            return true;
        } else {
            if (tryMove(myloc.directionTo(loc))) {
                return false;
            } else {
                tryMove(rotate(myloc.directionTo(loc),1));
                tryMove(rotate(myloc.directionTo(loc),7));
                tryMove(rotate(myloc.directionTo(loc),2));
                tryMove(rotate(myloc.directionTo(loc),6));
                return false;
            }
        }
    }

    boolean navigate2(MapLocation dest) throws GameActionException {
        MapLocation myloc = rc.getLocation();
        if (myloc == dest) {
            return true;
        }
        Direction dir = myloc.directionTo(dest);
        if (tryMove(dir)) { return true; }
        if (tryMove(dir.rotateRight())) { return true; }
        if (tryMove(dir.rotateLeft())) { return true; }
        if (tryMove(dir.rotateRight().rotateRight())) { return true; }
        if (tryMove(dir.rotateLeft().rotateLeft())) { return true; }
        return false;
    }

    boolean navigate(MapLocation dest) throws GameActionException {
        return navigate4(dest);
        /**MapLocation myloc = rc.getLocation();
        if (myloc == dest) {
            return true;
        }
        if (failed >= 5) {

            failed = 0;
        }
        Direction dir = myloc.directionTo(dest);
        if (tryMove(dir)) { if (failed >= 1) { failed -= 1; } return true; }
        if (tryMove(dir.rotateRight())) { failed += 1; return true; }
        if (tryMove(dir.rotateLeft())) { failed += 1; return true; }
        if (tryMove(dir.rotateRight().rotateRight())) { failed += 1; return true; }
        if (tryMove(dir.rotateLeft().rotateLeft())) { failed += 1; return true; }
        failed += 1;
        return false;**/
    }

    boolean navigate(Direction dir) throws GameActionException {
        if (failed >= 5) {
            failed = 0;
        }
        if (tryMove(dir)) { if (failed >= 1) { failed -= 1; } return true; }
        if (tryMove(dir.rotateRight())) { failed += 1; return true; }
        if (tryMove(dir.rotateLeft())) { failed += 1; return true; }
        if (tryMove(dir.rotateRight().rotateRight())) { failed += 1; return true; }
        if (tryMove(dir.rotateLeft().rotateLeft())) { failed += 1; return true; }
        failed += 1;
        return false;
    }

    boolean runaway2(MapLocation loc) throws GameActionException {
        if (loc != null) {
            MapLocation myloc = rc.getLocation();
            if (myloc == loc) {
                return true;
            } else {
                Direction dir = loc.directionTo(myloc);
                if (tryMove(dir)) {
                    return false;
                } else {
                    if(!tryMove(rotate(dir, 1))){
                        if(!tryMove(rotate(dir, 7))){
                            if(!tryMove(rotate(dir, 2))){
                                if(!tryMove(rotate(dir, 6))){
                                }}}}
                    scout();
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    boolean runaway(MapLocation loc) throws GameActionException {
        if (loc != null) {
            MapLocation myloc = rc.getLocation();
            if (myloc == loc) {
                return true;
            } else {
                Direction dir = loc.directionTo(myloc);
                if (navigate(myloc.add(dir))) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    void scout() throws GameActionException {

        if (rc.canMove(scoutDir)) {
            rc.move(scoutDir);
            System.out.println("scouted towards " + scoutDir);
        } else if (rc.isMovementReady()) {
            scoutDir = Util.randomDirection();
            System.out.println("changed scouting direction to " + scoutDir);
        }
    }

    void scout2() throws GameActionException {

        if (navigate(scoutDir)) {
            System.out.println("scouted towards " + scoutDir);
        } else if (rc.isMovementReady()) {
            scoutDir = Util.randomDirection();
            System.out.println("changed scouting direction to " + scoutDir);
        }
    }

    void orbit(MapLocation center, int maxDistance, int minDistance) throws GameActionException {
        MapLocation myloc = rc.getLocation();
        int distanceToCenter = myloc.distanceSquaredTo(center);
        if (distanceToCenter < minDistance) {
            navigate(myloc.add(myloc.directionTo(center).opposite()));
        } else if (distanceToCenter > maxDistance) {
            navigate(myloc.add(myloc.directionTo(center)));
        }
        Direction dir = myloc.directionTo(center).rotateLeft().rotateLeft();
        if (myloc.add(dir).distanceSquaredTo(center) > maxDistance) {
            dir = dir.rotateRight();
        } else if (myloc.add(dir).distanceSquaredTo(center) < minDistance) {
            dir = dir.rotateLeft();
        }

        if (navigate(myloc.add(dir))) {
            Clock.yield();
        }
    }

    static int postoint(MapLocation pos){
        return pos.x*60+pos.y;
    }
    static MapLocation inttopos(int integer){
        return new MapLocation(integer/60,integer%60);
    }

    MapLocation[] opposite(RobotController rc,MapLocation pos) throws GameActionException{
        MapLocation[] opp = {new MapLocation(rc.getMapWidth()-pos.x,rc.getMapHeight()-pos.y),new MapLocation(pos.x,rc.getMapHeight()-pos.y),new MapLocation(rc.getMapWidth()-pos.x,pos.y)};
        return opp;
    }
}
