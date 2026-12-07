/*
   URBAN LOOK - JAVASCRIPT PRINCIPAL
   Gestión de vistas, pestañas, modales y selección de citas
  */

function esRolSinAgendamiento() {
  try {
    const raw = localStorage.getItem('usuarioActivo');
    if (!raw) return false;
    const sesion = JSON.parse(raw);
    const rol = (sesion && sesion.rol ? String(sesion.rol) : '').toUpperCase();
    return rol === 'EMPLEADO' || rol === 'ADMIN';
  } catch (e) {
    return false;
  }
}

document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  initServicesFilter();
  initServiceSelection();
  initSubtabs();
  initModals();
  checkSessionStatus();
  checkBackendStatus();
});

async function checkBackendStatus() {
  const statusPill = document.getElementById('backend-status-pill');
  if (window.UrbanLookAPI) {
    const online = await window.UrbanLookAPI.verificarConexionBackend();
    if (statusPill) {
      if (online) {
        statusPill.innerHTML = '<i class="bi bi-circle-fill text-success" style="font-size:0.55rem;"></i> Backend: Online (8080)';
        statusPill.className = 'badge rounded-pill bg-success-subtle border border-success text-success small d-none d-md-inline-flex align-items-center gap-1 py-1 px-2';
      } else {
        statusPill.innerHTML = '<i class="bi bi-circle-fill text-danger" style="font-size:0.55rem;"></i> Backend: Desconectado';
        statusPill.className = 'badge rounded-pill bg-dark border border-danger text-danger small d-none d-md-inline-flex align-items-center gap-1 py-1 px-2';
      }
    }
  }
}

