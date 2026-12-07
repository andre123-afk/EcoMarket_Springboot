'use strict';
// Este archivo NO filtra, NO busca y NO valida: solo pide los datos a Spring Boot y los pinta.
// Cada filtro es un endpoint distinto de la API (como en la demo S04) y son independientes:
//   Todas          -> GET /api/products
//   Una categoría  -> GET /api/products?categoryId=ID
//   Solo en stock  -> GET /api/products/available
//   Precio máximo  -> GET /api/products/by-price?maxPrice=N
// Spring Boot sirve esta página y la API desde el mismo origen (localhost:8081): no hace falta CORS.
const $ = id => document.getElementById(id);
const dinero = new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'});

async function api(ruta) {
    const respuesta = await fetch(ruta);
    if (!respuesta.ok) {
        const mensajes = {400: 'El filtro no es válido.', 404: 'No encontramos lo que buscabas.'};
        throw new Error(mensajes[respuesta.status] || 'Error del servidor (HTTP ' + respuesta.status + ').');
    }
    return respuesta.json();
}

function mostrarEstado(texto, esError = false) {
    $('estado-catalogo').textContent = texto;
    $('estado-catalogo').classList.toggle('error', esError);
}

// Marca como activo solo el botón pulsado (los filtros no se combinan).
function marcarActivo(boton) {
    document.querySelectorAll('.etiqueta-filtro').forEach(b => b.classList.remove('activo'));
    if (boton) boton.classList.add('activo');
}

async function cargarCategorias() {
    try {
        const categorias = await api('/api/categories');
        categorias.forEach(c => {
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'etiqueta-filtro';
            boton.dataset.categoryId = c.id;
            boton.textContent = c.name;
            $('lista-categorias').append(boton);
        });
    } catch (e) {
        mostrarEstado('No se pudieron cargar las categorías.', true);
    }
}

async function cargarProductos(ruta, titulo) {
    $('titulo-catalogo').textContent = titulo;
    $('rejilla').setAttribute('aria-busy', 'true');
    try {
        const productos = await api(ruta);
        pintar(productos);
        mostrarEstado(productos.length
            ? productos.length + (productos.length === 1 ? ' producto' : ' productos')
            : 'No hay productos con este filtro.');
    } catch (e) {
        $('rejilla').replaceChildren();
        mostrarEstado(e instanceof TypeError
            ? 'No hay conexión con la API. ¿Está corriendo Spring Boot?'
            : e.message, true);
    } finally {
        $('rejilla').setAttribute('aria-busy', 'false');
    }
}

function pintar(productos) {
    $('rejilla').replaceChildren();
    productos.forEach(p => {
        const tarjeta = $('plantilla-tarjeta').content.cloneNode(true);
        const etiqueta = tarjeta.querySelector('.etiqueta-tarjeta');
        etiqueta.textContent = p.available ? 'En Stock' : 'Agotado';
        etiqueta.classList.add(p.available ? 'en-stock' : 'sin-stock');
        const img = tarjeta.querySelector('img');
        img.src = p.imageUrl || '/img/icons/logo.jpeg';
        img.alt = p.name;
        // textContent (no innerHTML) para que un nombre con HTML no se ejecute.
        tarjeta.querySelector('.categoria-tarjeta').textContent = p.category ? p.category.name : '';
        tarjeta.querySelector('h3').textContent = p.name;
        tarjeta.querySelector('.descripcion-tarjeta').textContent = p.description || '';
        tarjeta.querySelector('.precio-producto').textContent = dinero.format(p.price);
        $('rejilla').append(tarjeta);
    });
}

// Un solo listener para todos los botones de categoría.
$('lista-categorias').addEventListener('click', e => {
    const boton = e.target.closest('[data-category-id]');
    if (!boton) return;
    marcarActivo(boton);
    const id = boton.dataset.categoryId;
    cargarProductos(id ? '/api/products?categoryId=' + encodeURIComponent(id) : '/api/products',
        id ? boton.textContent : 'Todos nuestros productos');
});

$('filtro-stock').addEventListener('click', () => {
    marcarActivo($('filtro-stock'));
    cargarProductos('/api/products/available', 'Productos en stock');
});

$('form-precio').addEventListener('submit', e => {
    e.preventDefault();
    marcarActivo(null);
    // El valor se envía tal cual: si no es válido, Spring Boot responde 400.
    const precio = $('precio-maximo').value;
    cargarProductos('/api/products/by-price?maxPrice=' + encodeURIComponent(precio),
        'Hasta ' + precio + ' USD');
});

cargarCategorias();
cargarProductos('/api/products', 'Todos nuestros productos');
