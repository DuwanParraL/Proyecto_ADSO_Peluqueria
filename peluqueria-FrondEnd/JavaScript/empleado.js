/**
 * URBAN LOOK - Módulo del Panel de Empleado
 * Control de acceso estricto para rol EMPLEADO, gestión de citas propias,
 * horario laboral, calendario mensual de días libres y solicitudes de cambio de habilidades.
 */

const EmpleadoModule = {
  sesion: null,
  perfilEmpleado: null,
  citasEmpleado: [],
  diasLibresEmpleado: [],
  mesCalendario: new Date().getMonth(),
  anioCalendario: new Date().getFullYear(),

  verificarPermisosEmpleado() {
    const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
    if (!sesion || !sesion.idUsuario) {
      alert('Debes iniciar sesión con una cuenta de empleado para acceder a este panel.');
      window.location.href = '../login.html';
      return false;
    }

    const rol = (sesion.rol || '').toUpperCase();
    if (rol === 'ADMIN') {
      window.location.href = '../admin/citas.html';
      return false;
    }
    if (rol !== 'EMPLEADO') {
      alert('Acceso denegado: este apartado es exclusivo para empleados.');
      window.location.href = '../index.html';
      return false;
    }

    this.sesion = sesion;
    return true;
  },

  obtenerBadgeCita(estado) {
    switch ((estado || '').toUpperCase()) {
      case 'COMPLETADA': return 'bg-success';
      case 'ACEPTADA': return 'bg-primary';
      case 'EN ATENCION': return 'bg-info text-dark';
      case 'RECHAZADA': return 'bg-secondary';
      case 'CANCELADA': return 'bg-danger';
      case 'PENDIENTE':
      default:
        return 'bg-warning text-dark';
    }
  },

  obtenerBadgeSolicitud(estado) {
    switch ((estado || '').toUpperCase()) {
      case 'APROBADA': return 'bg-success';
      case 'RECHAZADA': return 'bg-danger';
      case 'PENDIENTE':
      default:
        return 'bg-warning text-dark';
    }
  },

  mostrarAlertaGlobal(tipo, texto) {
    const box = document.getElementById('empleado-alerta-global');
    if (!box) return;
    if (!texto) {
      box.className = 'alert d-none py-2 small';
      box.textContent = '';
      return;
    }
    box.className = `alert alert-${tipo} py-2 small`;
    box.textContent = texto;
  },

  async inicializar() {
    if (!this.verificarPermisosEmpleado()) return;

    const badge = document.getElementById('empleado-user-display');
    if (badge) {
      badge.textContent = `EMPLEADO: ${this.sesion.usuario}`;
    }

    const sub = document.getElementById('empleado-subtitulo');
    if (sub && this.sesion.nombreCompleto) {
      sub.textContent = `Bienvenido, ${this.sesion.nombreCompleto}. Gestiona tus citas recibidas, horario, días libres y habilidades.`;
    }

    this.vincularEventos();
    await this.cargarTodo();
  },

  vincularEventos() {
    document.getElementById('btn-refrescar-panel')?.addEventListener('click', () => this.cargarTodo());
    document.getElementById('filtro-estado-citas-emp')?.addEventListener('change', () => this.renderizarCitas());

    document.getElementById('btn-cal-anterior')?.addEventListener('click', () => {
      this.mesCalendario -= 1;
      if (this.mesCalendario < 0) {
        this.mesCalendario = 11;
        this.anioCalendario -= 1;
      }
      this.renderizarCalendario();
    });

    document.getElementById('btn-cal-siguiente')?.addEventListener('click', () => {
      this.mesCalendario += 1;
      if (this.mesCalendario > 11) {
        this.mesCalendario = 0;
        this.anioCalendario += 1;
      }
      this.renderizarCalendario();
    });

    document.getElementById('btn-cal-hoy')?.addEventListener('click', () => {
      const hoy = new Date();
      this.mesCalendario = hoy.getMonth();
      this.anioCalendario = hoy.getFullYear();
      this.renderizarCalendario();
    });

    document.getElementById('formSolicitudCambio')?.addEventListener('submit', (e) => this.enviarSolicitudCambio(e));
  },

  async cargarTodo() {
    this.mostrarAlertaGlobal(null, '');
    try {
      this.perfilEmpleado = await window.UrbanLookAPI.obtenerEmpleadoPorUsuario(this.sesion.idUsuario);
    } catch (err) {
      this.mostrarAlertaGlobal('warning', 'Tu usuario tiene rol EMPLEADO pero aún no tiene perfil laboral asociado en empleados. Contacta al administrador.');
      return;
    }

    this.renderizarResumenPerfil();

    await Promise.all([
      this.cargarCitas(),
      this.cargarDiasLibres(),
      this.cargarServiciosCatalogo(),
      this.cargarMisSolicitudes()
    ]);
  },

  renderizarResumenPerfil() {
    const emp = this.perfilEmpleado;
    if (!emp) return;

    const entrada = emp.horaEntrada ? String(emp.horaEntrada).substring(0, 5) : '--:--';
    const salida = emp.horaSalida ? String(emp.horaSalida).substring(0, 5) : '--:--';
    const almInicio = emp.horaAlmuerzoInicio ? String(emp.horaAlmuerzoInicio).substring(0, 5) : '12:00';
    const almFin = emp.horaAlmuerzoFin ? String(emp.horaAlmuerzoFin).substring(0, 5) : '13:00';

    const horarioEl = document.getElementById('emp-horario-texto');
    const almuerzoEl = document.getElementById('emp-almuerzo-texto');
    const estadoEl = document.getElementById('emp-estado-texto');
    const espEl = document.getElementById('emp-especialidades-actuales');
    const telEl = document.getElementById('emp-telefono-texto');
    const inputActuales = document.getElementById('solHabilidadesActuales');

    const resumenServicios = (emp.servicios && emp.servicios.length > 0)
      ? emp.servicios.map(s => s.nombre).join(', ')
      : (emp.especialidades || 'Sin servicios asignados');

    if (horarioEl) horarioEl.textContent = `${entrada} a ${salida}`;
    if (almuerzoEl) almuerzoEl.innerHTML = `<i class="bi bi-cup-hot-fill me-1"></i>Almuerzo: ${almInicio} a ${almFin}`;
    if (estadoEl) estadoEl.textContent = emp.activo ? 'Perfil Activo para agendamiento' : 'Perfil Inactivo';
    if (espEl) espEl.textContent = resumenServicios;
    if (telEl) telEl.textContent = `Tel: ${emp.telefono || 'No registrado'}`;
    if (inputActuales) inputActuales.value = resumenServicios;
  },

  async cargarCitas() {
    const tbody = document.getElementById('tabla-citas-empleado-body');
    if (!this.perfilEmpleado || !tbody) return;

    tbody.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">Cargando citas...</td></tr>';

    try {
      this.citasEmpleado = await window.UrbanLookAPI.obtenerCitasPorEmpleado(this.perfilEmpleado.id) || [];
      const pendientes = this.citasEmpleado.filter(c => (c.estado || '').toUpperCase() === 'PENDIENTE').length;
      const pendEl = document.getElementById('emp-pendientes-count');
      if (pendEl) pendEl.textContent = String(pendientes);
      this.renderizarCitas();
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-danger">Error al cargar citas: ${err.message}</td></tr>`;
    }
  },

  renderizarCitas() {
    const tbody = document.getElementById('tabla-citas-empleado-body');
    const countEl = document.getElementById('emp-total-citas-count');
    const filtro = (document.getElementById('filtro-estado-citas-emp')?.value || 'TODAS').toUpperCase();

    const lista = this.citasEmpleado.filter(c => {
      if (filtro === 'TODAS') return true;
      return (c.estado || 'PENDIENTE').toUpperCase() === filtro;
    });

    if (countEl) countEl.textContent = `${lista.length} citas`;
    if (!tbody) return;

    if (lista.length === 0) {
      tbody.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">No hay citas para mostrar con el filtro actual.</td></tr>';
      return;
    }

    tbody.innerHTML = '';
    lista.forEach(cita => {
      const estado = (cita.estado || 'PENDIENTE').toUpperCase();
      const tr = document.createElement('tr');

      const accionesHtml = [];
      if (estado === 'PENDIENTE') {
        accionesHtml.push(`<button class="btn btn-outline-primary" title="Aceptar Cita" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'ACEPTADA')"><i class="bi bi-check2-circle me-1"></i>Aceptar</button>`);
        accionesHtml.push(`<button class="btn btn-outline-danger" title="Rechazar Cita" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'RECHAZADA')"><i class="bi bi-x-circle me-1"></i>Rechazar</button>`);
      } else if (estado === 'ACEPTADA') {
        accionesHtml.push(`<button class="btn btn-outline-info" title="Iniciar Atención" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'EN ATENCION')"><i class="bi bi-play-fill"></i></button>`);
        accionesHtml.push(`<button class="btn btn-outline-success" title="Marcar Completada" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'COMPLETADA')"><i class="bi bi-check-lg"></i></button>`);
        accionesHtml.push(`<button class="btn btn-outline-danger" title="Rechazar Cita" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'RECHAZADA')"><i class="bi bi-x-lg"></i></button>`);
      } else if (estado === 'EN ATENCION') {
        accionesHtml.push(`<button class="btn btn-outline-success" title="Marcar Completada" onclick="EmpleadoModule.cambiarEstadoCita(${cita.id}, 'COMPLETADA')"><i class="bi bi-check-lg me-1"></i>Completar</button>`);
      }

      tr.innerHTML = `
        <td class="cell-id">#${cita.id}</td>
        <td class="text-white">${cita.fecha || '-'}</td>
        <td class="fw-bold text-warning">${cita.hora ? String(cita.hora).substring(0, 5) : '-'}</td>
        <td>
          <div class="fw-bold text-white js-cli-nombre"></div>
          <small class="cell-subtext js-cli-user"></small>
        </td>
        <td><span class="badge bg-dark border border-secondary text-light js-srv-nombre"></span></td>
        <td class="cell-observaciones js-obs"></td>
        <td><span class="badge ${this.obtenerBadgeCita(estado)}">${estado}</span></td>
        <td class="text-end"><div class="btn-group btn-group-sm">${accionesHtml.join('') || '<span class="text-muted small">Sin acciones</span>'}</div></td>
      `;

      tr.querySelector('.js-cli-nombre').textContent = cita.nombreCliente || `Cliente #${cita.idCliente}`;
      tr.querySelector('.js-cli-user').textContent = cita.usuarioCliente ? `@${cita.usuarioCliente}` : '';
      tr.querySelector('.js-srv-nombre').textContent = cita.nombreServicio || `Servicio #${cita.idServicio}`;
      tr.querySelector('.js-obs').textContent = cita.observaciones || 'Sin notas';

      tbody.appendChild(tr);
    });
  },

  async cambiarEstadoCita(idCita, nuevoEstado) {
    try {
      await window.UrbanLookAPI.cambiarEstadoCita(idCita, nuevoEstado);
      await this.cargarCitas();
    } catch (err) {
      alert(`No se pudo actualizar la cita: ${err.message}`);
    }
  },

  async cargarDiasLibres() {
    if (!this.perfilEmpleado) return;
    try {
      this.diasLibresEmpleado = await window.UrbanLookAPI.obtenerDiasLibresPorEmpleado(this.perfilEmpleado.id) || [];
    } catch (err) {
      this.diasLibresEmpleado = [];
    }
    this.renderizarCalendario();
  },

  renderizarCalendario() {
    const grid = document.getElementById('calendario-dias-grid');
    const tituloEl = document.getElementById('cal-mes-titulo');
    const listaEl = document.getElementById('lista-dias-libres-mes');
    if (!grid || !tituloEl) return;

    const meses = [
      'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
      'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
    ];
    tituloEl.textContent = `${meses[this.mesCalendario]} ${this.anioCalendario}`;

    const primerDia = new Date(this.anioCalendario, this.mesCalendario, 1);
    const totalDias = new Date(this.anioCalendario, this.mesCalendario + 1, 0).getDate();
    // Ajustar inicio a lunes = 0 ... domingo = 6
    const offsetInicio = (primerDia.getDay() + 6) % 7;

    const mapaDias = {};
    this.diasLibresEmpleado.forEach(d => {
      if (d.fecha) mapaDias[String(d.fecha)] = d;
    });

    const hoy = new Date();
    const hoyStr = `${hoy.getFullYear()}-${String(hoy.getMonth() + 1).padStart(2, '0')}-${String(hoy.getDate()).padStart(2, '0')}`;

    grid.innerHTML = '';
    for (let i = 0; i < offsetInicio; i++) {
      const vacia = document.createElement('div');
      vacia.className = 'calendario-celda vacia';
      grid.appendChild(vacia);
    }

    const diasDelMes = [];
    for (let dia = 1; dia <= totalDias; dia++) {
      const fechaStr = `${this.anioCalendario}-${String(this.mesCalendario + 1).padStart(2, '0')}-${String(dia).padStart(2, '0')}`;
      const infoLibre = mapaDias[fechaStr];
      const celda = document.createElement('div');
      let clases = 'calendario-celda';
      if (fechaStr === hoyStr) clases += ' hoy';

      let etiquetaEstado = '';
      if (infoLibre) {
        diasDelMes.push(infoLibre);
        const est = (infoLibre.estado || 'APROBADO').toUpperCase();
        if (est === 'APROBADO') {
          clases += ' libre-aprobado';
          etiquetaEstado = '<span class="badge bg-success" style="font-size:0.65rem;">Libre</span>';
        } else if (est === 'RECHAZADO') {
          clases += ' libre-rechazado';
          etiquetaEstado = '<span class="badge bg-danger" style="font-size:0.65rem;">Rechazado</span>';
        } else {
          clases += ' libre-pendiente';
          etiquetaEstado = '<span class="badge bg-warning text-dark" style="font-size:0.65rem;">Pendiente</span>';
        }
      }

      celda.className = clases;
      celda.innerHTML = `
        <div class="d-flex justify-content-between align-items-start">
          <span class="calendario-num text-white">${dia}</span>
          ${etiquetaEstado}
        </div>
        ${infoLibre ? `<small class="text-light text-truncate" title="${infoLibre.motivo || ''}" style="font-size:0.7rem;">${infoLibre.motivo || ''}</small>` : ''}
      `;
      grid.appendChild(celda);
    }

    if (listaEl) {
      if (diasDelMes.length === 0) {
        listaEl.innerHTML = '<p class="text-muted small mb-0">No tienes días libres programados en este mes.</p>';
      } else {
        listaEl.innerHTML = '';
        diasDelMes.forEach(d => {
          const item = document.createElement('div');
          item.className = 'p-2 mb-2 rounded border border-secondary bg-dark';
          const est = (d.estado || 'APROBADO').toUpperCase();
          const badge = est === 'APROBADO' ? 'bg-success' : (est === 'RECHAZADO' ? 'bg-danger' : 'bg-warning text-dark');
          item.innerHTML = `
            <div class="d-flex justify-content-between align-items-center">
              <strong class="text-warning">${d.fecha}</strong>
              <span class="badge ${badge}">${est}</span>
            </div>
            <div class="small text-light mt-1 js-dia-motivo"></div>
          `;
          item.querySelector('.js-dia-motivo').textContent = d.motivo || 'Sin motivo';
          listaEl.appendChild(item);
        });
      }
    }
  },

  async cargarServiciosCatalogo() {
    const contenedor = document.getElementById('solCatalogoCheckboxes');
    if (!contenedor) return;

    try {
      const servicios = await window.UrbanLookAPI.obtenerServiciosActivos();
      const actualesIds = (this.perfilEmpleado && this.perfilEmpleado.serviciosIds)
        ? this.perfilEmpleado.serviciosIds
        : [];
      window.UrbanLookServiciosUI.renderizarSelectorCheckboxes('solCatalogoCheckboxes', servicios || [], {
        seleccionadosIds: actualesIds,
        claseCheckbox: 'js-srv-checkbox'
      });
    } catch (err) {
      contenedor.innerHTML = '<small class="text-danger">No se pudo cargar la lista de servicios activos.</small>';
    }
  },

  async enviarSolicitudCambio(e) {
    e.preventDefault();
    const alertBox = document.getElementById('solicitud-cambio-alert');
    const btn = document.getElementById('btnEnviarSolicitudCambio');
    const serviciosIdsPropuestos = window.UrbanLookServiciosUI.obtenerSeleccionadosCheckboxes('solCatalogoCheckboxes');
    const motivo = document.getElementById('solMotivo')?.value.trim() || '';

    const mostrarAlerta = (tipo, texto) => {
      if (!alertBox) return;
      alertBox.className = `alert alert-${tipo} py-2 small`;
      alertBox.textContent = texto;
    };

    if (serviciosIdsPropuestos.length === 0) {
      mostrarAlerta('danger', 'Debes seleccionar al menos un servicio del catálogo para tu solicitud.');
      return;
    }

    if (btn) {
      btn.disabled = true;
      btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Enviando solicitud...';
    }

    try {
      await window.UrbanLookAPI.crearSolicitudCambioEmpleado({
        serviciosIdsPropuestos: serviciosIdsPropuestos,
        motivo: motivo
      });
      mostrarAlerta('success', 'Solicitud enviada correctamente. Quedó en estado PENDIENTE hasta que un administrador la apruebe.');
      document.getElementById('solMotivo').value = '';
      await this.cargarServiciosCatalogo();
      await this.cargarMisSolicitudes();
    } catch (err) {
      mostrarAlerta('danger', err.message || 'No se pudo enviar la solicitud.');
    } finally {
      if (btn) {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-send-check me-1"></i> Enviar Solicitud al Administrador';
      }
    }
  },

  async cargarMisSolicitudes() {
    const tbody = document.getElementById('tabla-mis-solicitudes-body');
    const totalEl = document.getElementById('total-mis-solicitudes');
    if (!tbody) return;

    try {
      const lista = await window.UrbanLookAPI.obtenerMisSolicitudesCambio() || [];
      if (totalEl) totalEl.textContent = `${lista.length} solicitudes`;

      if (lista.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">Aún no has enviado solicitudes de cambio.</td></tr>';
        return;
      }

      tbody.innerHTML = '';
      lista.forEach(s => {
        const tr = document.createElement('tr');
        const fecha = s.fechaSolicitud ? String(s.fechaSolicitud).replace('T', ' ').substring(0, 16) : '-';
        const estado = (s.estado || 'PENDIENTE').toUpperCase();
        tr.innerHTML = `
          <td class="small text-muted">${fecha}</td>
          <td class="small js-sol-antes"></td>
          <td class="small fw-bold text-warning js-sol-propuesta"></td>
          <td><span class="badge ${this.obtenerBadgeSolicitud(estado)}">${estado}</span></td>
          <td class="small js-sol-comentario"></td>
        `;
        tr.querySelector('.js-sol-antes').textContent = s.especialidadesActuales || '-';
        tr.querySelector('.js-sol-propuesta').textContent = s.especialidadesPropuestas || '-';
        tr.querySelector('.js-sol-comentario').textContent = s.comentarioAdmin || (estado === 'PENDIENTE' ? 'En revisión' : 'Sin comentario');
        tbody.appendChild(tr);
      });
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="5" class="text-center py-4 text-danger">Error al cargar historial: ${err.message}</td></tr>`;
    }
  }
};

window.EmpleadoModule = EmpleadoModule;

document.addEventListener('DOMContentLoaded', () => {
  EmpleadoModule.inicializar();
});
