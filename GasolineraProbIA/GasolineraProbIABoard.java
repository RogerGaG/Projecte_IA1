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
        return Integer.compare(this.dist, other.dist); // prioritzar les de menys distancia
    }
}

public class GasolineraProbIABoard {

    //Atributs: 
    public static int DIST_MAX = 640;
    public static final int NUM_VIATGES = 5;
    public static final int TAMANY_M = 100;
    public static int COST_KM = 2;
    public static int heuristictype = 3; //1 es ignorar els dies, 2 es nomes tenir en compte els seguents dies, 3 es la combinacio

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
        //printInstanceInfo();
    }

    public void setmaxdist(int h) {
        DIST_MAX = h * 80;
    }

    public void setcostkm(int c) {
        COST_KM = c;
    }
    public void setheuristictype(int h) {
        heuristictype = h; 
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
            ArrayList<Integer> peticionsdies = g.getPeticiones();
            int numPet = peticionsdies.size();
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
                        c.dies[slot] = peticionsdies.get(p);
                        recomputeTruck(c);

                        if (c.dist_rec <= DIST_MAX) {
                            colocada = true;
                            placed++;
                        } else {
                            c.destinsx[slot] = -1;
                            c.destinsy[slot] = -1;
                            c.dies[slot] = -1;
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
        //printSolutionInfoVerboseWithGasLinear();
    }

    public void genSolIniOrdenada() {
        if (peticionsGasolineres == null) {
            buildPeticionsFromLib();
        }
        // Calcula les distancies de cada gasolinera a cada centre i les ordena
        List<List<DistXCentre>> dists = new ArrayList<>(gasolineras.size());
        for (int i = 0; i < gasolineras.size(); i++) {
            Gasolinera g = gasolineras.get(i);
            int gx = g.getCoordX();
            int gy = g.getCoordY();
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
            List<Integer> petis = peticionsGasolineres.get(i);
            for (int p = 0; p < petis.size(); p++) {
                boolean placed = false;
                for (int l = 0; l < centrosdistrib.size() && !placed; l++) {
                    int centre = dists.get(i).get(l).centre;
                    CamionsDistribucio c = solution.get(centre);
                    for (int slot = 0; slot < 2 * NUM_VIATGES && !placed; slot++) {
                        if (c.destinsx[slot] == -1) {
                            if (insert(centre, slot, gx, gy, petis.get(p))) {
                                placed = true;
                            }
                        }
                    }
                }
            }
        }
        //printSolutionInfoVerboseWithGasLinear();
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
        int dies1 = c1.dies[inddesti1];
        int dies2 = c2.dies[inddesti2];

        c1.destinsx[inddesti1] = x2;
        c1.destinsy[inddesti1] = y2;
        c1.dies[inddesti1] = dies2;
        c2.destinsx[inddesti2] = x1;
        c2.destinsy[inddesti2] = y1;
        c2.dies[inddesti2] = dies1;

        // No permet inserir un segon desti ni no te un primer desti en el mateix viatge
        if (violatesPairInvariant(c1) || violatesPairInvariant(c2)) {
            c1.destinsx[inddesti1] = x1;
            c1.destinsy[inddesti1] = y1;
            c2.destinsx[inddesti2] = x2;
            c2.destinsy[inddesti2] = y2;
            c1.dies[inddesti1] = dies1;
            c2.dies[inddesti2] = dies2;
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
            c1.dies[inddesti1] = dies1;
            c2.dies[inddesti2] = dies2;
            recomputeTruck(c1);
            recomputeTruck(c2);
            return false;
        }
        return true;
    }

    public boolean insert(int indcamio, int indpos, int destix, int destiy, int dies) {
        if (indcamio < 0 || indcamio >= solution.size() || indpos < 0 || indpos >= 2 * NUM_VIATGES
                || destix < 0 || destiy < 0 || destix >= TAMANY_M || destiy >= TAMANY_M || dies < 0 || dies > 3) {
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
        c.dies[indpos] = dies;
        recomputeTruck(c);
        if (c.dist_rec > DIST_MAX) {
            // revertir
            c.destinsx[indpos] = -1;
            c.destinsy[indpos] = -1;
            c.dies[indpos] = -1;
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
        c.destinsx[indpos] = -1;
        c.destinsy[indpos] = -1;
        c.dies[indpos] = -1;
        recomputeTruck(c);
        return true;
    }

    //calcula la distancia recorreguda del camio i els earnings
    private void recomputeTruck(CamionsDistribucio c) {
        // distància total
        int dist = 0;
        for (int v = 0; v < NUM_VIATGES; v++) {
            int a = 2 * v, b = a + 1;
            int ax = c.destinsx[a], ay = c.destinsy[a];
            int bx = c.destinsx[b], by = c.destinsy[b];

            if (ax == -1 && bx == -1) {
                continue;
            }

            if (ax != -1 && bx != -1) {
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, bx, by);
                dist += distanciaxy(bx, by, c.inix, c.iniy);
            } else if (ax != -1) {
                dist += distanciaxy(c.inix, c.iniy, ax, ay);
                dist += distanciaxy(ax, ay, c.inix, c.iniy);
            }
        }

        // ingressos segons c.dies[s]
        double ingressos = 0.0;
        for (int s = 0; s < c.destinsx.length; s++) {
            if (c.destinsx[s] == -1) {
                continue;
            }
            int d = c.dies[s];
            double pct = (d == 0) ? 1.02 : (100.0 - Math.pow(2, d)) / 100.0;
            ingressos += 1000.0 * pct;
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
                int diesa = c.dies[a], diesb = c.dies[b];

                if (ax == -1 && bx == -1) {
                    System.out.println("  Viatge " + v + ": --- (buit)");
                    continue;
                }

                String labA = (ax != -1)
                        ? "(" + ax + "," + ay + ") [" + gasTagLinear(ax, ay) + "] (dies=" + diesa + ")"
                        : "—";

                String labB = (bx != -1)
                        ? "(" + bx + "," + by + ") [" + gasTagLinear(bx, by) + "] (dies=" + diesb + ")"
                        : "";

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

    public int distanciatotal() {
        int dist = 0;
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            dist += c.dist_rec;
        }
        return dist;
    }

    public double tempspendentmigpeticions()
    {
        double diespet = 0;
        double numpet = 0;
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            for (int j = 0; j < 2 * NUM_VIATGES; j++) {
                if (c.destinsx[j] != -1) {
                    numpet++;
                    diespet+= c.dies[j];
                }
            }
        }
        return diespet / numpet;
    }

    public double percentatgepeticions() {
        double numpettotal = totalPeticions();
        double numpet = 0;
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            for (int j = 0; j < 2 * NUM_VIATGES; j++) {
                if (c.destinsx[j] != -1) {
                    numpet++;
                }
            }
        }
        return numpet / numpettotal;
    }

    public boolean is_goal() {
        return (false);
    }

    public double SumValorDies() {

        int[] peticionsglobals = new int[4];
        for (int i = 0; i < peticionsGasolineres.size(); i++) {
            List<Integer> p = peticionsGasolineres.get(i);
            for (int j = 0; j < p.size(); j++) {
                int dies = p.get(j);
                peticionsglobals[dies]++;
            }
        }
        for (int i = 0; i < solution.size(); i++) {
            CamionsDistribucio c = solution.get(i);
            for (int j = 0; j < 2 * NUM_VIATGES; j++) {
                int dies = c.dies[j];
                if (dies != -1) {
                    peticionsglobals[dies]--;
                }
            }
        }

        double totalLoss = 0.0;

        for (int dies = 0; dies < 4; dies++) {
            if (dies == 0) {
                totalLoss += 40.0 * peticionsglobals[dies];
            } else {
                totalLoss += 10.0 * (1 << dies) * peticionsglobals[dies];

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

    public double SumBeneficisCamions() {
        int e = 0;
        for (CamionsDistribucio c : solution) {
            e += c.earnings;
        }
        return e;
    }

    public double heuristic() {
        if (heuristictype == 1) {
            return -SumBeneficisCamions();
        } else if (heuristictype == 2) {
            return SumValorDies();
        } else if (heuristictype == 3) {
            return SumValorDies() - SumBeneficisCamions();
        }
        return 0;
    }

}
