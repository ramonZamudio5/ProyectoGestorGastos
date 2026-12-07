package zamudio.ramon.gestorgastos.api.web.error;

//error 403
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