// ---------------------------------------------------------
// 1. NAVEGACIÓN POR PESTAÑAS (TABS)
// ---------------------------------------------------------
function initNavigation() {
  const navLinks = document.querySelectorAll('.nav-link-custom');
  const sections = document.querySelectorAll('.section-panel');
  const heroContent = document.getElementById('hero-banner-content');

  navLinks.forEach(link => {
    link.addEventListener('click', (e) => {
      e.preventDefault();
      const targetId = link.getAttribute('data-target');
      if (targetId === 'section-agendar' && esRolSinAgendamiento()) {
        return;
      }

      // Remover activo de todos los links
      navLinks.forEach(l => l.classList.remove('active'));
      link.classList.add('active');

      // Si selecciona una sección específica
      if (targetId) {
        sections.forEach(sec => sec.classList.remove('active'));
        const targetSec = document.getElementById(targetId);
        if (targetSec) {
          targetSec.classList.add('active');
          // Desplazar suavemente a la sección
          targetSec.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }
    });
  });

  // Botón "AGENDA TU CITA" del Hero
  const heroBtnAgenda = document.getElementById('hero-btn-agenda');
  if (heroBtnAgenda) {
    heroBtnAgenda.addEventListener('click', () => {
      if (esRolSinAgendamiento()) return;
      const agendaTab = document.querySelector('[data-target="section-agendar"]');
      if (agendaTab) agendaTab.click();
    });
  }

  // Logo lleva al Inicio
  const logoBrand = document.querySelector('.logo-brand');
  if (logoBrand) {
    logoBrand.addEventListener('click', (e) => {
      e.preventDefault();
      navLinks.forEach(l => l.classList.remove('active'));
      sections.forEach(sec => sec.classList.remove('active'));
      window.scrollTo({ top: 0, behavior: 'smooth' });
    });
  }
}

// ---------------------------------------------------------
// 2. VITRINA DINÁMICA, BUSCADOR Y FILTROS DE SERVICIOS
// ---------------------------------------------------------
let catalogoServiciosHome = [];
let categoriaActivaHome = 'all';
let textoBusquedaHome = '';
let servicioSeleccionadoHome = null;

async function initServicesFilter() {
  const grid = document.getElementById('services-grid-container');
  const pillsContainer = document.getElementById('servicios-category-pills');
  const searchInput = document.getElementById('servicios-buscador');
  const clearSearchBtn = document.getElementById('btn-limpiar-busqueda-servicios');
  const resetFiltersBtn = document.getElementById('btn-reset-filtros-servicios');

  if (!grid) return;

  const limpiarFiltros = () => {
    categoriaActivaHome = 'all';
    textoBusquedaHome = '';
    if (searchInput) searchInput.value = '';
    if (clearSearchBtn) clearSearchBtn.classList.add('d-none');
    renderizarPillsServiciosHome();
    renderizarTarjetasServiciosHome();
  };

  if (searchInput) {
    searchInput.addEventListener('input', () => {
      textoBusquedaHome = searchInput.value || '';
      if (clearSearchBtn) {
        clearSearchBtn.classList.toggle('d-none', !textoBusquedaHome.trim());
      }
      renderizarTarjetasServiciosHome();
    });
  }

  if (clearSearchBtn) {
    clearSearchBtn.addEventListener('click', () => {
      textoBusquedaHome = '';
      if (searchInput) {
        searchInput.value = '';
        searchInput.focus();
      }
      clearSearchBtn.classList.add('d-none');
      renderizarTarjetasServiciosHome();
    });
  }

  if (resetFiltersBtn) {
    resetFiltersBtn.addEventListener('click', limpiarFiltros);
  }

  try {
    catalogoServiciosHome = (window.UrbanLookAPI ? await window.UrbanLookAPI.obtenerServiciosActivos() : []) || [];
  } catch (err) {
    catalogoServiciosHome = [];
    grid.innerHTML = `
      <div class="col-12 text-center py-4 text-danger">
        <i class="bi bi-exclamation-triangle fs-4 d-block mb-1"></i>
        No se pudieron cargar los servicios desde el servidor.
      </div>
    `;
    return;
  }

  renderizarPillsServiciosHome(pillsContainer);
  renderizarTarjetasServiciosHome();
}

function renderizarPillsServiciosHome() {
  const pillsContainer = document.getElementById('servicios-category-pills');
  if (!pillsContainer) return;

  const categorias = [];
  const vistas = new Set();
  catalogoServiciosHome.forEach(s => {
    const cat = (s.categoria && String(s.categoria).trim()) || 'General';
    const key = window.UrbanLookServiciosUI
      ? window.UrbanLookServiciosUI.normalizarTexto(cat)
      : cat.toLowerCase();
    if (!vistas.has(key)) {
      vistas.add(key);
      categorias.push({ key, label: cat });
    }
  });

  const hayPromos = catalogoServiciosHome.some(s => {
    const calc = window.UrbanLookServiciosUI
      ? window.UrbanLookServiciosUI.calcularPrecio(s)
      : { tienePromo: false };
    return calc.tienePromo;
  });

  pillsContainer.innerHTML = '';

  const crearPill = (valor, etiqueta) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `category-pill-btn${categoriaActivaHome === valor ? ' active' : ''}`;
    btn.textContent = etiqueta;
    btn.addEventListener('click', () => {
      categoriaActivaHome = valor;
      renderizarPillsServiciosHome();
      renderizarTarjetasServiciosHome();
    });
    pillsContainer.appendChild(btn);
  };

  crearPill('all', 'Todos');
  categorias.forEach(c => crearPill(c.key, c.label));
  if (hayPromos) {
    crearPill('promos', 'Promociones');
  }
}

