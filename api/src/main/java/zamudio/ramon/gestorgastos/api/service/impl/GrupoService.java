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
import zamudio.ramon.gestorgastos.api.web.dto.request.ActualizarGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.RegistrarLiquidacionRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.AgregarMiembroRequest;
import zamudio.ramon.gestorgastos.api.web.dto.request.UnirseGrupoRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoDetalleResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.GrupoResponse;
import zamudio.ramon.gestorgastos.api.web.dto.response.MiembroResponse;
import zamudio.ramon.gestorgastos.api.web.error.AccesoDenegadoException;
import zamudio.ramon.gestorgastos.api.web.error.RecursoNoEncontradoException;

import java.security.SecureRandom;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
                .findByGrupoIdOrderByNombreMostrarAsc(grupoId).stream()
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
        if (dto.grupoId() != null && !grupoId.equals(dto.grupoId())) {
            throw new IllegalArgumentException("El gasto pertenece a otro grupo");
        }
        if (dto.miembroPagadorId() == null || dto.miembroPagadorId().isBlank()) {
            throw new IllegalArgumentException("El gasto debe indicar quién lo pagó");
        }
        miembroActivo(grupoId, dto.miembroPagadorId());

        Gasto gastoExistente = gastoRepository.findById(dto.id()).orElse(null);
        if (gastoExistente != null && !grupoId.equals(gastoExistente.getGrupoId())) {
            throw new AccesoDenegadoException("No puedes modificar un gasto que no pertenece a este grupo");
        }
        Gasto gasto = gastoExistente == null ? new Gasto() : gastoExistente;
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
            if (!dto.id().equals(deudaDto.gastoId())) {
                throw new IllegalArgumentException("La deuda debe pertenecer al gasto enviado");
            }
            MiembroGrupo deudor = miembroActivo(grupoId, deudaDto.miembroDeudorId());
            MiembroGrupo acreedor = miembroActivo(grupoId, deudaDto.miembroAcreedorId());
            if (deudor.getId().equals(acreedor.getId())) {
                throw new IllegalArgumentException("El deudor y el acreedor deben ser distintos");
            }
            if (!acreedor.getId().equals(dto.miembroPagadorId())) {
                throw new IllegalArgumentException("El acreedor de la deuda debe ser quien pagó el gasto");
            }

            DeudaGrupo deudaExistente = deudaGrupoRepository.findById(deudaDto.id()).orElse(null);
            if (deudaExistente != null
                    && (!grupoId.equals(deudaExistente.getGrupoId())
                    || !dto.id().equals(deudaExistente.getGastoId()))) {
                throw new AccesoDenegadoException("No puedes modificar una deuda de otro gasto o grupo");
            }
            DeudaGrupo deuda = deudaExistente == null ? new DeudaGrupo() : deudaExistente;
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

    @Override
    @Transactional
    public GrupoResponse actualizar(String grupoId, ActualizarGrupoRequest req, String usuarioId) {
        Grupo grupo = grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);
        if (!grupo.getUsuarioCreadorId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo quien creó el grupo puede modificar sus datos");
        }

        grupo.setNombre(req.nombre().trim());
        grupo.setDescripcion(vacioANull(req.descripcion()));
        grupo.setTipo(req.tipo());
        grupo.setPresupuestoGrupo(req.presupuestoGrupo());
        grupo.setFotoUrl(vacioANull(req.fotoUrl()));
        return aGrupoResponse(grupoRepository.save(grupo));
    }

    @Override
    @Transactional
    public void eliminar(String grupoId, String usuarioId) {
        Grupo grupo = grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);
        if (!grupo.getUsuarioCreadorId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo quien creó el grupo puede eliminarlo");
        }
        grupo.setEliminado(true);
        grupoRepository.save(grupo);
    }

    @Override
    @Transactional
    public LiquidacionDto registrarLiquidacion(String grupoId,
                                               RegistrarLiquidacionRequest req,
                                               String usuarioId) {
        grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);

        MiembroGrupo deudor = miembroActivo(grupoId, req.miembroDeudorId());
        MiembroGrupo acreedor = miembroActivo(grupoId, req.miembroAcreedorId());
        if (deudor.getId().equals(acreedor.getId())) {
            throw new IllegalArgumentException("El deudor y el acreedor deben ser distintos");
        }

        MiembroGrupo miembroActual = miembroGrupoRepository
                .findByGrupoIdAndUsuarioIdAndEliminadoFalse(grupoId, usuarioId)
                .orElseThrow(() -> new AccesoDenegadoException("No perteneces a este grupo"));
        if (!miembroActual.getId().equals(deudor.getId())) {
            throw new AccesoDenegadoException("Solo puedes registrar liquidaciones de tus propias deudas");
        }

        Liquidacion existente = liquidacionRepository.findById(req.id()).orElse(null);
        if (existente != null) {
            if (esLaMismaLiquidacion(existente, grupoId, req)) {
                return aLiquidacionDto(existente);
            }
            throw new IllegalArgumentException("Ya existe una liquidación diferente con ese id");
        }

        BigDecimal monto = req.monto().setScale(2, RoundingMode.UNNECESSARY);
        List<DeudaGrupo> deudas = deudaGrupoRepository
                .bloquearDeudasPendientes(grupoId, deudor.getId(), acreedor.getId());
        BigDecimal saldoPendiente = deudas.stream()
                .map(DeudaGrupo::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (saldoPendiente.compareTo(monto) < 0) {
            throw new IllegalArgumentException("El abono supera la deuda pendiente");
        }

        BigDecimal restante = monto;
        for (DeudaGrupo deuda : deudas) {
            if (restante.signum() <= 0) break;
            BigDecimal abono = deuda.getMonto().min(restante);
            BigDecimal saldo = deuda.getMonto().subtract(abono);
            deuda.setMonto(saldo);
            deuda.setSaldada(saldo.signum() == 0);
            restante = restante.subtract(abono);
        }
        deudaGrupoRepository.saveAll(deudas);

        Liquidacion liquidacion = new Liquidacion();
        liquidacion.setId(req.id());
        liquidacion.setGrupoId(grupoId);
        liquidacion.setMiembroDeudorId(deudor.getId());
        liquidacion.setMiembroAcreedorId(acreedor.getId());
        liquidacion.setMonto(monto);
        liquidacion.setMetodoPago(req.metodoPago());
        liquidacion.setFecha(req.fecha());
        liquidacion.setComprobanteUrl(vacioANull(req.comprobanteUrl()));
        return aLiquidacionDto(liquidacionRepository.saveAndFlush(liquidacion));
    }

    @Override
    @Transactional
    public MiembroResponse agregarInvitado(String grupoId, AgregarMiembroRequest req, String usuarioId) {
        Grupo grupo = grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);
        exigirCreador(grupo, usuarioId);

        String nombre = req.nombreMostrar().trim();
        MiembroGrupo existente = miembroGrupoRepository.findById(req.id()).orElse(null);
        if (existente != null) {
            if (grupoId.equals(existente.getGrupoId())
                    && existente.getUsuarioId() == null
                    && !existente.isEliminado()
                    && nombre.equals(existente.getNombreMostrar())) {
                return aMiembroResponse(existente);
            }
            throw new IllegalArgumentException("Ya existe un integrante diferente con ese id");
        }

        MiembroGrupo invitado = new MiembroGrupo();
        invitado.setId(req.id());
        invitado.setGrupoId(grupoId);
        invitado.setNombreMostrar(nombre);
        return aMiembroResponse(miembroGrupoRepository.saveAndFlush(invitado));
    }

    @Override
    @Transactional
    public void eliminarMiembro(String grupoId, String miembroId, String usuarioId) {
        Grupo grupo = grupoActivo(grupoId);
        exigirMembresia(grupoId, usuarioId);
        MiembroGrupo objetivo = miembroActivo(grupoId, miembroId);
        if (objetivo.getId().equals(miembroGrupoRepository
                .findByGrupoIdAndUsuarioIdAndEliminadoFalse(grupoId, grupo.getUsuarioCreadorId())
                .map(MiembroGrupo::getId)
                .orElse(null))) {
            throw new IllegalArgumentException("No se puede retirar a quien creó el grupo");
        }

        boolean esPropiaCuenta = usuarioId.equals(objetivo.getUsuarioId());
        if (!esPropiaCuenta && !grupo.getUsuarioCreadorId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo puedes salir del grupo o, si lo creaste, retirar a otro integrante");
        }
        if (deudaGrupoRepository.existeDeudaPendienteDelMiembro(grupoId, miembroId)) {
            throw new IllegalArgumentException("El integrante tiene deudas pendientes en este grupo");
        }

        objetivo.setEliminado(true);
        miembroGrupoRepository.save(objetivo);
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

    private MiembroGrupo miembroActivo(String grupoId, String miembroId) {
        if (miembroId == null || miembroId.isBlank()) {
            throw new IllegalArgumentException("El identificador del integrante es obligatorio");
        }
        return miembroGrupoRepository.findById(miembroId)
                .filter(m -> grupoId.equals(m.getGrupoId()) && !m.isEliminado())
                .orElseThrow(() -> new RecursoNoEncontradoException("El integrante no existe en este grupo"));
    }

    private void exigirCreador(Grupo grupo, String usuarioId) {
        if (!grupo.getUsuarioCreadorId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo quien creó el grupo puede realizar esta acción");
        }
    }

    private MiembroResponse aMiembroResponse(MiembroGrupo miembro) {
        return new MiembroResponse(
                miembro.getId(),
                miembro.getUsuarioId(),
                miembro.getNombreMostrar(),
                miembro.isEliminado());
    }

    private boolean esLaMismaLiquidacion(Liquidacion existente,
                                         String grupoId,
                                         RegistrarLiquidacionRequest req) {
        return grupoId.equals(existente.getGrupoId())
                && req.miembroDeudorId().equals(existente.getMiembroDeudorId())
                && req.miembroAcreedorId().equals(existente.getMiembroAcreedorId())
                && req.monto().compareTo(existente.getMonto()) == 0
                && req.metodoPago() == existente.getMetodoPago()
                && req.fecha().equals(existente.getFecha())
                && java.util.Objects.equals(vacioANull(req.comprobanteUrl()), existente.getComprobanteUrl());
    }

    private LiquidacionDto aLiquidacionDto(Liquidacion liquidacion) {
        return new LiquidacionDto(
                liquidacion.getId(),
                liquidacion.getMiembroDeudorId(),
                liquidacion.getMiembroAcreedorId(),
                liquidacion.getMonto(),
                liquidacion.getMetodoPago(),
                liquidacion.getFecha(),
                liquidacion.getComprobanteUrl(),
                liquidacion.isEliminado(),
                aEpoch(liquidacion.getFechaModificacion()));
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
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
