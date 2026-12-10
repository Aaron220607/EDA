/*********************************************************************
*
* Class Name: Main
* Author/s name: ABA_BD2_01
* Class description: Clase main sobre la que se ejecuta el programa
*
**********************************************************************
*/

import graphsDS_ESI_UCLM_v2.Vertex;

import java.io.IOException;
import java.util.*;
public class Main{
    static final Scanner teclado=new Scanner(System.in);
    public static void main(String[] args) {

        Migracion vuelo = new Migracion();

        try {
            System.out.println("Iniciando carga de datos...");

            vuelo.cargar("./data/escalas_migracion_aves.csv",
            "./data/vuelos_migracion_aves.csv");

            System.out.println("Datos cargados correctamente.");
            System.out.println("Numero de Escalas: "+vuelo.getNumEscalas(vuelo.getGrafoVuelos()));
            System.out.println("Numero de tramos: "+vuelo.getNumTramos(vuelo.getGrafoVuelos()));
            System.out.printf("Distancia media en km: %.2f\n",vuelo.getDistanciaKm());
            
        } catch (IOException e) {
            System.out.println("Error al cargar los datos.");
        }
        shellComandos(vuelo);
    }
  
/**********************************************************************
* Method name: shellComandos
*
* Description of the Method:
* Gestiona la interfaz de comandos del programa, leyendo e
* interpretando las opciones introducidas por el usuario.
* Permite crear el grafo de conectividad, buscar caminos entre
* escalas y finalizar la ejecucion del programa.
*
* Calling arguments: Migracion vuelos
**********************************************************************/
    public static void shellComandos(Migracion vuelos){
        boolean salir=false;
        String opcion;
        do{
            System.out.print("> ");
            opcion=teclado.nextLine();
            List <String> listaOpciones = new LinkedList<String>();
            StringTokenizer st = new StringTokenizer(opcion);
            while (st.hasMoreTokens()) {
                listaOpciones.add(st.nextToken());
            }
            switch (listaOpciones.getFirst()) {
                case "c":
                    opcionC(listaOpciones,vuelos);
                    break;
                case "v":
                    opcionV(listaOpciones,vuelos);
                    break;
                case "s":
                    if(listaOpciones.size()==1){
                        salir=true;
                    }else{
                        try{
                            if(listaOpciones.size()==3){
                            Stack<Vertex<Escala>> camino ;
                                camino = vuelos.caminoParadas(listaOpciones.get(1),listaOpciones.get(2));
                                System.out.println(vuelos.mostrarCamino(camino));
                            }else{
                                System.out.println("Error: Uso s <origen> <destino>");
                            }

                        }catch(NumberFormatException e){
                            System.out.println("debe ser un numero");
                        }catch(grafoConexoException e){
                            System.out.println(e.getMessage());
                        }catch(ParadaOPasoExecption e){
                            System.out.println(e.getMessage());
                        }
                    }
                    
                    break;
                default:
                    System.out.println("opcion invalida ");
                    break;
            }

            
        }while(!salir);
    }
   
/**********************************************************************
* Method name: opcionC
*
* Description of the Method:
* Gestiona la opcion c introducida por el usuario, comprobando
* que la distancia proporcionada sea numerica y positiva.
* Si es valida, crea el grafo de conectividad y muestra el
* numero de escalas y tramos que contiene.
*
* Calling arguments: List<String> listaOpciones, Migracion vuelos
**********************************************************************/
    public static void opcionC(List<String> listaOpciones,Migracion vuelos){
        try {
            double distancia;
            listaOpciones.removeFirst();
            if(!listaOpciones.isEmpty()) {
                if((distancia = Double.parseDouble(listaOpciones.getFirst()))>0) {
                    vuelos.CreargrafoConecto(distancia);
                    System.out.println("Numero de Escalas: "+vuelos.getNumEscalas(vuelos.getGrafoConexo()));
                    System.out.println("Numero de tramos: "+vuelos.getNumTramos(vuelos.getGrafoConexo()));
                }else{
                    System.out.println("Distacia debe de ser positivo");
                }
            }else{
                System.out.println("ERROR: USO c <distancia>");
            }
        }catch (NumberFormatException e){
            System.out.printf("Error %s debe ser un numero\n",listaOpciones.getFirst());
            listaOpciones.removeFirst();
        }
    }
  
/**********************************************************************
* Method name: opcionV
*
* Description of the Method:
* Gestiona la opcion v introducida por el usuario, comprobando
* que los argumentos y la direccion de vuelo sean validos.
* Busca un camino entre las escalas de origen y destino en
* la direccion indicada y muestra el resultado obtenido.
*
* Calling arguments: List<String> listaOpciones, Migracion vuelos
**********************************************************************/
    public static void opcionV(List<String> listaOpciones,Migracion vuelos){
        boolean direccion;
        Stack<Vertex<Escala>> camino;
        if (listaOpciones.size() != 4) {
            System.out.println("Uso: v <origen> <destino> <n|s>");
        } else if (!listaOpciones.get(3).equalsIgnoreCase("n") && !listaOpciones.get(3).equalsIgnoreCase("s")) {
            System.out.println("Error la opciones posibles deben ser n o s");
        } else {
            direccion = listaOpciones.get(3).equalsIgnoreCase("s");
            try {
                camino = vuelos.buscarCamino(listaOpciones.get(1), listaOpciones.get(2), direccion,false);
                System.out.println(vuelos.mostrarCamino(camino));
            } catch (grafoConexoException e) {
                System.out.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
