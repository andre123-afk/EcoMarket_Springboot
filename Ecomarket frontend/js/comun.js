'use strict';
// Utilidades compartidas por todas las páginas.
// El carrito del navegador guarda SOLO { productId, quantity }. Precios, stock, envío y
// totales los calcula Spring Boot (POST /api/cart/quote y POST /api/orders).
// S08: token JWT en memoria de la pestaña (no localStorage, sessionStorage ni cookies).
window.EcoAuth = {
    token: null,
    onUnauthorized: null
};

const Eco = (() => {
    const API_BASE = location.origin === 'http://localhost:8081' ? '' : 'http://localhost:8081';
    // Carpeta raíz del frontend, calculada desde la ubicación de js/comun.js.
    const RAIZ = new URL('..', document.currentScript.src);
    const CLAVE_CARRITO = 'ecomarket-carrito';
    const dinero = new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'});
    const fecha = new Intl.DateTimeFormat('es-CO', {dateStyle: 'medium', timeStyle: 'short'});

    // fetch + lectura de errores ProblemDetail (S07/S09): usa "detail" y, si existe, "errors" por campo.
    async function api(ruta, opciones = {}) {
        const headers = new Headers(opciones.headers || {});
        if (window.EcoAuth && window.EcoAuth.token && ruta !== '/api/auth/login') {
            headers.set('Authorization', 'Bearer ' + window.EcoAuth.token);
        }
        const respuesta = await fetch(API_BASE + ruta, {...opciones, headers});
        if (respuesta.status === 401 && ruta !== '/api/auth/login'
                && window.EcoAuth && typeof window.EcoAuth.onUnauthorized === 'function') {
            window.EcoAuth.onUnauthorized('Tu sesión no es válida o expiró. Inicia sesión nuevamente.');
        }
        if (!respuesta.ok) {
            let problema = null;
            try { problema = await respuesta.json(); } catch (e) { /* sin cuerpo JSON */ }
            let mensaje = problema && problema.detail
                ? problema.detail : 'No se pudo completar la operación (HTTP ' + respuesta.status + ').';
            if (problema && problema.errors) {
                const detalles = Object.values(problema.errors).flat();
                if (detalles.length) mensaje += ' ' + detalles.join(' · ');
            }
            const error = new Error(mensaje);
            error.status = respuesta.status;
            throw error;
        }
        return respuesta.status === 204 ? null : respuesta.json();
    }

    function enviarJson(ruta, metodo, cuerpo) {
        return api(ruta, {
            method: metodo,
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(cuerpo)
        });
    }

    function mensajeError(e) {
        return e instanceof TypeError ? 'No hay conexión con la API. ¿Está corriendo Spring Boot?' : e.message;
    }

    // La BD guarda rutas como /img/products/P6.jpg: se resuelven desde la carpeta del frontend.
    function imagen(ruta) {
        return new URL((ruta || 'img/icons/logo.jpeg').replace(/^\/+/, ''), RAIZ).href;
    }

    // ---------- carrito (solo IDs y cantidades) ----------
    function leerCarrito() {
        try {
            const datos = JSON.parse(localStorage.getItem(CLAVE_CARRITO));
            return Array.isArray(datos) ? datos : [];
        } catch (e) {
            return [];
        }
    }

    function guardarCarrito(items) {
        localStorage.setItem(CLAVE_CARRITO, JSON.stringify(items));
        actualizarContador();
    }

    function agregarAlCarrito(productId, cantidad = 1) {
        const items = leerCarrito();
        const existente = items.find(i => i.productId === productId);
        if (existente) existente.quantity = Math.min(99, existente.quantity + cantidad);
        else items.push({productId, quantity: cantidad});
        guardarCarrito(items);
    }

    function cambiarCantidad(productId, cantidad) {
        const items = leerCarrito()
            .map(i => i.productId === productId ? {productId, quantity: Math.min(99, cantidad)} : i)
            .filter(i => i.quantity > 0);
        guardarCarrito(items);
    }

    function quitarDelCarrito(productId) {
        guardarCarrito(leerCarrito().filter(i => i.productId !== productId));
    }

    function vaciarCarrito() {
        guardarCarrito([]);
    }

    function actualizarContador() {
        const unidades = leerCarrito().reduce((suma, i) => suma + i.quantity, 0);
        document.querySelectorAll('.contador-carrito').forEach(e => { e.textContent = unidades; });
    }

    // Aviso flotante breve (por ejemplo "Añadido al carrito").
    function notificar(texto, esError = false) {
        let caja = document.getElementById('notificacion');
        if (!caja) {
            caja = document.createElement('div');
            caja.id = 'notificacion';
            caja.className = 'notificacion';
            caja.setAttribute('role', 'status');
            caja.setAttribute('aria-live', 'polite');
            document.body.append(caja);
        }
        caja.textContent = texto;
        caja.classList.toggle('error', esError);
        caja.classList.add('visible');
        clearTimeout(caja.temporizador);
        caja.temporizador = setTimeout(() => caja.classList.remove('visible'), 2600);
    }

    // Etiquetas legibles para los valores que devuelve la API.
    const ESTADOS = {
        PENDIENTE: 'Pendiente de pago', PAGADO: 'Pagado', ENVIADO: 'Enviado',
        ENTREGADO: 'Entregado', CANCELADO: 'Cancelado'
    };
    const METODOS = {TARJETA: 'Tarjeta (simulado)', PSE: 'PSE', NEQUI: 'Nequi', CONTRA_ENTREGA: 'Contra entrega'};

    document.addEventListener('DOMContentLoaded', actualizarContador);

    return {
        api, enviarJson, imagen, mensajeError, dinero, fecha, notificar, ESTADOS, METODOS,
        leerCarrito, agregarAlCarrito, cambiarCantidad, quitarDelCarrito, vaciarCarrito, actualizarContador
    };
})();
