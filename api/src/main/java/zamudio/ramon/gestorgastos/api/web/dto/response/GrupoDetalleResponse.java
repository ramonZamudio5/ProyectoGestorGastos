package zamudio.ramon.gestorgastos.api.web.dto.response;

import zamudio.ramon.gestorgastos.api.web.dto.DeudaDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.LiquidacionDto;

import java.util.List;


public record GrupoDetalleResponse(
        GrupoResponse grupo,
        List<MiembroResponse> miembros,
        List<GastoDto> gastos,
        List<DeudaDto> deudas,
        List<LiquidacionDto> liquidaciones
) {}
