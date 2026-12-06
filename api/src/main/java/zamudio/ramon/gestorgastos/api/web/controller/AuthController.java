package zamudio.ramon.gestorgastos.api.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import zamudio.ramon.gestorgastos.api.service.IAuthService;
import zamudio.ramon.gestorgastos.api.web.dto.request.LoginRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.AuthResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final IAuthService authService;

    public AuthController(IAuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req){
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req){
        return authService.login(req);
    }
}
