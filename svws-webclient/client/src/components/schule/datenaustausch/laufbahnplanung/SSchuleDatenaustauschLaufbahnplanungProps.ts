import type { OperationResponse } from "@core/core/data/OperationResponse";

export interface SchuleDatenaustauschLaufbahnplanungProps {
	setGostLupoImportMDBFuerJahrgang: (formData: FormData, mode: 'none' | 'schueler' | 'all') => Promise<OperationResponse>;
}