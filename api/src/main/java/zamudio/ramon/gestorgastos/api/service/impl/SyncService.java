package zamudio.ramon.gestorgastos.api.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zamudio.ramon.gestorgastos.api.model.entity.ConfiguracionPresupuesto;
import zamudio.ramon.gestorgastos.api.model.entity.Gasto;
import zamudio.ramon.gestorgastos.api.model.entity.LimitePresupuesto;
import zamudio.ramon.gestorgastos.api.model.entity.TarjetaPago;
import zamudio.ramon.gestorgastos.api.repository.ConfiguracionPresupuestoRepository;
import zamudio.ramon.gestorgastos.api.repository.GastoRepository;
import zamudio.ramon.gestorgastos.api.repository.LimitePresupuestoRepository;
import zamudio.ramon.gestorgastos.api.repository.TarjetaPagoRepository;
import zamudio.ramon.gestorgastos.api.service.ISyncService;
import zamudio.ramon.gestorgastos.api.web.dto.ConfiguracionDto;
import zamudio.ramon.gestorgastos.api.web.dto.GastoDto;
import zamudio.ramon.gestorgastos.api.web.dto.LimiteDto;
import zamudio.ramon.gestorgastos.api.web.dto.TarjetaDto;
import zamudio.ramon.gestorgastos.api.web.dto.request.SyncRequest;
import zamudio.ramon.gestorgastos.api.web.dto.response.SyncResponse;

import java.time.Instant;
import java.util.List;

@Service
public class SyncService implements ISyncService {

    private final GastoRepository gastoRepository;
    private final TarjetaPagoRepository tarjetaPagoRepository;
    private final LimitePresupuestoRepository limitePresupuestoRepository;
    private final ConfiguracionPresupuestoRepository configuracionPresupuestoRepository;

    public SyncService(GastoRepository gastoRepository,
                       TarjetaPagoRepository tarjetaPagoRepository,
                       LimitePresupuestoRepository limitePresupuestoRepository,
                       ConfiguracionPresupuestoRepository configuracionPresupuestoRepository) {
        this.gastoRepository = gastoRepository;
        this.tarjetaPagoRepository = tarjetaPagoRepository;
        this.limitePresupuestoRepository = limitePresupuestoRepository;
        this.configuracionPresupuestoRepository = configuracionPresupuestoRepository;
    }

