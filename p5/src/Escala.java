/*********************************************************************
*
* Class Name: Escala
* Author/s name: ABA_BD2_01
* Class description: Clase con la que se crea y definen los atributos de una escala en el grafo.
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.*;

public class Escala implements Identity {
    private int id; // Identificador de la escala
    private String nombre; // Nombre de la escala 
    private String pais; // Pais de la escala
    private double latitud; // Latitud de la escala 
    private double longitud; // Longitud de la escala
    private Rol rol; // Rol de la escala

/**********************************************************************
* Method name: Escala
*
* Description of the Method:
* Constructor que crea una escala e inicializa sus atributos con
* los valores recibidos como argumentos.
*
* Calling arguments: int id, String nombre, String pais, double latitud, double longitud, Rol rol
**********************************************************************/
    public Escala( int id,String nombre, String pais, double latitud, double longitud, Rol rol) { 
        this.nombre = nombre;
        this.id = id;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
        this.rol = rol;
    }
    public String getID(){
        return String.valueOf(this.id);
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}