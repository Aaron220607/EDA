
import java.util.List;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

/**
 * Clase principal (punto de entrada) de la aplicación para la Práctica 5.
 * Orquesta la carga de la posición inicial de ajedrez, la visualización gráfica
 * del tablero, la construcción del árbol general de búsqueda, su evaluación
 * mediante el algoritmo Minimax y la reproducción animada de la solución.
 * 
 * @author [Iniciales de los estudiantes] - Grupo [Código de grupo]
 */
public class Main {

    /**
     * Método principal de ejecución del programa.
     * 
     * @param args Argumentos de línea de comandos (no utilizados).
     * @throws InterruptedException Si el hilo principal es interrumpido durante
     *                              las pausas de animación del visor gráfico.
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Práctica 5: Búsqueda de Mate Forzado (Minimax) ===");

        // 1. Configuración del tablero inicial (FEN del Mate de la Coz)
        String fenInicial = "r5k1/p1p3pp/1p6/6N1/8/1PQB4/P1P2PPP/6K1 w - - 1 2";
        Board board = new Board();
        board.loadFromFen(fenInicial);

        VisorTablero visor = new VisorTablero();
        visor.mostrarTablero(board);

        // 2. Construcción del árbol de búsqueda (5 jugadas blancas = 9 plies)
        ArbolAjedrez_completo arbol = new ArbolAjedrez_completo(board);
        int jugadasMate = 5;
        int profundidadBusqueda = (jugadasMate * 2) - 1;

        System.out.println("Construyendo árbol de búsqueda... (Profundidad: " + profundidadBusqueda + " plies)");
        arbol.construirArbol(profundidadBusqueda);

        // 3. Cálculo de métricas estructurales del árbol
        System.out.println("\nMétricas del árbol:");
        System.out.println(" - Nodos totales: " + arbol.contarNodos());
        System.out.println(" - Hojas: " + arbol.contarHojas());

        // 4. Evaluación Minimax (AND-OR) y presentación de resultados
        System.out.println("\nEvaluando nodos con Minimax para encontrar mate forzado...");
        List<Move> mateForzado = arbol.obtenerMateForzado();

        if (mateForzado != null && !mateForzado.isEmpty()) {
            System.out.println("¡Secuencia de Mate Forzado encontrada! (" + mateForzado.size() + " medios movimientos)");
            System.out.println(formatearSecuenciaAjedrez(mateForzado));

            // 5. Reproducción visual de la variante de mayor resistencia
            System.out.println("\nReproduciendo la variante de mayor resistencia...");
            board.loadFromFen(fenInicial);
            visor.mostrarTablero(board);
            Thread.sleep(1500);

            for (Move move : mateForzado) {
                board.doMove(move);
                visor.mostrarTablero(board);
                Thread.sleep(1500);
            }
            System.out.println("¡Mate sin opciones para el rival!");
        } else {
            System.out.println("Las blancas no pueden forzar el mate en " + jugadasMate + " jugadas desde esta posición.");
        }
    }

    /**
     * Formatea una lista de medios movimientos en notación ajedrecística horizontal
     * agrupada por jugadas completas (blanca, negra).
     * 
     * @param movimientos Lista ordenada de movimientos hasta el jaque mate.
     * @return Cadena formateada (ej. "1. c3c4, g8h8; 2. ...").
     */
    private static String formatearSecuenciaAjedrez(List<Move> movimientos) {
        StringBuilder sb = new StringBuilder();
        int numJugada = 1;

        for (int i = 0; i < movimientos.size(); i += 2) {
            sb.append(numJugada).append(". ").append(movimientos.get(i).toString());

            if (i + 1 < movimientos.size()) {
                sb.append(", ").append(movimientos.get(i + 1).toString()).append("; ");
            } else {
                sb.append("#");
            }
            numJugada++;
        }

        return sb.toString();
    }
}