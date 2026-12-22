import { expect, test } from '@playwright/test';
import { useLoginUtilsClient } from '@testStable/client/utils/LoginUtilsClient';
import { frontendURL } from '@testUtils/APIUtils';

test.use({
	ignoreHTTPSErrors: true,
});

const targetHost = frontendURL;

test('Admins können entsprechende Bereiche im STABLE Mode einsehen', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);
	await loginAdmin();

	await expect(page.getByRole('heading', { name: 'Schüler' })).toBeVisible();
	await page.getByRole('cell', { name: 'Triebel' }).click();
	await page.waitForURL('**/#/**/schueler/1010/daten', { timeout: 20_000 });
	await expect(page.locator('header')).toContainText('ID: 1010');


	await expect(page.getByRole('button', { name: 'Individualdaten' })).toBeVisible();
	await page.getByRole('button', { name: 'Individualdaten' }).click();
	await expect(page.getByText('Staatsangehörigkeit und Konfession')).toBeVisible();
	await expect(page.getByText('Migrationshintergrund', { exact: true })).toBeVisible();
	await expect(page.getByRole('combobox', { name: 'Fahrschüler' })).toBeVisible();
	await expect(page.getByRole('combobox', { name: 'Konfession' }).locator('xpath=..').locator('.ui-select--selection')).toContainText('evangelisch');


	await expect(page.getByRole('button', { name: 'Lernabschnitte' })).toBeVisible();
	await page.getByRole('button', { name: 'Lernabschnitte' }).click();
	await page.waitForURL('**/#/**/schueler/1010/lernabschnitt/**/**/leistungen', { timeout: 20_000 });
	await expect(page.getByRole('button', { name: 'Allgemein' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Leistungsdaten', exact: true })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Klausuren' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Versetzung/Abschluss' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Konferenz' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Zeugnisdruck' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Nachprüfung' })).toHaveCount(0);

	await page.getByRole('button', { name: 'Allgemein' }).click();
	await page.waitForURL('**/#/**/schueler/1010/lernabschnitt/**/**/allgemein', { timeout: 20_000 });
	await expect(page.getByText('Klassenlehrer')).toBeVisible();

	await page.getByRole('button', { name: 'Leistungsdaten' }).click();
	await page.waitForURL('**/#/**/schueler/1010/lernabschnitt/**/**/leistungen', { timeout: 20_000 });
	await expect(page.getByText('Fehlstunden (Summe)')).toBeVisible();

	await page.getByRole('button', { name: 'Klausuren' }).click();
	await page.waitForURL('**/#/**/schueler/1010/lernabschnitt/**/**/gostklausuren', { timeout: 20_000 });
	await expect(page.getByText('Abschnitt', { exact: true })).toBeVisible();


	await expect(page.getByRole('button', { name: 'Sprachen' })).toBeVisible();
	await page.getByRole('button', { name: 'Sprachen' }).click();
	await page.waitForURL('**/#/**/schueler/1010/sprachen', { timeout: 20_000 });
	await expect(page.getByText('Sprachenfolge')).toBeVisible();
	await expect(page.getByText('Sprachprüfungen — Herkunftsprachlicher Unterricht')).toBeVisible();
	await expect(page.getByText('Sprachprüfungen — Feststellungsprüfungen')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Laufbahnplanung' })).toBeVisible();
	await page.getByRole('button', { name: 'Laufbahnplanung' }).click();
	await page.waitForURL('**/#/**/schueler/1010/laufbahnplanung', { timeout: 20_000 });
	await expect(page.getByText('Belegprüfungsergebnisse')).toBeVisible();
	await expect(page.getByText('Wochenstunden')).toBeVisible();
	await expect(page.getByText('Projektkurs Informatik')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Stundenplan' })).toBeVisible();
	await page.getByRole('button', { name: 'Stundenplan' }).click();
	await page.waitForURL('**/#/**/schueler/1010/stundenplan/**', { timeout: 20_000 });
	await expect(page.getByText('Stundenplan 2. Halbjahr')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Sonstiges' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Erziehungsberechtigte' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Ausbildungsbetriebe' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'KAoA' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Schulbesuch' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Abitur' })).toHaveCount(0);
});

test('Admins können entsprechende Bereiche bei den Lehrern im STABLE Mode sehen', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);
	await loginAdmin();
	await page.getByRole('link', { name: 'Lehrkräfte' }).click();
	await expect(page.locator('header').first()).toContainText('ALBE');

	await expect(page.getByRole('button', { name: 'Individualdaten' })).toBeVisible();
	await page.getByRole('button', { name: 'Individualdaten' }).click();
	await expect(page.getByText('Wohnort und Kontaktdaten')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Stundenplan' })).toBeVisible();
	await page.getByRole('button', { name: 'Stundenplan' }).click();
	await expect(page.getByText('Stundenplan 2. Halbjahr')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Personaldaten' })).toBeVisible();
	await page.getByRole('button', { name: 'Personaldaten' }).click();
	await expect(page.getByRole('heading', { name: 'Mehr- und Minderleistungen, Anrechnungsstunden' })).toBeVisible();
	await expect(page.getByRole('heading', { name: 'Unterrichtsfächer', exact: true })).toBeVisible();


	await expect(page.getByRole('button', { name: 'Unterricht', exact: true })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Einwilligungen' })).toBeVisible();
	await page.getByRole('button', { name: 'Einwilligungen' }).click();
	await expect(page.getByRole('heading', { name: 'Nicht abgefragt' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Lernplattformen' })).toBeVisible();
	await page.getByRole('button', { name: 'Lernplattformen' }).click();
	await expect(page.locator('.page').getByRole('table')).toBeVisible();
});

test('Admins können Oberstufe bearbeiten', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);
	await loginAdmin();
	await expect(page.getByRole('link', { name: 'Oberstufe' })).toBeVisible();
});

test('Admins können Einstellung vornehmen', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);
	await loginAdmin();
	await expect(page.getByRole('link', { name: 'Einstellungen' })).toBeVisible();
});