function renderizarTarjetasServiciosHome() {
  const grid = document.getElementById('services-grid-container');
  const emptyState = document.getElementById('servicios-empty-state');
  if (!grid) return;

  const normalizar = window.UrbanLookServiciosUI
    ? (t) => window.UrbanLookServiciosUI.normalizarTexto(t)
    : (t) => String(t || '').toLowerCase().trim();
  const calcularPrecio = window.UrbanLookServiciosUI
    ? (s) => window.UrbanLookServiciosUI.calcularPrecio(s)
    : (s) => ({ tienePromo: false, precioBase: Number(s.precio || 0), precioVigente: Number(s.precio || 0), porcentajeDescuento: 0 });

  const q = normalizar(textoBusquedaHome);
  const ocultarSeleccion = esRolSinAgendamiento();

  const filtrados = catalogoServiciosHome.filter(s => {
    const catKey = normalizar((s.categoria && String(s.categoria).trim()) || 'General');
    const { tienePromo } = calcularPrecio(s);

    if (categoriaActivaHome === 'promos') {
      if (!tienePromo) return false;
    } else if (categoriaActivaHome !== 'all' && catKey !== categoriaActivaHome) {
      return false;
    }

    if (q) {
      const textoServicio = normalizar(`${s.nombre || ''} ${s.descripcion || ''} ${s.categoria || ''}`);
      if (!textoServicio.includes(q)) return false;
    }
    return true;
  });

  grid.innerHTML = '';

  if (filtrados.length === 0) {
    if (emptyState) emptyState.classList.remove('d-none');
    return;
  }

  if (emptyState) emptyState.classList.add('d-none');

  filtrados.forEach(s => {
    const { tienePromo, precioBase, precioVigente, porcentajeDescuento } = calcularPrecio(s);
    const estaSeleccionado = servicioSeleccionadoHome && servicioSeleccionadoHome.id === s.id;

    const col = document.createElement('div');
    col.className = 'col-12 col-md-6 col-lg-4 service-card-item';
    col.innerHTML = `
      <div class="service-card${estaSeleccionado ? ' selected' : ''}">
        ${tienePromo ? `<span class="service-badge-promo">${porcentajeDescuento}% OFF</span>` : ''}
        <h3 class="service-title"></h3>
        <div class="service-meta">
          <span class="service-duration"><i class="bi bi-clock me-1"></i> ${s.duracionMinutos || 30} min</span>
          <div>
            ${tienePromo ? `<span class="service-old-price">$${precioBase.toLocaleString('es-CO')}</span>` : ''}
            <span class="service-price">$${precioVigente.toLocaleString('es-CO')}</span>
          </div>
        </div>
        <p class="service-desc"></p>
        ${ocultarSeleccion ? '' : `<button type="button" class="btn-select-service">${estaSeleccionado ? '✓ Seleccionado' : 'Seleccionar'}</button>`}
      </div>
    `;

    col.querySelector('.service-title').textContent = s.nombre || 'Servicio';
    col.querySelector('.service-desc').textContent = s.descripcion || 'Servicio de peluquería.';

    const btnSel = col.querySelector('.btn-select-service');
    if (btnSel) {
      btnSel.addEventListener('click', (e) => {
        e.stopPropagation();
        if (esRolSinAgendamiento()) {
          alert('Solo los clientes pueden seleccionar servicios para agendar citas.');
          return;
        }
        if (servicioSeleccionadoHome && servicioSeleccionadoHome.id === s.id) {
          servicioSeleccionadoHome = null;
        } else {
          servicioSeleccionadoHome = {
            id: s.id,
            name: s.nombre,
            price: precioVigente
          };
        }
        actualizarBarraServicioSeleccionado();
        renderizarTarjetasServiciosHome();
      });
    }

    grid.appendChild(col);
  });
}

// ---------------------------------------------------------
// 3. SELECCIÓN DE SERVICIO (1 POR CITA) Y BARRA FLOTANTE
// ---------------------------------------------------------
function actualizarBarraServicioSeleccionado() {
  const floatingBar = document.getElementById('floating-cart-bar');
  const countLabel = document.getElementById('cart-service-count');
  const totalLabel = document.getElementById('cart-total-price');

  if (!floatingBar) return;
  if (servicioSeleccionadoHome && !esRolSinAgendamiento()) {
    countLabel.textContent = `Servicio: ${servicioSeleccionadoHome.name}`;
    totalLabel.textContent = `$${Number(servicioSeleccionadoHome.price || 0).toLocaleString('es-CO')}`;
    floatingBar.classList.add('visible');
  } else {
    floatingBar.classList.remove('visible');
  }
}

function initServiceSelection() {
  const btnNext = document.getElementById('cart-btn-next');

  if (btnNext) {
    btnNext.addEventListener('click', () => {
      if (esRolSinAgendamiento()) {
        alert('Solo los clientes pueden agendar citas.');
        return;
      }
      const user = localStorage.getItem('usuarioActivo');
      if (!user) {
        openModal('modal-login');
        return;
      }
      if (servicioSeleccionadoHome && servicioSeleccionadoHome.id) {
        window.location.href = `./cliente/agendar.html?servicio=${servicioSeleccionadoHome.id}`;
        return;
      }
      const agendaTab = document.querySelector('[data-target="section-agendar"]');
      if (agendaTab) agendaTab.click();
    });
  }
}

