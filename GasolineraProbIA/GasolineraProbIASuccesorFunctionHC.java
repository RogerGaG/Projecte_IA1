package GasolineraProbIA;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;

import java.util.ArrayList;
import java.util.List;

public class GasolineraProbIASuccesorFunctionHC implements SuccessorFunction {

    private static final int MAX_SUCC = 500000;

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getSuccessors(Object state) {
        GasolineraProbIABoard b = (GasolineraProbIABoard) state;
        ArrayList<Successor> succ = new ArrayList<>();

        final int camions = b.solution.size();
        final int numdestins = GasolineraProbIABoard.NUM_VIATGES * 2;

        //operador de delete, nomes utilitzat per l'experiment 6
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio c = b.solution.get(i);
            for (int a = numdestins-1; a >= 0; a--) {
                if (c.destinsx[a] != -1) {
                    GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                    if (nb.delete(i, a)) {
                        succ.add(new Successor("delete " + i + ":" + a , nb));
                        if (succ.size() >= MAX_SUCC) {
                            return succ;
                        }
                    }
                }

            }

        }

        // provem canviant d'ordre gasolineres del mateix camio
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio ci = b.solution.get(i);
            for (int a = 0; a < numdestins; a++) {
                int x = ci.destinsx[a];
                if (x != -1) {
                    for (int d = 0; d < numdestins; d++) {
                        if (d != a) {
                            GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                            if (nb.swap(i, i, a, d)) {
                                succ.add(new Successor("swap_en_mateix_camio  " + i + ":" + a + " -> " + i + ":" + d, nb));
                                if (succ.size() >= MAX_SUCC) {
                                    return succ;
                                }
                            }
                        }
                    }
                }
            }

        }

        // provem canviant la gasolinera d'un camio amb la d'un altre camio
        /* 
            for (int i = 0; i < camions; i++) {
                CamionsDistribucio ci = b.solution.get(i);
                for (int a = 0; a < numdestins; a++) {
                    int x = ci.destinsx[a];
                    if (x != -1) {
                        for (int j = 0; j < camions; j++) {
                            if (j != i) {
                                CamionsDistribucio cj = b.solution.get(j);
                                for (int d = 0; d < numdestins; d++) {
                                    if (cj.destinsx[d] == -1) {
                                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                                        if (nb.swap(i, j, a, d)) {
                                            succ.add(new Successor("swap_en_diferent_camio " + i + ":" + a + " -> " + j + ":" + d, nb));
                                            if (succ.size() >= MAX_SUCC) {
                                                return succ;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }*/
        //guardem peticions de gasolineres no realitzades
        final int m = GasolineraProbIABoard.gasolineras.size();
        List<List<Integer>> peticionsGasolineres = new ArrayList<>(m);
        for (int i = 0; i < m; i++) {
            ArrayList<Integer> p = GasolineraProbIABoard.gasolineras.get(i).getPeticiones();
            peticionsGasolineres.add(new ArrayList<>(p));
        }
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio c = b.solution.get(i);
            for (int s = 0; s < numdestins; s++) {
                int x = c.destinsx[s], y = c.destinsy[s], dies = c.dies[s];
                if (x == -1) {
                    continue;
                }
                List<Integer> candidates = idxGasesByXY(x, y);
                boolean found = false;
                for (int l = 0; l < candidates.size() && !found; l++) {
                    int gi = candidates.get(l);
                    List<Integer> peticions_gas = peticionsGasolineres.get(gi);
                    for (int k = 0; k < peticions_gas.size() && !found; k++) {
                        if (dies == peticions_gas.get(k)) {
                            peticions_gas.set(k, -1);
                            found = true;
                        }
                    }
                }
            }
        }

        for (int gi = 0; gi < m; gi++) {
            List<Integer> peticions_gas = peticionsGasolineres.get(gi);
            for (int p = 0; p < peticions_gas.size(); p++) {
                if (peticions_gas.get(p) != -1) {
                    int gx = GasolineraProbIABoard.gasolineras.get(gi).getCoordX();
                    int gy = GasolineraProbIABoard.gasolineras.get(gi).getCoordY();
                    int dies = peticions_gas.get(p);
                    //Provem inserint les peticions no assignades de les gasolineres a algun lloc
                    for (int i = 0; i < camions; i++) {
                        CamionsDistribucio ci = b.solution.get(i);
                        for (int d = 0; d < numdestins; d++) {
                            if (ci.destinsx[d] == -1) {
                                if ((d % 2) == 1 && ci.destinsx[d - 1] == -1) {
                                    continue;
                                }
                                GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                                if (nb.insert(i, d, gx, gy, dies)) {
                                    succ.add(new Successor("inserir_peticio_no_assignada Gas#" + gi + " -> " + i + ":" + d, nb));
                                    if (succ.size() >= MAX_SUCC) {
                                        return succ;
                                    }
                                }
                            }
                        }
                    }

                    //Provem inserint les peticions no assignades de les gasolineres treient una altra peticio
                    for (int i = 0; i < camions; i++) {
                        CamionsDistribucio ci2 = b.solution.get(i);
                        for (int s = 0; s < numdestins; s++) {
                            if (ci2.destinsx[s] == -1) {
                                continue;
                            }
                            GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                            if (nb.delete(i, s) && nb.insert(i, s, gx, gy, dies)) {
                                succ.add(new Successor("reemplaçar_peticio_no_assignada Gas#" + gi + " at " + i + ":" + s, nb));
                                if (succ.size() >= MAX_SUCC) {
                                    return succ;
                                }
                            }
                        }

                    }
                }
            }

        }

        //provem fent més swaps entre camions quan tenen destins buits
        for (int i = 0; i < camions; i++) {
            for (int j = i; j < camions; j++) {
                for (int a = 0; a < numdestins; a++) {
                    int start = (j == i) ? a + 1 : 0;
                    for (int c = start; c < numdestins; c++) {
                        if (b.solution.get(i).destinsx[a] == -1
                                && b.solution.get(j).destinsx[c] == -1) {
                            continue;
                        }
                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.swap(i, j, a, c)) {
                            succ.add(new Successor("swap " + i + ":" + a + " <-> " + j + ":" + c, nb));
                            if (succ.size() >= MAX_SUCC) {
                                return succ;
                            }
                        }
                    }
                }
            }

        }

        return succ;
    }

    // torna les gasolineres que estan exactament a (x,y)
    private static List<Integer> idxGasesByXY(int x, int y) {
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < GasolineraProbIABoard.gasolineras.size(); i++) {
            IA.Gasolina.Gasolinera g = GasolineraProbIABoard.gasolineras.get(i);
            if (g.getCoordX() == x && g.getCoordY() == y) {
                ids.add(i);
            }
        }
        return ids;
    }

}
