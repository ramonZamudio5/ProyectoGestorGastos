package zamudio.ramon.gestorgastos.api.service;

import zamudio.ramon.gestorgastos.api.web.dto.request.LoginRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.AuthResponse;

public interface IAuthService {
    AuthResponse registrar(RegistroRequest req);
    AuthResponse login(LoginRequest req);
}
