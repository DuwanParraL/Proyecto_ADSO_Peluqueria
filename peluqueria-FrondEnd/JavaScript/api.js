/**
 * URBAN LOOK - Cliente API REST para Backend Spring Boot
 * Conecta el Front-End directamente con MySQL a través de Spring Boot en el puerto 8080.
 */

function obtenerBaseUrl() {
  if (typeof window === 'undefined' || !window.location || window.location.protocol === 'file:') {
    return 'http://localhost:8080';
  }

  const { protocol, hostname, port, origin } = window.location;

  // Cuando se sirve desde server.js (puerto 3000) o mediante un túnel HTTPS apuntando a server.js,
  // usar el mismo origen para enrutar /api a través del proxy integrado en server.js.
  if (port === '3000' || protocol === 'https:') {
    return origin;
  }

  // En otros servidores locales (ej. Live Server o XAMPP), apuntar al puerto 8080 del mismo host.
  return `http://${hostname || 'localhost'}:8080`;
}

const API_CONFIG = {
  BASE_URL: obtenerBaseUrl(),
  TIMEOUT_MS: 10000,
  ENDPOINTS: {
    // Autenticación
    LOGIN: '/api/auth/login',
    REGISTRO_PUBLICO: '/api/auth/registro',
    RECUPERAR_SOLICITAR: '/api/auth/recuperar/solicitar',
    RECUPERAR_RESTABLECER: '/api/auth/recuperar/restablecer',

    // Servicios
    SERVICIOS: '/api/servicios',
    SERVICIOS_ACTIVOS: '/api/servicios/estado',

    // Citas
    CITAS: '/api/citas',
    DISPONIBILIDAD_CITAS: (idEmpleado, fecha, idServicio) => `/api/citas/disponibilidad?idEmpleado=${encodeURIComponent(idEmpleado)}&fecha=${encodeURIComponent(fecha)}&idServicio=${encodeURIComponent(idServicio)}`,
    CITAS_POR_CLIENTE: (idCliente) => `/api/citas/cliente/${idCliente}`,
    CITAS_POR_EMPLEADO: (idEmpleado) => `/api/citas/empleado/${idEmpleado}`,
    CITAS_POR_EMPLEADO_FECHA: (idEmpleado, fecha) => `/api/citas/empleado/${idEmpleado}/fecha/${fecha}`,
    CAMBIAR_ESTADO_CITA: (id, nuevoEstado) => `/api/citas/${id}/estado/${nuevoEstado}`,
    CITAS_PENDIENTES_CONTADOR: (idEmpleado) => idEmpleado ? `/api/citas/pendientes/contador?idEmpleado=${idEmpleado}` : '/api/citas/pendientes/contador',

    // Usuarios
    USUARIOS: '/api/usuarios',
    USUARIOS_ADMIN: '/api/usuarios/admin',
    USUARIOS_POR_NOMBRE: (nombres) => `/api/usuarios/findNombres/${nombres}`,

    // Empleados
    EMPLEADOS: '/api/empleados',
    EMPLEADOS_ACTIVOS: '/api/empleados/activos',
    EMPLEADOS_POR_USUARIO: (idUsuario) => `/api/empleados/usuario/${idUsuario}`,
    EMPLEADOS_POR_SERVICIO: (idServicio) => `/api/empleados/por-servicio/${idServicio}`,
    SERVICIOS_DE_EMPLEADO: (idEmpleado) => `/api/empleados/${idEmpleado}/servicios`,

    // Roles y Días Libres
    ROLES: '/api/roles',
    DIAS_LIBRES: '/api/diaslibres',
    DIAS_LIBRES_POR_EMPLEADO: (idEmpleado) => `/api/diaslibres/empleado/${idEmpleado}`,

    // Solicitudes de cambio de empleado
    SOLICITUDES_EMPLEADO: '/api/solicitudes-empleado',
    SOLICITUDES_EMPLEADO_MIAS: '/api/solicitudes-empleado/mias',
    SOLICITUDES_EMPLEADO_PENDIENTES: '/api/solicitudes-empleado/pendientes/contador',
    RESOLVER_SOLICITUD_EMPLEADO: (id) => `/api/solicitudes-empleado/${id}/resolver`
  }
};

