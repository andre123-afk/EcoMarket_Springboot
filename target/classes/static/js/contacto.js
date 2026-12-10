'use strict';
// Contacto: datos de la tienda desde la API y envío del formulario a POST /api/messages.
const $ = id => document.getElementById(id);

function aviso(texto, esError = false) {
    $('aviso').textContent = texto;
    $('aviso').classList.toggle('error', esError);
}

(async () => {
    try {
        const [contacto, horario] = await Promise.all([Eco.api('/api/contact'), Eco.api('/api/schedule')]);
        $('direccion').textContent = contacto.address;
        $('email').textContent = contacto.email;
        $('telefono').textContent = contacto.phone;
        $('horario').textContent = horario.days + ', ' + horario.openingTime + ' a ' + horario.closingTime;
    } catch (e) {
        $('direccion').textContent = 'No se pudieron cargar los datos de la tienda.';
    }
})();

$('form-contacto').addEventListener('submit', async e => {
    e.preventDefault();
    $('boton-enviar').disabled = true;
    try {
        // La validación real (obligatorios, formato de correo, longitudes) la hace Spring Boot con @Valid.
        await Eco.enviarJson('/api/messages', 'POST', {
            name: $('nombre').value, email: $('correo').value, message: $('mensaje').value
        });
        $('form-contacto').reset();
        aviso('¡Gracias! Recibimos tu mensaje y te responderemos pronto.');
    } catch (error) {
        aviso(Eco.mensajeError(error), true);
    } finally {
        $('boton-enviar').disabled = false;
    }
});
