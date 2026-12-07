package com.sena.adso.peluqueria.adso.servicios;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;

@Service
public class ServiciosServices {

    private record ServicioOficial(
            String nombre,
            String categoria,
            String descripcion,
            Double precio,
            Double precioPromocion,
            Integer duracionMinutos,
            List<String> alias) {
    }

    private static final List<ServicioOficial> CATALOGO_OFICIAL = List.of(
            new ServicioOficial(
                    "Corte Clásico + Barba",
                    "Combos",
                    "Corte personalizado con tijera o máquina, perfilado de barba con navaja, toalla caliente relajante y peinado con cera mate.",
                    35000.0, 29750.0, 60,
                    List.of("corte clasico + barba")
            ),
            new ServicioOficial(
                    "Fade / Degradado",
                    "Cabello",
                    "Transición milimétrica (Low, Mid o High Fade), desvanecido perfecto a navaja o shaver, lavado capilar y producto de fijación.",
                    22000.0, 22000.0, 45,
                    List.of("fade / degradado moderno", "fade")
            ),
            new ServicioOficial(
                    "Rapado Uniforme",
                    "Cabello",
                    "Ejecutado con máquina para un acabado limpio y parejo. Incluye cerquillo en cuello y patillas, lavado y loción refrescante.",
                    18000.0, 18000.0, 20,
                    List.of()
            ),
            new ServicioOficial(
                    "Corte Niño (1 a 12 años)",
                    "Cabello",
                    "Atención con paciencia y técnicas adaptadas para los más pequeños, corte de moda y peinado con gel suave infantil.",
                    20000.0, 20000.0, 35,
                    List.of("corte nino")
            ),
            new ServicioOficial(
                    "Perfilado de Barba Spa",
                    "Barba",
                    "Recorte de volumen, alineado a navaja, doble toalla caliente con aceites esenciales hidratantes y bálsamo para barba.",
                    18000.0, 18000.0, 30,
                    List.of("perfilado barba spa")
            ),
            new ServicioOficial(
                    "Diseño de Cejas",
                    "Cejas",
                    "Limpieza y perfilado natural con navaja y tijera, manteniendo la armonía masculina sin perder la forma natural.",
                    12000.0, 12000.0, 15,
                    List.of()
            ),
            new ServicioOficial(
                    "Facial Vapor de Ozono",
                    "Faciales",
                    "Apertura de poros con vapor ozonizado, exfoliación profunda de puntos negros, mascarilla de carbón activado e hidratación.",
                    35000.0, 35000.0, 35,
                    List.of()
            ),
            new ServicioOficial(
                    "Alisado Capilar Keratina",
                    "Tratamientos",
                    "Tratamiento técnico anti-frizz para controlar cabellos rebeldes y ondulados, otorgando brillo natural y suavidad prolongada.",
                    57000.0, 57000.0, 60,
                    List.of()
            ),
            new ServicioOficial(
                    "Camuflaje de Canas",
                    "Tratamientos",
                    "Tonalización sutil sin efecto tinturado artificial. Disimula las canas en barba o cabello en solo 10 minutos de aplicación.",
                    45000.0, 45000.0, 30,
                    List.of("tinte / camuflaje de canas", "camuflaje canas")
            )
    );

    private final ServiciosRepository repository;

    public ServiciosServices(ServiciosRepository repository) {
        this.repository = repository;
    }

    public List<ServiciosEntity> getALL() {
        return repository.findAll();
    }

    public Optional<ServiciosEntity> getById(Integer id) {
        return repository.findById(id);
    }

    public List<ServiciosEntity> getActive() {
        return repository.findByEstadoTrueOrderByIdAsc();
    }

    public ServiciosEntity save(ServiciosEntity entity) {
        return repository.save(entity);
    }

    public ServiciosEntity update(ServiciosEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return repository.save(entity);
        }
        return null;
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }

    /**
     * Sincroniza de manera idempotente el catálogo oficial de servicios en MySQL.
     * Actualiza coincidencias existentes conservando su ID y desactiva (sin borrar) registros obsoletos.
     */
    @Transactional
    public void sincronizarCatalogoOficial() {
        List<ServiciosEntity> existentes = repository.findAll();

        Map<String, ServiciosEntity> porNombreNormalizado = new HashMap<>();
        for (ServiciosEntity s : existentes) {
            String clave = normalizarNombre(s.getNombre());
            if (!clave.isEmpty()) {
                // Conservar el primer registro (idealmente el menor ID) si hubiera duplicados históricos
                porNombreNormalizado.putIfAbsent(clave, s);
            }
        }

        Set<Integer> idsOficiales = new HashSet<>();

        for (ServicioOficial oficial : CATALOGO_OFICIAL) {
            ServiciosEntity destino = buscarCoincidencia(oficial, porNombreNormalizado, idsOficiales);
            if (destino == null) {
                destino = new ServiciosEntity();
            }

            destino.setNombre(oficial.nombre());
            destino.setCategoria(oficial.categoria());
            destino.setDescripcion(oficial.descripcion());
            destino.setPrecio(oficial.precio());
            destino.setPrecioPromocion(oficial.precioPromocion());
            destino.setDuracionMinutos(oficial.duracionMinutos());
            destino.setEstado(true);

            ServiciosEntity guardado = repository.save(destino);
            if (guardado.getId() != null) {
                idsOficiales.add(guardado.getId());
            }
        }

        // Desactivar servicios antiguos de prueba o duplicados sin borrarlos físicamente para preservar citas
        for (ServiciosEntity s : existentes) {
            if (s.getId() != null && !idsOficiales.contains(s.getId()) && Boolean.TRUE.equals(s.getEstado())) {
                s.setEstado(false);
                repository.save(s);
            }
        }
    }

    private ServiciosEntity buscarCoincidencia(
            ServicioOficial oficial,
            Map<String, ServiciosEntity> porNombreNormalizado,
            Set<Integer> idsYaAsignados) {

        String clavePrincipal = normalizarNombre(oficial.nombre());
        ServiciosEntity match = porNombreNormalizado.get(clavePrincipal);
        if (match != null && !idsYaAsignados.contains(match.getId())) {
            return match;
        }

        for (String alias : oficial.alias()) {
            ServiciosEntity alt = porNombreNormalizado.get(normalizarNombre(alias));
            if (alt != null && !idsYaAsignados.contains(alt.getId())) {
                return alt;
            }
        }
        return null;
    }

    public static String normalizarNombre(String valor) {
        if (valor == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }
}
