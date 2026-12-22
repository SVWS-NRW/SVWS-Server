import { expect, test } from '@playwright/test';
import { useLoginUtilsClient } from '@testDev/client/utils/LoginUtils';
import { getResetButton, getSaveButton, startGruppenprozessMitSchuelern } from '@testDev/client/utils/SchuelerGruppenprozesseUtils';
import { frontendURL } from '@testUtils/APIUtils';

test.use({
	ignoreHTTPSErrors: true,
});

const targetHost = frontendURL;

test('Smoke Test Gruppenprozesse', async ({ page }) => {
	const { loginAdmin } = useLoginUtilsClient(targetHost, page);

	// locators
	const headlineLocator = page.locator('.svws-headline');
	const subheadlineLocator = page.locator('.svws-subline');

	const saveBtnLocator = await getSaveButton(page);
	const resetBtnLocator = await getResetButton(page);

	const auswahlItemCheckbox = page.getByRole('row', { name: '09a Bechtel Kerstin' }).getByRole('checkbox');

	const statusSelectFieldLocator = page.locator('.ui-select').filter({ has: page.getByLabel('Status') });

	// loginAdmin
	await loginAdmin();

	// Prüfe Headline von initialer Page
	await expect(headlineLocator).toContainText('Eleonora Externa');
	await expect(subheadlineLocator).toBeHidden();

	await startGruppenprozessMitSchuelern(page, ['09a Ankel Matthias', '09a Bechtel Kerstin'], false);

	// Prüfen, ob Mehrfachauswahl mit Schülern im Titel erscheint
	await expect(headlineLocator).toContainText('Mehrfachauswahl');
	await expect(subheadlineLocator).toContainText('Matthias Ankel, Kerstin Bechtel');

	// Prüfe richtige URL
	await expect(page).toHaveURL(/.*\/schueler\/gruppenprozesse\/allgemeines/);

	// Prüfen, ob alle Tabs angezeigt werden und der richtige Tab als Default selektiert wurde
	const tabsLocator = page.locator('.svws-ui-tab-button');
	await expect(tabsLocator).toContainText(['Allgemeines', 'Individualdaten']);
	await expect(tabsLocator.locator(':scope.svws-active')).toContainText('Allgemeines');

	// Auf Individualdaten wechseln
	await tabsLocator.filter({ hasText: 'Individualdaten' }).click();
	await expect(page).toHaveURL(/.*\/schueler\/gruppenprozesse\/daten/);

	// Prüfen ob alle Individualdaten Content-Cards angezeigt werden
	await expect(page.locator('.content-card--header'))
		.toContainText(['Statusdaten', 'Staatsangehörigkeit und Konfession', 'Migrationshintergrund']);
	// Prüfen, ob Status initial leer
	await expect(statusSelectFieldLocator).toContainText("");

	// Status Änderung vornehmen
	await statusSelectFieldLocator.click();
	await statusSelectFieldLocator.locator('li').filter({ hasText: '2 - Aktiv' }).click();

	// Prüfen, ob Änderung im Feld angezeigt wird und Auswahl nicht mehr möglich ist
	await expect(statusSelectFieldLocator).toContainText('2 - Aktiv');
	await expect(auswahlItemCheckbox).toBeDisabled();

	// Änderungen zurücksetzen
	await resetBtnLocator.click();

	// Prüfen, ob ohne offene Änderungen Auswahl möglich ist
	await expect(auswahlItemCheckbox).toBeEnabled();

	// Status Änderung vornehmen und speichern
	await statusSelectFieldLocator.click();
	await statusSelectFieldLocator.locator('li').filter({ hasText: '2 - Aktiv' }).click();
	await saveBtnLocator.click();

	// Prüfe, ob Status danach geleert wurde, die Aktions-Buttons ohne offene Änderungen ausgeblendet sind und die Auswahl wieder aktiv ist
	await expect(statusSelectFieldLocator).toContainText("");
	await expect(saveBtnLocator).toBeHidden();
	await expect(resetBtnLocator).toBeHidden();
	await expect(auswahlItemCheckbox).toBeEnabled();

	// Selektion der Schüler zurücknehmen
	await auswahlItemCheckbox.uncheck();
	await page.getByRole('row', { name: '09a Ankel Matthias' }).getByRole('checkbox').uncheck();

	// prüfen, ob Einzelansicht Individualdaten erscheint
	await expect(headlineLocator).toContainText('Eleonora Externa');
	await expect(subheadlineLocator).toBeHidden();
});
