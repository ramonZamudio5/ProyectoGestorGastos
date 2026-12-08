package zamudio.ramon.gestorgastos.api.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import zamudio.ramon.gestorgastos.api.web.dto.response.ArchivoResponse;

public interface IArchivoService {
    ArchivoResponse guardarComprobante(String usuarioId, String gastoId, MultipartFile archivo);

    Resource obtenerComprobante(String usuarioId, String gastoId, String versionId);

    void eliminarComprobante(String usuarioId, String gastoId, String url);

    ArchivoResponse guardarFotoPerfil(String usuarioId, MultipartFile archivo);

    Resource obtenerFotoPerfil(String usuarioId, String versionId);

    void eliminarFotoPerfil(String usuarioId, String url);
}