const UrbanLookAPI = {
  obtenerActorHeaders() {
    try {
      const raw = localStorage.getItem('usuarioActivo');
      if (!raw) return {};
      const sesion = JSON.parse(raw);
      if (sesion && sesion.idUsuario) {
        return { 'X-Usuario-Id': String(sesion.idUsuario) };
      }
    } catch (e) {
      // Ignorar sesión corrupta en almacenamiento local
    }
    return {};
  },

  /**
   * Helper genérico para peticiones HTTP
   */
  async request(endpoint, options = {}) {
    const url = `${API_CONFIG.BASE_URL}${endpoint}`;
    const defaultHeaders = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...this.obtenerActorHeaders()
    };

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), API_CONFIG.TIMEOUT_MS);

    try {
      const response = await fetch(url, {
        ...options,
        headers: { ...defaultHeaders, ...options.headers },
        signal: controller.signal
      });

      clearTimeout(timeoutId);

      // Si la respuesta no tiene contenido (204 No Content)
      if (response.status === 204) return null;

      const data = await response.json().catch(() => null);

      if (!response.ok) {
        const errorMsg = (data && data.mensaje) || (data && data.error) || `Error ${response.status}: ${response.statusText}`;
        const error = new Error(errorMsg);
        error.status = response.status;
        error.data = data;
        throw error;
      }

      return data;
    } catch (error) {
      clearTimeout(timeoutId);
      if (error.name === 'AbortError') {
        throw new Error('Tiempo de espera agotado al conectar con el servidor.');
      }
      throw error;
    }
  },

  /**
   * Verifica el estado de conexión con el backend
   */
  async verificarConexionBackend() {
    try {
      await this.request(API_CONFIG.ENDPOINTS.SERVICIOS_ACTIVOS, { method: 'GET' });
      return true;
    } catch (err) {
      return false;
    }
  },

  // ============================================================================
  // 1. MÓDULO DE AUTENTICACIÓN (/api/auth)
  // ============================================================================
  /**
   * Inicia sesión contra el backend con usuario/correo y contraseña
   * @param {string} usuario Nombre de usuario o correo electrónico
   * @param {string} password Contraseña
   * @returns {Promise<Object>} { idUsuario, usuario, nombreCompleto, idRol, rol, idEmpleado? }
   */
  async login(usuario, password) {
    return await this.request(API_CONFIG.ENDPOINTS.LOGIN, {
      method: 'POST',
      body: JSON.stringify({ usuario, password })
    });
  },

  async registrarClientePublico(usuario) {
    return await this.request(API_CONFIG.ENDPOINTS.REGISTRO_PUBLICO, {
      method: 'POST',
      body: JSON.stringify(usuario)
    });
  },

  async solicitarRecuperacionPassword(identificador) {
    return await this.request(API_CONFIG.ENDPOINTS.RECUPERAR_SOLICITAR, {
      method: 'POST',
      body: JSON.stringify({ identificador })
    });
  },

  async restablecerPassword(identificador, codigo, nuevaPassword) {
    return await this.request(API_CONFIG.ENDPOINTS.RECUPERAR_RESTABLECER, {
      method: 'POST',
      body: JSON.stringify({ identificador, codigo, nuevaPassword })
    });
  },

  // ============================================================================
  // 2. MÓDULO DE USUARIOS (/api/usuarios)
  // ============================================================================
  async registrarUsuario(usuario) {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS, {
      method: 'POST',
      body: JSON.stringify(usuario)
    });
  },

  async crearCuentaAdmin(payload) {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS_ADMIN, {
      method: 'POST',
      body: JSON.stringify(payload)
    });
  },

  async obtenerUsuarios() {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS, { method: 'GET' });
  },

  async obtenerUsuarioPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, { method: 'GET' });
  },

  async actualizarUsuario(id, usuario) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(usuario)
    });
  },

  async eliminarUsuario(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, { method: 'DELETE' });
  },

  async buscarUsuariosPorNombre(nombres) {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS_POR_NOMBRE(nombres), { method: 'GET' });
  },

  // ============================================================================
  // 3. MÓDULO DE SERVICIOS (/api/servicios)
  // ============================================================================
  async obtenerServicios() {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS, { method: 'GET' });
  },

  async obtenerServiciosActivos() {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS_ACTIVOS, { method: 'GET' });
  },

  async obtenerServicioPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, { method: 'GET' });
  },

  async crearServicio(servicio) {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS, {
      method: 'POST',
      body: JSON.stringify(servicio)
    });
  },

  async actualizarServicio(id, servicio) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(servicio)
    });
  },

  async eliminarServicio(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 4. MÓDULO DE CITAS (/api/citas)
  // ============================================================================
  async obtenerTodasLasCitas() {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS, { method: 'GET' });
  },

  async obtenerCitasPorCliente(idCliente) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_CLIENTE(idCliente), { method: 'GET' });
  },

  async obtenerCitasPorEmpleado(idEmpleado) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_EMPLEADO(idEmpleado), { method: 'GET' });
  },

  async obtenerAgendaEmpleadoPorFecha(idEmpleado, fecha) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_EMPLEADO_FECHA(idEmpleado, fecha), { method: 'GET' });
  },

  async obtenerDisponibilidadCitas(idEmpleado, fecha, idServicio) {
    return await this.request(API_CONFIG.ENDPOINTS.DISPONIBILIDAD_CITAS(idEmpleado, fecha, idServicio), { method: 'GET' });
  },

  obtenerFechaHoyLocal() {
    const ahora = new Date();
    const anio = ahora.getFullYear();
    const mes = String(ahora.getMonth() + 1).padStart(2, '0');
    const dia = String(ahora.getDate()).padStart(2, '0');
    return `${anio}-${mes}-${dia}`;
  },

  async contarCitasPendientes(idEmpleado = null) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_PENDIENTES_CONTADOR(idEmpleado), { method: 'GET' });
  },

  async crearCita(cita) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS, {
      method: 'POST',
      body: JSON.stringify(cita)
    });
  },

  async cambiarEstadoCita(idCita, nuevoEstado) {
    return await this.request(API_CONFIG.ENDPOINTS.CAMBIAR_ESTADO_CITA(idCita, nuevoEstado), {
      method: 'PUT'
    });
  },

  async eliminarCita(idCita) {
    return await this.request(`${API_CONFIG.ENDPOINTS.CITAS}/${idCita}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 5. MÓDULO DE EMPLEADOS (/api/empleados)
  // ============================================================================
  async obtenerEmpleados() {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS, { method: 'GET' });
  },

  async obtenerEmpleadosActivos() {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS_ACTIVOS, { method: 'GET' });
  },

  async obtenerEmpleadoPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, { method: 'GET' });
  },

  async obtenerEmpleadoPorUsuario(idUsuario) {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS_POR_USUARIO(idUsuario), { method: 'GET' });
  },

  async obtenerEmpleadosPorServicio(idServicio) {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS_POR_SERVICIO(idServicio), { method: 'GET' });
  },

  async obtenerServiciosDeEmpleado(idEmpleado) {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS_DE_EMPLEADO(idEmpleado), { method: 'GET' });
  },

  async crearEmpleado(empleado) {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS, {
      method: 'POST',
      body: JSON.stringify(empleado)
    });
  },

  async actualizarEmpleado(id, empleado) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(empleado)
    });
  },

  async eliminarEmpleado(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 6. MÓDULO DE DÍAS LIBRES (/api/diaslibres)
  // ============================================================================
  async obtenerDiasLibres() {
    return await this.request(API_CONFIG.ENDPOINTS.DIAS_LIBRES, { method: 'GET' });
  },

  async crearDiaLibre(diaLibre) {
    return await this.request(API_CONFIG.ENDPOINTS.DIAS_LIBRES, {
      method: 'POST',
      body: JSON.stringify(diaLibre)
    });
  },

  async actualizarDiaLibre(id, diaLibre) {
    return await this.request(`${API_CONFIG.ENDPOINTS.DIAS_LIBRES}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(diaLibre)
    });
  },

  async eliminarDiaLibre(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.DIAS_LIBRES}/${id}`, { method: 'DELETE' });
  },

  async obtenerDiasLibresPorEmpleado(idEmpleado) {
    return await this.request(API_CONFIG.ENDPOINTS.DIAS_LIBRES_POR_EMPLEADO(idEmpleado), { method: 'GET' });
  },

  // ============================================================================
  // 7. MÓDULO DE SOLICITUDES DE CAMBIO DE EMPLEADO (/api/solicitudes-empleado)
  // ============================================================================
  async crearSolicitudCambioEmpleado(payload) {
    return await this.request(API_CONFIG.ENDPOINTS.SOLICITUDES_EMPLEADO, {
      method: 'POST',
      body: JSON.stringify(payload)
    });
  },

  async obtenerMisSolicitudesCambio() {
    return await this.request(API_CONFIG.ENDPOINTS.SOLICITUDES_EMPLEADO_MIAS, { method: 'GET' });
  },

  async obtenerSolicitudesCambio(estado = '') {
    const query = estado && estado !== 'TODAS' ? `?estado=${encodeURIComponent(estado)}` : '';
    return await this.request(`${API_CONFIG.ENDPOINTS.SOLICITUDES_EMPLEADO}${query}`, { method: 'GET' });
  },

  async contarSolicitudesCambioPendientes() {
    return await this.request(API_CONFIG.ENDPOINTS.SOLICITUDES_EMPLEADO_PENDIENTES, { method: 'GET' });
  },

  async resolverSolicitudCambio(id, estado, comentarioAdmin = '') {
    return await this.request(API_CONFIG.ENDPOINTS.RESOLVER_SOLICITUD_EMPLEADO(id), {
      method: 'PUT',
      body: JSON.stringify({ estado, comentarioAdmin })
    });
  },

  // ============================================================================
  // 8. MÓDULO DE ROLES (/api/roles)
  // ============================================================================
  async obtenerRoles() {
    return await this.request(API_CONFIG.ENDPOINTS.ROLES, { method: 'GET' });
  }
};

const UrbanLookServiciosUI = {
  normalizarTexto(texto) {
    return String(texto || '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  },

  calcularPrecio(servicio) {
    const precioBase = Number(servicio && servicio.precio ? servicio.precio : 0);
    const precioPromoRaw = Number(servicio && servicio.precioPromocion ? servicio.precioPromocion : 0);
    const tienePromo = precioPromoRaw > 0 && precioPromoRaw < precioBase;
    const precioVigente = tienePromo ? precioPromoRaw : precioBase;
    const porcentajeDescuento = tienePromo && precioBase > 0
      ? Math.round(((precioBase - precioPromoRaw) / precioBase) * 100)
      : 0;
    return { tienePromo, precioBase, precioVigente, porcentajeDescuento };
  },

  renderizarSelectorCheckboxes(containerId, servicios, opciones = {}) {
    const contenedor = document.getElementById(containerId);
    if (!contenedor) return;

    const lista = Array.isArray(servicios) ? servicios : [];
    const setSel = new Set((opciones.seleccionadosIds || []).map(Number));
    const claseCheckbox = opciones.claseCheckbox || 'js-srv-cb';
    const onChange = typeof opciones.onChange === 'function' ? opciones.onChange : null;

    if (lista.length === 0) {
      contenedor.innerHTML = '<small class="text-warning">No hay servicios activos en el catálogo.</small>';
      return;
    }

    contenedor.innerHTML = `
      <div class="d-flex flex-wrap align-items-center gap-2 mb-2 pb-2 border-bottom border-secondary">
        <input type="text" class="form-control form-control-sm bg-black text-light border-secondary flex-grow-1 js-ui-srv-search" placeholder="Buscar servicio..." style="min-width: 150px;">
        <span class="badge bg-warning text-dark js-ui-srv-count">0 seleccionados</span>
        <button type="button" class="btn btn-outline-warning btn-sm py-0 px-2 js-ui-srv-all">Seleccionar todos</button>
        <button type="button" class="btn btn-outline-secondary btn-sm py-0 px-2 js-ui-srv-clear">Limpiar</button>
      </div>
      <div class="js-ui-srv-scroll" style="max-height: 220px; overflow-y: auto; padding-right: 4px;"></div>
      <div class="small text-muted d-none mt-2 js-ui-srv-empty">No hay servicios que coincidan con la búsqueda.</div>
    `;

    const scrollBox = contenedor.querySelector('.js-ui-srv-scroll');
    const searchInput = contenedor.querySelector('.js-ui-srv-search');
    const countBadge = contenedor.querySelector('.js-ui-srv-count');
    const emptyMsg = contenedor.querySelector('.js-ui-srv-empty');
    const btnAll = contenedor.querySelector('.js-ui-srv-all');
    const btnClear = contenedor.querySelector('.js-ui-srv-clear');

    const grupos = new Map();
    lista.forEach(s => {
      const cat = (s.categoria && String(s.categoria).trim()) || 'General';
      if (!grupos.has(cat)) grupos.set(cat, []);
      grupos.get(cat).push(s);
    });

    const categoriasOrdenadas = Array.from(grupos.keys()).sort((a, b) => a.localeCompare(b, 'es'));

    categoriasOrdenadas.forEach(cat => {
      const grupoDiv = document.createElement('div');
      grupoDiv.className = 'mb-2 js-ui-srv-group';
      grupoDiv.dataset.categoria = this.normalizarTexto(cat);

      const header = document.createElement('div');
      header.className = 'text-warning fw-bold text-uppercase mb-1';
      header.style.fontSize = '0.72rem';
      header.style.letterSpacing = '0.6px';
      header.textContent = cat;
      grupoDiv.appendChild(header);

      grupos.get(cat).forEach(s => {
        const { tienePromo, precioBase, precioVigente, porcentajeDescuento } = this.calcularPrecio(s);
        const cbId = `${containerId}-srv-${s.id}`;
        const itemDiv = document.createElement('div');
        itemDiv.className = 'form-check mb-1 js-ui-srv-item';
        itemDiv.dataset.search = this.normalizarTexto(`${s.nombre} ${cat} ${s.descripcion || ''}`);

        itemDiv.innerHTML = `
          <input class="form-check-input ${claseCheckbox} js-ui-srv-cb" type="checkbox" id="${cbId}" value="${s.id}" ${setSel.has(Number(s.id)) ? 'checked' : ''}>
          <label class="form-check-label text-light small d-inline-flex flex-wrap align-items-center gap-1" for="${cbId}"></label>
        `;
        const label = itemDiv.querySelector('label');
        const textoPrecio = tienePromo
          ? `$${precioVigente.toLocaleString('es-CO')} (antes $${precioBase.toLocaleString('es-CO')} · ${porcentajeDescuento}% OFF)`
          : `$${precioVigente.toLocaleString('es-CO')}`;
        label.textContent = `${s.nombre} — ${textoPrecio} · ${s.duracionMinutos || 30} min`;
        grupoDiv.appendChild(itemDiv);
      });

      scrollBox.appendChild(grupoDiv);
    });

    const actualizarContador = () => {
      const total = contenedor.querySelectorAll('.js-ui-srv-cb:checked').length;
      if (countBadge) {
        countBadge.textContent = `${total} ${total === 1 ? 'seleccionado' : 'seleccionados'}`;
      }
      if (onChange) {
        onChange(this.obtenerSeleccionadosCheckboxes(containerId));
      }
    };

    const aplicarFiltro = () => {
      const q = this.normalizarTexto(searchInput ? searchInput.value : '');
      let visiblesTotales = 0;

      contenedor.querySelectorAll('.js-ui-srv-group').forEach(grupo => {
        let visiblesGrupo = 0;
        grupo.querySelectorAll('.js-ui-srv-item').forEach(item => {
          const coincide = !q || (item.dataset.search || '').includes(q);
          item.classList.toggle('d-none', !coincide);
          if (coincide) {
            visiblesGrupo++;
            visiblesTotales++;
          }
        });
        grupo.classList.toggle('d-none', visiblesGrupo === 0);
      });

      if (emptyMsg) {
        emptyMsg.classList.toggle('d-none', visiblesTotales > 0);
      }
    };

    scrollBox.addEventListener('change', (e) => {
      if (e.target && e.target.classList.contains('js-ui-srv-cb')) {
        actualizarContador();
      }
    });

    if (searchInput) {
      searchInput.addEventListener('input', aplicarFiltro);
    }

    if (btnAll) {
      btnAll.addEventListener('click', () => {
        contenedor.querySelectorAll('.js-ui-srv-item:not(.d-none) .js-ui-srv-cb').forEach(cb => {
          cb.checked = true;
        });
        actualizarContador();
      });
    }

    if (btnClear) {
      btnClear.addEventListener('click', () => {
        contenedor.querySelectorAll('.js-ui-srv-cb').forEach(cb => {
          cb.checked = false;
        });
        actualizarContador();
      });
    }

    actualizarContador();
  },

  obtenerSeleccionadosCheckboxes(containerId) {
    const contenedor = document.getElementById(containerId);
    if (!contenedor) return [];
    return Array.from(contenedor.querySelectorAll('.js-ui-srv-cb:checked'))
      .map(cb => parseInt(cb.value, 10))
      .filter(n => !isNaN(n));
  }
};

const UrbanLookHorariosUI = {
  renderizarBloques(containerId, disponibilidad, opciones = {}) {
    const contenedor = document.getElementById(containerId);
    if (!contenedor) return;

    const onSeleccionar = typeof opciones.onSeleccionar === 'function' ? opciones.onSeleccionar : null;
    const horaSeleccionada = opciones.horaSeleccionada ? String(opciones.horaSeleccionada).substring(0, 5) : '';
    const bloques = (disponibilidad && Array.isArray(disponibilidad.bloques)) ? disponibilidad.bloques : [];

    contenedor.innerHTML = '';

    if (bloques.length === 0) {
      const aviso = document.createElement('div');
      aviso.className = 'alert alert-warning py-2 px-3 small mb-0';
      aviso.textContent = (disponibilidad && disponibilidad.motivo)
        ? disponibilidad.motivo
        : 'No hay horarios disponibles para el empleado y fecha seleccionados.';
      contenedor.appendChild(aviso);
      return;
    }

    const manana = bloques.filter(b => b.periodo === 'MANANA');
    const tarde = bloques.filter(b => b.periodo === 'TARDE');

    const crearGrupo = (titulo, iconoCss, lista) => {
      if (!lista || lista.length === 0) return;

      const wrap = document.createElement('div');
      wrap.className = 'mb-3';

      const header = document.createElement('div');
      header.className = 'slot-group-title';
      header.innerHTML = `<i class="bi ${iconoCss} me-1"></i> ${titulo}`;
      wrap.appendChild(header);

      const grid = document.createElement('div');
      grid.className = 'slot-time-grid';

      lista.forEach(bloque => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'slot-time-btn';
        if (horaSeleccionada && bloque.horaInicio === horaSeleccionada) {
          btn.classList.add('active');
        }
        btn.textContent = bloque.etiqueta || `${bloque.horaInicio} - ${bloque.horaFin}`;
        btn.dataset.horaInicio = bloque.horaInicio;
        btn.addEventListener('click', () => {
          contenedor.querySelectorAll('.slot-time-btn').forEach(b => b.classList.remove('active'));
          btn.classList.add('active');
          if (onSeleccionar) {
            onSeleccionar(bloque);
          }
        });
        grid.appendChild(btn);
      });

      wrap.appendChild(grid);
      contenedor.appendChild(wrap);
    };

    crearGrupo('Mañana', 'bi-brightness-high-fill', manana);
    crearGrupo('Tarde', 'bi-sunset-fill', tarde);

    const lastChild = contenedor.lastElementChild;
    if (lastChild) {
      lastChild.classList.remove('mb-3');
      lastChild.classList.add('mb-0');
    }
  }
};

window.UrbanLookAPI = UrbanLookAPI;
window.UrbanLookServiciosUI = UrbanLookServiciosUI;
window.UrbanLookHorariosUI = UrbanLookHorariosUI;
