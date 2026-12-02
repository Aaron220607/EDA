package ajedrez;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import treesDS_ESI_UCLM_v2.GenTree;
import treesDS_ESI_UCLM_v2.NodeGenTree;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Clase encargada de gestionar el árbol general de estados de la partida
 * y de ejecutar los algoritmos de construcción (con poda táctica) y
 * evaluación Minimax (AND-OR) para encontrar secuencias de jaque mate forzado.
 * 
 * Debe implementarse siguiendo los principios de la programación estructurada
 * (único punto de entrada y salida por método, sin saltos incondicionales).
 * 
 * @author [Iniciales de los estudiantes] - Grupo [Código de grupo]
 */
public class ArbolAjedrez {

    /**
     * Estructura de datos principal: Árbol General proporcionado por la librería
     * de la asignatura (treesDS_ESI_UCLM_v2). Cada nodo almacena un objeto
     * EstadoPosicion (tablero + movimiento que llevó a él).
     */
    private GenTree<EstadoPosicion> arbol;

    /**
     * Constructor de la clase ArbolAjedrez.
     * Inicializa el árbol vacío e inserta la posición de partida como nodo raíz.
     * 
     * @param tableroInicial Estado inicial del tablero cargado desde el FEN.
     */
    public ArbolAjedrez(Board tableroInicial) {
        // TODO 1: Inicializar el atributo 'arbol' instanciando un nuevo GenTree<EstadoPosicion>.
        // A continuación, crear el EstadoPosicion inicial (usando tableroInicial.clone() y null
        // como movimiento previo, ya que es la posición de partida) e insertarlo como raíz
        // del árbol mediante el método addRoot(...).
    }

    /**
     * Método público lanzador que inicia la construcción del árbol de búsqueda
     * desde el nodo raíz hasta una profundidad máxima medida en medios movimientos (plies).
     * 
     * @param maxProfundidad Límite máximo de niveles del árbol (ej. 9 plies = 5 jugadas blancas).
     */
    public void construirArbol(int maxProfundidad) {
        if (arbol != null && !arbol.isEmpty()) {
            expandirNodo(arbol.getRoot(), 0, maxProfundidad);
        }
    }

    /**
     * Método recursivo en preorden que genera todos los hijos válidos de un nodo
     * hasta alcanzar la profundidad límite o un estado terminal (mate/ahogado).
     * 
     * @param nodo       Nodo actual del árbol que se va a expandir.
     * @param profActual Nivel de profundidad actual (0 para la raíz).
     * @param profMax    Profundidad máxima permitida.
     */
    private void expandirNodo(NodeGenTree<EstadoPosicion> nodo, int profActual, int profMax) {
        // Solo expandimos si no hemos alcanzado la profundidad límite
        if (profActual < profMax) {
            Board boardActual = nodo.getElement().getBoard();

            // Solo expandimos si la partida sigue activa (ni jaque mate ni tablas por ahogado)
            if (!boardActual.isMated() && !boardActual.isStaleMate()) {
                boolean jueganBlancas = boardActual.getSideToMove().name().equals("WHITE");
                List<Move> movimientosLegales = boardActual.legalMoves();

                for (Move move : movimientosLegales) {
                    // Clonamos el tablero para simular la jugada sin alterar el estado del nodo padre
                    Board nuevoBoard = boardActual.clone();
                    nuevoBoard.doMove(move);

                    // PODA TÁCTICA ESTRUCTURADA:
                    // Exploramos la rama si juegan las negras (todas sus defensas legales)
                    // o si juegan las blancas y el movimiento realizado da jaque al rey rival.
                    if (!jueganBlancas || nuevoBoard.isKingAttacked()) {
                        EstadoPosicion nuevoEstado = new EstadoPosicion(nuevoBoard, move);

                        // TODO 2: Crear un nuevo nodo de árbol general (NodeGenTree<EstadoPosicion>)
                        // que contenga 'nuevoEstado'.
                        // Insertar dicho nodo como hijo de 'nodo' utilizando la sobrecarga eficiente O(1):
                        // arbol.addChild(nodoPadre, nodoHijo).
                        // Finalmente, realizar la llamada recursiva a expandirNodo(...) incrementando
                        // la profundidad actual en 1.
                    }
                }
            }
        }
    }

    /**
     * Calcula el número total de nodos que componen el árbol generado.
     * 
     * @return Cantidad total de nodos (incluyendo la raíz y las hojas).
     */
    public int contarNodos() {
        int total = 0;
        if (arbol != null && !arbol.isEmpty()) {
            total = contarNodosRecursivo(arbol.getRoot());
        }
        return total;
    }

    /**
     * Recorrido recursivo auxiliar para contar todos los nodos del subárbol
     * que cuelga de un nodo dado (único punto de retorno).
     * 
     * @param nodo Raíz del subárbol a contabilizar.
     * @return Número de nodos en el subárbol.
     */
    private int contarNodosRecursivo(NodeGenTree<EstadoPosicion> nodo) {
        int totalNodos = 0;

        // TODO 3a: Implementar el conteo recursivo de nodos manteniendo un único return al final.
        // Pista: Si 'nodo' no es null, inicializa totalNodos a 1 (el propio nodo) y suma
        // recursivamente el número de nodos de todos sus hijos usando nodo.getChildren().

        return totalNodos;
    }

    /**
     * Calcula el número total de nodos hoja (nodos terminales sin descendientes)
     * en el árbol generado.
     * 
     * @return Cantidad de nodos hoja.
     */
    public int contarHojas() {
        int total = 0;
        if (arbol != null && !arbol.isEmpty()) {
            total = contarHojasRecursivo(arbol.getRoot());
        }
        return total;
    }

