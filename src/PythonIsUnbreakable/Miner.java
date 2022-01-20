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

        //todo: zu alten schlacht feldern hingehen
        // suche freie pb felder
        MapLocation leadTiles[] = rc.senseNearbyLocationsWithLead(RobotType.MINER.visionRadiusSquared);
        for (MapLocation l : leadTiles) {
            if (!isOccupied(l)){
                freeLeadTiles.put(l, rc.senseLead(l));
            }
        }



        // zwei hauptfaelle: target bekannt oder target unbekannt
        if (target != null) {
            rc.setIndicatorString("#");
            // FALL 1: target ist bekannt

            //schlechter fix vom miner mint nicht problem
            for (Direction d : Util.directionswithcenter) {
                MapLocation leadpos = myloc.add(d);
                if (rc.onTheMap(leadpos)) {
                    tryMineLead(leadpos);
                }
            }


            // wenn optimal unbekannt ist und die umgebung von target in sichtweite ist, dann finde optimal
            optimal = target;

            // wenn optimal bekannt ist und optimal erreicht wurde oder ein benachbartes feld von target erreicht wurde (falls optimal besetzt ist)
            if (optimal != null && (myloc == optimal || ((target.isAdjacentTo(myloc) || target == myloc) && rc.isLocationOccupied(optimal)))) {
                rc.setIndicatorString("M");
                /* if (( senseNearbyRobotsOfType(target, 2, rc.getTeam(), RobotType.MINER).length > 6 && rc.senseLead(target) <= 1 ) || rc.senseLead(target) < 1) {
                    freeLeadTiles.remove(target);
                    target = null;
                    optimal = null;
                } else */
                if (rc.senseLead(target) > 1) {
                    // versuche solange pb abzubauen bis nur noch 1 pb übrig ist (nachhaltig abbauen)
                    tryMineLead(target);
                } else {
                    // wenn nur noch 1 pb übrig ist, dann setzte denn cooldown vom feld auf 100 und setze target und optimal zurück
                    freeLeadTiles.put(target, 1);
                    target = null;
                    optimal = null;
                }
            } else {
                rc.setIndicatorString("G");
                nav.navigate(target);
            }
        } else {
            rc.setIndicatorString(" ");
            // FALL 2: target ist unbekannt

            // falls keine freien pb felder bekannt sind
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
                    for (MapLocation l : readyTiles) {
                        if ((freeLeadTiles.get(l) / (myloc.distanceSquaredTo(l) + 1)) < (freeLeadTiles.get(target) / (myloc.distanceSquaredTo(target) + 1))) {
                            target = l;
                        }
                    }
                }
            }
            // wenn immernoch kein target gefunden wurde, dann versuch entweder dich vom eigenen archon zu entfernen oder einfach erkunden
            if (target == null) {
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
        }

        // jede runde alle cooldowns um 1 senken
        for (MapLocation l : freeLeadTiles.keySet()) {
            int val = freeLeadTiles.get(l);
            if (val > 0) {
                freeLeadTiles.put(l, val+(5/20));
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
        if (senseNearbyRobotsOfType(leadTile, 2, rc.getTeam(), RobotType.MINER).length > 0) {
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


