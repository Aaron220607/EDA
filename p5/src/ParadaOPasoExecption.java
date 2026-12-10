/*********************************************************************
*
* Class Name: ParadaOPasoException
* Author/s name: ABA_BD2_01
* Class description: Excepcion personalizada que evita que se compare un tipo de rol que no corresponde con el del enunciado
*
**********************************************************************
*/

public class ParadaOPasoExecption extends RuntimeException {
    public ParadaOPasoExecption(String message) {
        super(message);
    }
}
