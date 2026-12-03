import { useEffect, useState } from 'react'
import {
  devolverPrestamo,
  listarEstudiantes,
  listarLibros,
  listarPrestamosActivos,
  registrarPrestamo,
} from './api.js'

const pesos = new Intl.NumberFormat('es-CO')

function fechaDeHoy() {
  const ahora = new Date()
  return new Date(ahora.getTime() - ahora.getTimezoneOffset() * 60_000).toISOString().slice(0, 10)
}

export default function App() {
  const [libros, setLibros] = useState([])
  const [estudiantes, setEstudiantes] = useState([])
  const [prestamos, setPrestamos] = useState([])
  const [estudianteId, setEstudianteId] = useState('')
  const [libroId, setLibroId] = useState('')
  const [fechaPrestamo, setFechaPrestamo] = useState(fechaDeHoy)
  const [fechaDevolucion, setFechaDevolucion] = useState(fechaDeHoy)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    Promise.all([listarLibros(), listarEstudiantes(), listarPrestamosActivos()])
      .then(([librosCargados, estudiantesCargados, prestamosCargados]) => {
        setLibros(librosCargados)
        setEstudiantes(estudiantesCargados)
        setPrestamos(prestamosCargados)
      })
      .catch((causa) => setError(causa.message))
  }, [])

  async function recargar() {
    const [librosCargados, prestamosCargados] = await Promise.all([listarLibros(), listarPrestamosActivos()])
    setLibros(librosCargados)
    setPrestamos(prestamosCargados)
  }

  async function prestar(evento) {
    evento.preventDefault()
    setError('')
    setAviso('')
    try {
      const prestamo = await registrarPrestamo({
        estudianteId: estudianteId ? Number(estudianteId) : null,
        libroId: libroId ? Number(libroId) : null,
        fechaPrestamo: fechaPrestamo || null,
      })
      setAviso(
        `Préstamo registrado: ${prestamo.tituloLibro} para ${prestamo.nombreEstudiante}. Fecha límite: ${prestamo.fechaLimite}`,
      )
      await recargar()
    } catch (causa) {
      setError(causa.message)
    }
  }

  async function devolver(prestamo) {
    setError('')
    setAviso('')
    try {
      const devuelto = await devolverPrestamo(prestamo.id, fechaDevolucion || null)
      setAviso(`Devolución registrada: ${devuelto.tituloLibro}. Multa: $${pesos.format(devuelto.multa)}`)
      await recargar()
    } catch (causa) {
      setError(causa.message)
    }
  }

  return (
    <main>
      <header>
        <h1>PrestaLibro</h1>
        <p>Préstamos de la biblioteca universitaria</p>
      </header>

      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      {aviso && (
        <p role="status" className="aviso" data-testid="aviso">
          {aviso}
        </p>
      )}

      <section>
        <h2>Catálogo</h2>
        <table data-testid="catalogo">
          <thead>
            <tr>
              <th>Título</th>
              <th>Autor</th>
              <th>Disponibles</th>
            </tr>
          </thead>
          <tbody>
            {libros.map((libro) => (
              <tr key={libro.id}>
                <td>{libro.titulo}</td>
                <td>{libro.autor}</td>
                <td data-testid={`disponibles-${libro.id}`}>{libro.ejemplaresDisponibles}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section>
        <h2>Nuevo préstamo</h2>
        <form onSubmit={prestar}>
          <label htmlFor="estudiante">Estudiante</label>
          <select id="estudiante" value={estudianteId} onChange={(e) => setEstudianteId(e.target.value)}>
            <option value="">Seleccione un estudiante</option>
            {estudiantes.map((estudiante) => (
              <option key={estudiante.id} value={estudiante.id}>
                {estudiante.nombre}
              </option>
            ))}
          </select>

          <label htmlFor="libro">Libro</label>
          <select id="libro" value={libroId} onChange={(e) => setLibroId(e.target.value)}>
            <option value="">Seleccione un libro</option>
            {libros.map((libro) => (
              <option key={libro.id} value={libro.id}>
                {libro.titulo}
              </option>
            ))}
          </select>

          <label htmlFor="fecha-prestamo">Fecha del préstamo</label>
          <input
            id="fecha-prestamo"
            type="date"
            value={fechaPrestamo}
            onChange={(e) => setFechaPrestamo(e.target.value)}
          />

          <button type="submit">Prestar</button>
        </form>
      </section>

      <section>
        <h2>Préstamos activos</h2>
        <div className="devolucion">
          <label htmlFor="fecha-devolucion">Fecha de devolución</label>
          <input
            id="fecha-devolucion"
            type="date"
            value={fechaDevolucion}
            onChange={(e) => setFechaDevolucion(e.target.value)}
          />
        </div>
        <table data-testid="prestamos-activos">
          <thead>
            <tr>
              <th>Estudiante</th>
              <th>Libro</th>
              <th>Prestado el</th>
              <th>Fecha límite</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {prestamos.map((prestamo) => (
              <tr key={prestamo.id} data-testid={`prestamo-${prestamo.id}`}>
                <td>{prestamo.nombreEstudiante}</td>
                <td>{prestamo.tituloLibro}</td>
                <td>{prestamo.fechaPrestamo}</td>
                <td>{prestamo.fechaLimite}</td>
                <td>
                  <button
                    type="button"
                    aria-label={`Devolver ${prestamo.tituloLibro} de ${prestamo.nombreEstudiante}`}
                    onClick={() => devolver(prestamo)}
                  >
                    Devolver
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {prestamos.length === 0 && <p data-testid="sin-prestamos">No hay préstamos activos.</p>}
      </section>
    </main>
  )
}
