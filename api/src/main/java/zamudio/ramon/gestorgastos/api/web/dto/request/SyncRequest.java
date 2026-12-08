package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.Valid;
import zamudio.ramon.gestorgastos.api.web.dto.ConfiguracionDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.LimiteDto;
import zamudio.ramon.gestorgastos.api.web.dto.TarjetaDto;

import java.util.List;

//este metodo sirve para sincronizar lo que tiene la app plebes
public record SyncRequest(
        List<@Valid GastoDto> gastos,
        List<@Valid TarjetaDto> tarjetas,
        List<@Valid LimiteDto> limites,
        @Valid ConfiguracionDto configuracion
) {}
