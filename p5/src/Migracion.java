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

/**********************************************************************
* Method name: cargar
*
* Description of the Method:
* Carga los datos de las escalas y los tramos desde dos
* ficheros CSV, insertando las escalas como vertices y los
* tramos validos como aristas del grafo de vuelos.
* Una vez cargados los datos, almacena el grafo generado e
* inicializa el grafo de conectividad como nulo.
*
* Calling arguments: String ficheroEscalas, String ficheroVuelos
**********************************************************************/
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

/**********************************************************************
* Method name: getNumEscalas
*
* Description of the Method:
* Obtiene el numero total de escalas existentes en un grafo
* mediante la consulta de su numero de vertices.
*
* Calling arguments: Graph<Escala,Tramo> grafo
**********************************************************************/
    public int getNumEscalas(Graph<Escala,Tramo> grafo){
        return grafo.getN();
    }

/**********************************************************************
* Method name: getNumTramos
*
* Description of the Method:
* Obtiene el numero total de tramos existentes en un grafo
* mediante la consulta de su numero de aristas.
*
* Calling arguments: Graph<Escala,Tramo> grafo
**********************************************************************/
    public int getNumTramos(Graph<Escala,Tramo> grafo){
        return grafo.getM();
    }
    public Graph<Escala,Tramo> getGrafoVuelos(){
        return this.grafoVuelos;
    }
    public Graph<Escala,Tramo> getGrafoConexo(){
        return this.grafoConexo;
    }

/**********************************************************************
* Method name: getDistanciaKm
*
* Description of the Method:
* Calcula la distancia media en kilometros de los tramos del
* grafo de vuelos, sumando las distancias de todas sus aristas
* y dividiendo el resultado entre el numero total de tramos.
* Si el grafo no contiene tramos, devuelve cero.
*
* Calling arguments: void
**********************************************************************/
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

/**********************************************************************
* Method name: CreargrafoConecto
*
* Description of the Method:
* Crea un grafo de conectividad a partir de las escalas del
* grafo de vuelos, calculando la distancia entre cada pareja
* de escalas.
* Se inserta un tramo cuando la distancia es menor o igual
* a la distancia maxima indicada y no existe un tramo previo
* o su probabilidad de exito es mayor o igual al 95%.
*
* Calling arguments: double n
**********************************************************************/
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

/**********************************************************************
* Method name: calcularDistancia
*
* Description of the Method:
* Calcula la distancia geografica aproximada en kilometros
* entre dos escalas a partir de sus coordenadas geograficas,
* teniendo en cuenta sus diferencias de latitud y longitud
* y realizando una correccion mediante la latitud media.
*
* Calling arguments: Escala e1, Escala e2
**********************************************************************/
    public double calcularDistancia(Escala e1, Escala e2) {
        double latm = Math.toRadians((e1.getLatitud() + e2.getLatitud()) / 2.0);
        double dLat = e2.getLatitud() - e1.getLatitud();
        double dLon = (e2.getLongitud() - e1.getLongitud()) * Math.cos(latm);
        return 111.32 * Math.sqrt(dLat * dLat + dLon * dLon);
    }
 
/**********************************************************************
* Method name: buscarCamino
*
* Description of the Method:
* Busca un camino entre dos escalas del grafo de conectividad
* mediante un algoritmo de busqueda en anchura (BFS).
* Utiliza una cola para recorrer los vertices y un decorador
* para almacenar los vertices visitados y sus predecesores.
* La busqueda puede realizarse siguiendo una direccion
* geografica o limitando el recorrido a escalas de parada
* o paso mediante tramos de hasta 500 kilometros.
* Devuelve una pila con el camino encontrado o null si
* no existe un camino valido.
*
* Calling arguments: String idOrigen, String idDestino, boolean norteSur, boolean parada
**********************************************************************/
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
    
/**********************************************************************
* Method name: caminoParadas
*
* Description of the Method:
* Comprueba que las escalas de origen y destino sean de
* parada o paso, lanzando una excepcion personalizada si
* alguna de ellas no cumple esta condicion.
* Realiza una busqueda en anchura para obtener un camino
* formado por escalas de parada o paso y tramos cuya
* distancia no supere los 500 kilometros.
*
* Calling arguments: String idOrigen, String idDestino
**********************************************************************/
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
  
/**********************************************************************
* Method name: mostrarCamino
*
* Description of the Method:
* Genera una cadena de texto con la informacion del camino
* encontrado, mostrando la escala de origen, las siguientes
* escalas, la distancia de cada tramo y el numero total
* de escalas del recorrido.
* Extrae los vertices de la pila hasta vaciarla.
* Si el camino es nulo, devuelve un mensaje indicando
* que no existe dicho camino.
*
* Calling arguments: Stack<Vertex<Escala>> camino
**********************************************************************/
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
 
/**********************************************************************
* Method name: buscarTramo
*
* Description of the Method:
* Busca el tramo que conecta dos vertices de un grafo,
* recorriendo las aristas incidentes en el vertice de origen
* y comprobando si alguna de ellas conecta con el destino.
* Devuelve el tramo encontrado o null si no existe.
*
* Calling arguments: Graph<Escala,Tramo> grafo, Vertex<Escala> origen, Vertex<Escala> destino
**********************************************************************/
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
   
/**********************************************************************
* Method name: esParadOPaso
*
* Description of the Method:
* Comprueba si una escala tiene un rol correspondiente a
* una parada o paso, verificando que su rol no sea de
* cria en Europa ni de invernada en Africa.
* Devuelve true si cumple la condicion y false en caso
* contrario.
*
* Calling arguments: Vertex<Escala> nodo
**********************************************************************/
    public boolean esParadOPaso(Vertex<Escala> nodo){
        Rol rolNodo =  nodo.getData().getRol();
        return (rolNodo != Rol.CRIA_EUROPA && rolNodo != Rol.INVERNADA_AFRICA);
    }
}
