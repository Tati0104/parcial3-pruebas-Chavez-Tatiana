async function pedir(ruta, opciones = {}) {
  const respuesta = await fetch(ruta, {
    ...opciones,
    headers: { 'Content-Type': 'application/json' },
  })
  const cuerpo = await respuesta.json().catch(() => null)
  if (!respuesta.ok) {
    throw new Error(cuerpo?.mensaje ?? `Error ${respuesta.status}`)
  }
  return cuerpo
}

export function listarLibros() {
  return pedir('/api/libros')
}

export function listarEstudiantes() {
  return pedir('/api/estudiantes')
}

export function listarPrestamosActivos() {
  return pedir('/api/prestamos')
}

export function registrarPrestamo(datos) {
  return pedir('/api/prestamos', { method: 'POST', body: JSON.stringify(datos) })
}

export function devolverPrestamo(id, fechaDevolucion) {
  return pedir(`/api/prestamos/${id}/devolucion`, {
    method: 'POST',
    body: JSON.stringify({ fechaDevolucion }),
  })
}
