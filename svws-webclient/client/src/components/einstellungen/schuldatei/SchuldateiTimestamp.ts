/**
 * Hilfsfunktionen für die Zeitstempel der Schuldatei. Der Server verwendet UTC im Format yyyy-MM-dd HH:mm:ss.SSS.
 */

/**
 * Liest einen UTC-Zeitstempel des Servers.
 *
 * @param timestamp   der Zeitstempel (Format yyyy-MM-dd HH:mm:ss.SSS, auch mit T als Trenner und ohne Millisekunden)
 *
 * @returns das Datum oder null, wenn der Zeitstempel leer oder ungültig ist
 */
export function parseUtcTimestamp(timestamp: string): Date | null {
	if (!/^\d{4}-\d{2}-\d{2}[ T]\d{2}:\d{2}:\d{2}(\.\d{1,9})?$/.test(timestamp)) {
		return null;
	}
	const date = new Date(`${timestamp.replace(" ", "T")}Z`);
	return Number.isNaN(date.getTime()) ? null : date;
}

/**
 * Formatiert ein Datum als UTC-Zeitstempel im Format des Servers.
 *
 * @param date   das Datum
 *
 * @returns der Zeitstempel im Format yyyy-MM-dd HH:mm:ss.SSS (UTC)
 */
export function toUtcTimestamp(date: Date): string {
	return date.toISOString().replace("T", " ").replace("Z", "");
}

/**
 * Formatiert einen UTC-Zeitstempel des Servers für die Anzeige in der lokalen Zeit.
 *
 * @param timestamp   der Zeitstempel des Servers
 *
 * @returns die Anzeige in der lokalen Zeit oder ein Strich, wenn der Zeitstempel leer oder ungültig ist
 */
export function formatLocal(timestamp: string): string {
	const date = parseUtcTimestamp(timestamp);
	return (date === null) ? "–" : date.toLocaleString("de-DE");
}
