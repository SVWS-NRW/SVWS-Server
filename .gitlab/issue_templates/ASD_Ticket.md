## Obervalidatoren

Bitte eintragen, welcher Subvalidator was prüft. Die Nummer genügt, z. B. „00“ für KA00. Für den Obervalidator bitte immer die JSON-Spezifikation angeben.

| Obervalidator | Pflichtfeld | Leerzeichen | Darf nur einmal vorkommen | Gültige E-Mail | Gültige Telefonnummer | Gültiges Datum | Zeichenlänge | Zahlenbereich | Nachkommastellen | Datumsbereich | Anzahl ausgewählter Einträge |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| [Kürzel](JSON-Link) | | | | | | | | | | | |

<details>
<summary>Beispiel</summary>

| Obervalidator | Pflichtfeld | Leerzeichen | Darf nur einmal vorkommen | Gültige E-Mail | Gültige Telefonnummer | Gültiges Datum | Zeichenlänge | Zahlenbereich | Nachkommastellen | Datumsbereich | Anzahl ausgewählter Einträge |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| [SSN](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/schueler/ValidatorSsnSchuelerStammdatenNachname.json) | 00, 10 | | | | | | | | | | |
| [SSD](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/schueler/ValidatorSsdSchuelerStammdatenGeburtsdatum.json) | 00 | | | | | 01 | | | | | |
| [SSMK](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/schueler/ValidatorSsmkSchuelerStammdatenMigrationshintergrundKombination.json) | | | | | | | | | | | |
| [SSMZ](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/schueler/ValidatorSsmzSchuelerStammdatenMigrationshintergrundZuzugsjahr.json) | | | | | | | | | | 11 | |
| [LSV](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/lehrer/ValidatorLsvLehrerStammdatenVorname.json) | 00, 10 | 12 | | | | | | | | | |
| [UW](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/kurse/ValidatorUwUnterrichtsverteilungsdatenWochenstunden.json) | 00 | | | | | | | 10 | | | |
| [KA](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/klassen/ValidatorKaKlassenAbkuerzung.json) | 00 | | 10 | | | | 11 | | | | |
| [KL](https://git.svws-nrw.de/svws/SVWS-Server/-/blob/dev/svws-asd/src/main/resources/de/svws_nrw/asd/validate/klassen/ValidatorKlKlassenKlassenleitung.json) | | | | | | | | | | | 10 |

- **Zeichenlänge, Zahlenbereich, Datumsbereich, Anzahl ausgewählter Einträge**: eintragen, wenn eine Unter- oder Obergrenze geprüft wird.
- **Nachkommastellen**: auch eintragen, wenn nur ganze Zahlen erlaubt sind.
- Wird nichts davon geprüft, bleibt die Zeile leer (siehe SSMK).
- Andere Prüfungen (z. B. ob ein Wert im Katalog steht) müssen nicht angegeben werden.

</details>

/status "Ready For Refinement"

/label Tickettyp::Story

/label init

/label ASD::*
