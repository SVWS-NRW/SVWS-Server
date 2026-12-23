import { expect, test } from '@playwright/test';
import { useLoginUtilsClient } from '@testDev/client/utils/LoginUtils';
import { frontendURL } from '@testUtils/APIUtils';

test.use({
	ignoreHTTPSErrors: true,
});

const targetHost = frontendURL;

test('Smoke Test für alte Gruppenprozesse, anhand des Haltestellen Katalogs', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);

	// locators
	const headlineLocator = page.locator('.svws-headline');

	const auswahlItem1Checkbox = page.getByRole('row', { name: '628 Meckelstraße' }).getByRole('checkbox');
	const auswahlItem2Checkbox = page.getByRole('row', { name: '628 Fingscheid' }).getByRole('checkbox');
	const einzelansicht = /628 Meckelstraße|628 Fingscheid|RE7 Hauptbahnhof/;

	// loginAdmin
	await loginAdmin();

	// Schule -> Haltestellen Katalog aufrufen
	await page.getByRole('link', { name: 'Schule' }).click();
	await page.getByRole('row', { name: 'Kataloge' }).click();
	await page.getByRole('link', { name: 'Haltestellen' }).click();

	// prüfen, ob die Einzelansicht erscheint
	await expect(headlineLocator).toContainText(einzelansicht);

	// zwei Haltestellen selektieren
	await auswahlItem1Checkbox.check();
	await auswahlItem2Checkbox.check();

	// Prüfen, ob die Gruppenprozesse im Titel erscheinen
	await expect(headlineLocator).toContainText('Gruppenprozesse');

	// Prüfe richtige URL
	await expect(page).toHaveURL(/.*\/schule\/haltestellen\/gruppenprozesse/);

	// Selektion der Haltestellen zurücknehmen
	await auswahlItem1Checkbox.uncheck();
	await auswahlItem2Checkbox.uncheck();

	// prüfen, ob die Einzelansicht erscheint
	await expect(headlineLocator).toContainText(einzelansicht);
});
