package GasolineraProbIA;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;
import IA.Gasolina.Gasolinera;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GasolineraProbIASuccesorFunctionSA implements SuccessorFunction {

    // Quants successors volem retornar per pas (SA n’escollirà 1)
    private static final int BATCH_SUCC = 20;
    // Quants intents màxims per omplir el batch
    private static final int MAX_TRIES = 2000;

    private final Random rnd;

    public GasolineraProbIASuccesorFunctionSA() {
        this.rnd = new Random(); // o passa-li una llavor si vols repetir experiments
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getSuccessors(Object state) {
        GasolineraProbIABoard b = (GasolineraProbIABoard) state;
        ArrayList<Successor> succ = new ArrayList<>(BATCH_SUCC);

        final int T = b.solution.size();
        final int S = GasolineraProbIABoard.NUM_VIATGES * 2;

        int tries = 0;
        while (succ.size() < BATCH_SUCC && tries < MAX_TRIES) {
            tries++;

            int op = rnd.nextInt(3); // 0: reinserció, 1: insert-unassigned, 2: swap, 3: move
            switch (op) {
                case 0: { // reinserció intra-camió (delete+insert)
                    int i = rnd.nextInt(T);
                    CamionsDistribucio ci = b.solution.get(i);
                    int a = randomFilledSlot(ci, S);
                    if (a == -1) {
                        break;
                    }

                    int d = randomEmptySlotRespectAB(ci, S);
                    if (d == -1 || d == a) {
                        break;
                    }

                    GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                    int x = ci.destinsx[a], y = ci.destinsy[a], dies = ci.dies[a];
                    if (nb.delete(i, a) && nb.insert(i, d, x, y, dies)) {
                        succ.add(new Successor("SA :swap_en_mateix_camio  " + i + ":" + a + "->" + i + ":" + d, nb));
                    }
                    break;
                }
                case 1: { // inserir peticions no assignades
                    int[] un = pickRandomUnassigned(b);
                    if (un == null) {
                        break;
                    }

                    int gi = un[0], gx = un[1], gy = un[2], dies = un[3];

                    if (alreadyAssigned(b, gx, gy, dies)) {
                       break; 
                    }

                    int j = rnd.nextInt(T);
                    CamionsDistribucio cj = b.solution.get(j);
                    int d = randomEmptySlotRespectAB(cj, S);
                    if (d == -1) {
                        // si no hi ha buit, intenta “replace”: treu un slot ocupat i posa-hi aquesta
                        int s = randomFilledSlot(cj, S);
                        if (s == -1) {
                            break;
                        }
                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.delete(j, s) && nb.insert(j, s, gx, gy, dies)) {
                            succ.add(new Successor("SA: inserir_peticio_no_assignada Gas#" + gi + " at " + j + ":" + s, nb));
                        }
                    } else {
                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.insert(j, d, gx, gy, dies)) {
                            succ.add(new Successor("SA: reemplaçar_peticio_no_assignada Gas#" + gi + " -> " + j + ":" + d, nb));
                        }
                    }
                    break;
                }
                case 2: { // swap
                    int i = rnd.nextInt(T), j = rnd.nextInt(T);
                    CamionsDistribucio ci = b.solution.get(i);
                    CamionsDistribucio cj = b.solution.get(j);

                    int a = rnd.nextInt(S);
                    int c = rnd.nextInt(S);
                    // evita buit<->buit
                    if (slotIsEmpty(ci, a) && slotIsEmpty(cj, c)) {
                        break;
                    }

                    GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                    if (nb.swap(i, j, a, c)) {
                        succ.add(new Successor("SA: swap " + i + ":" + a + " <-> " + j + ":" + c, nb));
                    }
                    break;
                }
                /* 
                case 3: { // move entre camions (delete+insert)
                    int i = rnd.nextInt(T), j = rnd.nextInt(T);
                    if (i == j) {
                        break;
                    }
                    CamionsDistribucio ci = b.solution.get(i);
                    CamionsDistribucio cj = b.solution.get(j);

                    int a = randomFilledSlot(ci, S);
                    if (a == -1) {
                        break;
                    }
                    int d = randomEmptySlotRespectAB(cj, S);
                    if (d == -1) {
                        break;
                    }

                    GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                    int x = ci.destinsx[a], y = ci.destinsy[a], dies = ci.dies[a];
                    if (nb.delete(i, a) && nb.insert(j, d, x, y, dies)) {
                        succ.add(new Successor("SA: swap_en_diferent_camio " + i + ":" + a + " -> " + j + ":" + d, nb));
                    }
                    break;
                }
                */
            }

        }

        // si per qualsevol motiu no s’ha generat res, caiem en un veí trivial (si es pot)
        // if (succ.isEmpty()) {
        //     // petit intent segur
        //     for (int i = 0; i < T && succ.isEmpty(); i++) {
        //         CamionsDistribucio ci = b.solution.get(i);
        //         int a = randomFilledSlot(ci, S);
        //         int d = randomEmptySlotRespectAB(ci, S);
        //         if (a != -1 && d != -1 && a != d) {
        //             GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
        //             int x = ci.destinsx[a], y = ci.destinsy[a], dies = ci.dies[a];
        //             if (nb.delete(i, a) && nb.insert(i, d, x, y, dies)) {
        //                 succ.add(new Successor("SA: fallback reinsercio " + i + ":" + a + "->" + i + ":" + d, nb));
        //             }
        //         }
        //     }
        // }
        return succ;
    }

    // ---------- Helpers ----------
    private static boolean slotIsEmpty(CamionsDistribucio c, int s) {
        return c.destinsx[s] == -1;
    }

    private int randomFilledSlot(CamionsDistribucio c, int S) {
        // prova uns quants intents
        for (int t = 0; t < 20; t++) {
            int s = rnd.nextInt(S);
            if (c.destinsx[s] != -1) {
                return s;
            }
        }
        // cerca lineal si falla
        for (int s = 0; s < S; s++) {
            if (c.destinsx[s] != -1) {
                return s;
            }
        }
        return -1;
    }

    private int randomEmptySlotRespectAB(CamionsDistribucio c, int S) {
        // prova uns quants intents
        for (int t = 0; t < 20; t++) {
            int s = rnd.nextInt(S);
            if (c.destinsx[s] == -1 && respectsAB(c, s)) {
                return s;
            }
        }
        // cerca lineal si falla
        for (int s = 0; s < S; s++) {
            if (c.destinsx[s] == -1 && respectsAB(c, s)) {
                return s;
            }
        }
        return -1;
    }

    private static boolean respectsAB(CamionsDistribucio c, int slot) {
        // No posar B si A és buit
        return (slot % 2 == 0) || (c.destinsx[slot - 1] != -1);
    }

    /**
     * Tria una petició no assignada: compara #peticions de la llibreria amb les
     * visites actuals per gasolinera i, si n’hi falten, en retorna (gi, x, y).
     */
    private int[] pickRandomUnassigned(GasolineraProbIABoard b) {
        final int m = GasolineraProbIABoard.gasolineras.size();
        List<List<Integer>> peticionsGasolineres = new ArrayList<>(m);
        for (int i = 0; i < m; i++) {
            ArrayList<Integer> p = GasolineraProbIABoard.gasolineras.get(i).getPeticiones();
            peticionsGasolineres.add(new ArrayList<>(p));
        }

        // Comptar servides a partir de coordenades de la solució (primer match per (x,y))
        for (int i = 0; i < b.solution.size(); i++) {
            CamionsDistribucio c = b.solution.get(i);
            for (int s = 0; s < GasolineraProbIABoard.NUM_VIATGES * 2; s++) {
                int x = c.destinsx[s], y = c.destinsy[s], dies = c.dies[s];
                if (x == -1) {
                    continue;
                }
                int gi = idxGasByXY(x, y);
                if (gi >= 0) {
                    List<Integer> peticions_gas = peticionsGasolineres.get(gi);
                    boolean found = false;
                    for (int k = 0; k < peticions_gas.size() && !found; k++) {
                        if (dies == peticions_gas.get(k)) {
                            peticions_gas.set(k, -1);
                            found = true;
                        }
                    }
                }
            }
        }

        // construeix llista de candidates
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int gi = 0; gi < m; gi++) {
            List<Integer> peticions_gas = peticionsGasolineres.get(gi);
            for (int k = 0; k < peticions_gas.size(); k++) {
                if (peticions_gas.get(k) != -1) {
                    candidates.add(gi);
                }
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }

        int gi = candidates.get(rnd.nextInt(candidates.size()));
        Gasolinera g = GasolineraProbIABoard.gasolineras.get(gi);
        List<Integer> peticions_gas = peticionsGasolineres.get(gi);
        ArrayList<Integer> candidatesdies = new ArrayList<>();
        for (int k = 0; k < peticions_gas.size(); k++) {
            if (peticions_gas.get(k) != -1) {
                candidatesdies.add(peticions_gas.get(k));
            }
        }

        if (candidatesdies.isEmpty()) {
            return null;
        }
        int dies = candidatesdies.get(rnd.nextInt(candidatesdies.size()));
        return new int[]{gi, g.getCoordX(), g.getCoordY(), dies};
    }

    private static int idxGasByXY(int x, int y) {
        for (int i = 0; i < GasolineraProbIABoard.gasolineras.size(); i++) {
            Gasolinera g = GasolineraProbIABoard.gasolineras.get(i);
            if (g.getCoordX() == x && g.getCoordY() == y) {
                return i;
            }
        }
        return -1;
    }
    // retorna si la gosolinera (gx, gy) ja esta asignada a aquell dia
    private static boolean alreadyAssigned(GasolineraProbIABoard b, int gx, int gy, int dies) {
        for (CamionsDistribucio c: b.solution) {
            for (int s = 0; s < GasolineraProbIABoard.NUM_VIATGES * 2; s++) {
                if (c.destinsx[s] == gx && c.destinsy[s] == gy && c.dies[s] == dies)
                return true;
            }
        }
        return false;
    }
}
