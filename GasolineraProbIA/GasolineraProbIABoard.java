package GasolineraProbIA;

import java.util.*;

import IA.Gasolina.CentrosDistribucion;
import IA.Gasolina.Gasolineras;
import IA.Gasolina.Distribucion;
import IA.Gasolina.Gasolinera;

class DistXCentre implements Comparable<DistXCentre> {

    int dist;
    int centre;

    DistXCentre(int dist, int centre) {
        this.dist = dist;
        this.centre = centre;
    }

    @Override
    public int compareTo(DistXCentre other) {
        return Integer.compare(this.dist, other.dist);
    }
}

public class GasolineraProbIABoard {

    //Atributs: 
    public static final int DIST_MAX = 640;
    public static final int NUM_VIATGES = 5;
    public static final int TAMANY_M = 100;
    public static final int COST_KM = 2;

    static Gasolineras gasolineras;
    static CentrosDistribucion centrosdistrib;
    public int ncamionsxcentre;

    public double earnings;

    public List<CamionsDistribucio> solution;
    public List<List<Integer>> peticionsGasolineres;

    //Creadora
    public GasolineraProbIABoard(GasolineraProbIABoard x) {
        gasolineras = x.gasolineras;
        centrosdistrib = x.centrosdistrib;
        ncamionsxcentre = x.ncamionsxcentre;
        earnings = x.earnings;
        solution = new ArrayList<>();
        for (CamionsDistribucio c : x.solution) {
            solution.add(c.copy());
        }
        if (x.peticionsGasolineres != null) {
            peticionsGasolineres = new ArrayList<>(x.peticionsGasolineres.size());
            for (List<Integer> li : x.peticionsGasolineres) {
                peticionsGasolineres.add(new ArrayList<>(li));
            }
        }
    }

    /* Explicació parametres;
        gasolineres:    numero de gasolineres
        centresdistrib: numero de centres de distribució
        ncamions:       numero de camions
        seed:           Semilla del generador aleatori
     */
    public GasolineraProbIABoard(int gasolineres, int centresdistrib, int ncamionsxentre, int seed) throws Exception {
        gasolineras = new Gasolineras(gasolineres, seed);
        centrosdistrib = new CentrosDistribucion(centresdistrib, ncamionsxentre, seed);
        this.ncamionsxcentre = ncamionsxentre;
        this.earnings = 0;
        this.solution = new ArrayList<>(centrosdistrib.size());

        for (int i = 0; i < centrosdistrib.size(); i++) {
            int inix = centrosdistrib.get(i).getCoordX();
            int iniy = centrosdistrib.get(i).getCoordY();
            solution.add(new CamionsDistribucio(inix, iniy));
        }
        buildPeticionsFromLib();
        printInstanceInfo();
    }

    //solució dolenta però serveix per generar un estat inicial rapid 
    public void genSolIniPerIndex() {

        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }

