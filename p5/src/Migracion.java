/*********************************************************************
*
* Class Name: Migracion
* Author/s name: ABA_BD2_01
* Class description: Clase que contiene la logística con la que el codigo funciona.
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.*;

import java.io.*;
import java.util.*;

public class Migracion {
    
    private Graph<Escala,Tramo> grafoVuelos;
    private Graph<Escala,Tramo> grafoConexo;

    public void cargar(String ficheroEscalas, String ficheroVuelos) throws IOException {
        Graph<Escala,Tramo> g = new TreeMapGraph<Escala, Tramo>();
        Scanner sc = null;
        String linea;
        String[] campos;

        // ---------- escalas: id,nombre,pais,lat,lon,tipo ----------
        try {
            sc = new Scanner(new File(ficheroEscalas));
            sc.nextLine();                                   // cabecera
            while (sc.hasNextLine()) {
                linea = sc.nextLine();
                if (!linea.isEmpty()) {
                    campos = linea.split(",");
                    Escala escala = new Escala(Integer.parseInt(campos[0].trim()),
                            campos[1].trim(),
                            campos[2].trim(),
                            Double.parseDouble(campos[3].trim()),
                            Double.parseDouble(campos[4].trim()),
                            Rol.valueOf(campos[5].trim().toUpperCase()));
                    g.insertVertex(escala);
                }
            }
        } catch (RuntimeException e) {
            throw new IOException("Error al cargar las escalas", e);
        } finally {
            if (sc != null) sc.close();
        }

        // ---------- tramos: id_origen,nombre,id_destino,nombre,distancia,riesgo,prob_exito,capacidad ----------
        try {
            sc = new Scanner(new File(ficheroVuelos));
            sc.nextLine();                                   // cabecera
            while (sc.hasNextLine()) {
                linea = sc.nextLine();
                if (!linea.isEmpty()) {
                    campos = linea.split(",");
                    // se ignoran los nombres (campos 1 y 3) y la capacidad (campo 7)
                    int idOrigen = Integer.parseInt(campos[0].trim());
                    int idDestino = Integer.parseInt(campos[2].trim());
                    double distancia = Double.parseDouble(campos[4].trim());
                    double probFracaso = Double.parseDouble(campos[5].trim());
                    double probExito = Double.parseDouble(campos[6].trim());
                    Tramo tramo = new Tramo(idOrigen, idDestino, distancia, probExito, probFracaso);

                    Vertex<Escala> origen = g.getVertex(String.valueOf(idOrigen));
                    Vertex<Escala> destino = g.getVertex(String.valueOf(idDestino));
                    if (origen != null && destino != null && !g.areAdjacent(origen, destino)) {
                        g.insertEdge(origen, destino, tramo);
                    }
                }
            }
        } catch (RuntimeException e) {
            throw new IOException("Error al cargar los tramos", e);
        } finally {
            if (sc != null) sc.close();
        }

        grafoVuelos = g;
        grafoConexo = null;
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
    public Stack<Vertex<Escala>> buscarCamino(String idOrigen, String idDestino, boolean norteSur,boolean parada) throws grafoConexoException{
        Queue<Vertex<Escala>> cola = new LinkedList<Vertex<Escala>>();
        boolean destNoEnc = true;
        Vertex<Escala> u = null;
        Vertex<Escala> v = null;
        Vertex<Escala> z = null;
        Iterator<Edge<Tramo>> itE ;
        Edge<Tramo> e;
        Marca marca = null;
        Stack<Vertex<Escala>> camino = new Stack<>();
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
                if(parada){
                    avanza = esParadOPaso(z)&&e.getData().getDistanciaKm()<=500;
                }else{
                if (norteSur) {
                    avanza = z.getData().getLatitud() < u.getData().getLatitud();
                } else {
                    avanza = z.getData().getLatitud() > u.getData().getLatitud();
                }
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
            camino = null;
        }else {
            v = destino;
            while (v != null) {
                camino.push(v);
                marca = (Marca) v.getDecorator();
                v = marca.getAnterior();
            }
        }
        return camino;
    }
    public Stack<Vertex<Escala>> caminoParadas(String idOrigen, String idDestino) throws ParadaOPasoExecption{
        Vertex<Escala> origen = grafoConexo.getVertex(idOrigen);
        Vertex<Escala> destino = grafoConexo.getVertex(idDestino);
        Stack<Vertex<Escala>> pilaBFS = new Stack<>();
        if(!esParadOPaso(origen)){
            throw new ParadaOPasoExecption("El nodo origen no es parada o paso");
        }
        if(!esParadOPaso(destino)){
            throw new ParadaOPasoExecption("El nodo destino no es parada o paso");
        }
        pilaBFS = buscarCamino(idOrigen,idDestino,true,true);
        return pilaBFS;
    }
    public String mostrarCamino(Stack<Vertex<Escala>> camino){
        Vertex<Escala> anterior;
        Vertex<Escala> actual;
        Tramo tramo;
        double total;
        String info = "";
        if(camino==null){
            info += "No existe dicho camino";
        }else{
            total = camino.size();
            actual = camino.pop();
            info += "Origen: "+actual.getData().getNombre()+"\n";
            for(int i = 1;i<total;i++){
                anterior = actual;
                actual = camino.pop();
                tramo = buscarTramo(grafoConexo,anterior,actual);
                info +=  actual.getData().getNombre()+" distancia: "+tramo.getDistanciaKm()+"\n";
            }
            info += "Numero de escalas: " + total;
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
    public boolean esParadOPaso(Vertex<Escala> nodo){
        Rol rolNodo =  nodo.getData().getRol();
        return (rolNodo != Rol.CRIA_EUROPA && rolNodo != Rol.INVERNADA_AFRICA);
    }
}
