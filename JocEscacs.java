import java.util.Scanner;

public class JocEscacs {
    Scanner sc = new Scanner(System.in);
    String[][] tauler = new String[8][8];
    String[] cementerio = new String[32]; 
    int piezasMuertas = 0; 
    
    String nom1;
    String nom2;
    int turno = 1; 
    boolean partidaEnMarxa = true;

    public static void main(String[] args) {
        JocEscacs p = new JocEscacs();
        p.principal();    
    }

    public void principal() {
        inicializarTauler();
        figuras();
        
        System.out.println("----- JOC ESCACS -----");
        System.out.print("Introduce nombre del jugador 1 (Blancas): ");
        nom1 = sc.nextLine();
        System.out.print("Introduce nombre del jugador 2 (Negras): ");
        nom2 = sc.nextLine();

        comenzarPartida();
    }

    public void comenzarPartida() {
        partidaEnMarxa = true;
        while (partidaEnMarxa == true) {
            for(int fila = 0; fila < 8; fila ++) {
                System.out.println("");
                System.out.print((fila + 1) + "|  "); 
                for(int columna = 0; columna < 8; columna ++) {
                    System.out.print(tauler[fila][columna] + " "); 
                }
            }
            System.out.println("\n    _ _ _ _ _ _ _ _");
            System.out.println("    A B C D E F G H");

            String jugadorActual;
            if (turno == 1) {
                jugadorActual = nom1;
            } else {
                jugadorActual = nom2;
            }

            System.out.println("\n>>> TURNO DE: " + jugadorActual);
            System.out.println("1. Mover pieza");
            System.out.println("2. Ver piezas capturadas");
            System.out.println("3. Rendirse");
            System.out.print("Elige una opción: ");
            int opcion = sc.nextInt();

            if (opcion == 1) {
                sistemaMovimiento();
            } else if (opcion == 2) {
                mostrarCementerio();
            } else if (opcion == 3) {
                System.out.println("Partida finalizada por abandono.");
                partidaEnMarxa = false;
            }
        }
    }

    public void mostrarCementerio() {
        System.out.print("\nPIEZAS CAPTURADAS: ");
        if (piezasMuertas == 0) {
            System.out.print("Ninguna todavía.");
        } else {
            for (int i = 0; i < piezasMuertas; i++) {
                System.out.print(cementerio[i] + " ");
            }
        }
        System.out.println();
    }

    public void sistemaMovimiento() {
        System.out.print("Columna origen (A-H): ");
        String colLetraOr = sc.next().toUpperCase();
        System.out.print("Fila origen (1-8): ");
        int fO = sc.nextInt() - 1;

        System.out.print("Columna destí (A-H): ");
        String colLetraDest = sc.next().toUpperCase();
        System.out.print("Fila destí (1-8): ");
        int fD = sc.nextInt() - 1;

        int cO = convertirLetraANumero(colLetraOr);
        int cD = convertirLetraANumero(colLetraDest);

        String pieza = tauler[fO][cO];
        String destino = tauler[fD][cD];

        if (pieza.equals(".")) {
            System.out.println("ERROR: No hay pieza en el origen.");
            return;
        }

        if (turno == 1 && esBlanca(pieza) == false) {
            System.out.println("ERROR: Eres Blancas, debes mover MAYÚSCULAS.");
            return;
        }
        if (turno == 2 && esBlanca(pieza) == true) {
            System.out.println("ERROR: Eres Negras, debes mover minúsculas.");
            return;
        }

        if (destino.equals(".") == false) {
            if (esBlanca(pieza) == esBlanca(destino)) {
                System.out.println("ERROR: No puedes capturar tu propia pieza.");
                return;
            }
        }

        boolean ok = false;
        String tipo = pieza.toLowerCase();

        if (tipo.equals("p")) {
            ok = mourePeo(pieza, fO, cO, fD, cD);
        } else if (tipo.equals("t")) {
            ok = moureTorre(fO, cO, fD, cD);
        } else if (tipo.equals("c")) {
            ok = moureCavall(fO, cO, fD, cD);
        } else if (tipo.equals("a")) {
            ok = moureAlfil(fO, cO, fD, cD);
        } else if (tipo.equals("q")) {
            ok = moureReina(fO, cO, fD, cD);
        } else if (tipo.equals("k")) {
            ok = moureRei(fO, cO, fD, cD);
        }

        if (ok == true) {
            if (destino.equals(".") == false) {
                cementerio[piezasMuertas] = destino;
                piezasMuertas++;
            }

            tauler[fD][cD] = pieza;
            tauler[fO][cO] = ".";

            if (estaElReyVivo("K") == false) {
                System.out.println("¡FINAL! " + nom2 + " GANA (Rey blanco eliminado).");
                partidaEnMarxa = false;
            } else if (estaElReyVivo("k") == false) {
                System.out.println("¡FINAL! " + nom1 + " GANA (Rey negro eliminado).");
                partidaEnMarxa = false;
            }

            if (partidaEnMarxa == true) {

                if (Jaque() == true) {
                    System.out.println("!!! ATENCIÓN: ¡JAQUE AL REY! !!!");
                }
                
                if (turno == 1) {
                    turno = 2;
                } else {
                    turno = 1;
                }
            }
        } else {
            System.out.println("Movimiento ilegal para esta pieza.");
        }
    }

