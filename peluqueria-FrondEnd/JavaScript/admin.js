/**
 * URBAN LOOK - Módulo de Administración
 * Control de acceso estricto para rol ADMIN y utilidades de panel administrativo
 */

const AdminModule = {
  /**
   * Verifica si el usuario activo posee estrictamente el rol ADMIN
   */
  verificarPermisosAdmin() {
    const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
    if (!sesion) {
      alert('Debes iniciar sesión con una cuenta de administrador para acceder a este panel.');
      window.location.href = '../login.html';
      return false;
    }

    const rol = (sesion.rol || '').toUpperCase();
    if (rol === 'EMPLEADO') {
      alert('Acceso restringido: esta sección es exclusiva del rol ADMIN. Te redirigimos a tu panel de empleado.');
      window.location.href = '../empleado/panel.html';
      return false;
    }

    if (rol !== 'ADMIN') {
      alert('Acceso denegado: tu cuenta no posee permisos administrativos.');
      window.location.href = '../index.html';
      return false;
    }

    return true;
  },

  /**
   * Obtiene la clase CSS de Bootstrap para un estado de cita
   */
  obtenerBadgeEstado(estado) {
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

  /**
   * Consulta las solicitudes pendientes de cambio de habilidades y actualiza el badge en la barra admin
   */
  async cargarBadgeSolicitudesAdmin() {
    const badge = document.getElementById('badge-solicitudes-pendientes');
    if (!badge || !window.UrbanLookAPI || !window.UrbanLookAPI.contarSolicitudesCambioPendientes) return;

    try {
      const res = await window.UrbanLookAPI.contarSolicitudesCambioPendientes();
      const total = res && typeof res.totalPendientes === 'number' ? res.totalPendientes : 0;
      if (total > 0) {
        badge.textContent = String(total);
        badge.classList.remove('d-none');
      } else {
        badge.textContent = '0';
        badge.classList.add('d-none');
      }
    } catch (err) {
      badge.classList.add('d-none');
    }
  }
};

window.AdminModule = AdminModule;
