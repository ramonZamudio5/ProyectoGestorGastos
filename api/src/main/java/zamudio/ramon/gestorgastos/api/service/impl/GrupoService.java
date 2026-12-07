package zamudio.ramon.gestorgastos.api.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zamudio.ramon.gestorgastos.api.model.entity.DeudaGrupo;
import zamudio.ramon.gestorgastos.api.model.entity.Gasto;
import zamudio.ramon.gestorgastos.api.model.entity.Grupo;
import zamudio.ramon.gestorgastos.api.model.entity.Liquidacion;
import zamudio.ramon.gestorgastos.api.model.entity.MiembroGrupo;
import zamudio.ramon.gestorgastos.api.model.entity.Usuario;
import zamudio.ramon.gestorgastos.api.repository.DeudaGrupoRepository;
import zamudio.ramon.gestorgastos.api.repository.GastoRepository;
import zamudio.ramon.gestorgastos.api.repository.GrupoRepository;
import zamudio.ramon.gestorgastos.api.repository.LiquidacionRepository;
import zamudio.ramon.gestorgastos.api.repository.MiembroGrupoRepository;
import zamudio.ramon.gestorgastos.api.repository.UsuarioRepository;
import zamudio.ramon.gestorgastos.api.service.IGrupoService;
import zamudio.ramon.gestorgastos.api.web.dto.DeudaDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.LiquidacionDto;
import zamudio.ramon.gestorgastos.api.web.dto.request.CrearGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.GastoGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.UnirseGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoDetalleResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.MiembroResponse;
import zamudio.ramon.gestorgastos.api.web.error.AccesoDenegadoException;
import zamudio.ramon.gestorgastos.api.web.error.RecursoNoEncontradoException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class GrupoService implements IGrupoService {

    private static final String ALFABETO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD_CODIGO = 6;
    private static final int INTENTOS_CODIGO = 20;

    private final GrupoRepository grupoRepository;
    private final MiembroGrupoRepository miembroGrupoRepository;
    private final GastoRepository gastoRepository;
    private final DeudaGrupoRepository deudaGrupoRepository;
    private final LiquidacionRepository liquidacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final SecureRandom random = new SecureRandom();

    public GrupoService(GrupoRepository grupoRepository,
                        MiembroGrupoRepository miembroGrupoRepository,
                        GastoRepository gastoRepository,
                        DeudaGrupoRepository deudaGrupoRepository,
                        LiquidacionRepository liquidacionRepository,
                        UsuarioRepository usuarioRepository) {
        this.grupoRepository = grupoRepository;
        this.miembroGrupoRepository = miembroGrupoRepository;
        this.gastoRepository = gastoRepository;
        this.deudaGrupoRepository = deudaGrupoRepository;
        this.liquidacionRepository = liquidacionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public GrupoResponse crear(CrearGrupoRequest req, String usuarioId) {
        if (grupoRepository.existsById(req.id())) {
            throw new IllegalArgumentException("Ya existe un grupo con ese id");
        }

        Grupo grupo = new Grupo();
        grupo.setId(req.id());
        grupo.setUsuarioCreadorId(usuarioId);
        grupo.setNombre(req.nombre().trim());
        grupo.setDescripcion(req.descripcion());
        grupo.setTipo(req.tipo());
        grupo.setPresupuestoGrupo(req.presupuestoGrupo());
        grupo.setFotoUrl(req.fotoUrl());
        grupo.setCodigoInvitacion(generarCodigoUnico());
        grupoRepository.save(grupo);

        guardarMiembro(grupo.getId(), usuarioId, nombreDe(usuarioId));

        return aGrupoResponse(grupo);
    }

    @Override
    @Transactional
    public GrupoResponse unirse(UnirseGrupoRequest req, String usuarioId) {
        Grupo grupo = grupoRepository
                .findByCodigoInvitacionIgnoreCaseAndEliminadoFalse(req.codigo().trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un grupo con ese código"));

        if (!miembroGrupoRepository.existsByGrupoIdAndUsuarioIdAndEliminadoFalse(grupo.getId(), usuarioId)) {
            guardarMiembro(grupo.getId(), usuarioId, nombreDe(usuarioId));
        }

        return aGrupoResponse(grupo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> misGrupos(String usuarioId) {
        return grupoRepository.findGruposDeUsuario(usuarioId).stream()
                .map(this::aGrupoResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoDetalleResponse detalle(String grupoId, String usuarioId) {
        Grupo grupo = grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);

        List<MiembroResponse> miembros = miembroGrupoRepository
                .findByGrupoIdAndEliminadoFalseOrderByNombreMostrarAsc(grupoId).stream()
                .map(m -> new MiembroResponse(m.getId(), m.getUsuarioId(), m.getNombreMostrar(), m.isEliminado()))
                .toList();

        List<GastoDto> gastos = gastoRepository.findByGrupoIdAndEliminadoFalse(grupoId).stream()
                .map(GrupoService::aGastoDto)
                .toList();

        List<DeudaDto> deudas = deudaGrupoRepository.findByGrupoIdAndEliminadoFalse(grupoId).stream()
                .map(d -> new DeudaDto(
                        d.getId(),
                        d.getGastoId(),
                        d.getMiembroDeudorId(),
                        d.getMiembroAcreedorId(),
                        d.getMonto(),
                        d.isSaldada(),
                        d.isEliminado(),
                        aEpoch(d.getActualizadoEn())))
                .toList();

        List<LiquidacionDto> liquidaciones = liquidacionRepository.findByGrupoIdAndEliminadoFalse(grupoId).stream()
                .map(l -> new LiquidacionDto(
                        l.getId(),
                        l.getMiembroDeudorId(),
                        l.getMiembroAcreedorId(),
                        l.getMonto(),
                        l.getMetodoPago(),
                        l.getFecha(),
                        l.getComprobanteUrl(),
                        l.isEliminado(),
                        aEpoch(l.getFechaModificacion())))
                .toList();

        return new GrupoDetalleResponse(aGrupoResponse(grupo), miembros, gastos, deudas, liquidaciones);
    }

    @Override
    @Transactional
    public GastoDto registrarGasto(String grupoId, GastoGrupoRequest req, String usuarioId) {
        grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);

        GastoDto dto = req.gasto();
        Gasto gasto = gastoRepository.findById(dto.id()).orElseGet(Gasto::new);
        gasto.setId(dto.id());
        gasto.setUsuarioId(usuarioId);
        gasto.setGrupoId(grupoId);
        gasto.setNombre(dto.nombre());
        gasto.setCategoriaPresupuesto(dto.categoriaPresupuesto());
        gasto.setCantidad(dto.cantidad());
        gasto.setFecha(dto.fecha());
        gasto.setTipoPago(dto.tipoPago());
        gasto.setTarjetaPagoId(dto.tarjetaPagoId());
        gasto.setEsIngreso(dto.esIngreso());
        gasto.setMiembroPagadorId(dto.miembroPagadorId());
        gasto.setLugarNombre(dto.lugarNombre());
        gasto.setLatitud(dto.latitud());
        gasto.setLongitud(dto.longitud());
        gasto.setComprobanteUrl(dto.comprobanteUrl());
        gasto.setEliminado(dto.eliminado());
        gastoRepository.save(gasto);

        for (DeudaDto deudaDto : req.deudas()) {
            DeudaGrupo deuda = deudaGrupoRepository.findById(deudaDto.id()).orElseGet(DeudaGrupo::new);
            deuda.setId(deudaDto.id());
            deuda.setGastoId(gasto.getId());
            deuda.setGrupoId(grupoId);
            deuda.setMiembroDeudorId(deudaDto.miembroDeudorId());
            deuda.setMiembroAcreedorId(deudaDto.miembroAcreedorId());
            deuda.setMonto(deudaDto.monto());
            deuda.setSaldada(deudaDto.saldada());
            deuda.setEliminado(deudaDto.eliminado());
            deudaGrupoRepository.save(deuda);
        }

        return aGastoDto(gasto);
    }

    private Grupo grupoActivo(String grupoId) {
        return grupoRepository.findById(grupoId)
                .filter(g -> !g.isEliminado())
                .orElseThrow(() -> new RecursoNoEncontradoException("El grupo no existe"));
    }

    private void exigirMembresia(String grupoId, String usuarioId) {
        if (!miembroGrupoRepository.existsByGrupoIdAndUsuarioIdAndEliminadoFalse(grupoId, usuarioId)) {
            throw new AccesoDenegadoException("No perteneces a este grupo");
        }
    }

    private void guardarMiembro(String grupoId, String usuarioId, String nombreMostrar) {
        MiembroGrupo miembro = new MiembroGrupo();
        miembro.setId(UUID.randomUUID().toString());
        miembro.setGrupoId(grupoId);
        miembro.setUsuarioId(usuarioId);
        miembro.setNombreMostrar(nombreMostrar);
        miembroGrupoRepository.save(miembro);
    }

    private String nombreDe(String usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .map(this::nombreCompleto)
                .orElse("Usuario");
    }

    private String nombreCompleto(Usuario u) {
        return Stream.of(u.getNombre(), u.getApellidoPaterno(), u.getApellidoMaterno())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }

    private String generarCodigoUnico() {
        for (int intento = 0; intento < INTENTOS_CODIGO; intento++) {
            String codigo = generarCodigo();
            if (!grupoRepository.existsByCodigoInvitacionIgnoreCase(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("No se pudo generar un código de invitación libre");
    }

    private String generarCodigo() {
        StringBuilder sb = new StringBuilder(LONGITUD_CODIGO);
        for (int i = 0; i < LONGITUD_CODIGO; i++) {
            sb.append(ALFABETO_CODIGO.charAt(random.nextInt(ALFABETO_CODIGO.length())));
        }
        return sb.toString();
    }

    private GrupoResponse aGrupoResponse(Grupo g) {
        return new GrupoResponse(
                g.getId(),
                g.getUsuarioCreadorId(),
                g.getNombre(),
                g.getDescripcion(),
                g.getTipo(),
                g.getCodigoInvitacion(),
                g.getPresupuestoGrupo(),
                g.getFotoUrl(),
                g.isEliminado(),
                aEpoch(g.getFechaModificacion()));
    }

    static GastoDto aGastoDto(Gasto g) {
        return new GastoDto(
                g.getId(),
                g.getNombre(),
                g.getCategoriaPresupuesto(),
                g.getCantidad(),
                g.getFecha(),
                g.getTipoPago(),
                g.getTarjetaPagoId(),
                g.isEsIngreso(),
                g.getGrupoId(),
                g.getMiembroPagadorId(),
                g.getLugarNombre(),
                g.getLatitud(),
                g.getLongitud(),
                g.getComprobanteUrl(),
                g.isEliminado(),
                aEpoch(g.getFechaModificacion()));
    }

    static Long aEpoch(Instant instante) {
        return instante == null ? null : instante.toEpochMilli();
    }
}
