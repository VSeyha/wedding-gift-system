import { test, expect } from '@playwright/test'
import fs from 'node:fs'
import path from 'node:path'

const pause = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms))

test('Full Wedding Gift Management System E2E flow (Khmer default + English switch + Cash/QR + real-time Display)', async ({ browser }) => {
  const videoOutputDir = path.resolve(process.cwd(), '../test-videos')
  fs.mkdirSync(videoOutputDir, { recursive: true })

  // Context 1: Second Monitor (/display) — no login, zero admin controls, Khmer default
  const displayContext = await browser.newContext({
    viewport: { width: 1280, height: 800 },
    recordVideo: {
      dir: path.join(videoOutputDir, 'raw-display'),
      size: { width: 1280, height: 800 },
    },
  })

  // Context 2: Operator Computer (/admin)
  const adminContext = await browser.newContext({
    viewport: { width: 1280, height: 800 },
    acceptDownloads: true,
    recordVideo: {
      dir: path.join(videoOutputDir, 'raw-admin'),
      size: { width: 1280, height: 800 },
    },
  })

  const displayPage = await displayContext.newPage()
  const adminPage = await adminContext.newPage()

  const baseUrl = process.env.E2E_BASE_URL || 'http://localhost:3000'
  const suffix = String(Date.now()).slice(-4)
  const groomGuestName = `Dara Kim ${suffix}`
  const brideGuestName = `Sokha Chan ${suffix}`
  const brideEditedName = `Sokha Chan VIP ${suffix}`

  try {
    // 1. Open Second Monitor Display Screen (public, Khmer default, zero admin controls)
    await displayPage.goto(`${baseUrl}/display`)
    await expect(displayPage.getByText('សូមស្វាគមន៍មកកាន់ពិធីអាពាហ៍ពិពាហ៍របស់យើង')).toBeVisible()
    await expect(displayPage.getByText('វ៉េត សីហា')).toBeVisible()
    await expect(displayPage.getByText('ស ណារី')).toBeVisible()
    await expect(displayPage.getByText('Vet Seyha & Sar Nary')).toBeVisible()
    await expect(displayPage.getByText('សូមអរគុណចំពោះចំណងដៃ និងការជូនពរ')).toBeVisible()
    await expect(displayPage.getByText('តុប្រតិបត្តិការ')).toHaveCount(0)
    await expect(displayPage.getByText('រក្សាទុកចំណងដៃ')).toHaveCount(0)

    // 2. Open /admin -> redirected to /login (verify Khmer is default!)
    await adminPage.goto(`${baseUrl}/admin`)
    await expect(adminPage).toHaveURL(/\/login/)
    await expect(adminPage.getByText('ចូលប្រព័ន្ធប្រតិបត្តិការ')).toBeVisible()
    await pause(600)

    await adminPage.getByRole('textbox', { name: 'ឈ្មោះអ្នកប្រើប្រាស់' }).fill(process.env.OPERATOR_USERNAME || 'admin')
    await adminPage.getByRole('textbox', { name: 'ពាក្យសម្ងាត់' }).fill(process.env.OPERATOR_PASSWORD || 'wedding2026')
    await pause(400)
    await adminPage.getByRole('button', { name: 'ចូលទៅកាន់តុប្រតិបត្តិការ' }).click()

    await expect(adminPage).toHaveURL(/\/admin$/)
    // Verify Khmer default UI on /admin
    await expect(adminPage.getByText('កត់ត្រាចំណងដៃថ្មី')).toBeVisible()
    await expect(adminPage.getByText('ភ្ជាប់ផ្ទាល់')).toBeVisible()
    await pause(1000)

    // 3. Verify Khmer Validation Check: Decimal KHR amount must be rejected (Bride & KHR selected by default!)
    await adminPage.getByRole('textbox', { name: /ឈ្មោះភ្ញៀវ/ }).fill('Validation Test')
    await adminPage.getByRole('spinbutton', { name: /ចំនួនទឹកប្រាក់/ }).fill('50000.5')
    await adminPage.locator('.v-combobox input').first().fill('កណ្តាល')
    await adminPage.getByRole('button', { name: 'រក្សាទុកចំណងដៃ' }).click()
    await expect(adminPage.getByText('ចំនួនទឹកប្រាក់ KHR ត្រូវតែជាចំនួនគត់')).toBeVisible()
    await pause(1000)

    // Reset form in Khmer
    await adminPage.getByRole('button', { name: 'សម្អាតទម្រង់' }).click()
    await pause(500)

    // 4. Register Groom USD Cash Gift in Khmer UI — test offline location suggestion autocomplete!
    await adminPage.getByRole('textbox', { name: /ឈ្មោះភ្ញៀវ/ }).fill(groomGuestName)
    await adminPage.getByRole('button', { name: 'កូនកំលោះ' }).click()
    await adminPage.getByRole('button', { name: 'USD ($)' }).click()
    await adminPage.getByRole('button', { name: 'សាច់ប្រាក់' }).click()
    await adminPage.getByRole('spinbutton', { name: /ចំនួនទឹកប្រាក់/ }).fill('100')
    const locationInput = adminPage.locator('.v-combobox input').first()
    await locationInput.click()
    await locationInput.fill('ព្រៃ')
    await pause(300)
    await adminPage.getByRole('option', { name: 'ព្រៃវែង', exact: true }).click()
    await pause(400)
    await adminPage.getByRole('button', { name: 'រក្សាទុកចំណងដៃ' }).click()

    await expect(adminPage.getByText(groomGuestName).first()).toBeVisible()
    await expect(displayPage.getByText(groomGuestName)).toBeVisible()
    await expect(displayPage.getByText('$100.00')).toBeVisible()
    await expect(displayPage.getByText('ព្រៃវែង')).toBeVisible()
    await pause(1200)

    // 4b. Click "Welcome Guest" button on /admin -> verify /display switches to Welcome Guest screen!
    await adminPage.getByRole('button', { name: 'បង្ហាញផ្ទាំងស្វាគមន៍ភ្ញៀវ' }).click()
    await expect(displayPage.getByText('សូមស្វាគមន៍ភ្ញៀវកិត្តិយសទាំងអស់')).toBeVisible()
    await expect(displayPage.getByText(groomGuestName)).toHaveCount(0)
    await pause(1400)

    // 5. Switch Language to English (EN) and verify instant UI translation!
    await adminPage.getByRole('button', { name: 'EN', exact: true }).click()
    await expect(adminPage.getByText('Register Wedding Gift')).toBeVisible()
    await expect(adminPage.getByText('Live Sync')).toBeVisible()
    await expect(adminPage.getByRole('button', { name: 'Show Latest Guest' })).toBeVisible()
    await pause(800)

    // Register Bride KHR QR Gift in English UI
    await adminPage.getByRole('textbox', { name: /Guest Name/i }).fill(brideGuestName)
    await adminPage.getByRole('button', { name: 'Bride' }).click()
    await adminPage.getByRole('button', { name: 'KHR (៛)' }).click()
    await adminPage.getByRole('button', { name: 'QR', exact: true }).click()
    await adminPage.getByRole('spinbutton', { name: /Amount/i }).fill('400000')
    const enLocationInput = adminPage.locator('.v-combobox input').first()
    await enLocationInput.click()
    await enLocationInput.fill('Phnom')
    await pause(300)
    await adminPage.getByRole('option', { name: 'Phnom Penh', exact: true }).click()
    await pause(400)
    await adminPage.getByRole('button', { name: /Save Gift/i }).click()

    await expect(displayPage.getByText(brideGuestName)).toBeVisible()
    await expect(displayPage.getByText('400,000 ៛')).toBeVisible()
    await expect(displayPage.getByText('Phnom Penh')).toBeVisible()
    await pause(1400)

    // 6. Navigate to Gift Management (/admin/gifts), filter by QR Report
    await adminPage.getByRole('link', { name: /Gift Records/i }).click()
    await expect(adminPage).toHaveURL(/\/admin\/gifts$/)
    await expect(adminPage.getByText('Gift Management & Reports')).toBeVisible()
    await pause(700)

    await adminPage.getByText('QR Report').click()
    await pause(800)
    await expect(adminPage.getByText(brideGuestName)).toBeVisible()

    // Switch back to Khmer on Gift Management page and verify translation
    await adminPage.getByRole('button', { name: 'ខ្មែរ', exact: true }).click()
    await expect(adminPage.getByText('គ្រប់គ្រងចំណងដៃ និងរបាយការណ៍')).toBeVisible()
    await pause(800)

    // Switch back to All Gifts & search
    await adminPage.getByText('ចំណងដៃទាំងអស់').click()
    await pause(500)
    await adminPage.getByRole('textbox', { name: 'ស្វែងរកឈ្មោះភ្ញៀវ' }).fill(brideGuestName)
    await adminPage.getByRole('button', { name: 'អនុវត្តការច្រោះ' }).click()
    await pause(700)

    // 7. Edit Latest Gift -> verify real-time update on /display
    const targetRow = adminPage.locator('tbody tr', { hasText: brideGuestName }).first()
    await targetRow.locator('button').nth(0).click()
    await expect(adminPage.getByText('កែសម្រួលចំណងដៃ')).toBeVisible()
    await pause(500)

    const dialog = adminPage.getByRole('dialog')
    await dialog.getByRole('textbox', { name: /ឈ្មោះភ្ញៀវ/ }).fill(brideEditedName)
    await dialog.getByRole('spinbutton', { name: /ចំនួនទឹកប្រាក់/ }).fill('500000')
    await pause(400)
    await dialog.getByRole('button', { name: 'រក្សាទុកការផ្លាស់ប្តូរ' }).click()

    await expect(displayPage.getByText(brideEditedName)).toBeVisible()
    await expect(displayPage.getByText('500,000 ៛')).toBeVisible()
    await pause(1200)

    // 8. View Detail & Soft Delete Latest Gift -> verify /display reverts to Vet Seyha
    await adminPage.getByRole('button', { name: 'សម្អាតការច្រោះ' }).click()
    await pause(500)
    const editedRow = adminPage.locator('tbody tr', { hasText: brideEditedName }).first()
    await editedRow.locator('a').first().click()
    await expect(adminPage).toHaveURL(/\/admin\/gifts\/\d+$/)
    await expect(adminPage.getByText(brideEditedName)).toBeVisible()
    await expect(adminPage.getByText('វិធីបង់ប្រាក់')).toBeVisible()
    await pause(1000)

    await adminPage.getByRole('button', { name: 'លុបចំណងដៃ' }).click()
    await expect(adminPage.getByText('បញ្ជាក់ការលុប')).toBeVisible()
    await pause(600)
    await adminPage.getByRole('dialog').getByRole('button', { name: 'លុបចំណងដៃ' }).click()

    await expect(adminPage).toHaveURL(/\/admin\/gifts$/)
    await expect(displayPage.getByText(groomGuestName)).toBeVisible()
    await expect(displayPage.getByText('$100.00')).toBeVisible()
    await pause(1200)

    // 9. Export Excel
    const [download] = await Promise.all([
      adminPage.waitForEvent('download'),
      adminPage.getByRole('button', { name: 'ទាញយក Excel តាមការច្រោះ' }).click(),
    ])
    expect(download.suggestedFilename()).toMatch(/^wedding-gifts-.*\.xlsx$/)
    const downloadPath = await download.path()
    expect(downloadPath).toBeTruthy()
    expect(fs.statSync(downloadPath!).size).toBeGreaterThan(2000)
    await pause(800)

    // 10. Refresh Display Screen -> verify persistence
    await displayPage.reload()
    await expect(displayPage.getByText(groomGuestName)).toBeVisible()
    await expect(displayPage.getByText('$100.00')).toBeVisible()
    await pause(800)
  } finally {
    const adminVideo = adminPage.video()
    const displayVideo = displayPage.video()

    await adminContext.close()
    await displayContext.close()

    if (adminVideo) {
      await adminVideo.saveAs(path.join(videoOutputDir, '1-admin-operator-flow.webm'))
    }
    if (displayVideo) {
      await displayVideo.saveAs(path.join(videoOutputDir, '2-display-screen-realtime.webm'))
    }
  }
})