    /**
     * Recorrido recursivo auxiliar para contar las hojas del subárbol
     * que cuelga de un nodo dado (único punto de retorno).
     * 
     * @param nodo Raíz del subárbol a inspeccionar.
     * @return Número de hojas en el subárbol.
     */
    private int contarHojasRecursivo(NodeGenTree<EstadoPosicion> nodo) {
        int totalHojas = 0;

        // TODO 3b: Implementar el conteo recursivo de hojas manteniendo un único return al final.
        // Pista: Si 'nodo' no es null, obtén su iterador de hijos con nodo.getChildren().
        // Si el iterador es null o !hijos.hasNext(), entonces es una hoja (totalHojas = 1).
        // En caso contrario (else), acumula recursivamente las hojas de todos sus hijos.

        return totalHojas;
    }

    /**
     * Método público lanzador que evalúa el árbol completo para determinar si existe
     * una secuencia de jaque mate forzado desde la posición inicial.
     * 
     * @return Lista ordenada de movimientos (Move) desde la raíz hasta el mate,
     *         o null si el bando defensor puede evitar el mate dentro del límite.
     */
    public List<Move> obtenerMateForzado() {
        List<Move> resultado = null;
        if (arbol != null && !arbol.isEmpty()) {
            resultado = minimaxMate(arbol.getRoot());
        }
        return resultado;
    }

    /**
     * Algoritmo recursivo de evaluación en postorden tipo Minimax (Árbol AND-OR).
     * Evalúa primero los estados hijos (de abajo hacia arriba) para decidir qué camino
     * garantiza la victoria blanca independientemente de cómo se defiendan las negras.
     * 
     * Implementado con único punto de retorno al final del método.
     * 
     * @param nodo Nodo actual que se está evaluando.
     * @return Lista de movimientos hacia el mate forzado desde este nodo, o null si no hay mate forzado.
     */
    private List<Move> minimaxMate(NodeGenTree<EstadoPosicion> nodo) {
        List<Move> resultado = null;
        Board board = nodo.getElement().getBoard();

        if (board.isMated()) {
            // CASO BASE DE ÉXITO: El tablero en este nodo es jaque mate.
            // Inicializamos una lista vacía sobre la que se irán añadiendo los movimientos al retroceder.
            resultado = new ArrayList<>();
        } else {
            Iterator<NodeGenTree<EstadoPosicion>> hijos = nodo.getChildren();

            // Si no es mate y tiene hijos, evaluamos los subárboles según el turno.
            // Si es una hoja sin mate, 'resultado' permanece a null (el defensor escapó).
            if (hijos != null && hijos.hasNext()) {
                boolean jueganBlancas = board.getSideToMove().name().equals("WHITE");

                if (jueganBlancas) {
                    // =========================================================================
                    // TODO 4a: TURNO DE LAS BLANCAS (NODO OR - Búsqueda del mate más rápido)
                    // =========================================================================
                    // Las blancas eligen jugada: les basta con que AL MENOS UN hijo conduzca a mate (!= null).
                    // Entre todos los hijos que devuelvan una secuencia válida, deben elegir la MÁS CORTA
                    // (menor secuencia.size()).
                    //
                    // Pasos sugeridos:
                    // 1. Declarar variables para guardar 'varianteMasCorta' (List<Move> = null) y
                    //    'mejorMovimientoBlanco' (Move = null).
                    // 2. Recorrer todos los hijos con while (hijos.hasNext()):
                    //      - Llamar recursivamente a minimaxMate(hijo).
                    //      - Si el resultado != null y (varianteMasCorta == null || secuencia.size() < varianteMasCorta.size()):
                    //          actualizar varianteMasCorta y guardar hijo.getElement().getMove().
                    // 3. Al salir del bucle, si varianteMasCorta != null:
                    //      - Insertar mejorMovimientoBlanco al principio (varianteMasCorta.add(0, mejorMovimientoBlanco)).
                    //      - Asignar resultado = varianteMasCorta.

                } else {
                    // =========================================================================
                    // TODO 4b: TURNO DE LAS NEGRAS (NODO AND - Defensa de mayor resistencia)
                    // =========================================================================
                    // Las negras intentan sobrevivir: si encuentran AL MENOS UN hijo que devuelva null,
                    // tienen escapatoria y las blancas NO pueden forzar el mate desde este nodo.
                    // Si TODOS los hijos acaban en mate, las negras elegirán la línea MÁS LARGA
                    // (mayor secuencia.size()) para retrasar su derrota el máximo número de turnos.
                    //
                    // Pasos sugeridos (manteniendo la estructura sin break ni return anticipado):
                    // 1. Declarar 'varianteMasLarga' (List<Move> = null), 'mejorMovimientoNegro' (Move = null)
                    //    y una bandera booleana 'hayEscapatoria = false'.
                    // 2. Recorrer los hijos con while (hijos.hasNext() && !hayEscapatoria):
                    //      - Llamar recursivamente a minimaxMate(hijo).
                    //      - Si secuencia == null -> activar hayEscapatoria = true.
                    //      - En caso contrario (else if), si varianteMasLarga == null || secuencia.size() > varianteMasLarga.size():
                    //          actualizar varianteMasLarga y guardar hijo.getElement().getMove().
                    // 3. Al salir del bucle, si (!hayEscapatoria && varianteMasLarga != null):
                    //      - Insertar mejorMovimientoNegro al principio (varianteMasLarga.add(0, mejorMovimientoNegro)).
                    //      - Asignar resultado = varianteMasLarga.

                }
            }
        }

        return resultado;
    }
}