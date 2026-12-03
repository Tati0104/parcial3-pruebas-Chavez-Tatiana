// Parcial individual: el uso de IA está prohibido por las reglas del curso.
import { expect, test } from '@playwright/test'
import { buscarLibro } from './apoyo.js'

test('la pantalla muestra los mismos libros que entrega la API', async ({ page, request }) => {
  const libros = await (await request.get('/api/libros')).json()
  const cienAnios = await buscarLibro(request, 'Cien años de soledad')

  await page.goto('/')

  await expect(page.getByRole('heading', { name: 'PrestaLibro' })).toBeVisible()
  const catalogo = page.getByTestId('catalogo')
  await expect(catalogo.locator('tbody tr')).toHaveCount(libros.length)
  await expect(catalogo).toContainText('Cien años de soledad')
  await expect(page.getByTestId(`disponibles-${cienAnios.id}`)).toHaveText(String(cienAnios.ejemplaresDisponibles))
  await expect(page.getByLabel('Estudiante', { exact: true })).toBeVisible()
  await expect(page.getByRole('alert')).toHaveCount(0)
})
