import { defineConfig, devices } from '@playwright/test'

const mavenWrapper = process.platform === 'win32' ? 'mvnw.cmd' : './mvnw'

export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  workers: 1,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  reporter: [
    ['list'],
    ['html', { open: 'never' }],
    ['junit', { outputFile: 'test-results/junit.xml' }],
  ],
  use: {
    baseURL: 'http://localhost:5180',
    trace: 'retain-on-failure',
  },
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
  ],
  webServer: [
    {
      command: `${mavenWrapper} spring-boot:run`,
      cwd: '../backend',
      url: 'http://localhost:8080/api/libros',
      timeout: 300_000,
      reuseExistingServer: !process.env.CI,
    },
    {
      command: 'npm run dev',
      url: 'http://localhost:5180',
      timeout: 60_000,
      reuseExistingServer: !process.env.CI,
    },
  ],
})
