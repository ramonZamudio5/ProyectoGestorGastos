package zamudio.ramon.gestorgastos.api.web.error;

// error 401
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}