    @Override
    @Transactional
    public SyncResponse empujar(SyncRequest req, String usuarioId) {
        if (req.gastos() != null) {
            req.gastos().forEach(dto -> guardarGasto(dto, usuarioId));
        }
        if (req.tarjetas() != null) {
            req.tarjetas().forEach(dto -> guardarTarjeta(dto, usuarioId));
        }
        if (req.limites() != null) {
            req.limites().forEach(dto -> guardarLimite(dto, usuarioId));
        }
        if (req.configuracion() != null) {
            guardarConfiguracion(req.configuracion(), usuarioId);
        }
        return traer(null, usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public SyncResponse traer(Long desde, String usuarioId) {
        Instant corte = desde == null ? null : Instant.ofEpochMilli(desde);

        List<GastoDto> gastos = (corte == null
                ? gastoRepository.findByUsuarioIdAndGrupoIdIsNull(usuarioId)
                : gastoRepository.findByUsuarioIdAndGrupoIdIsNullAndFechaModificacionAfter(usuarioId, corte))
                .stream()
                .map(GrupoService::aGastoDto)
                .toList();

        List<TarjetaDto> tarjetas = (corte == null
                ? tarjetaPagoRepository.findByUsuarioId(usuarioId)
                : tarjetaPagoRepository.findByUsuarioIdAndFechaModificacionAfter(usuarioId, corte))
                .stream()
                .map(t -> new TarjetaDto(
                        t.getId(),
                        t.getBanco(),
                        t.getAlias(),
                        t.getTitular(),
                        t.getUltimosCuatroDigitos(),
                        t.isEliminado(),
                        GrupoService.aEpoch(t.getFechaModificacion())))
                .toList();

        List<LimiteDto> limites = (corte == null
                ? limitePresupuestoRepository.findByUsuarioId(usuarioId)
                : limitePresupuestoRepository.findByUsuarioIdAndFechaModificacionAfter(usuarioId, corte))
                .stream()
                .map(l -> new LimiteDto(
                        l.getId(),
                        l.getCategoria(),
                        l.getLimite(),
                        l.isEliminado(),
                        GrupoService.aEpoch(l.getFechaModificacion())))
                .toList();

        ConfiguracionDto configuracion = configuracionPresupuestoRepository.findById(usuarioId)
                .filter(c -> corte == null
                        || c.getFechaModificacion() == null
                        || c.getFechaModificacion().isAfter(corte))
                .map(c -> new ConfiguracionDto(
                        c.getIngresoMensual(),
                        c.getGastosFijos(),
                        c.isAlertaActiva(),
                        c.getPorcentajeAlerta(),
                        c.isModoCantidadFija(),
                        GrupoService.aEpoch(c.getFechaModificacion())))
                .orElse(null);

        return new SyncResponse(gastos, tarjetas, limites, configuracion, System.currentTimeMillis());
    }

    private void guardarGasto(GastoDto dto, String usuarioId) {
        if (dto.grupoId() != null || dto.miembroPagadorId() != null) {
            throw new IllegalArgumentException("Los gastos de grupo deben sincronizarse mediante la API de grupos");
        }
        Gasto gasto = gastoRepository.findById(dto.id()).orElseGet(Gasto::new);
        if (gasto.getUsuarioId() != null && !gasto.getUsuarioId().equals(usuarioId)) {
            return;
        }
        if (esMasViejo(dto.actualizadoEn(), gasto.getFechaModificacion())) {
            return;
        }
        gasto.setId(dto.id());
        gasto.setUsuarioId(usuarioId);
        gasto.setNombre(dto.nombre());
        gasto.setCategoriaPresupuesto(dto.categoriaPresupuesto());
        gasto.setCantidad(dto.cantidad());
        gasto.setFecha(dto.fecha());
        gasto.setTipoPago(dto.tipoPago());
        gasto.setTarjetaPagoId(dto.tarjetaPagoId());
        gasto.setEsIngreso(dto.esIngreso());
        gasto.setGrupoId(null);
        gasto.setMiembroPagadorId(null);
        gasto.setLugarNombre(dto.lugarNombre());
        gasto.setLatitud(dto.latitud());
        gasto.setLongitud(dto.longitud());
        gasto.setComprobanteUrl(dto.comprobanteUrl());
        gasto.setEliminado(dto.eliminado());
        gastoRepository.save(gasto);
    }

    private void guardarTarjeta(TarjetaDto dto, String usuarioId) {
        TarjetaPago tarjeta = tarjetaPagoRepository.findById(dto.id()).orElseGet(TarjetaPago::new);
        if (tarjeta.getUsuarioId() != null && !tarjeta.getUsuarioId().equals(usuarioId)) {
            return;
        }
        if (esMasViejo(dto.actualizadoEn(), tarjeta.getFechaModificacion())) {
            return;
        }
        tarjeta.setId(dto.id());
        tarjeta.setUsuarioId(usuarioId);
        tarjeta.setBanco(dto.banco());
        tarjeta.setAlias(dto.alias());
        tarjeta.setTitular(dto.titular());
        tarjeta.setUltimosCuatroDigitos(dto.ultimosCuatroDigitos());
        tarjeta.setEliminado(dto.eliminado());
        tarjetaPagoRepository.save(tarjeta);
    }

    private void guardarLimite(LimiteDto dto, String usuarioId) {
        LimitePresupuesto limite = limitePresupuestoRepository.findById(dto.id()).orElseGet(LimitePresupuesto::new);
        if (limite.getUsuarioId() != null && !limite.getUsuarioId().equals(usuarioId)) {
            return;
        }
        if (esMasViejo(dto.actualizadoEn(), limite.getFechaModificacion())) {
            return;
        }
        limite.setId(dto.id());
        limite.setUsuarioId(usuarioId);
        limite.setCategoria(dto.categoria());
        limite.setLimite(dto.limite());
        limite.setEliminado(dto.eliminado());
        limitePresupuestoRepository.save(limite);
    }

    private void guardarConfiguracion(ConfiguracionDto dto, String usuarioId) {
        ConfiguracionPresupuesto configuracion = configuracionPresupuestoRepository.findById(usuarioId)
                .orElseGet(ConfiguracionPresupuesto::new);
        if (esMasViejo(dto.actualizadoEn(), configuracion.getFechaModificacion())) {
            return;
        }
        configuracion.setUsuarioId(usuarioId);
        configuracion.setIngresoMensual(dto.ingresoMensual());
        configuracion.setGastosFijos(dto.gastosFijos());
        configuracion.setAlertaActiva(dto.alertaActiva());
        configuracion.setPorcentajeAlerta(dto.porcentajeAlerta());
        configuracion.setModoCantidadFija(dto.modoCantidadFija());
        configuracionPresupuestoRepository.save(configuracion);
    }

    private boolean esMasViejo(Long entranteEpoch, Instant guardado) {
        if (entranteEpoch == null || guardado == null) {
            return false;
        }
        return Instant.ofEpochMilli(entranteEpoch).isBefore(guardado);
    }
}
