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

/**********************************************************************
* Method name: ArbolAjedrez
*
* Description of the Method:
* Constructor que inicializa un arbol general de estados de ajedrez
* e inserta como nodo raiz una copia del tablero inicial, sin asociarle
* ningun movimiento previo.
*
* Calling arguments: Board tableroInicial
**********************************************************************/
    public ArbolAjedrez(Board tableroInicial) {
        this.arbol=new GenTree<EstadoPosicion>();
        arbol.addRoot(new EstadoPosicion(tableroInicial.clone(),null));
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
                        NodeGenTree<EstadoPosicion> nodoHijo= new NodeGenTree<>(nuevoEstado); // Se crea un nuevo nodo que almacena el estado generado.
                        arbol.addChild(nodo,nodoHijo); // Se inserta el nuevo nodo como hijo del nodo actual.
                        expandirNodo(nodoHijo,profActual+1,profMax); // Se realiza una llamada recursiva para expandir el nodo hijo, aumentando en una unidad la profundidad actual.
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

/**********************************************************************
* Method name: contarNodosRecursivo
*
* Description of the Method:
* Metodo recursivo cuyo objetivo es calcular el numero total de
* nodos de un subarbol. Si el nodo recibido no es nulo, se
* contabiliza el propio nodo y se recorren sus hijos para
* acumular el resultado de las llamadas recursivas.
*
* Calling arguments: NodeGenTree<EstadoPosicion> nodo
**********************************************************************/
    private int contarNodosRecursivo(NodeGenTree<EstadoPosicion> nodo) {
        int totalNodos = 0;
        if(nodo!=null){
            totalNodos = 1;
            Iterator<NodeGenTree<EstadoPosicion>> itv = nodo.getChildren();
            while(itv !=null && itv.hasNext()){
                totalNodos = totalNodos + contarHojasRecursivo(itv.next());
            }
        }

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

/**********************************************************************
* Method name: contarHojasRecursivo
*
* Description of the Method:
* Metodo recursivo cuyo objetivo es calcular el numero de hojas
* de un subarbol. Si el nodo no tiene hijos, se contabiliza como
* una hoja. En caso contrario, se recorren sus descendientes
* mediante llamadas recursivas para acumular el resultado.
*
* Calling arguments: NodeGenTree<EstadoPosicion> nodo
**********************************************************************/
    private int contarHojasRecursivo(NodeGenTree<EstadoPosicion> nodo) {
        int totalHojas = 0;

        if(nodo!=null){
            Iterator<NodeGenTree<EstadoPosicion>> hijos = nodo.getChildren();
            if(hijos == null || !hijos.hasNext()){
                totalHojas = 1;
            }else{
                while(hijos.hasNext()){
                    totalHojas += contarNodosRecursivo(hijos.next());
                }
            }
        }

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
                    List<Move> varianteMasCorta = null;  // Se inicializan las variables que almacenaran la secuencia mas corta y el movimiento blanco asociado a ella
                    Move mejorMovimientoBlanco = null;
                    
                    while(hijos.hasNext()) { // Se recorren todos los nodos hijos del nodo actual
                        NodeGenTree<EstadoPosicion> hijo = hijos.next();
                        List<Move> secuencia = minimaxMate(hijo); // Se evalua recursivamente si desde el nodo hijo existe una secuencia que permita alcanzar el mate
                        if (secuencia != null && (varianteMasCorta == null || secuencia.size() < varianteMasCorta.size())) { // En el caso en el que existiese una secuencia más corta que la almacenada, se actualiza
                            varianteMasCorta = secuencia;
                            mejorMovimientoBlanco = hijo.getElement().getMove();
                        }
                    }
                    if (varianteMasCorta != null) { // Si se ha encontrado una secuencia valida, se añade al pricipio el movimiento blanco que permite alcanzarlo y se almacena como resultado
                        varianteMasCorta.add(0, mejorMovimientoBlanco);
                        resultado = varianteMasCorta;
                    }

                } else {
                    List<Move> varianteMasLarga = null; // Se inicializan las variables que almacenaran la secuencia mas larga, el movimiento negro asociado y la existencia de una posible escapatoria
                    Move mejorMovimientoNegro = null;
                    boolean hayEscapatoria = false;

                    while (hijos.hasNext() && !hayEscapatoria) {  // Se recorren los nodos hijos mientras queden movimientos por evaluar y no se haya encontrado una escapatoria
                        NodeGenTree<EstadoPosicion> hijo = hijos.next();

                        List<Move> secuencia = minimaxMate(hijo);  // Se evalua recursivamente el resultado de cada posible movimiento de las negras
                        if (secuencia == null) {// Si la secuencia es nula, las negras disponen de un movimiento que permite evitar el mate forzado
                            hayEscapatoria = true;
                        } else if (varianteMasLarga == null
                                || secuencia.size() > varianteMasLarga.size()) { // Si no existe una escapatoria, se selecciona la secuencia que permita retrasar mas el jaque mate
                            varianteMasLarga = secuencia;
                            mejorMovimientoNegro = hijo.getElement().getMove();
                        }
                    }
                    if (!hayEscapatoria && varianteMasLarga != null) { // Si no se ha encontrado ninguna escapatoria, se añade al principio de la secuencia el movimiento negro elegido y se almacena la variante mas larga como resultado
                        varianteMasLarga.add(0, mejorMovimientoNegro);
                        resultado = varianteMasLarga;
                    }

                }
            }
        }

        return resultado;
    }
}