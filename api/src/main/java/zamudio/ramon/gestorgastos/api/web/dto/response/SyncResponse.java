package zamudio.ramon.gestorgastos.api.web.dto.response;

import zamudio.ramon.gestorgastos.api.web.dto.ConfiguracionDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.LimiteDto;
import zamudio.ramon.gestorgastos.api.web.dto.TarjetaDto;

import java.util.List;

// Lo que cambio en el servidor desde la ultima sincronizacion
public record SyncResponse(
        List<GastoDto> gastos,
        List<TarjetaDto> tarjetas,
        List<LimiteDto> limites,
        ConfiguracionDto configuracion,
        long servidorEn
) {}
