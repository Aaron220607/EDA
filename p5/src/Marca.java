/*********************************************************************
*
* Class Name: Marca
* Author/s name: ABA_BD2_01
* Class description: Clase con la que se crean y definen los atributos de una marca del grafo junto con los de su decorador.
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.*;

public class Marca extends Decorator<Escala>{
    private boolean visitado;
    private Vertex<Escala> anterior;

/**********************************************************************
* Method name: Marca
*
* Description of the Method:
* Constructor que crea un decorador asociado a una escala,
* inicializando su estado como no visitado y su vertice
* anterior como nulo.
*
* Calling arguments: Escala escala
**********************************************************************/
    public Marca(Escala escala){ 
        super(escala);
        visitado=false;
        anterior = null;

    }

/**********************************************************************
* Method name: reiniciar
*
* Description of the Method:
* Restablece los atributos del decorador a su estado inicial,
* indicando que el vertice no ha sido visitado y eliminando
* la referencia a su vertice anterior.
*
* Calling arguments: void
**********************************************************************/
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