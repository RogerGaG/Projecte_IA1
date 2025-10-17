package GasolineraProbIA;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GasolineraProbIASuccesorFunction implements SuccessorFunction {

    // Puja-ho si vols explorar més veïns
    private static final int MAX_SUCC = 1000000;

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List getSuccessors(Object state) {
        GasolineraProbIABoard b = (GasolineraProbIABoard) state;
        ArrayList<Successor> succ = new ArrayList<>();

        final int T = b.solution.size();
        final int S = GasolineraProbIABoard.NUM_VIATGES * 2;

        // ---------- (1) COALESCIR DUPLICATS al mateix viatge ----------
        // Mapa (x,y) -> llista d'ocurrències [truck,slot,x,y]
        HashMap<Long, ArrayList<int[]>> occ = new HashMap<>();
        for (int i = 0; i < T; i++) {
            CamionsDistribucio c = b.solution.get(i);
            for (int s = 0; s < S; s++) {
                int x = c.destinsx[s], y = c.destinsy[s];
                if (x == -1) continue;
                long key = (((long) x) << 32) ^ (long) (y & 0xFFFFFFFF);
                occ.computeIfAbsent(key, k -> new ArrayList<>()).add(new int[]{i, s, x, y});
            }
        }

        for (ArrayList<int[]> list : occ.values()) {
            if (list.size() < 2) continue;
            for (int a = 0; a < list.size(); a++) {
                int[] A = list.get(a);
                int i = A[0], sA = A[1], x = A[2], y = A[3];
                int pairA = (sA % 2 == 0) ? sA + 1 : sA - 1; // slot parella dins del viatge

                // Si el slot parella del mateix viatge està buit, intenta portar-hi algun altre duplicat
                if (b.solution.get(i).destinsx[pairA] == -1) {
                    for (int bIdx = 0; bIdx < list.size(); bIdx++) {
                        if (bIdx == a) continue;
                        int[] B = list.get(bIdx);
                        int j = B[0], sB = B[1];

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.swap(j, i, sB, pairA)) { // swap amb buit (el teu swap ja ho permet)
                            succ.add(new Successor("coalesce " + j + ":" + sB + " -> " + i + ":" + pairA, nb));
                            //Successor last = succ.get(succ.size() - 1); 
                            //GasolineraProbIABoard tmp = (GasolineraProbIABoard) last.getState(); 
                            //System.out.println("Aádido sucesor: " + last.getAction() + " heuristica = " + tmp.heuristic());
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // ---------- (2) MOURE A CAMIÓ DEL CENTRE MÉS PROPER (slot buit) ----------
        final int C = GasolineraProbIABoard.centrosdistrib.size();
        final int K = b.ncamionsxcentre;

        for (int i = 0; i < T; i++) {
            CamionsDistribucio ci = b.solution.get(i);
            for (int s = 0; s < S; s++) {
                int x = ci.destinsx[s], y = ci.destinsy[s];
                if (x == -1) continue;

                // cerca centre més proper a (x,y)
                int bestC = -1, bestD = Integer.MAX_VALUE;
                for (int cc = 0; cc < C; cc++) {
                    int cx = GasolineraProbIABoard.centrosdistrib.get(cc).getCoordX();
                    int cy = GasolineraProbIABoard.centrosdistrib.get(cc).getCoordY();
                    int d = GasolineraProbIABoard.distanciaxy(x, y, cx, cy);
                    if (d < bestD) { bestD = d; bestC = cc; }
                }
                if (bestC == -1) continue;

                // prova moure a qualsevol camió d'aquest centre, a qualsevol slot BUIT
                for (int k = 0; k < K; k++) {
                    int j = bestC * K + k;
                    for (int d = 0; d < S; d++) {
                        if (b.solution.get(j).destinsx[d] != -1) continue;

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.swap(i, j, s, d)) {
                            succ.add(new Successor("move-nearest " + i + ":" + s + " -> " + j + ":" + d, nb));
                            //Successor last = succ.get(succ.size() - 1); 
                            //GasolineraProbIABoard tmp = (GasolineraProbIABoard) last.getState(); 
                            //System.out.println("Aádido sucesor: " + last.getAction() + " heuristica = " + tmp.heuristic());
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // ---------- (3) SWAPS GENÈRICS (lleugers) ----------
        for (int i = 0; i < T; i++) {
            for (int j = i; j < T; j++) {
                for (int a = 0; a < S; a++) {
                    int startB = (j == i) ? a + 1 : 0; // tall de simetria
                    // si tots dos buit, no cal
                    if (b.solution.get(i).destinsx[a] == -1 && (j == i || b.solution.get(j).destinsx[startB] == -1)) {
                        continue;
                    }
                    for (int c = startB; c < S; c++) {
                        if (b.solution.get(i).destinsx[a] == -1 && b.solution.get(j).destinsx[c] == -1) continue;

                        GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                        if (nb.swap(i, j, a, c)) {
                            succ.add(new Successor("swap " + i + ":" + a + " <-> " + j + ":" + c, nb));
                            //Successor last = succ.get(succ.size() - 1); 
                            //GasolineraProbIABoard tmp = (GasolineraProbIABoard) last.getState(); 
                            //System.out.println("Aádido sucesor: " + last.getAction() + " heuristica = " + tmp.heuristic());
                            if (succ.size() >= MAX_SUCC) return succ;
                        }
                    }
                }
            }
        }

        // Fallback: un successor “neutre” per permetre a HC sortir net si no hi ha res
        if (succ.isEmpty()) {
            outer:
            for (int i = 0; i < T; i++) for (int a = 0; a + 1 < S; a++) {
                GasolineraProbIABoard nb = new GasolineraProbIABoard(b);
                if (nb.swap(i, i, a, a + 1)) {
                    succ.add(new Successor("neutral " + i + ":" + a + "<->" + i + ":" + (a + 1), nb));
                    //Successor last = succ.get(succ.size() - 1); 
                    //GasolineraProbIABoard tmp = (GasolineraProbIABoard) last.getState(); 
                    //System.out.println("Aádido sucesor: " + last.getAction() + " heuristica = " + tmp.heuristic());
                    break outer;
                }
            }
        }
        return succ;
    }
}
