/**
 * URBAN LOOK - Módulo de Autenticación Real
 * Conexión directa con POST /api/auth/login del backend Spring Boot
 */

function obtenerUsuarioSesion() {
  const data = localStorage.getItem('usuarioActivo');
  if (!data) return null;
  try {
    return JSON.parse(data);
  } catch (e) {
    localStorage.removeItem('usuarioActivo');
    return null;
  }
}

async function procesarInicioSesion(usuario, password, origen = 'modal', errorElementId = null) {
  if (!usuario || !password) {
    mostrarMensajeError('Por favor ingresa usuario/correo y contraseña.', errorElementId);
    return;
  }

  mostrarMensajeCargando(true, origen);

  try {
    if (!window.UrbanLookAPI) {
      throw new Error('El módulo de API no está inicializado.');
    }

    const respuesta = await window.UrbanLookAPI.login(usuario.trim(), password);

    // Guardar sesión real retornada por Spring Boot / MySQL
    localStorage.setItem('usuarioActivo', JSON.stringify(respuesta));

    const rol = (respuesta.rol || 'CLIENTE').toUpperCase();

    // Redirección basada en rol real
    const isInSubfolder = window.location.pathname.includes('/cliente/')
      || window.location.pathname.includes('/admin/')
      || window.location.pathname.includes('/empleado/');
    const basePath = isInSubfolder ? '../' : './';

    if (rol === 'ADMIN') {
      window.location.href = `${basePath}admin/citas.html`;
    } else if (rol === 'EMPLEADO') {
      window.location.href = `${basePath}empleado/panel.html`;
    } else {
      if (origen === 'standalone') {
        window.location.href = `${basePath}cliente/catalogo.html`;
      } else {
        window.location.reload();
      }
    }
  } catch (error) {
    console.error('[Auth Error]', error);
    mostrarMensajeError(error.message || 'Error al iniciar sesión. Verifica tus credenciales.', errorElementId);
  } finally {
    mostrarMensajeCargando(false, origen);
  }
}

function mostrarMensajeError(mensaje, elementId) {
  if (elementId) {
    const el = document.getElementById(elementId);
    if (el) {
      el.textContent = mensaje;
      el.classList.remove('d-none');
      return;
    }
  }
  alert(`⚠️ ${mensaje}`);
}

function mostrarMensajeCargando(cargando, origen) {
  const btnSubmit = origen === 'modal' 
    ? document.querySelector('#formLoginModal button[type="submit"]')
    : document.querySelector('#formLogin button[type="submit"]');

  if (btnSubmit) {
    if (cargando) {
      btnSubmit.disabled = true;
      btnSubmit.dataset.originalText = btnSubmit.innerHTML;
      btnSubmit.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Verificando...';
    } else {
      btnSubmit.disabled = false;
      if (btnSubmit.dataset.originalText) {
        btnSubmit.innerHTML = btnSubmit.dataset.originalText;
      }
    }
  }
}

// Handler formulario login en modal (index.html)
document.addEventListener('DOMContentLoaded', () => {
  const formModal = document.getElementById('formLoginModal');
  if (formModal) {
    formModal.addEventListener('submit', async function (e) {
      e.preventDefault();
      const usuarioInput = document.getElementById('usuarioModal');
      const passwordInput = document.getElementById('passwordModal');
      const usuario = usuarioInput ? usuarioInput.value : '';
      const password = passwordInput ? passwordInput.value : '';
      await procesarInicioSesion(usuario, password, 'modal', 'login-modal-error');
    });
  }

  // Handler formulario login en login.html
  const formLogin = document.getElementById('formLogin');
  if (formLogin) {
    formLogin.addEventListener('submit', async function (e) {
      e.preventDefault();
      const usuarioInput = document.getElementById('usuario');
      const passwordInput = document.getElementById('password');
      const usuario = usuarioInput ? usuarioInput.value : '';
      const password = passwordInput ? passwordInput.value : '';
      await procesarInicioSesion(usuario, password, 'standalone', 'login-error-msg');
    });
  }

  initRecuperacionPassword();
});

