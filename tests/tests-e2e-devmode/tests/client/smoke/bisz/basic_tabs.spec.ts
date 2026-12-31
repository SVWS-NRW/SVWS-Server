import { expect, test } from '@playwright/test';
import { useLoginUtilsClient } from '@testDev/client/utils/LoginUtils';
import { frontendURL } from '@testUtils/APIUtils';

test.use({
	ignoreHTTPSErrors: true,
});

const targetHost = frontendURL;

test('Nicht privilegierte Nutzer können nur entsprechende Schüler Tabs im DEV Mode einsehen', async ({ page }) => {
	const { loginBISZ } = useLoginUtilsClient(targetHost, page);
	await loginBISZ();

	await expect(page.getByRole('heading', { name: 'Schüler' })).toBeVisible();
	await page.getByRole('cell', { name: 'Triebel' }).click();
	await expect(page.locator('header')).toContainText('ID: 1010');


	await expect(page.getByRole('button', { name: 'Individualdaten' })).toBeVisible();
	await page.getByRole('button', { name: 'Individualdaten' }).click();
	await expect(page.getByText('Staatsangehörigkeit und Konfession')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Sonstiges' })).toBeVisible();
	await page.getByRole('button', { name: 'Sonstiges' }).click();
	await expect(page.getByRole('button', { name: 'Vermerke' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Einwilligungen' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Lernplattformen' })).toBeVisible();
	await page.getByRole('button', { name: 'Vermerke' }).click();
	await expect(page.getByText('Nur sichtbare Vermerkarten anzeigen')).toBeVisible();
	await page.getByRole('button', { name: 'Einwilligungen' }).click();
	await expect(page.getByText('Nicht abgefragt')).toBeVisible();
	await page.getByRole('button', { name: 'Lernplattformen' }).click();
	await expect(page.getByText('Einwilligung Abgefragt')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Erziehungsberechtigte' })).toBeVisible();
	await page.getByRole('button', { name: 'Erziehungsberechtigte' }).click();
	await expect(page.getByRole('heading', { name: 'Erziehungsberechtigte', exact: true })).toBeVisible();
	await expect(page.getByText('Daten zu Caroline Triebel')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Betriebe' })).toBeVisible();
	await page.getByRole('button', { name: 'Betriebe' }).click();
	await expect(page.getByRole('heading', { name: 'Betriebe', exact: true })).toBeVisible();
	await page.waitForTimeout(300);


	await expect(page.getByRole('button', { name: 'KAoA' })).toBeVisible();
	await page.getByRole('button', { name: 'KAoA' }).click();
	await expect(page.getByRole('button', { name: 'Neuen Eintrag anlegen' })).toBeVisible();
	await page.waitForTimeout(300);


	await expect(page.getByRole('button', { name: 'Schulbesuch' })).toBeVisible();
	await page.getByRole('button', { name: 'Schulbesuch' }).click();
	await expect(page.getByText('Im Schuljahr vor der Aufname')).toBeVisible();
	await page.waitForTimeout(300);


	await expect(page.getByRole('button', { name: 'Lernabschnitte' })).toBeVisible();
	await page.getByRole('button', { name: 'Lernabschnitte' }).click();
	await page.waitForTimeout(300);
	await expect(page.getByRole('button', { name: 'Allgemein' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Leistungsdaten', exact: true })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Versetzung/Abschluss' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Konferenz' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Zeugnisdruck' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Nachprüfung' })).toBeVisible();

	await page.getByRole('button', { name: 'Allgemein' }).click();
	await expect(page.getByText('Klassenlehrer')).toBeVisible();

	await page.getByRole('button', { name: 'Leistungsdaten' }).click();
	await expect(page.getByText('Fehlstunden (Summe)')).toBeVisible();

	await page.getByRole('button', { name: 'Versetzung/Abschluss' }).click();
	await expect(page.getByRole('heading', { name: 'Protokoll der Berechnung', exact: true })).toBeVisible();

	await page.getByRole('button', { name: 'Konferenz' }).click();
	await expect(page.getByText('Abschnitt', { exact: true })).toBeVisible();

	await page.getByRole('button', { name: 'Zeugnisdruck' }).click();
	await expect(page.getByText('TODO: nur Anzeige - abschluss', { exact: true })).toBeVisible();

	await page.getByRole('button', { name: 'Nachprüfung' }).click();
	await expect(page.getByText(' Dieser Bereich ist noch in Entwicklung.')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Sprachen' })).toBeVisible();
	await page.getByRole('button', { name: 'Sprachen' }).click();
	await expect(page.getByText('Sprachenfolge')).toBeVisible();
	await expect(page.getByText('Sprachprüfungen — Herkunftsprachlicher Unterricht')).toBeVisible();
	await expect(page.getByText('Sprachprüfungen — Feststellungsprüfungen')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Stundenplan' })).toBeVisible();
	await page.getByRole('button', { name: 'Stundenplan' }).click();
	await expect(page.getByText('Stundenplan 2. Halbjahr')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Laufbahnplanung' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Abitur' })).toHaveCount(0);

});

test('Nicht privilegierte Nutzer können nur entsprechende Lehrern Tabs im DEV Mode sehen', async ({ page }) => {
	const { loginBISZ } = useLoginUtilsClient(targetHost, page);
	await loginBISZ();
	await page.getByRole('link', { name: 'Lehrkräfte' }).click();
	await expect(page.locator('header').first()).toContainText('ALBE');


	await expect(page.getByRole('button', { name: 'Individualdaten' })).toBeVisible();
	await page.getByRole('button', { name: 'Individualdaten' }).click();
	await expect(page.getByText('Wohnort und Kontaktdaten')).toBeVisible();


	await expect(page.getByRole('button', { name: 'Stundenplan' })).toBeVisible();
	await page.getByRole('button', { name: 'Stundenplan' }).click();
	await expect(page.getByText('Stundenplan 2. Halbjahr')).toBeVisible();


	// Der Reiter Unterricht setzt wie die Personaldaten deren Kompetenz voraus
	await expect(page.getByRole('button', { name: 'Unterricht', exact: true })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Personaldaten' })).toHaveCount(0);
	await expect(page.getByRole('button', { name: 'Einwilligungen' })).toBeVisible();
	await page.getByRole('button', { name: 'Einwilligungen' }).click();
	await expect(page.getByRole('heading', { name: 'Nicht abgefragt' })).toBeVisible();
	await expect(page.getByRole('button', { name: 'Lernplattformen' })).toBeVisible();
	await page.getByRole('button', { name: 'Lernplattformen' }).click();
	await expect(page.locator('.page').getByRole('table')).toBeVisible();
});

test('Nicht privilegierter User können Oberstufe nicht bearbeiten', async ({ page }) => {
	test.setTimeout(60_000);
	const { loginBISZ } = useLoginUtilsClient(targetHost, page);
	await loginBISZ();
	await expect(page.getByRole('link', { name: 'Oberstufe' })).not.toBeVisible();
});

test('Nicht privilegierter User können Einstellung nicht vornehmen', async ({ page }) => {
	test.setTimeout(60_000);
	const { loginBISZ } = useLoginUtilsClient(targetHost, page);
	await loginBISZ();
	await expect(page.getByRole('link', { name: 'Einstellung' })).not.toBeVisible();
});
