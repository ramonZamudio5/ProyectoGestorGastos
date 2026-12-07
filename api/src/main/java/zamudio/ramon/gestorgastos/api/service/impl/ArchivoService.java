package zamudio.ramon.gestorgastos.api.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import zamudio.ramon.gestorgastos.api.service.IArchivoService;
import zamudio.ramon.gestorgastos.api.web.dto.response.ArchivoResponse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class ArchivoService implements IArchivoService {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024;

    @Value("${app.almacenamiento.directorio:./uploads}")
    private String directorio;

    @Override
    public ArchivoResponse guardarComprobante(String usuarioId, String gastoId, MultipartFile archivo) {
        validarArchivo(archivo);
        byte[] contenido = leerContenido(archivo, "comprobante");
        String versionId = hash(contenido);
        Path destino = rutaComprobante(usuarioId, gastoId, versionId);
        guardarEnDisco(destino, contenido, "comprobante");

        return new ArchivoResponse("/api/archivos/comprobantes/" + UUID.fromString(gastoId) + "/" + versionId);
    }

    @Override
    public ArchivoResponse guardarFotoPerfil(String usuarioId, MultipartFile archivo) {
        validarArchivo(archivo);
        byte[] contenido = leerContenido(archivo, "foto de perfil");
        String versionId = hash(contenido);
        Path destino = rutaFotoPerfil(usuarioId, versionId);
        guardarEnDisco(destino, contenido, "foto de perfil");
        return new ArchivoResponse("/api/archivos/perfil/" + versionId);
    }

    @Override
    public Resource obtenerFotoPerfil(String usuarioId, String versionId) {
        Path archivo = rutaFotoPerfil(usuarioId, versionId);
        if (!Files.isRegularFile(archivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la foto de perfil");
        }
        return new FileSystemResource(archivo);
    }

    @Override
    public void eliminarFotoPerfil(String usuarioId, String url) {
        if (url == null || url.isBlank()) return;
        String prefijo = "/api/archivos/perfil/";
        if (!url.startsWith(prefijo)) return;
        String versionId = url.substring(prefijo.length());
        try {
            Files.deleteIfExists(rutaFotoPerfil(usuarioId, versionId));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo eliminar la foto de perfil", e);
        }
    }

    private byte[] leerContenido(MultipartFile archivo, String tipo) {
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer la " + tipo, e);
        }
    }

    private void guardarEnDisco(Path destino, byte[] contenido, String tipo) {
        try {
            Files.createDirectories(destino.getParent());
            if (!Files.exists(destino)) {
                Path temporal = Files.createTempFile(destino.getParent(), "archivo-", ".tmp");
                try {
                    Files.write(temporal, contenido);
                    try {
                        Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE);
                    } catch (AtomicMoveNotSupportedException e) {
                        Files.move(temporal, destino);
                    }
                } catch (java.nio.file.FileAlreadyExistsException ignored) {
                    // Otra petición con el mismo contenido ya guardó el mismo comprobante.
                } finally {
                    Files.deleteIfExists(temporal);
                }
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la " + tipo, e);
        }
    }

    @Override
    public Resource obtenerComprobante(String usuarioId, String gastoId, String versionId) {
        Path archivo = rutaComprobante(usuarioId, gastoId, versionId);
        if (!Files.isRegularFile(archivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el comprobante");
        }
        return new FileSystemResource(archivo);
    }

    @Override
    public void eliminarComprobante(String usuarioId, String gastoId, String url) {
        if (url == null || url.isBlank()) return;
        try {
            String prefijo = "/api/archivos/comprobantes/" + UUID.fromString(gastoId) + "/";
            if (!url.startsWith(prefijo)) return;
            String versionId = url.substring(prefijo.length());
            Files.deleteIfExists(rutaComprobante(usuarioId, gastoId, versionId));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo eliminar el comprobante", e);
        }
    }

    private Path rutaComprobante(String usuarioId, String gastoId, String versionId) {
        try {
            String usuarioSeguro = UUID.fromString(usuarioId).toString();
            String gastoSeguro = UUID.fromString(gastoId).toString();
            if (versionId == null || !versionId.matches("[a-f0-9]{64}")) {
                throw new IllegalArgumentException("Identificador de versión inválido");
            }
            Path raiz = Path.of(directorio).toAbsolutePath().normalize();
            Path carpetaGasto = raiz.resolve("comprobantes").resolve(usuarioSeguro).resolve(gastoSeguro).normalize();
            Path archivo = carpetaGasto.resolve(versionId + ".jpg").normalize();
            if (!archivo.startsWith(carpetaGasto)) {
                throw new IllegalArgumentException("Ruta de comprobante inválida");
            }
            return archivo;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de archivo inválido", e);
        }
    }

    private Path rutaFotoPerfil(String usuarioId, String versionId) {
        try {
            String usuarioSeguro = UUID.fromString(usuarioId).toString();
            if (versionId == null || !versionId.matches("[a-f0-9]{64}")) {
                throw new IllegalArgumentException("Identificador de versi�n inv�lido");
            }
            Path raiz = Path.of(directorio).toAbsolutePath().normalize();
            Path carpetaUsuario = raiz.resolve("perfiles").resolve(usuarioSeguro).normalize();
            Path archivo = carpetaUsuario.resolve(versionId + ".jpg").normalize();
            if (!archivo.startsWith(carpetaUsuario)) {
                throw new IllegalArgumentException("Ruta de foto inv�lida");
            }
            return archivo;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de foto inv�lido", e);
        }
    }

    private void validarArchivo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "El comprobante supera los 5 MB");
        }
        if (!"image/jpeg".equalsIgnoreCase(archivo.getContentType())) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El comprobante debe ser una imagen JPEG");
        }
        try (InputStream entrada = archivo.getInputStream()) {
            byte[] firma = entrada.readNBytes(3);
            if (!Arrays.equals(firma, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF})) {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El archivo no contiene una imagen JPEG válida");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el comprobante", e);
        }
    }

    private String hash(byte[] contenido) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenido));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