        int truck = 0;
        int placed = 0;
        int skipped = 0;
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX(), gy = g.getCoordY();
            int numPet = g.getPeticiones().size();
            for (int p = 0; p < numPet; p++) {
                boolean colocada = false;
                int intents = 0;
                while (!colocada && intents < solution.size()) {
                    CamionsDistribucio c = solution.get(truck);
                    int slot = -1;
                    for (int s = 0; s < 2 * NUM_VIATGES; s++) {
                        if (c.destinsx[s] != -1) {
                            continue;
                        }
                        if ((s % 2) == 1 && c.destinsx[s - 1] == -1) {
                            continue;

                        }
                        slot = s;
                        break;
                    }

                    if (slot != -1) {
                        c.destinsx[slot] = gx;
                        c.destinsy[slot] = gy;
                        recomputeTruck(c);

                        if (c.dist_rec <= DIST_MAX) {
                            colocada = true;
                            placed++;
                        } else {
                            c.destinsx[slot] = -1;
                            c.destinsy[slot] = -1;
                            recomputeTruck(c);
                        }
                    }
                    truck = (truck + 1) % solution.size();
                    intents++;
                }
                if (!colocada) {
                    skipped++;
                }
            }
        }

        calcEarnings();
        printSolutionInfoVerboseWithGasLinear();

    }

    public void genSolIniOrdenada() {
        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }
        // Calcula les distancies de cada gasolinera a cada centre i les ordena
        List<List<DistXCentre>> dists = new ArrayList<>(gasolineras.size());
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX(), gy = g.getCoordY();
            List<DistXCentre> fila = new ArrayList<>(centrosdistrib.size());
            for (int j = 0; j < centrosdistrib.size(); j++) {
                int cx = centrosdistrib.get(j).getCoordX();
                int cy = centrosdistrib.get(j).getCoordY();
                fila.add(new DistXCentre(distanciaxy(gx, gy, cx, cy), j));
            }
            Collections.sort(fila);
            dists.add(fila);
        }
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX(), gy = g.getCoordY();
            List<Integer> petis = (i < peticionsGasolineres.size()) ? peticionsGasolineres.get(i) : Collections.emptyList();
            for (int p = 0; p < petis.size(); p++) {
                boolean placed = false;
                for (int l = 0; l < centrosdistrib.size() && !placed; l++) {
                    int centre = dists.get(i).get(l).centre;
                    CamionsDistribucio c = solution.get(centre);
                    for (int slot = 0; slot < 2 * NUM_VIATGES && !placed; slot++) {
                        if (c.destinsx[slot] == -1) {
                            if (insert(centre, slot, gx, gy)) {
                                placed = true;
                            }
                        }
                    }
                }
            }
        }
        calcEarnings();
        printSolutionInfoVerboseWithGasLinear();
    }

    public static int distanciaxy(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public boolean swap(int indcamio1, int indcamio2, int inddesti1, int inddesti2) {
        if (indcamio1 < 0 || indcamio1 >= solution.size()
                || indcamio2 < 0 || indcamio2 >= solution.size()) {
            return false;
        }

        if (inddesti1 < 0 || inddesti1 >= 2 * NUM_VIATGES || inddesti2 < 0 || inddesti2 >= 2 * NUM_VIATGES) {
            return false;
        }

        CamionsDistribucio c1 = solution.get(indcamio1);
        CamionsDistribucio c2 = solution.get(indcamio2);

        int x1 = c1.destinsx[inddesti1], y1 = c1.destinsy[inddesti1];
        int x2 = c2.destinsx[inddesti2], y2 = c2.destinsy[inddesti2];

        c1.destinsx[inddesti1] = x2;
        c1.destinsy[inddesti1] = y2;
        c2.destinsx[inddesti2] = x1;
        c2.destinsy[inddesti2] = y1;

        // No permet inserir un segon desti ni no te un primer desti en el mateix viatge
        if (violatesPairInvariant(c1) || violatesPairInvariant(c2)) {
            c1.destinsx[inddesti1] = x1;
            c1.destinsy[inddesti1] = y1;
            c2.destinsx[inddesti2] = x2;
            c2.destinsy[inddesti2] = y2;
            return false;
        }
        recomputeTruck(c1);
        recomputeTruck(c2);
        if (c1.dist_rec > DIST_MAX || c2.dist_rec > DIST_MAX) {
            // revertir
            c1.destinsx[inddesti1] = x1;
            c1.destinsy[inddesti1] = y1;
            c2.destinsx[inddesti2] = x2;
            c2.destinsy[inddesti2] = y2;
            recomputeTruck(c1);
            recomputeTruck(c2);
            return false;
        }
        return true;
    }

    public boolean insert(int indcamio, int indpos, int destix, int destiy) {
        if (indcamio < 0 || indcamio >= solution.size() || indpos < 0 || indpos >= 2 * NUM_VIATGES
                || destix < 0 || destiy < 0 || destix >= TAMANY_M || destiy >= TAMANY_M) {
            return false;
        }
        CamionsDistribucio c = solution.get(indcamio);

        //Viatge buit
        if (c.destinsx[indpos] != -1) {
            return false;
        }

        // No permet inserir un segon desti ni no te un primer desti en el mateix viatge
        if ((indpos % 2) == 1) {
            int a = indpos - 1;
            if (c.destinsx[a] == -1) {
                return false;

            }
        }
        c.destinsx[indpos] = destix;
        c.destinsy[indpos] = destiy;
        recomputeTruck(c);
        if (c.dist_rec > DIST_MAX) {
            // revertir
            c.destinsx[indpos] = -1;
            c.destinsy[indpos] = -1;
            recomputeTruck(c);
            return false;
        }
        return true;
    }

    public boolean delete(int indcamio, int indpos) {
        if (indcamio < 0 || indcamio >= solution.size()) {
            return false;
        }
        if (indpos < 0 || indpos >= 2 * NUM_VIATGES) {
            return false;
        }

        CamionsDistribucio c = solution.get(indcamio);

        // Viatge buit
        if (c.destinsx[indpos] == -1) {
            return false;
        }

        // No permet treure el primer desti d'un viatge si despres va a un altre lloc
        if ((indpos % 2) == 0) {
            int b = indpos + 1;
            if (c.destinsx[b] != -1) {
                return false;
            }
        }
        int oldx = c.destinsx[indpos];
        int oldy = c.destinsy[indpos];
        c.destinsx[indpos] = -1;
        c.destinsy[indpos] = -1;
        recomputeTruck(c);
        return true;
    }

    //calcula la distancia recorreguda del camio
    private void recomputeTruck(CamionsDistribucio c) {
        // 1) Distància del camió (per viatges A/B)
        int dist = 0;
        for (int v = 0; v < NUM_VIATGES; v++) {
            int a = 2 * v, b = a + 1;
            int ax = c.destinsx[a], ay = c.destinsy[a];
            int bx = c.destinsx[b], by = c.destinsy[b];

            if (ax == -1 && bx == -1) { // no va enlloc
                continue;
            }
            if (ax != -1 && bx != -1) {// anada, 2 destins i tornada
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, bx, by);
                dist += distanciaxy(bx, by, c.inix, c.iniy);
            } else if (ax != -1) {// anada i tornada
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, c.inix, c.iniy);
            }
        }
        int[] servedBefore = new int[gasolineras.size()];
        for (CamionsDistribucio other : solution) {
            if (other == c) {
                continue;
            }
            for (int s = 0; s < other.destinsx.length; s++) {
                int x = other.destinsx[s];
                if (x == -1) {
                    continue;
                }
                int y = other.destinsy[s];
                int i = idxGasByXY(x, y);
                if (i >= 0) {
                    servedBefore[i]++;
                }
            }
        }
        int[] localCount = new int[gasolineras.size()];
        double ingressos = 0.0;
        for (int s = 0; s < c.destinsx.length; s++) {
            int x = c.destinsx[s];
            if (x == -1) {
                continue;
            }
            int y = c.destinsy[s];

            int i = idxGasByXY(x, y);
            int index = servedBefore[i] + localCount[i];
            List<Integer> diesList = gasolineras.get(i).getPeticiones();
            if (index < diesList.size()) {
                int dies = diesList.get(index);
                double pct = (dies == 0) ? 1.02 : (100.0 - Math.pow(2, dies)) / 100.0;

                ingressos += 1000.0 * pct;
            }
            localCount[i]++;
        }

        c.dist_rec = dist;
        c.earnings = (int) Math.round(ingressos - COST_KM * dist);
    }

    // Comprova que no te un segon desti sense anar enlloc en el primer desti del mateix viatge
    private boolean violatesPairInvariant(CamionsDistribucio c) {
        for (int v = 0; v < NUM_VIATGES; v++) {
            int a = 2 * v, b = a + 1;
            if (c.destinsx[a] == -1 && c.destinsx[b] != -1) {
                return true;
            }
        }
        return false;
    }

    private void buildPeticionsFromLib() {
        peticionsGasolineres = new ArrayList<>(gasolineras.size());
        for (int i = 0; i < gasolineras.size(); i++) {
            ArrayList<Integer> p = gasolineras.get(i).getPeticiones();
            peticionsGasolineres.add(new ArrayList<>(p));
        }
    }

    private String gasTagLinear(int x, int y) {
        ArrayList<Integer> ids = new ArrayList<>();
        ids.add(idxGasByXY(x, y));

        if (ids.isEmpty()) {
            return "no-gas";
        }
        return (ids.size() == 1) ? ("Gas#" + ids.get(0)) : ("Gas#" + ids.toString());
    }

    //Print de quin viatge fa cada camió amb la seva informacio
    public void printSolutionInfoVerboseWithGasLinear() {
        System.out.println("=========== ASSIGNACIONS (cerca lineal Gas#) ===========");
        if (solution == null) {
            System.out.println("(solution == null)");
            return;
        }

        for (int t = 0; t < solution.size(); t++) {
            CamionsDistribucio c = solution.get(t);
            System.out.println("Camió #" + t
                    + " | start=(" + c.inix + "," + c.iniy + ")"
                    + " | dist=" + c.dist_rec
                    + " | earnings=" + c.earnings);

            for (int v = 0; v < NUM_VIATGES; v++) {
                int a = 2 * v, b = a + 1;
                int ax = c.destinsx[a], ay = c.destinsy[a];
                int bx = c.destinsx[b], by = c.destinsy[b];

                if (ax == -1 && bx == -1) {
                    System.out.println("  Viatge " + v + ": --- (buit)");
                    continue;
                }

                String labA = (ax != -1) ? ("(" + ax + "," + ay + ") [" + gasTagLinear(ax, ay) + "]") : "—";
                String labB = (bx != -1) ? ("(" + bx + "," + by + ") [" + gasTagLinear(bx, by) + "]") : "";

                StringBuilder sb = new StringBuilder();
                sb.append("  Viatge ").append(v).append(": ");
                sb.append("(").append(c.inix).append(",").append(c.iniy).append(") -> ");
                sb.append(labA);
                if (bx != -1) {
                    sb.append(" -> ").append(labB);
                }
                sb.append(" -> (").append(c.inix).append(",").append(c.iniy).append(")");

                System.out.println(sb.toString());
            }
        }
        System.out.println("=========================================================");
    }

    //Retorna el numero de peticions totals
    private int totalPeticions() {
        if (peticionsGasolineres == null) {
            return 0;
        }
        int tot = 0;
        for (List<Integer> li : peticionsGasolineres) {
            tot += li.size();
        }
        return tot;
    }

    //Escriu les dades del programa (util per veure com es la configuracio inicial)
    public void printInstanceInfo() {
        System.out.println("=============== DADES DE LA INSTÀNCIA ===============");
        if (gasolineras == null || centrosdistrib == null) {
            System.out.println("(gasolineras o centrosdistrib és null)");
            return;
        }
        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }

        System.out.println("Gasolineres: " + gasolineras.size()
                + " | Centres: " + centrosdistrib.size()
                + " | Camions/centre: " + ncamionsxcentre
                + " | Peticions totals: " + totalPeticions());

        // Print dels centres de distribució
        System.out.println("-- Centres de distribució --");
        for (int c = 0; c < centrosdistrib.size(); c++) {
            int cx = centrosdistrib.get(c).getCoordX();
            int cy = centrosdistrib.get(c).getCoordY();
            int firstTruck = c * ncamionsxcentre;
            int lastTruck = firstTruck + ncamionsxcentre - 1;
            System.out.printf("Centre #%d: (%d,%d) | camions idx [%d..%d]%n",
                    c, cx, cy, firstTruck, lastTruck);
        }

        // Print de les peticions de les gasolineres
        System.out.println("-- Gasolineres --");
        for (int i = 0; i < gasolineras.size(); i++) {
            IA.Gasolina.Gasolinera g = gasolineras.get(i);
            ArrayList<Integer> p = g.getPeticiones();
            System.out.printf("Gas #%d: (%d,%d) | #peticions=%d | dies=%s%n",
                    i, g.getCoordX(), g.getCoordY(), p.size(), p.toString());
        }
        System.out.println("=====================================================");
    }

    public void calcEarnings() {
        double ingressos = 0.0;
        double cost = 0.0;
        List<List<Integer>> petDies = new ArrayList<>(gasolineras.size());
        for (int i = 0; i < gasolineras.size(); i++) {
            petDies.add(new ArrayList<>(gasolineras.get(i).getPeticiones()));
        }
        int[] used = new int[gasolineras.size()];
        for (CamionsDistribucio c : solution) {
            cost += COST_KM * c.dist_rec;

            for (int s = 0; s < c.destinsx.length; s++) {
                int x = c.destinsx[s];
                if (x == -1) {
                    continue;
                }
                int y = c.destinsy[s];
                int i = idxGasByXY(x, y);
                int idx = used[i];
                List<Integer> diesList = petDies.get(i);

                int dies = diesList.get(idx);
                used[i] = idx + 1;

                double pct = (dies == 0) ? 1.02 : (1.0 - 0.02 * dies);

                ingressos += 1000.0 * pct;
            }
        }

        earnings = ingressos - cost;
    }

    public boolean is_goal() {
        return (false);
    }

    public double heuristic2() {

        // Conta quantes peticions de cada gasolinera ja estan assignades a la solucio
        int[] served = new int[gasolineras.size()];
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            for (int s = 0; s < 2 * NUM_VIATGES; s++) {
                int x = c.destinsx[s], y = c.destinsy[s];
                if (x == -1) {
                    continue;
                }
                int id = idxGasByXY(x, y);
                if (id >= 0) {
                    served[id]++;
                }
            }
        }

        double totalLoss = 0.0;

        for (int i = 0; i < gasolineras.size(); i++) {
            ArrayList<Integer> dies = new ArrayList<>(gasolineras.get(i).getPeticiones());
            dies.sort((a, b) -> Integer.compare(b, a));
            int used = Math.min(served[i], dies.size());
            for (int k = 0; k < used; k++) {
                dies.remove(0);
            }

            // calcula la diferencia que es perd deixant la peticio sense atendre 1 dia més
            for (int d : dies) {
                if (d == 0) {
                    totalLoss += 40.0;
                } else {
                    totalLoss += 10.0 * (1 << d);

                }
            }
        }
        return totalLoss;
    }

    // retorna l'índex de gasolinera per coordenades 
    private static int idxGasByXY(int x, int y) {
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            if (g.getCoordX() == x && g.getCoordY() == y) {
                return i;
            }
        }
        return -1;
    }

    public double heuristic() {
        //return heuristic2();
        int e = 0;
        for (CamionsDistribucio c : solution) {
            e += c.earnings;
        }
        return -e;
    }

}
