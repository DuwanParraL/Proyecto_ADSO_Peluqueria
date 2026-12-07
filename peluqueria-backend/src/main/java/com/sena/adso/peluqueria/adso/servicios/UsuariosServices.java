package com.sena.adso.peluqueria.adso.servicios;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class UsuariosServices {

    private final UsuariosRepository repositorio;
    private final PasswordService passwordService;
    private final EmpleadosRepository empleadosRepository;
    private final PermisosService permisosService;
    private final EmpleadosServices empleadosServices;

    public UsuariosServices(
            UsuariosRepository repositorio,
            PasswordService passwordService,
            EmpleadosRepository empleadosRepository,
            PermisosService permisosService,
            EmpleadosServices empleadosServices) {
        this.repositorio = repositorio;
        this.passwordService = passwordService;
        this.empleadosRepository = empleadosRepository;
        this.permisosService = permisosService;
        this.empleadosServices = empleadosServices;
    }

    public List<UsuariosEntity> getdAll() {
        List<UsuariosEntity> usuarios = repositorio.findAll();
        usuarios.forEach(this::enriquecer);
        return usuarios;
    }

    public Optional<UsuariosEntity> getById(Integer id) {
        return repositorio.findById(id).map(this::enriquecer);
    }

    public UsuariosEntity registrarClientePublico(UsuariosEntity entity) {
        if (entity == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe enviar los datos del usuario.");
        }
        // El registro público siempre fuerza el rol CLIENTE (id_roles = 1).
        entity.setId_roles(PermisosService.ROL_CLIENTE);
        return save(entity);
    }

    public UsuariosEntity save(UsuariosEntity entity) {
        if (entity == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe enviar los datos del usuario.");
        }
        if (entity.getId_roles() == null) {
            entity.setId_roles(PermisosService.ROL_CLIENTE);
        }
        validarDatosUsuario(entity, null, true);

        if (!passwordService.isHashed(entity.getPassword())) {
            entity.setPassword(passwordService.hash(entity.getPassword()));
        }
        return enriquecer(repositorio.save(entity));
    }

    @Transactional
    public Map<String, Object> crearCuentaPorAdmin(Map<String, Object> payload) {
        if (payload == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe enviar los datos de la cuenta.");
        }

        Integer idRol = parseInteger(payload.get("id_roles"));
        if (idRol == null) {
            idRol = parseInteger(payload.get("idRol"));
        }
        if (idRol == null || (idRol != PermisosService.ROL_CLIENTE
                && idRol != PermisosService.ROL_EMPLEADO
                && idRol != PermisosService.ROL_ADMIN)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El rol seleccionado es inválido (1: CLIENTE, 2: EMPLEADO, 3: ADMIN).");
        }

        UsuariosEntity nuevoUsuario = new UsuariosEntity();
        nuevoUsuario.setNombre(asString(payload.get("nombre")));
        nuevoUsuario.setApellido(asString(payload.get("apellido")));
        nuevoUsuario.setIdentification(asString(payload.get("identification")));
        nuevoUsuario.setCorreo(asString(payload.get("correo")));
        nuevoUsuario.setUser(asString(payload.get("user")));
        nuevoUsuario.setPassword(asString(payload.get("password")));
        nuevoUsuario.setId_roles(idRol);

        UsuariosEntity usuarioGuardado = save(nuevoUsuario);

        EmpleadosEntity empleadoGuardado = null;
        if (idRol == PermisosService.ROL_EMPLEADO) {
            List<Integer> serviciosIds = parseIntegerList(payload.get("serviciosIds"));
            List<ServiciosEntity> servicios = empleadosServices.validarYObtenerServicios(serviciosIds, true);

            EmpleadosEntity empleado = new EmpleadosEntity();
            empleado.setIdUsuario(usuarioGuardado.getId());
            empleado.setEspecialidades(empleadosServices.construirResumenEspecialidades(servicios));
            String telefono = trimOrEmpty(asString(payload.get("telefono")));
            empleado.setTelefono(telefono.isEmpty() ? null : telefono);
            empleado.setHoraEntrada(parseTimeOrDefault(asString(payload.get("horaEntrada")), LocalTime.of(8, 0)));
            empleado.setHoraSalida(parseTimeOrDefault(asString(payload.get("horaSalida")), LocalTime.of(17, 0)));
            empleado.setHoraAlmuerzoInicio(parseTimeOrDefault(asString(payload.get("horaAlmuerzoInicio")), null));
            empleado.setHoraAlmuerzoFin(parseTimeOrDefault(asString(payload.get("horaAlmuerzoFin")), null));
            empleadosServices.validarYNormalizarHorarios(empleado, true);
            Boolean activo = payload.get("activo") instanceof Boolean b ? b : Boolean.TRUE;
            empleado.setActivo(activo);
            empleado.setEstado(Boolean.TRUE.equals(activo) ? "ACTIVO" : "INACTIVO");

            empleadoGuardado = empleadosRepository.save(empleado);
            empleadosServices.sincronizarServiciosDeEmpleado(empleadoGuardado, serviciosIds, true);
            empleadoGuardado = empleadosServices.getById(empleadoGuardado.getId()).orElse(empleadoGuardado);
            usuarioGuardado.setIdEmpleado(empleadoGuardado.getId());
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("usuario", usuarioGuardado);
        if (empleadoGuardado != null) {
            respuesta.put("empleado", empleadoGuardado);
        }
        return respuesta;
    }

    public UsuariosEntity update(UsuariosEntity entity) {
        Optional<UsuariosEntity> usuarioOpt = repositorio.findById(entity.getId());
        if (usuarioOpt.isEmpty()) {
            return null;
        }

        UsuariosEntity existente = usuarioOpt.get();

        if (entity.getNombre() != null) existente.setNombre(entity.getNombre().trim());
        if (entity.getApellido() != null) existente.setApellido(entity.getApellido().trim());
        if (entity.getIdentification() != null) existente.setIdentification(entity.getIdentification().trim());
        if (entity.getCorreo() != null) existente.setCorreo(entity.getCorreo().trim());
        if (entity.getUser() != null) existente.setUser(entity.getUser().trim());
        if (entity.getId_roles() != null) existente.setId_roles(entity.getId_roles());

        validarDatosUsuario(existente, existente.getId(), false);

        if (entity.getPassword() != null && !entity.getPassword().isBlank()) {
            if (entity.getPassword().length() < 4) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 4 caracteres.");
            }
            existente.setPassword(passwordService.isHashed(entity.getPassword())
                    ? entity.getPassword()
                    : passwordService.hash(entity.getPassword()));
        }

        return enriquecer(repositorio.save(existente));
    }

    public void actualizarPassword(Integer idUsuario, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.length() < 4) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener al menos 4 caracteres.");
        }
        UsuariosEntity usuario = repositorio.findById(idUsuario)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        usuario.setPassword(passwordService.hash(nuevaPassword));
        repositorio.save(usuario);
    }

    public void delete(Integer id) {
        repositorio.deleteById(id);
    }

    public List<UsuariosEntity> getByNombres(String nombres) {
        List<UsuariosEntity> usuarios = repositorio.findByNombreLike('%' + nombres + '%');
        usuarios.forEach(this::enriquecer);
        return usuarios;
    }

    private UsuariosEntity enriquecer(UsuariosEntity usuario) {
        if (usuario == null) {
            return null;
        }
        usuario.setRolNombre(permisosService.obtenerNombreRol(usuario));
        empleadosRepository.findByUsuario(usuario.getId())
                .ifPresent(emp -> usuario.setIdEmpleado(emp.getId()));
        return usuario;
    }

    private void validarDatosUsuario(UsuariosEntity entity, Integer idIgnorar, boolean exigirPassword) {
        entity.setNombre(trimOrEmpty(entity.getNombre()));
        entity.setApellido(trimOrEmpty(entity.getApellido()));
        entity.setIdentification(trimOrEmpty(entity.getIdentification()));
        entity.setCorreo(trimOrEmpty(entity.getCorreo()));
        entity.setUser(trimOrEmpty(entity.getUser()));

        if (entity.getNombre().isEmpty() || entity.getApellido().isEmpty() || entity.getIdentification().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nombre, apellido e identificación son obligatorios.");
        }

        if (entity.getUser().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre de usuario es obligatorio.");
        }
        if (entity.getUser().length() < 3 || entity.getUser().contains(" ")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre de usuario debe tener al menos 3 caracteres y no contener espacios.");
        }

        if (entity.getCorreo().isEmpty() || !entity.getCorreo().contains("@") || !entity.getCorreo().contains(".")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes ingresar un correo electrónico válido.");
        }

        if (exigirPassword && (entity.getPassword() == null || entity.getPassword().length() < 4)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 4 caracteres.");
        }

        Optional<UsuariosEntity> conMismoUser = repositorio.findByUserIgnoreCase(entity.getUser());
        if (conMismoUser.isPresent() && !conMismoUser.get().getId().equals(idIgnorar)) {
            throw new ApiException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado. Elige otro.");
        }

        Optional<UsuariosEntity> conMismoCorreo = repositorio.findByCorreoIgnoreCase(entity.getCorreo());
        if (conMismoCorreo.isPresent() && !conMismoCorreo.get().getId().equals(idIgnorar)) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado.");
        }
    }

    private String trimOrEmpty(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String asString(Object valor) {
        return valor == null ? null : String.valueOf(valor);
    }

    private Integer parseInteger(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof Number num) {
            return num.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(valor).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalTime parseTimeOrDefault(String valor, LocalTime defecto) {
        if (valor == null || valor.isBlank()) {
            return defecto;
        }
        try {
            return LocalTime.parse(valor.trim());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Formato de hora inválido: " + valor);
        }
    }

    private List<Integer> parseIntegerList(Object valor) {
        if (!(valor instanceof List<?> lista)) {
            return List.of();
        }
        List<Integer> resultado = new ArrayList<>();
        for (Object item : lista) {
            Integer parsed = parseInteger(item);
            if (parsed != null) {
                resultado.add(parsed);
            }
        }
        return resultado;
    }
}
