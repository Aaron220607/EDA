import graphsDS_ESI_UCLM_v2.*;

import java.io.*;
import java.util.*;

public class Migracion {
    
    private Graph<Escala,Tramo> grafoVuelos;
    private Graph<Escala,Tramo> grafoConexo;
        



    public void cargar(String ficheroEscalas, String ficheroVuelos) throws IOException {
        Graph<Escala,Tramo> g = new TreeMapGraph<Escala, Tramo>();
        FicheroSecuencial<Escala> ficheroEscala = new FicheroSecuencial<Escala>(ficheroEscalas,",");
        FicheroSecuencial<Tramo> ficheroTramo = new FicheroSecuencial<Tramo>(ficheroVuelos,",");
        try{
            ficheroEscala.saltarLinea();
            while(!ficheroEscala.finDelFichero()){
                Escala  escala = ficheroEscala.leerLinea(new LectorEscala());
                g.insertVertex(escala);
            }
            }catch (Exception e) {
                
                throw new IOException("Error al cargar las escalas", e);
            }
        finally {
            ficheroEscala.cerrarFichero();
        }
        try{
            ficheroTramo.saltarLinea();
            while (!ficheroTramo.finDelFichero()) {
                Tramo tramo =ficheroTramo.leerLinea(new LectorTramo());
                Vertex<Escala> origen=g.getVertex(String.valueOf(tramo.getIdOrigen()));
                Vertex<Escala> destino=g.getVertex(String.valueOf(tramo.getIdDestino()));
                if (origen != null && destino != null && !g.areAdjacent(origen, destino)) {
                    Edge<Tramo> arista = g.insertEdge(origen, destino,tramo);
        
                }
                
            }
            }catch (Exception e) {
                
                throw new IOException("Error al cargar los tramos", e);
            }finally {
            ficheroTramo.cerrarFichero();
        }
        grafoVuelos=g;
        grafoConexo=null;
    }
    public int getNumEscalas(Graph<Escala,Tramo> grafo){
        return grafo.getN();
    }
    public int getNumTramos(Graph<Escala,Tramo> grafo){
        return grafo.getM();
    }
    public Graph<Escala,Tramo> getGrafoVuelos(){
        return this.grafoVuelos;
    }
    public Graph<Escala,Tramo> getGrafoConexo(){
        return this.grafoConexo;
    }
    public double getDistanciaKm(){
        double suma = 0;
        double resultado = 0;
        Iterator<Edge<Tramo>> it = grafoVuelos.getEdges();
        while (it.hasNext()) {
            suma += it.next().getData().getDistanciaKm();
        }
        if (grafoVuelos.getM() == 0) {
            resultado = 0;
        } else {
            resultado = suma / grafoVuelos.getM();
        }
    return  resultado;
    }

    public void CreargrafoConecto(double n) {

        Graph<Escala, Tramo> g = new TreeMapGraph<>();
        List<Vertex<Escala>> original = new ArrayList<>();
        Iterator<Vertex<Escala>> vertices = grafoVuelos.getVertices();
        while (vertices.hasNext()) {
            Vertex<Escala> vertex = vertices.next();
            original.add(vertex);
            g.insertVertex(vertex.getData());
        }
        for (int i = 0; i < original.size(); i++) {
            Vertex<Escala> v1 = original.get(i);
            for (int j = i + 1; j < original.size(); j++) {
                Vertex<Escala> v2 = original.get(j);
                    double distancia = calcularDistancia(
                        v1.getData(), v2.getData());
                    
                    if (distancia <= n) {
                        Tramo tramo = buscarTramo(grafoVuelos, v1, v2);
                        if (tramo == null || tramo.getProbExito()>=0.95) {
                            Tramo nuevoTramo = new Tramo(v1.getData().getId(), v2.getData().getId(), distancia);
                            g.insertEdge(g.getVertex(v1.getID()),g.getVertex(v2.getID()),nuevoTramo);
                            
                            
                        }
                    }
                }
            }

        grafoConexo = g;
    }

