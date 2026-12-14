'use strict';
// Página de inicio: pinta los destacados que decide Spring Boot.
(async () => {
    const rejilla = document.getElementById('rejilla-destacados');
    const estado = document.getElementById('estado-destacados');
    try {
        const productos = await Eco.api('/api/products/featured');
        estado.textContent = productos.length ? '' : 'Pronto tendremos nuevos productos.';
        productos.forEach(p => {
            const tarjeta = document.getElementById('plantilla-destacado').content.cloneNode(true);
            const img = tarjeta.querySelector('img');
            img.src = p.imageUrl || '/img/icons/logo.jpeg';
            img.alt = p.name;
            tarjeta.querySelector('h3').textContent = p.name;
            tarjeta.querySelector('.precio-producto').textContent = Eco.dinero.format(p.price);
            tarjeta.querySelector('.descripcion-tarjeta').textContent = p.description || '';
            tarjeta.querySelector('button').addEventListener('click', () => {
                Eco.agregarAlCarrito(p.id);
                Eco.notificar('“' + p.name + '” añadido al carrito');
            });
            rejilla.append(tarjeta);
        });
    } catch (e) {
        estado.textContent = Eco.mensajeError(e);
        estado.classList.add('error');
    }
})();
