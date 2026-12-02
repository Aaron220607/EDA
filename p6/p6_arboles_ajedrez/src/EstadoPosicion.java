package ajedrez;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

/**
 * Clase envoltorio (wrapper) que representa el estado del tablero en un nodo del árbol.
 */
public class EstadoPosicion {
    private Board board;
    private Move move;

    /**
     * @param board Estado del tablero tras el movimiento.
     * @param move Movimiento que condujo a este tablero (null si es la raíz).
     */
    public EstadoPosicion(Board board, Move move) {
        this.board = board;
        this.move = move;
    }

    public Board getBoard() { 
        return board; 
    }
    
    public Move getMove() { 
        return move; 
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EstadoPosicion that = (EstadoPosicion) obj;
        
        // Es importante para la librería GenTree tener bien definido el equals()
        if (this.move == null) {
            return that.move == null && this.board.getFen().equals(that.board.getFen());
        }
        return this.move.equals(that.move) && this.board.getFen().equals(that.board.getFen());
    }

    @Override
    public String toString() {
        return move != null ? move.toString() : "Raíz (Pos. Inicial)";
    }
}
