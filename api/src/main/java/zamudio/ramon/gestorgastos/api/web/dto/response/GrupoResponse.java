package zamudio.ramon.gestorgastos.api.web.dto.response;

import zamudio.ramon.gestorgastos.api.model.enums.TipoGrupo;

import java.math.BigDecimal;

public record GrupoResponse(
        String id,
        String usuarioCreadorId,
        String nombre,
        String descripcion,
        TipoGrupo tipo,
        String codigoInvitacion,
        BigDecimal presupuestoGrupo,
        String fotoUrl,
        boolean eliminado,
        Long actualizadoEn
) {}
