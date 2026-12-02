package ajedrez;

import javax.swing.*;
import java.awt.*;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;

/**
 * Librería gráfica sencilla basada en Swing para visualizar objetos Board de chesslib.
 */
public class VisorTablero extends JFrame {
    private JPanel panelTablero;
    private JLabel[][] casillas;

    public VisorTablero() {
        setTitle("Visor de Ajedrez - Práctica 5");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null); // Centrar en pantalla

        panelTablero = new JPanel(new GridLayout(8, 8));
        casillas = new JLabel[8][8];

        for (int fila = 0; fila < 8; fila++) {
            for (int col = 0; col < 8; col++) {
                JLabel lbl = new JLabel("", SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 45));
                
                // Color del tablero (ajedrezado)
                if ((fila + col) % 2 == 0) {
                    lbl.setBackground(new Color(240, 217, 181)); // Casilla clara
                } else {
                    lbl.setBackground(new Color(181, 136, 99));  // Casilla oscura
                }
                casillas[fila][col] = lbl;
                panelTablero.add(lbl);
            }
        }
        add(panelTablero);
    }

    /**
     * Dibuja el estado actual del tablero leyendo desde el objeto Board de chesslib.
     */
    public void mostrarTablero(Board board) {
        // En chesslib, las filas (ranks) van del 1 al 8 y las columnas (files) de la A a la H.
        for (int filaAjedrez = 8; filaAjedrez >= 1; filaAjedrez--) {
            for (char colAjedrez = 'A'; colAjedrez <= 'H'; colAjedrez++) {
                String squareName = "" + colAjedrez + filaAjedrez;
                Square sq = Square.valueOf(squareName);
                Piece p = board.getPiece(sq);
                
                int indexFila = 8 - filaAjedrez;
                int indexCol = colAjedrez - 'A';
                
                casillas[indexFila][indexCol].setText(obtenerSimboloUnicode(p));
                
                // Efecto visual rápido para actualizar
                casillas[indexFila][indexCol].repaint();
            }
        }
        this.setVisible(true);
    }

    private String obtenerSimboloUnicode(Piece p) {
        if (p == null || p == Piece.NONE) return "";
        switch (p) {
            case WHITE_KING: return "♔";
            case WHITE_QUEEN: return "♕";
            case WHITE_ROOK: return "♖";
            case WHITE_BISHOP: return "♗";
            case WHITE_KNIGHT: return "♘";
            case WHITE_PAWN: return "♙";
            case BLACK_KING: return "♚";
            case BLACK_QUEEN: return "♛";
            case BLACK_ROOK: return "♜";
            case BLACK_BISHOP: return "♝";
            case BLACK_KNIGHT: return "♞";
            case BLACK_PAWN: return "♟";
            default: return "";
        }
    }
}