    public double calcularDistancia(Escala e1, Escala e2) {
        double latm = Math.toRadians((e1.getLatitud() + e2.getLatitud()) / 2.0);
        double dLat = e2.getLatitud() - e1.getLatitud();
        double dLon = (e2.getLongitud() - e1.getLongitud()) * Math.cos(latm);
        return 111.32 * Math.sqrt(dLat * dLat + dLon * dLon);
    }
    public List<Vertex<Escala>> buscarCamino(String idOrigen,String idDestino,boolean norteSur) throws grafoConexoException{
        Queue<Vertex<Escala>> cola = new LinkedList<Vertex<Escala>>();
        boolean destNoEnc = true;
        Vertex<Escala> u = null;
        Vertex<Escala> v = null;
        Vertex<Escala> z = null;
        Iterator<Edge<Tramo>> itE ;
        Edge<Tramo> e;
        Marca marca = null;
        List<Vertex<Escala>> camino = new ArrayList<Vertex<Escala>>();
        boolean avanza;
        if(grafoConexo==null){
            throw new grafoConexoException("ERROR, es posible que no se hay creado todavia el grafo con la conectivida");
        }
        Vertex<Escala> origen = grafoConexo.getVertex(idOrigen);
        Vertex<Escala> destino = grafoConexo.getVertex(idDestino);
        Iterator<Vertex<Escala>> todos = grafoConexo.getVertices();
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("No existe alguna de las escalas indicadas");
        }
        while(todos.hasNext()){
            Vertex<Escala> nodoReiniciar = todos.next();
            nodoReiniciar.setDecorator(new Marca(nodoReiniciar.getData()));
        }
        marca = (Marca) origen.getDecorator();
        marca.setVisitado(true);
        cola.add(origen);
        destNoEnc = !origen.getID().equals(destino.getID());
        while(!cola.isEmpty() && destNoEnc){
            u = cola.poll();
            itE = grafoConexo.incidentEdges(u);
            while(itE.hasNext() && destNoEnc){
                e = itE.next();
                z = grafoConexo.opposite(u,e);
                marca = (Marca) z.getDecorator();
                if (norteSur) {
                    avanza = z.getData().getLatitud() < u.getData().getLatitud();
                } else {
                    avanza = z.getData().getLatitud() > u.getData().getLatitud();
                }
                    if(!marca.isVisitado() && avanza){
                    marca.setVisitado(true);
                    marca.setAnterior(u);
                    cola.add(z);
                    destNoEnc = !(z.getData().equals(destino.getData()));
                }
            }
        }
        if (destNoEnc) {
            camino = null;                                        // no hay camino
        }else {
            v = destino;
            while (v != null) {
                camino.addFirst(v);
                marca = (Marca) v.getDecorator();
                v = marca.getAnterior();
            }
        }
        return camino;
    }
    public String mostrarCamino(List<Vertex<Escala>> camino){
        Vertex<Escala> anterior;
        Vertex<Escala> actual;
        Tramo tramo;
        String info = "";
        if(camino==null){
            info += "No existe dicho camino";
        }else{
            info += "Origen: "+camino.get(0).getData().getNombre()+"\n";
            for(int i = 1;i<camino.size();i++){
                anterior = camino.get(i-1);
                actual = camino.get(i);
                tramo = buscarTramo(grafoConexo,anterior,actual);
                info +=  actual.getData().getNombre()+" distancia: "+tramo.getDistanciaKm()+"\n";
            }
            info += "Numero de escalas: " + camino.size();
        }
        return info;
    }
    public Tramo buscarTramo(Graph<Escala,Tramo> grafo, Vertex<Escala> origen, Vertex<Escala> destino) {
        Iterator<Edge<Tramo>> aristas = grafo.incidentEdges(origen);
        Tramo aristaBuscar=null;
        while (aristas.hasNext()) {
            Edge<Tramo> arista = aristas.next();
            if (grafo.opposite(origen, arista).getID().equals( destino.getID())) {
                aristaBuscar = arista.getData();
            }
        }
        return aristaBuscar;
    }
}
