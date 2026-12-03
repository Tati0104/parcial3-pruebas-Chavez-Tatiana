import { expect } from '@playwright/test'

export async function buscarEstudiante(request, nombre) {
  const estudiantes = await (await request.get('/api/estudiantes')).json()
  return estudiantes.find((estudiante) => estudiante.nombre === nombre)
}

export async function buscarLibro(request, titulo) {
  const libros = await (await request.get('/api/libros')).json()
  return libros.find((libro) => libro.titulo === titulo)
}

export async function prestarPorApi(request, nombreEstudiante, tituloLibro, fechaPrestamo) {
  const estudiante = await buscarEstudiante(request, nombreEstudiante)
  const libro = await buscarLibro(request, tituloLibro)
  const respuesta = await request.post('/api/prestamos', {
    data: { estudianteId: estudiante.id, libroId: libro.id, fechaPrestamo },
  })
  expect(respuesta.status()).toBe(201)
  return respuesta.json()
}

export async function devolverPrestamosDe(request, nombreEstudiante) {
  const activos = await (await request.get('/api/prestamos')).json()
  for (const prestamo of activos.filter((p) => p.nombreEstudiante === nombreEstudiante)) {
    await request.post(`/api/prestamos/${prestamo.id}/devolucion`, {
      data: { fechaDevolucion: prestamo.fechaPrestamo },
    })
  }
}
