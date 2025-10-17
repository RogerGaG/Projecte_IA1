package GasolineraProbIA;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;

import java.util.ArrayList;
import java.util.List;

public class GasolineraProbIASuccesorFunction implements SuccessorFunction {

    private static final int MAX_SUCC = 50000;

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public List getSuccessors(Object state) {
        GasolineraProbIABoard b = (GasolineraProbIABoard) state;
        ArrayList<Successor> succ = new ArrayList<>();

        final int camions = b.solution.size();
        final int S = GasolineraProbIABoard.NUM_VIATGES * 2;

        // ---------- 1) REINSERCIÓ INTRA-CAMIÓ (delete + insert) ----------
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio ci = b.solution.get(i);
            for (int a = 0; a < S; a++) {
                int x = ci.destinsx[a], y = ci.destinsy[a];
                if (x == -1) continue; // només re-inserim si hi ha visita

                for (int d = 0; d < S; d++) {
                    if (d == a) continue;               // mateix slot -> no-op
                    if (ci.destinsx[d] != -1) continue; // volem destí buit (la regla B sense A ja la valida insert)

                    GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                    if (nb.delete(i, a) && nb.insert(i, d, x, y)) {
                        succ.add(new Successor("reinsercio-intra " + i + ":" + a + " -> " + i + ":" + d, nb));
                        if (succ.size() >= MAX_SUCC) return succ;
                    }
                }
            }
        }

        // ---------- 2) MOVE ENTRE CAMIONS (delete + insert) ----------
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio ci = b.solution.get(i);
            for (int a = 0; a < S; a++) {
                int x = ci.destinsx[a], y = ci.destinsy[a];
                if (x == -1) continue;

                for (int j = 0; j < camions; j++) {
                    if (j == i) continue;
                    CamionsDistribucio cj = b.solution.get(j);

                    for (int d = 0; d < S; d++) {
                        if (cj.destinsx[d] != -1) continue; // cal slot buit al destí

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.delete(i, a) && nb.insert(j, d, x, y)) {
                            succ.add(new Successor("move-inter " + i + ":" + a + " -> " + j + ":" + d, nb));
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // ---------- 3) EMPLENAR B SI A EXISTEIX (delete + insert) ----------
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio ci = b.solution.get(i);
            for (int v = 0; v < GasolineraProbIABoard.NUM_VIATGES; v++) {
                int aSlot = 2 * v;
                int bSlot = aSlot + 1;

                int ax = ci.destinsx[aSlot], ay = ci.destinsy[aSlot];
                int bx = ci.destinsx[bSlot];
                if (ax == -1 || bx != -1) continue; // cal A ocupat i B buit

                // Prova portar una visita d’algun lloc cap a B
                for (int j = 0; j < camions; j++) {
                    CamionsDistribucio cj = b.solution.get(j);
                    for (int s = 0; s < S; s++) {
                        if (j == i && s == bSlot) continue;
                        int x = cj.destinsx[s], y = cj.destinsy[s];
                        if (x == -1) continue;

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.delete(j, s) && nb.insert(i, bSlot, x, y)) {
                            succ.add(new Successor("fill-B " + j + ":" + s + " -> " + i + ":" + bSlot, nb));
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // ---------- 4) INSERIR PETICIONS NO ASSIGNADES ----------
        // Calculem quantes peticions de cada gasolinera encara NO s’han servit
        final int m = GasolineraProbIABoard.gasolineras.size();
        int[] total = new int[m];
        int[] served = new int[m];

        for (int gi = 0; gi < m; gi++) {
            total[gi] = GasolineraProbIABoard.gasolineras.get(gi).getPeticiones().size();
        }
        // Comptar servides a partir de coordenades de la solució (primer match per (x,y))
        for (int i = 0; i < camions; i++) {
            CamionsDistribucio c = b.solution.get(i);
            for (int s = 0; s < S; s++) {
                int x = c.destinsx[s], y = c.destinsy[s];
                if (x == -1) continue;
                int gi = idxGasByXY(x, y);
                if (gi >= 0) served[gi]++;
            }
        }

        // Per cada gasolinera amb peticions pendents, intenta INSERT a qualsevol slot buit factible
        for (int gi = 0; gi < m; gi++) {
            int remaining = total[gi] - served[gi];
            if (remaining <= 0) continue;

            int gx = GasolineraProbIABoard.gasolineras.get(gi).getCoordX();
            int gy = GasolineraProbIABoard.gasolineras.get(gi).getCoordY();

            // Intenta col·locar tantes vegades com "remaining" hi hagi
            for (int r = 0; r < remaining; r++) {
                for (int i = 0; i < camions; i++) {
                    CamionsDistribucio ci = b.solution.get(i);
                    for (int d = 0; d < S; d++) {
                        if (ci.destinsx[d] != -1) continue;          // cal buit
                        if ((d % 2) == 1 && ci.destinsx[d - 1] == -1) continue; // no B sense A

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.insert(i, d, gx, gy)) {
                            succ.add(new Successor("insert-unassigned Gas#" + gi + " -> " + i + ":" + d, nb));
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }

                // (Opcional) Si no hi ha buits, prova "reemplaçar":
                // borrar un slot ocupat i posar-hi aquesta petició
                for (int i = 0; i < camions; i++) {
                    CamionsDistribucio ci2 = b.solution.get(i);
                    for (int s = 0; s < S; s++) {
                        if (ci2.destinsx[s] == -1) continue;

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.delete(i, s) && nb.insert(i, s, gx, gy)) {
                            succ.add(new Successor("replace-with-unassigned Gas#" + gi + " at " + i + ":" + s, nb));
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // ---------- 5) SWAP Fallback (per robustesa) ----------
        for (int i = 0; i < camions; i++) {
            for (int j = i; j < camions; j++) {
                for (int a = 0; a < S; a++) {
                    int start = (j == i) ? a + 1 : 0;
                    for (int c = start; c < S; c++) {
                        if (b.solution.get(i).destinsx[a] == -1 &&
                            b.solution.get(j).destinsx[c] == -1) continue;

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.swap(i, j, a, c)) {
                            succ.add(new Successor("swap " + i + ":" + a + " <-> " + j + ":" + c, nb));
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        return succ;
    }

    // Cerca l'índex de gasolinera per coordenades (primer match); O(m).
    private static int idxGasByXY(int x, int y) {
        for (int i = 0; i < GasolineraProbIABoard.gasolineras.size(); i++) {
            IA.Gasolina.Gasolinera g = GasolineraProbIABoard.gasolineras.get(i);
            if (g.getCoordX() == x && g.getCoordY() == y) return i;
        }
        return -1;
    }
}