function initRecuperacionPassword() {
  const modalRecuperar = document.getElementById('modal-recuperar');
  if (!modalRecuperar) return;

  const alertBox = document.getElementById('rec-alert');
  const formSolicitar = document.getElementById('formRecuperarSolicitar');
  const formRestablecer = document.getElementById('formRecuperarRestablecer');
  const inputIdentificador = document.getElementById('recIdentificador');
  const resumenCuenta = document.getElementById('recCuentaResumen');
  const btnVolverPaso1 = document.getElementById('btn-rec-volver-paso1');

  let identificadorActual = '';

  const mostrarAlerta = (tipo, texto) => {
    if (!alertBox) return;
    if (!texto) {
      alertBox.className = 'alert d-none py-2 small';
      alertBox.textContent = '';
      return;
    }
    alertBox.className = `alert alert-${tipo} py-2 small`;
    alertBox.textContent = texto;
  };

  const irAPaso1 = () => {
    if (formSolicitar) formSolicitar.classList.remove('d-none');
    if (formRestablecer) {
      formRestablecer.classList.add('d-none');
      formRestablecer.reset();
    }
  };

  const irAPaso2 = (identificador) => {
    identificadorActual = identificador;
    if (resumenCuenta) resumenCuenta.textContent = identificador;
    if (formSolicitar) formSolicitar.classList.add('d-none');
    if (formRestablecer) formRestablecer.classList.remove('d-none');
  };

  document.querySelectorAll('.btn-open-recuperar').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      const modalLogin = document.getElementById('modal-login');
      if (modalLogin) modalLogin.classList.remove('active');
      mostrarAlerta(null, '');
      irAPaso1();
      if (formSolicitar) formSolicitar.reset();
      modalRecuperar.classList.add('active');
    });
  });

  document.querySelectorAll('.btn-close-recuperar').forEach(btn => {
    btn.addEventListener('click', () => {
      modalRecuperar.classList.remove('active');
    });
  });

  modalRecuperar.addEventListener('click', (e) => {
    if (e.target === modalRecuperar) {
      modalRecuperar.classList.remove('active');
    }
  });

  if (btnVolverPaso1) {
    btnVolverPaso1.addEventListener('click', () => {
      mostrarAlerta(null, '');
      irAPaso1();
    });
  }

  if (formSolicitar) {
    formSolicitar.addEventListener('submit', async (e) => {
      e.preventDefault();
      const identificador = inputIdentificador ? inputIdentificador.value.trim() : '';
      if (!identificador) {
        mostrarAlerta('danger', 'Ingresa tu usuario o correo electrónico.');
        return;
      }

      const btn = document.getElementById('btnRecEnviar');
      if (btn) {
        btn.disabled = true;
        btn.dataset.originalText = btn.innerHTML;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Enviando código...';
      }
      mostrarAlerta(null, '');

      try {
        const res = await window.UrbanLookAPI.solicitarRecuperacionPassword(identificador);
        mostrarAlerta('success', (res && res.mensaje) || 'Código enviado a tu correo Gmail.');
        irAPaso2(identificador);
      } catch (err) {
        mostrarAlerta('danger', err.message || 'No se pudo enviar el código de recuperación.');
      } finally {
        if (btn) {
          btn.disabled = false;
          if (btn.dataset.originalText) btn.innerHTML = btn.dataset.originalText;
        }
      }
    });
  }

  if (formRestablecer) {
    formRestablecer.addEventListener('submit', async (e) => {
      e.preventDefault();
      const codigo = document.getElementById('recCodigo')?.value.trim() || '';
      const nuevaPassword = document.getElementById('recNuevaPassword')?.value || '';
      const confirmarPassword = document.getElementById('recConfirmarPassword')?.value || '';

      if (!codigo) {
        mostrarAlerta('danger', 'Ingresa el código recibido en tu correo.');
        return;
      }
      if (nuevaPassword.length < 4) {
        mostrarAlerta('danger', 'La nueva contraseña debe tener al menos 4 caracteres.');
        return;
      }
      if (nuevaPassword !== confirmarPassword) {
        mostrarAlerta('danger', 'Las contraseñas no coinciden.');
        return;
      }

      const btn = document.getElementById('btnRecRestablecer');
      if (btn) {
        btn.disabled = true;
        btn.dataset.originalText = btn.innerHTML;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Actualizando...';
      }
      mostrarAlerta(null, '');

      try {
        const res = await window.UrbanLookAPI.restablecerPassword(identificadorActual, codigo, nuevaPassword);
        mostrarAlerta('success', (res && res.mensaje) || 'Contraseña restablecida correctamente.');
        setTimeout(() => {
          modalRecuperar.classList.remove('active');
          const modalLogin = document.getElementById('modal-login');
          if (modalLogin) modalLogin.classList.add('active');
        }, 1600);
      } catch (err) {
        mostrarAlerta('danger', err.message || 'No se pudo restablecer la contraseña.');
      } finally {
        if (btn) {
          btn.disabled = false;
          if (btn.dataset.originalText) btn.innerHTML = btn.dataset.originalText;
        }
      }
    });
  }
}

function cerrarSesion() {
  localStorage.removeItem('usuarioActivo');
  const isInSubfolder = window.location.pathname.includes('/cliente/')
    || window.location.pathname.includes('/admin/')
    || window.location.pathname.includes('/empleado/');
  if (isInSubfolder) {
    window.location.href = '../index.html';
  } else {
    window.location.reload();
  }
}

window.obtenerUsuarioSesion = obtenerUsuarioSesion;
window.cerrarSesion = cerrarSesion;
