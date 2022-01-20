package PythonIsUnbreakable;

import battlecode.common.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public class Miner extends Robot {
    HashMap<MapLocation,Integer> freeLeadTiles = new HashMap<>(); // alle bekannten freien pb felder mit cooldown wert
    MapLocation target = null; // angepeiltes pb feld
    MapLocation optimal = null; // optimales feld um pb abzubauen (feld mit niedrigstem rubble wert)

    public Miner(RobotController rc) {
        super(rc);
    }

    public void takeTurn() throws GameActionException {
        super.takeTurn();

        //NICHT WEGMACHEN
        int miners = rc.readSharedArray(0);
        rc.writeSharedArray(0,miners+1);
        detect_enemie.detect_enemie(rc);
        //NICHT WEGMACHEN

        MapLocation leadTiles[] = rc.senseNearbyLocationsWithLead(RobotType.MINER.visionRadiusSquared);
        if (leadTiles.length > 0) {
            for (MapLocation l : leadTiles) {
                if (!freeLeadTiles.containsKey(l)) {
                    freeLeadTiles.put(l, rc.senseLead(l));
                }
            }
        }



        // todo: zu alten schlacht feldern hingehen ("ich kümmer mich drum" -niklas)

        // suche freie pb felder
        if (target == null) {

            if (!freeLeadTiles.isEmpty()) {
                // suche alle pb felder mit min 4 pb
                ArrayList<MapLocation> readyTiles = new ArrayList<>();
                for (MapLocation l : freeLeadTiles.keySet()) {
                    if (freeLeadTiles.get(l) >= 4) {
                        readyTiles.add(l);
                    }
                }
                // suche das nächste pb feld mit max pb
                if (readyTiles.size() > 0) {
                    target = readyTiles.get(0);
                    int targetLead = freeLeadTiles.get(target);
                    int targetDist = myloc.distanceSquaredTo(target);
                    for (MapLocation l : readyTiles) {
                        if (freeLeadTiles.get(l) / (myloc.distanceSquaredTo(l) + 0.1) < targetLead / (targetDist + 0.1)) {
                            target = l;
                            targetLead = freeLeadTiles.get(target);
                            targetDist = myloc.distanceSquaredTo(target);
                        }
                    }
                }
            }

        }

        if (target != null) {
            if (rc.canSenseLocation(target)) {
                if (rc.senseLead(target) <= 0) {
                    freeLeadTiles.remove(target);
                    target = null;
                    optimal = null;
                } else if (rc.senseLead(target) == 1) {
                    freeLeadTiles.put(target, 1);
                    target = null;
                    optimal = null;
                }
            }

            if (target != null) {

                if (myloc == target || myloc.isAdjacentTo(target)) {
                    tryMineLead(target);
                } else {
                    nav.navigate(target);
                }
            }
        } else {
            // wenn immernoch kein target gefunden wurde, dann versuch entweder dich vom eigenen archon zu entfernen oder einfach erkunden
            MapLocation parkplatz = new MapLocation(0,0);
            boolean kannparken = false;
            for (int i = 1;i<16;i++){
                if (nav.inttopos(rc.readSharedArray(i)).x != 0){
                    parkplatz = nav.inttopos(rc.readSharedArray(i));
                    kannparken = true;
                    break;
                }
            }
            if (kannparken == true && myloc.distanceSquaredTo(parkplatz)>=50){nav.navigate(parkplatz);}
            else{nav.scout();}
        }

        // jede runde wert von allen pb feldern um 5/20 (5pb alle 20 runden) erhöhen
        for (MapLocation l : freeLeadTiles.keySet()) {
            int val = freeLeadTiles.get(l);
            if (val > 0) {
                freeLeadTiles.put(l, val + 5/20);
            }
        }
    }

    boolean tryMineLead(MapLocation loc) throws GameActionException {
        boolean returnval = false;
        for (int i = 1;i<rc.senseLead(loc);i++){
            if (rc.canMineLead(loc)) {
                returnval = true;
                rc.mineLead(loc);
            }
        }
        return returnval;
    }

    boolean isOccupied(MapLocation leadTile) throws GameActionException {
        if (senseNearbyRobotsOfType(leadTile, 2, rc.getTeam(), RobotType.MINER).length > 1) {
            return true;
        }
        return false;
    }

    MapLocation findOptimalMiningSpot(MapLocation leadTile) throws GameActionException {
        MapLocation result = leadTile;
        for (Direction d : Util.directionswithcenter) {
            MapLocation toCheck = leadTile.add(d);
            if (rc.onTheMap(toCheck) && (rc.senseRubble(toCheck) < rc.senseRubble(result))) {
                result = leadTile.add(d);
            }
        } return result;
    }

    RobotInfo[] senseNearbyRobotsOfType(MapLocation center, int radiusSquared, Team team, RobotType type) {
        RobotInfo[] bots = rc.senseNearbyRobots(center, radiusSquared, team);
        RobotInfo[] temp = {};
        ArrayList<RobotInfo> botsOfType = new ArrayList<>();
        for (RobotInfo r : bots) {
            if (r.type == type) {
                botsOfType.add(r);
            }
        }
        return botsOfType.toArray(temp);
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

// TODO: pb klumpen als eine koordiante einspeichern


