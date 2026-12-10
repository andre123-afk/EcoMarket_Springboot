'use strict';
// Catálogo. Este archivo NO filtra, NO busca y NO decide si algo se puede comprar:
// pide los datos a Spring Boot y los pinta. Cada filtro es un endpoint distinto:
//   Todas          -> GET /api/products
//   Una categoría  -> GET /api/products?categoryId=ID
//   Solo en stock  -> GET /api/products/available
//   Precio máximo  -> GET /api/products/by-price?maxPrice=N
const $ = id => document.getElementById(id);

function marcarActivo(boton) {
    document.querySelectorAll('.etiqueta-filtro').forEach(b => b.classList.remove('activo'));
    if (boton) boton.classList.add('activo');
}

async function cargarCategorias() {
    try {
        const categorias = await Eco.api('/api/categories');
        categorias.forEach(c => {
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'etiqueta-filtro';
            boton.dataset.categoryId = c.id;
            boton.textContent = c.name;
            $('lista-categorias').append(boton);
        });
    } catch (e) {
        $('estado-catalogo').textContent = 'No se pudieron cargar las categorías.';
    }
}

async function cargarProductos(ruta, titulo) {
    $('titulo-catalogo').textContent = titulo;
    $('rejilla').setAttribute('aria-busy', 'true');
    $('estado-catalogo').classList.remove('error');
    try {
        const productos = await Eco.api(ruta);
        pintar(productos);
        $('estado-catalogo').textContent = productos.length
            ? productos.length + (productos.length === 1 ? ' producto' : ' productos')
            : 'No hay productos con este filtro.';
    } catch (e) {
        $('rejilla').replaceChildren();
        $('estado-catalogo').textContent = Eco.mensajeError(e);
        $('estado-catalogo').classList.add('error');
    } finally {
        $('rejilla').setAttribute('aria-busy', 'false');
    }
}

function pintar(productos) {
    $('rejilla').replaceChildren();
    productos.forEach(p => {
        const tarjeta = $('plantilla-tarjeta').content.cloneNode(true);
        // "purchasable" lo calcula el servidor (publicado y con stock).
        const etiqueta = tarjeta.querySelector('.etiqueta-tarjeta');
        etiqueta.textContent = p.purchasable ? 'En stock' : 'Agotado';
        etiqueta.classList.add(p.purchasable ? 'en-stock' : 'sin-stock');
        const img = tarjeta.querySelector('img');
        img.src = p.imageUrl || '/img/icons/logo.jpeg';
        img.alt = p.name;
        // textContent (no innerHTML) para que un nombre con HTML no se ejecute.
        tarjeta.querySelector('.categoria-tarjeta').textContent = p.category ? p.category.name : '';
        tarjeta.querySelector('h3').textContent = p.name;
        tarjeta.querySelector('.descripcion-tarjeta').textContent = p.description || '';
        tarjeta.querySelector('.precio-producto').textContent = Eco.dinero.format(p.price);
        tarjeta.querySelector('.stock-tarjeta').textContent = p.purchasable ? p.stock + ' disponibles' : '';
        const comprar = tarjeta.querySelector('.boton-comprar');
        if (p.purchasable) {
            comprar.addEventListener('click', () => {
                Eco.agregarAlCarrito(p.id);
                Eco.notificar('“' + p.name + '” añadido al carrito');
            });
        } else {
            comprar.disabled = true;
            comprar.textContent = 'Agotado';
        }
        $('rejilla').append(tarjeta);
    });
}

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
    // El valor se envía tal cual: si no es válido, Spring Boot responde 400 con el motivo.
    const precio = $('precio-maximo').value;
    cargarProductos('/api/products/by-price?maxPrice=' + encodeURIComponent(precio), 'Hasta ' + precio + ' USD');
});

cargarCategorias();
cargarProductos('/api/products', 'Todos nuestros productos');
