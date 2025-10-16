package GasolineraProbIA;

import java.util.Arrays;

public class CamionsDistribucio {

    // La forma de destinsx será:
    // 2 -1 291321 233 189 213 -1 -1 -1 -1
    // Tindrem 3 casos (suposo i parella)
    // v[i] > -1 && v[i+1] == -1
    // el camió farà un viatge d'anada a v[i] y després tornara a casa
    //
    // v[i] > -1 && v[i+1] > -1
    // el camió farà un viatge d'anada a v[i], despres anirà a v[i+1], després
    // torna a casa
    //
    // v[i] == -1
    // el camió esta a casa a l'inici, no es mou, i per tant els altres viatges
    // es a dir, posicions posteriors a i, tots han de ser -1.
    public Integer[] destinsx;
    public Integer[] destinsy;
    public int earnings;
    public int dist_rec;
    public int viatges;
    public int inix;
    public int iniy;

    //public vector<vector<int>>peticions_gasolineres;

    public static int DIST_MAX = 640;
    public static int NUM_VIATGES = 5;
    public static int TAMANY_M = 100;

    public CamionsDistribucio(int inix, int iniy) {
        this.earnings = 0;
        this.dist_rec = 0;
        this.inix = inix;
        this.iniy = iniy;

        this.destinsx = new Integer[10];
        Arrays.fill(this.destinsx, -1);
        this.destinsy = new Integer[10];
        Arrays.fill(this.destinsy, -1);

         
    }

        public CamionsDistribucio copy() {
        CamionsDistribucio c = new CamionsDistribucio(this.inix, this.iniy);
        c.earnings = this.earnings;
        c.dist_rec = this.dist_rec;
        c.viatges = this.viatges;
        c.destinsx = Arrays.copyOf(this.destinsx, NUM_VIATGES * 2);
        c.destinsy = Arrays.copyOf(this.destinsy, NUM_VIATGES * 2);
        return c;
    }

    /*public CamionsDistribucio(Gasolineras gasolineresv, CentrosDistribucion centrosdistribv, int ncamionscentre) {
        int n = centresdistribv.length; 
        int m = gasolineresv.length; 
        destinsx = new vector<vector<int> > [n*ncamionscentre][2*NUM_VIATGES];
        destinsy = new vector<vector<int> > [n*ncamionscentre][2*NUM_VIATGES];
        earnings = new vector<int> [n*ncamionscentre]; 
        dist_rec = new vector<int> [n*ncamionscentre];
        viatges =  new vector<int> [n*ncamionscentre]; 
        inix =     new vector<int> [n*ncamionscentre];  
        iniy =     new vector<int> [n*ncamionscentre]; 
        peticions_gasolineres = 
                   new vector<vector<int> > [m][];

                   /* 
        //inici en 0 y negatius
        for (int i = 0; i < n; i++) {
            for (int ii = 0; ii < ncamionscentre; ii++){
                earnings[i+ii] = 0;
                dist_rec[i+ii] = 0; 
                viatges[i+ii] = 0;
                inix[i+ii] = gasolineresv.get(i).getCoordX();
                iniy[i+ii] = gasolineresv.get(i).getCoordY();
                for (int j = 0; j < 2*NUM_VIATGES; j++) {
                    destinsx[i+ii][j] = -1;
                    destinsy[i+ii][j] = -1;
                }

            }
        }

        //posar les peticions a peticions_gasolineres
        for (i = 0; i < m; ++i) {
            int npeticions = 0;
            ArrayList<int> peticions = gasolineresv.get(i).getPeticiones(); 
            if (!peticions.isEmpty()) {
                for (int j = 0; j < peticions.length; j++) {
                    peticions_gasolineres.add(peticions[j]);
                }
            }
        }



        
        //implementació estat incial dolent
        int currentcamio = 0;
        for (int i = 0; i < m && currentcamio < n * ncamionsxentre; i++) {
            for (int j = 0; j < gasolineresv.get(i).getPeticions().size(); j++) {
                boolean trobat = false;
                while (!trobat && (currentcamio < centresdistrib * ncamionscentre)) {
                    if (viatges[currentcamio] < 5 && (dist_rec[currentcamio] + 2*dist(gasolineresv[i], centrosdistribv[currentcamio]) <= DIST_MAX)) {
                        {
                            trobat = true;
                            solution[currentcamio].viatges++;
                            solution[currentcamio].destinsx.push_back(gasolineresv[i].getCoordX);
                            solution[currentcamio].destinsy.push_back(gasolineresv[i].getCoordY);
                            solution[currentcamio].dist_rec += 2 * dist(gasolineresv[i], centrosdistribv[currentcamio]);
                            solution[currentcamio].earnings++;
                        }
                    }
                    else
                        currentcamio++;

                }
            }*/
     

    

 



}