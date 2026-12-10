/*********************************************************************
*
* Class Name: Tramo
* Author/s name: ABA_BD2_01
* Class description: Clase con la que se crean y definen los atributos de un tramo en el grafo
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.Identity;

public class Tramo implements Identity {
    private  int idOrigen;
    private int idDestino;
    private  double distanciaKm;
    private  double probExito;
    private  double probFracaso;

/**********************************************************************
* Method name: Tramo
*
* Description of the Method: Constructor que crea un tramo entre dos escalas, inicializando los diferentes atributos de la misma
*
* Calling arguments: int idOrigen, int idDestino, double distanciaKm, double probExito, double probFracaso
**********************************************************************/
    public Tramo(int idOrigen, int idDestino, double distanciaKm, double probExito,double probFracaso ) {
        this.idOrigen = idOrigen;
        this.idDestino = idDestino;
        this.distanciaKm = distanciaKm;
        this.probExito = probExito;
        this.probFracaso = probFracaso;
    }
  
/**********************************************************************
* Method name: Tramo
*
* Description of the Method: Constructor que crea un tramo entre dos escalas, inicializando unicamente los identificadores de origen y destino y la distancia que existe entre ambas
* Las probabilidades de exito y fracaso son las mismas
*
* Calling arguments: int idOrigen, int idDestino, double distanciaKm
**********************************************************************/
    public Tramo(int idOrigen,int idDestino,double distanciaKm){
        this.idOrigen=idOrigen;
        this.idDestino=idDestino;
        this.distanciaKm=distanciaKm;
    }
    public double getDistanciaKm() {
    return distanciaKm; }

    public double getProbExito() { 
        return probExito; }

    public int getIdOrigen() {
        return idOrigen;
    }

    public int getIdDestino() {
        return idDestino;
    }


    public double getProbFracaso() {
        return probFracaso;
    }

    public String getID() {
    return idOrigen + "-" + idDestino;
    }
}