// ---------------------------------------------------------
// 4. SUBPESTAÑAS QUIÉNES SOMOS (HISTORIA Y RESEÑAS)
// ---------------------------------------------------------
function initSubtabs() {
  const subtabBtns = document.querySelectorAll('.subtab-btn');
  const subtabPanels = document.querySelectorAll('.subtab-content');

  subtabBtns.forEach(btn => {
    btn.addEventListener('click', () => {
      subtabBtns.forEach(b => b.classList.remove('active'));
      btn.classList.add('active');

      const targetId = btn.getAttribute('data-subtab');
      subtabPanels.forEach(panel => {
        panel.style.display = panel.id === targetId ? 'block' : 'none';
      });
    });
  });
}

// ---------------------------------------------------------
// 5. GESTIÓN DE MODALES
// ---------------------------------------------------------
function initModals() {
  // Botones para abrir login
  document.querySelectorAll('.btn-open-login').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      closeModal('modal-registro');
      openModal('modal-login');
    });
  });

  // Botones para abrir registro
  document.querySelectorAll('.btn-open-registro').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      closeModal('modal-login');
      openModal('modal-registro');
    });
  });

  // Botones de cierre (X)
  document.querySelectorAll('.btn-close-modal').forEach(btn => {
    btn.addEventListener('click', () => {
      const modal = btn.closest('.modal-backdrop-custom');
      if (modal) modal.classList.remove('active');
    });
  });

  // Cerrar al dar clic fuera de la tarjeta modal
  document.querySelectorAll('.modal-backdrop-custom').forEach(modal => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) {
        modal.classList.remove('active');
      }
    });
  });

  // Alternar visibilidad de contraseña
  document.querySelectorAll('.btn-toggle-pwd').forEach(btn => {
    btn.addEventListener('click', () => {
      const targetInput = document.getElementById(btn.getAttribute('data-input'));
      if (targetInput) {
        targetInput.type = targetInput.type === 'password' ? 'text' : 'password';
      }
    });
  });

  // Formulario de Registro Público (Conectado con Spring Boot /api/auth/registro)
  const formRegistro = document.getElementById('formRegistro');
  if (formRegistro) {
    formRegistro.addEventListener('submit', async (e) => {
      e.preventDefault();

      const alertBox = document.getElementById('registro-modal-alert');
      const mostrarAlertaModal = (tipo, texto) => {
        if (alertBox) {
          alertBox.className = `alert alert-${tipo} py-2 small`;
          alertBox.textContent = texto;
        } else {
          alert(texto);
        }
      };

      if (alertBox) alertBox.className = 'alert d-none py-2 small';

      const nombre = document.getElementById('regNombre')?.value.trim() || '';
      const apellido = document.getElementById('regApellido')?.value.trim() || '';
      const identification = document.getElementById('regDocumento')?.value.trim() || '';
      const correo = document.getElementById('regEmail')?.value.trim() || '';
      const user = document.getElementById('regUser')?.value.trim() || '';
      const password = document.getElementById('regPassword')?.value || '';
      const passwordVerify = document.getElementById('regPasswordVerify')?.value || '';

      if (!user || user.length < 3 || /\s/.test(user)) {
        mostrarAlertaModal('danger', 'El campo Usuario debe tener al menos 3 caracteres y no contener espacios.');
        return;
      }

      if (password.length < 4) {
        mostrarAlertaModal('danger', 'La contraseña debe tener al menos 4 caracteres.');
        return;
      }

      if (password !== passwordVerify) {
        mostrarAlertaModal('danger', 'Las contraseñas no coinciden.');
        return;
      }

      const nuevoUsuario = {
        nombre: nombre,
        apellido: apellido,
        identification: identification,
        correo: correo,
        user: user,
        password: password
      };

      const btnSubmit = formRegistro.querySelector('button[type="submit"]');
      if (btnSubmit) {
        btnSubmit.disabled = true;
        btnSubmit.dataset.originalText = btnSubmit.innerHTML;
        btnSubmit.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Registrando...';
      }

      try {
        if (!window.UrbanLookAPI) {
          throw new Error('Cliente API no disponible.');
        }
        await window.UrbanLookAPI.registrarClientePublico(nuevoUsuario);
        formRegistro.reset();
        alert(`✅ ¡Cuenta creada exitosamente!\n\nBienvenido ${nombre} ${apellido} (@${user}). Ahora puedes iniciar sesión con tu usuario o correo.`);
        closeModal('modal-registro');
        openModal('modal-login');
      } catch (err) {
        console.error('[Error de registro]', err.message);
        mostrarAlertaModal('danger', err.message || 'No se pudo registrar la cuenta.');
      } finally {
        if (btnSubmit) {
          btnSubmit.disabled = false;
          if (btnSubmit.dataset.originalText) {
            btnSubmit.innerHTML = btnSubmit.dataset.originalText;
          }
        }
      }
    });
  }

  // Formulario de Contacto
  const formContacto = document.getElementById('formContacto');
  if (formContacto) {
    formContacto.addEventListener('submit', (e) => {
      e.preventDefault();
      alert('¡Gracias por escribirnos! Tu mensaje ha sido recibido.');
      formContacto.reset();
    });
  }
}

function openModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.add('active');
}

function closeModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.remove('active');
}

// ---------------------------------------------------------
// 6. ESTADO DE SESIÓN (LOGIN / PERFIL)
// ---------------------------------------------------------
function checkSessionStatus() {
  const userJson = localStorage.getItem('usuarioActivo');
  const btnLoginHeader = document.getElementById('header-btn-login');
  const userProfileDropdown = document.getElementById('header-user-profile');
  const userNameDisplay = document.getElementById('display-user-name');
  const userRoleBadge = document.getElementById('display-user-role');
  const panelAdminLink = document.getElementById('dropdown-link-admin');
  const panelEmpleadoLink = document.getElementById('dropdown-link-empleado');
  const agendarDropdownLink = document.getElementById('dropdown-link-agendar');
  const navItemAgendar = document.getElementById('nav-item-agendar');
  const heroBtnAgenda = document.getElementById('hero-btn-agenda');
  const sectionAgendar = document.getElementById('section-agendar');
  const floatingCartBar = document.getElementById('floating-cart-bar');

  const ocultarAgendamiento = esRolSinAgendamiento();
  if (agendarDropdownLink) agendarDropdownLink.style.display = ocultarAgendamiento ? 'none' : 'flex';
  if (navItemAgendar) navItemAgendar.style.display = ocultarAgendamiento ? 'none' : '';
  if (heroBtnAgenda) heroBtnAgenda.style.display = ocultarAgendamiento ? 'none' : '';
  if (sectionAgendar && ocultarAgendamiento) {
    sectionAgendar.classList.remove('active');
    sectionAgendar.style.display = 'none';
  }
  if (floatingCartBar && ocultarAgendamiento) {
    floatingCartBar.classList.remove('visible');
    floatingCartBar.style.display = 'none';
  }
  if (ocultarAgendamiento) {
    document.querySelectorAll('.btn-select-service, .js-btn-agendar-emp').forEach(btn => {
      btn.style.display = 'none';
    });
  }

  if (userJson) {
    try {
      const user = JSON.parse(userJson);
      const rol = (user.rol || 'CLIENTE').toUpperCase();
      if (btnLoginHeader) btnLoginHeader.style.display = 'none';
      if (userProfileDropdown) userProfileDropdown.style.display = 'flex';
      if (userNameDisplay) userNameDisplay.textContent = user.usuario || 'Usuario';
      if (userRoleBadge) userRoleBadge.textContent = rol;

      if (panelAdminLink) {
        panelAdminLink.style.display = rol === 'ADMIN' ? 'flex' : 'none';
      }
      if (panelEmpleadoLink) {
        panelEmpleadoLink.style.display = rol === 'EMPLEADO' ? 'flex' : 'none';
      }
    } catch (err) {
      console.error(err);
    }
  } else {
    if (btnLoginHeader) btnLoginHeader.style.display = 'inline-flex';
    if (userProfileDropdown) userProfileDropdown.style.display = 'none';
  }

  // Toggle dropdown del perfil
  const btnAvatar = document.getElementById('btn-toggle-profile-menu');
  const menuDropdown = document.getElementById('profile-menu-dropdown');
  if (btnAvatar && menuDropdown) {
    btnAvatar.addEventListener('click', (e) => {
      e.stopPropagation();
      menuDropdown.classList.toggle('active');
    });
    document.addEventListener('click', () => {
      menuDropdown.classList.remove('active');
    });
  }
}

// Función global para cerrar sesión
window.cerrarSesion = function () {
  localStorage.removeItem('usuarioActivo');
  window.location.reload();
};
