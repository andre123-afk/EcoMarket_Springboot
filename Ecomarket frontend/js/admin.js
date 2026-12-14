'use strict';
// Panel admin. Solo envía formularios y muestra resultados: validaciones, reglas de borrado y
// transiciones de pedidos las decide Spring Boot (los errores llegan como ProblemDetail).
// S08: requiere inicio de sesión JWT (token guardado solo en memoria de la pestaña).
const $ = id => document.getElementById(id);

function aviso(texto, esError = false) {
    $('aviso').textContent = texto;
    $('aviso').classList.toggle('error', esError);
}

function celda(fila, valor) {
    const td = document.createElement('td');
    if (valor instanceof Node) td.append(valor); else td.textContent = valor;
    fila.append(td);
    return td;
}

function boton(texto, clase, accion) {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = 'boton boton-mini ' + clase;
    b.textContent = texto;
    b.addEventListener('click', accion);
    return b;
}

// ---------- pestañas (solo interfaz) ----------
document.querySelectorAll('.pestanas [data-panel]').forEach(pestana => {
    pestana.addEventListener('click', () => {
        document.querySelectorAll('.pestanas [data-panel]').forEach(p => {
            p.setAttribute('aria-selected', String(p === pestana));
            $(p.dataset.panel).hidden = p !== pestana;
        });
        aviso('');
        if (pestana.dataset.panel === 'panel-pedidos') cargarPedidos();
        if (pestana.dataset.panel === 'panel-mensajes') cargarMensajes();
    });
});

// ---------- productos ----------
async function cargarProductos() {
    const productos = await Eco.api('/api/products');
    $('contador-productos').textContent = '(' + productos.length + ')';
    $('tabla-productos').replaceChildren();
    productos.forEach(p => {
        const fila = document.createElement('tr');
        [p.id, p.name, p.category.name, Eco.dinero.format(p.price), p.stock, p.available ? 'Sí' : 'No']
            .forEach(v => celda(fila, v));
        const acciones = celda(fila, '');
        acciones.className = 'acciones';
        acciones.append(boton('Editar', 'boton-secundario', () => editarProducto(p.id)), ' ',
            boton('Eliminar', 'boton-peligro', () => eliminarProducto(p)));
        $('tabla-productos').append(fila);
    });
}

async function editarProducto(id) {
    try {
        const p = await Eco.api('/api/products/' + id);
        $('producto-id').value = p.id;
        $('nombre').value = p.name;
        $('descripcion').value = p.description || '';
        $('precio').value = p.price;
        $('stock').value = p.stock;
        $('categoria').value = p.category.id;
        $('imagen').value = p.imageUrl || '';
        $('disponible').checked = p.available;
        $('titulo-form').textContent = 'Editar producto #' + p.id;
        $('boton-guardar').textContent = 'Guardar cambios';
        $('boton-cancelar').hidden = false;
        $('nombre').focus();
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

function limpiarFormulario() {
    $('form-producto').reset();
    $('producto-id').value = '';
    $('titulo-form').textContent = 'Nuevo producto';
    $('boton-guardar').textContent = 'Crear producto';
    $('boton-cancelar').hidden = true;
}

async function eliminarProducto(p) {
    if (!confirm('¿Eliminar "' + p.name + '"?')) return;
    try {
        await Eco.api('/api/products/' + p.id, {method: 'DELETE'});
        aviso('Producto eliminado.');
        if ($('producto-id').value === String(p.id)) limpiarFormulario();
        await cargarProductos();
    } catch (e) {
        aviso(Eco.mensajeError(e), true); // Ej. 409: sigue publicado o tiene pedidos.
    }
}

$('form-producto').addEventListener('submit', async e => {
    e.preventDefault();
    const id = $('producto-id').value;
    const cuerpo = {
        name: $('nombre').value,
        description: $('descripcion').value,
        price: $('precio').value === '' ? null : Number($('precio').value),
        stock: $('stock').value === '' ? null : Number($('stock').value),
        available: $('disponible').checked,
        imageUrl: $('imagen').value,
        categoryId: $('categoria').value === '' ? null : Number($('categoria').value)
    };
    try {
        const guardado = await Eco.enviarJson(id ? '/api/products/' + id : '/api/products', id ? 'PUT' : 'POST', cuerpo);
        aviso(id ? 'Producto #' + guardado.id + ' actualizado.' : 'Producto #' + guardado.id + ' creado.');
        limpiarFormulario();
        await cargarProductos();
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
    }
});

$('boton-cancelar').addEventListener('click', () => { limpiarFormulario(); aviso(''); });

// ---------- categorías ----------
async function cargarCategorias() {
    const categorias = await Eco.api('/api/categories');
    $('categoria').replaceChildren(...categorias.map(c => new Option(c.name, c.id)));
    $('tabla-categorias').replaceChildren();
    categorias.forEach(c => {
        const fila = document.createElement('tr');
        celda(fila, c.id);
        celda(fila, c.name);
        celda(fila, boton('Eliminar', 'boton-peligro', async () => {
            if (!confirm('¿Eliminar la categoría "' + c.name + '"?')) return;
            try {
                await Eco.api('/api/categories/' + c.id, {method: 'DELETE'});
                aviso('Categoría eliminada.');
                await cargarCategorias();
            } catch (e) {
                aviso(Eco.mensajeError(e), true); // 409 si tiene productos.
            }
        }));
        $('tabla-categorias').append(fila);
    });
}

$('form-categoria').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const c = await Eco.enviarJson('/api/categories', 'POST', {name: $('nombre-categoria').value});
        aviso('Categoría "' + c.name + '" creada.');
        $('nombre-categoria').value = '';
        await cargarCategorias();
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
    }
});