    public boolean mourePeo(String p, int fO, int cO, int fD, int cD) {

        int dir;
        if (p.equals("P")) { dir = -1; } else { dir = 1; }
        
        if (cO == cD && tauler[fD][cD].equals(".")) {
            if (fD == fO + dir) return true;
            if ((fO == 6 || fO == 1) && fD == fO + 2 * dir) return true;
        }
        if (Math.abs(cD - cO) == 1 && fD == fO + dir && tauler[fD][cD].equals(".") == false) {
            return true;
        }
        return false;
    }

    public boolean moureTorre(int fO, int cO, int fD, int cD) {

        return (fO == fD || cO == cD);
    }

    public boolean moureAlfil(int fO, int cO, int fD, int cD) {

        return (Math.abs(fD - fO) == Math.abs(cD - cO));
    }

    public boolean moureCavall(int fO, int cO, int fD, int cD) {
    
        int df = Math.abs(fD - fO);
        int dc = Math.abs(cD - cO);
        return (df == 2 && dc == 1) || (df == 1 && dc == 2);
    }

    public boolean moureReina(int fO, int cO, int fD, int cD) {
        return (fO == fD || cO == cD || Math.abs(fD - fO) == Math.abs(cD - cO));
    }

    public boolean moureRei(int fO, int cO, int fD, int cD) {
        return (Math.abs(fD - fO) <= 1 && Math.abs(cD - cO) <= 1);
    }

    public boolean Jaque() {
        String reyEnemigo;
        if (turno == 1) { reyEnemigo = "k"; } else { reyEnemigo = "K"; }

        int rf = -1, rc = -1;
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                if (tauler[f][c].equals(reyEnemigo)) {
                    rf = f; rc = c;
                }
            }
        }
        
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                String p = tauler[f][c];
                boolean soyYo = false;
                if (turno == 1 && esBlanca(p)) soyYo = true;
                if (turno == 2 && esBlanca(p) == false && p.equals(".") == false) soyYo = true;

                if (soyYo == true) {
                    if (validarSimple(p, f, c, rf, rc)) return true;
                }
            }
        }
        return false;
    }

    public boolean validarSimple(String p, int fO, int cO, int fD, int cD) {
        String t = p.toLowerCase();
        if (t.equals("p")) return mourePeo(p, fO, cO, fD, cD);
        if (t.equals("t")) return moureTorre(fO, cO, fD, cD);
        if (t.equals("c")) return moureCavall(fO, cO, fD, cD);
        if (t.equals("a")) return moureAlfil(fO, cO, fD, cD);
        if (t.equals("q")) return moureReina(fO, cO, fD, cD);
        if (t.equals("k")) return moureRei(fO, cO, fD, cD);
        return false;
    }

    // --- MÉTODOS AUXILIARES ---

    public boolean esBlanca(String s) {
        return s.equals(s.toUpperCase()) && s.equals(".") == false;
    }

    public int convertirLetraANumero(String letra) {
        switch (letra) {
            case "A": return 0; case "B": return 1; case "C": return 2; case "D": return 3;
            case "E": return 4; case "F": return 5; case "G": return 6; case "H": return 7;
            default: return -1;
        }
    }

    public boolean estaElReyVivo(String r) {
        for (int f = 0; f < 8; f++) {
            for (int c = 0; c < 8; c++) {
                if (tauler[f][c].equals(r)) return true;
            }
        }
        return false;
    }

    public void inicializarTauler() {
        for(int f = 0; f < 8; f++) {
            for(int c = 0; c < 8; c++) tauler[f][c] = ".";
        }
    }

    public void figuras() {
        tauler[0] = new String[] {"t", "c", "a", "q", "k", "a", "c", "t"};
        for(int i = 0; i < 8; i++) tauler[1][i] = "p"; 
        for(int i = 0; i < 8; i++) tauler[6][i] = "P";
        tauler[7] = new String[] {"T", "C", "A", "Q", "K", "A", "C", "T"};
    }
}