const formulario = document.getElementById('formulario');
const aviso = document.getElementById('aviso');
const lista = document.getElementById('lista');
const resumen = document.getElementById('resumen');

// textContent evita que un reporte inyecte código en la página.
function elemento(etiqueta, texto) {
  const e = document.createElement(etiqueta);
  e.textContent = texto;
  return e;
}

async function cargar() {
  try {
    const respuesta = await fetch('/api/reportes');
    const datos = await respuesta.json();
    if (!respuesta.ok) throw new Error(datos.mensaje);

    const pendientes = datos.filter(r => r.estado === 'PENDIENTE').length;
    resumen.textContent = `Total: ${datos.length} · Pendientes: ${pendientes}`;
    lista.replaceChildren(...datos.map(r => {
      const tarjeta = document.createElement('article');
      tarjeta.append(
        elemento('strong', `#${r.id} ${r.tipo} (${r.estado.replace('_', ' ')})`),
        elemento('p', r.descripcion),
        elemento('small', `${r.ubicacion} · ${r.nombre} · ${r.fecha}`)
      );
      return tarjeta;
    }));
  } catch (error) {
    resumen.textContent = 'No se pudieron cargar los reportes: ' + error.message;
  }
}

formulario.addEventListener('submit', async evento => {
  evento.preventDefault();
  try {
    const respuesta = await fetch('/api/reportes', {
      method: 'POST',
      body: new URLSearchParams(new FormData(formulario))
    });
    const datos = await respuesta.json();
    aviso.textContent = datos.mensaje;
    if (respuesta.ok) {
      formulario.reset();
      cargar();
    }
  } catch (error) {
    aviso.textContent = 'No hay conexión con el servidor.';
  }
});

cargar();
