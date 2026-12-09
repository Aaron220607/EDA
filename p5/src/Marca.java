/*********************************************************************
*
* Class Name: Marca
* Author/s name: ABA_BD2_01
* Class description: Clase con la que se crean y definen 
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.*;

public class Marca extends Decorator<Escala>{
    private boolean visitado;
    private Vertex<Escala> anterior;
    public Marca(Escala escala){ // Constructor de la clase
        super(escala);
        visitado=false;
        anterior = null;

    }
    public void reiniciar(){
        visitado=false;
        anterior = null;
    }

    public boolean isVisitado() {
        return visitado;
    }

    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }

    public Vertex<Escala> getAnterior() {
        return anterior;
    }

    public void setAnterior(Vertex<Escala> anterior) {
        this.anterior = anterior;
    }
}