package zamudio.ramon.gestorgastos.api.web.error;

//error 409
public class CorreoYaRegistradoException extends RuntimeException {
    public CorreoYaRegistradoException() {
        super("Ese correo ya está registrado");
    }
}