// ---------- pedidos ----------
const ETIQUETA_ACCION = {ENVIADO: 'Marcar enviado', ENTREGADO: 'Marcar entregado', CANCELADO: 'Cancelar'};

async function cargarPedidos() {
    try {
        const estado = $('filtro-estado').value;
        const pedidos = await Eco.api('/api/orders' + (estado ? '?status=' + estado : ''));
        $('contador-pedidos').textContent = '(' + pedidos.length + ')';
        $('tabla-pedidos').replaceChildren();
        if (!pedidos.length) {
            const fila = document.createElement('tr');
            celda(fila, 'No hay pedidos con este filtro.').colSpan = 7;
            $('tabla-pedidos').append(fila);
        }
        pedidos.forEach(p => {
            const fila = document.createElement('tr');
            const enlace = document.createElement('a');
            enlace.href = 'pedido.html?id=' + p.id;
            enlace.textContent = '#' + p.id;
            celda(fila, enlace);
            celda(fila, Eco.fecha.format(new Date(p.createdAt)));
            celda(fila, p.customerName + ' · ' + p.customerEmail);
            celda(fila, Eco.dinero.format(p.total));
            celda(fila, p.payment ? (Eco.METODOS[p.payment.method] || p.payment.method) + ' · ' + p.payment.reference : '—');
            const insignia = document.createElement('span');
            insignia.className = 'estado-pedido estado-' + p.status;
            insignia.textContent = Eco.ESTADOS[p.status];
            celda(fila, insignia);
            // Los botones salen de nextStatuses: el servidor dice qué transiciones son válidas.
            const acciones = celda(fila, '');
            acciones.className = 'acciones';
            p.nextStatuses.forEach(siguiente => {
                acciones.append(boton(ETIQUETA_ACCION[siguiente] || siguiente,
                    siguiente === 'CANCELADO' ? 'boton-peligro' : 'boton-principal',
                    () => cambiarEstado(p.id, siguiente)), ' ');
            });
            $('tabla-pedidos').append(fila);
        });
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

async function cambiarEstado(id, estado) {
    if (estado === 'CANCELADO' && !confirm('¿Cancelar el pedido #' + id + '? Se devolverá el stock.')) return;
    try {
        await Eco.enviarJson('/api/orders/' + id + '/status', 'PUT', {status: estado});
        aviso('Pedido #' + id + ': ' + Eco.ESTADOS[estado] + '.');
        await cargarPedidos();
        await cargarProductos(); // El stock pudo cambiar al cancelar.
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

$('filtro-estado').addEventListener('change', cargarPedidos);

// ---------- mensajes ----------
async function cargarMensajes() {
    try {
        const mensajes = await Eco.api('/api/messages');
        $('tabla-mensajes').replaceChildren();
        if (!mensajes.length) {
            const fila = document.createElement('tr');
            celda(fila, 'Todavía no hay mensajes.').colSpan = 4;
            $('tabla-mensajes').append(fila);
        }
        mensajes.forEach(m => {
            const fila = document.createElement('tr');
            celda(fila, Eco.fecha.format(new Date(m.createdAt)));
            celda(fila, m.name);
            celda(fila, m.email);
            celda(fila, m.message).className = 'mensaje-texto';
            $('tabla-mensajes').append(fila);
        });
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

// ---------- sesión JWT (S08) ----------
function cerrarSesion(mensaje = '') {
    window.EcoAuth.token = null;
    $('admin-panel').hidden = true;
    $('panel-login').hidden = false;
    $('login-error').textContent = mensaje;
    $('identidad-admin').textContent = '';
    $('login-clave').value = '';
    aviso('');
}

window.EcoAuth.onUnauthorized = cerrarSesion;

$('boton-salir').addEventListener('click', () => {
    cerrarSesion('Sesión cerrada en esta pestaña.');
});

$('form-login').addEventListener('submit', async e => {
    e.preventDefault();
    const botonLogin = $('boton-login');
    if (botonLogin.disabled) return;
    botonLogin.disabled = true;
    $('login-error').textContent = '';
    try {
        const res = await Eco.enviarJson('/api/auth/login', 'POST', {
            username: $('login-usuario').value,
            password: $('login-clave').value
        });
        window.EcoAuth.token = res.accessToken;
        // Consultamos una ruta protegida: no decodificamos el JWT en el navegador.
        const user = await Eco.api('/api/auth/me');
        const roles = Array.isArray(user.roles) ? user.roles : [];
        if (!roles.includes('ADMIN')) {
            cerrarSesion('Acceso solo para administradores (rol actual: ' + (roles.join(', ') || 'ninguno') + ').');
            return;
        }
        $('login-clave').value = '';
        $('identidad-admin').textContent = 'Sesión de ' + user.username + ' (' + roles.join(', ') + ')';
        $('panel-login').hidden = true;
        $('admin-panel').hidden = false;
        aviso('Sesión iniciada. Ya puedes administrar EcoMarket.');
        await cargarCategorias();
        await cargarProductos();
    } catch (err) {
        cerrarSesion(Eco.mensajeError(err));
    } finally {
        botonLogin.disabled = false;
    }
});
