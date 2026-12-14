'use strict';
// Detalle de un pedido: GET /api/orders/{id}. Pagar y cancelar también los decide el servidor
// (los botones solo aparecen si nextStatuses / el estado lo permiten).
const $ = id => document.getElementById(id);
const id = new URLSearchParams(location.search).get('id');

function aviso(texto, esError = false) {
    $('aviso').textContent = texto;
    $('aviso').classList.toggle('error', esError);
}

function pintar(p) {
    $('contenido').hidden = false;
    $('numero').textContent = p.id;
    $('estado').textContent = Eco.ESTADOS[p.status] || p.status;
    $('estado').className = 'estado-pedido estado-' + p.status;
    $('fecha').textContent = Eco.fecha.format(new Date(p.createdAt));
    $('cliente').textContent = p.customerName;
    $('correo').textContent = p.customerEmail;
    $('telefono').textContent = p.customerPhone;
    $('direccion').textContent = p.shippingAddress;

    $('lineas').replaceChildren();
    p.items.forEach(item => {
        const fila = document.createElement('tr');
        [item.productName, item.quantity, Eco.dinero.format(item.unitPrice), Eco.dinero.format(item.subtotal)]
            .forEach(valor => {
                const celda = document.createElement('td');
                celda.textContent = valor;
                fila.append(celda);
            });
        $('lineas').append(fila);
    });
    $('subtotal').textContent = Eco.dinero.format(p.subtotal);
    $('envio').textContent = Number(p.shippingCost) === 0 ? 'Gratis' : Eco.dinero.format(p.shippingCost);
    $('total').textContent = Eco.dinero.format(p.total);

    $('datos-pago').hidden = !p.payment;
    if (p.payment) {
        $('pago-metodo').textContent = Eco.METODOS[p.payment.method] || p.payment.method;
        $('pago-estado').textContent = p.payment.status === 'APROBADO' ? 'Aprobado ✔' : 'Reembolsado';
        $('pago-referencia').textContent = p.payment.reference;
        $('pago-fecha').textContent = Eco.fecha.format(new Date(p.payment.paidAt));
    }
    $('form-pago').hidden = p.status !== 'PENDIENTE';
    $('boton-cancelar').hidden = !p.nextStatuses.includes('CANCELADO');
}

async function cargar() {
    if (!id) {
        aviso('Falta el número de pedido en la dirección.', true);
        return;
    }
    try {
        pintar(await Eco.api('/api/orders/' + encodeURIComponent(id)));
    } catch (e) {
        aviso(Eco.mensajeError(e), true);
    }
}

$('form-pago').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        pintar(await Eco.enviarJson('/api/orders/' + id + '/payment', 'POST', {method: $('metodo').value}));
        aviso('¡Pago aprobado! Gracias por tu compra.');
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
    }
});

$('boton-cancelar').addEventListener('click', async () => {
    if (!confirm('¿Cancelar el pedido #' + id + '? Si ya lo pagaste, se reembolsará.')) return;
    try {
        pintar(await Eco.enviarJson('/api/orders/' + id + '/status', 'PUT', {status: 'CANCELADO'}));
        aviso('Pedido cancelado.');
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
    }
});

// Mensaje de bienvenida cuando venimos del carrito.
cargar().then(() => {
    if (document.referrer.includes('carrito.html') && $('estado').textContent === 'Pagado') {
        aviso('¡Gracias por tu compra! Tu pago fue aprobado.');
    }
});
