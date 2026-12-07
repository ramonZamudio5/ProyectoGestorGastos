package zamudio.ramon.gestorgastos.api.service;

import zamudio.ramon.gestorgastos.api.web.dto.request.SyncRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.SyncResponse;

public interface ISyncService {
    SyncResponse empujar(SyncRequest req, String usuarioId);

    SyncResponse traer(Long desde, String usuarioId);
}
