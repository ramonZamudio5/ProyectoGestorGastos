package zamudio.ramon.gestorgastos.api.service;

import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.request.CrearGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.GastoGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.ActualizarGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistrarLiquidacionRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.AgregarMiembroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.UnirseGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.LiquidacionDto;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoDetalleResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.MiembroResponse;

import java.util.List;

public interface IGrupoService {
    GrupoResponse crear(CrearGrupoRequest req, String usuarioId);

    GrupoResponse unirse(UnirseGrupoRequest req, String usuarioId);

    List<GrupoResponse> misGrupos(String usuarioId);

    GrupoDetalleResponse detalle(String grupoId, String usuarioId);

    GastoDto registrarGasto(String grupoId, GastoGrupoRequest req, String usuarioId);

    GrupoResponse actualizar(String grupoId, ActualizarGrupoRequest req, String usuarioId);

    void eliminar(String grupoId, String usuarioId);

    LiquidacionDto registrarLiquidacion(String grupoId, RegistrarLiquidacionRequest req, String usuarioId);

    MiembroResponse agregarInvitado(String grupoId, AgregarMiembroRequest req, String usuarioId);

    void eliminarMiembro(String grupoId, String miembroId, String usuarioId);
}
