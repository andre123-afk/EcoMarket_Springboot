'use strict';
// Carrito: el navegador guarda solo IDs y cantidades. Cada vez que algo cambia,
// POST /api/cart/quote devuelve precios, avisos de stock, envío y total calculados por Spring Boot.
const $ = id => document.getElementById(id);
let ultimaCotizacion = null;

function aviso(texto, esError = false) {
    $('aviso').textContent = texto;
    $('aviso').classList.toggle('error', esError);
}

async function cotizar() {
    const items = Eco.leerCarrito();
    if (!items.length) {
        $('carrito-vacio').hidden = false;
        $('disposicion').hidden = true;
        return;
    }
    try {
        ultimaCotizacion = await Eco.enviarJson('/api/cart/quote', 'POST', {items});
        pintar(ultimaCotizacion);
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

function pintar(cotizacion) {
    $('carrito-vacio').hidden = true;
    $('disposicion').hidden = false;
    $('lineas').replaceChildren();
    cotizacion.lines.forEach(linea => {
        const nodo = $('plantilla-linea').content.cloneNode(true);
        const img = nodo.querySelector('img');
        img.src = linea.imageUrl || '/img/icons/logo.jpeg';
        img.alt = linea.name;
        nodo.querySelector('h3').textContent = linea.name;
        nodo.querySelector('.precio-unitario').textContent = Eco.dinero.format(linea.unitPrice) + ' c/u';
        nodo.querySelector('.valor').textContent = linea.quantity;
        nodo.querySelector('.subtotal-linea').textContent = Eco.dinero.format(linea.subtotal);
        // El aviso (agotado, poco stock, ya no existe) lo redacta el servidor.
        nodo.querySelector('.aviso-linea').textContent = linea.warning || '';
        nodo.querySelector('.menos').addEventListener('click', () => {
            Eco.cambiarCantidad(linea.productId, linea.quantity - 1);
            cotizar();
        });
        nodo.querySelector('.mas').addEventListener('click', () => {
            Eco.cambiarCantidad(linea.productId, linea.quantity + 1);
            cotizar();
        });
        nodo.querySelector('.enlace-quitar').addEventListener('click', () => {
            Eco.quitarDelCarrito(linea.productId);
            cotizar();
        });
        $('lineas').append(nodo);
    });
    $('subtotal').textContent = Eco.dinero.format(cotizacion.subtotal);
    $('envio').textContent = Number(cotizacion.shippingCost) === 0 ? 'Gratis' : Eco.dinero.format(cotizacion.shippingCost);
    $('total').textContent = Eco.dinero.format(cotizacion.total);
    $('nota-envio').textContent = 'Envío gratis desde ' + Eco.dinero.format(cotizacion.freeShippingFrom) + '.';
    // canCheckout también lo decide el servidor.
    $('boton-comprar').disabled = !cotizacion.canCheckout;
    if (!cotizacion.canCheckout) aviso('Corrige los productos marcados para poder comprar.', true);
    else aviso('');
}

$('form-compra').addEventListener('submit', async e => {
    e.preventDefault();
    $('boton-comprar').disabled = true;
    aviso('Procesando tu pedido…');
    const pedido = {
        customerName: $('nombre').value,
        customerEmail: $('correo').value,
        customerPhone: $('telefono').value,
        shippingAddress: $('direccion').value,
        items: Eco.leerCarrito()
    };
    const metodo = document.querySelector('input[name="metodo"]:checked').value;
    let creado;
    try {
        // 1) Crear el pedido: el servidor valida, calcula y descuenta stock.
        creado = await Eco.enviarJson('/api/orders', 'POST', pedido);
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
        $('boton-comprar').disabled = false;
        cotizar(); // Por si cambió el stock mientras tanto.
        return;
    }
    Eco.vaciarCarrito();
    try {
        // 2) Pagar (simulado).
        await Eco.enviarJson('/api/orders/' + creado.id + '/payment', 'POST', {method: metodo});
    } catch (error) {
        // El pedido existe aunque el pago falle: en su página se puede reintentar.
    }
    location.href = 'pedido.html?id=' + creado.id;
});

cotizar();
