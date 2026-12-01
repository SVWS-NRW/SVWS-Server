import type { OperationResponse } from "@core/core/data/OperationResponse";

export interface SchuleDatenaustauschKurs42BlockungProps {
	setGostKurs42ImportZip: (formData: FormData) => Promise<OperationResponse>;
}