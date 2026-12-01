import type { OperationResponse } from "@core/core/data/OperationResponse";

export interface SchuleDatenaustauschUntisImporteProps {
	importUntisStundenplanGPU001: (formData: FormData, ignoreMissing: boolean) => Promise<OperationResponse>;
	importUntisRaeumeGPU005: (formData: FormData) => Promise<OperationResponse>;
}
