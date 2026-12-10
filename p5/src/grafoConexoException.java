/*********************************************************************
*
* Class Name: grafoConexoException
* Author/s name: ABA_BD2_01
* Class description: Excepcion personalizada que salta si intenta acceder al grafo conexo cuando no ha sido creado previamente
*
**********************************************************************
*/

public class grafoConexoException extends RuntimeException {
    public grafoConexoException(String message) {
        super(message);
    }
}
