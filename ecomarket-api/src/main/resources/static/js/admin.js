'use strict';
// Panel para probar el CRUD de la API (POST, PUT, DELETE) desde el navegador.
const $ = id => document.getElementById(id);
const dinero = new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'});

async function api(ruta, opciones = {}) {
    const respuesta = await fetch(ruta, opciones);
    if (!respuesta.ok) {
        const mensajes = {
            400: 'Revisa los campos: nombre, precio (> 0), disponibilidad y categoría son obligatorios.',
            404: 'El producto o la categoría ya no existe. Recarga la lista.',
            409: 'Conflicto con los datos actuales (nombre repetido o categoría con productos).'
        };
        throw new Error(mensajes[respuesta.status] || 'Error HTTP ' + respuesta.status);
    }
    // DELETE responde 204 sin cuerpo: no intentamos leer JSON.
    return respuesta.status === 204 ? null : respuesta.json();
}

function aviso(texto, esError = false) {
    $('aviso').textContent = texto;
    $('aviso').classList.toggle('error', esError);
}

function error(e) {
    return e instanceof TypeError ? 'No hay conexión con la API. ¿Está corriendo Spring Boot?' : e.message;
}

async function cargarCategorias() {
    const categorias = await api('/api/categories');
    $('categoria').replaceChildren();
    categorias.forEach(c => $('categoria').append(new Option(c.name, c.id)));
}

async function cargarProductos() {
    const productos = await api('/api/products');
    $('contador').textContent = '(' + productos.length + ')';
    $('cuerpo-tabla').replaceChildren();
    productos.forEach(p => {
        const fila = document.createElement('tr');
        [p.id, p.name, p.category.name, dinero.format(p.price), p.available ? 'Sí' : 'No'].forEach(valor => {
            const celda = document.createElement('td');
            celda.textContent = valor;
            fila.append(celda);
        });
        const acciones = document.createElement('td');
        acciones.className = 'acciones';
        const editar = document.createElement('button');
        editar.className = 'boton boton-secundario';
        editar.textContent = 'Editar';
        editar.addEventListener('click', () => editarProducto(p.id));
        const borrar = document.createElement('button');
        borrar.className = 'boton boton-peligro';
        borrar.textContent = 'Eliminar';
        borrar.addEventListener('click', () => eliminarProducto(p));
        acciones.append(editar, ' ', borrar);
        fila.append(acciones);
        $('cuerpo-tabla').append(fila);
    });
}

// GET /api/products/{id} y llena el formulario.
async function editarProducto(id) {
    try {
        const p = await api('/api/products/' + id);
        $('producto-id').value = p.id;
        $('nombre').value = p.name;
        $('descripcion').value = p.description || '';
        $('precio').value = p.price;
        $('categoria').value = p.category.id;
        $('imagen').value = p.imageUrl || '';
        $('disponible').checked = p.available;
        $('titulo-form').textContent = 'Editar producto #' + p.id;
        $('boton-guardar').textContent = 'Guardar cambios';
        $('boton-cancelar').hidden = false;
        aviso('');
        $('nombre').focus();
    } catch (e) {
        aviso(error(e), true);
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
    if (!window.confirm('¿Eliminar "' + p.name + '"?')) return;
    try {
        await api('/api/products/' + p.id, {method: 'DELETE'});
        aviso('Producto eliminado (204 No Content).');
        if ($('producto-id').value === String(p.id)) limpiarFormulario();
        await cargarProductos();
    } catch (e) {
        aviso(error(e), true);
    }
}

$('form-producto').addEventListener('submit', async e => {
    e.preventDefault();
    const id = $('producto-id').value;
    // Mismo formato que ProductRequest en Java.
    const cuerpo = {
        name: $('nombre').value,
        description: $('descripcion').value,
        price: $('precio').value === '' ? null : Number($('precio').value),
        available: $('disponible').checked,
        imageUrl: $('imagen').value,
        categoryId: Number($('categoria').value)
    };
    try {
        const guardado = await api(id ? '/api/products/' + id : '/api/products', {
            method: id ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(cuerpo)
        });
        aviso(id ? 'Producto #' + guardado.id + ' actualizado (200 OK).'
                 : 'Producto #' + guardado.id + ' creado (201 Created).');
        limpiarFormulario();
        await cargarProductos();
    } catch (e) {
        aviso(error(e), true);
    }
});

$('boton-cancelar').addEventListener('click', () => { limpiarFormulario(); aviso(''); });

$('form-categoria').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const c = await api('/api/categories', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({name: $('nombre-categoria').value})
        });
        aviso('Categoría "' + c.name + '" creada (201 Created).');
        $('nombre-categoria').value = '';
        await cargarCategorias();
    } catch (e) {
        aviso(error(e), true);
    }
});

(async () => {
    try {
        await cargarCategorias();
        await cargarProductos();
    } catch (e) {
        aviso(error(e), true);
    }
})();
