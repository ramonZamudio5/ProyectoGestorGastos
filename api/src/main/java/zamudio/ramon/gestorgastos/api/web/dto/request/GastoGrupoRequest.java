package zamudio.ramon.gestorgastos.api.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import zamudio.ramon.gestorgastos.api.web.dto.DeudaDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;

import java.util.List;

public record GastoGrupoRequest(
        @NotNull @Valid GastoDto gasto,
        @NotNull List<@Valid DeudaDto> deudas
) {}
