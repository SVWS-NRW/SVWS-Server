import type { CoreTypeData } from "@core/asd/data/CoreTypeData";
import { CoreTypeDataNurSchulformen } from "@core/asd/data/CoreTypeDataNurSchulformen";
import { CoreTypeDataNurSchulformenUndSchulgliederungen } from "@core/asd/data/CoreTypeDataNurSchulformenUndSchulgliederungen";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import type { SelectFilter } from "./SelectFilter";

/**
 * Ein Filter für die UiSelect-Komponente. Er behält nur die Katalogeinträge, die selbst bei der Schulform zulässig sind. Der
 * CoreTypeSelectManager bietet dagegen auch Werte an, die nur in einem anderen Schuljahr bei der Schulform zulässig sind.
 */
export class CoreTypeSchulformSelectFilter implements SelectFilter<CoreTypeData> {

	public readonly key: string;

	/** Liefert die Schulform, nach der gefiltert wird */
	private readonly _schulform: () => Schulform;

	/**
	 * Erzeugt einen neuen Filter.
	 *
	 * @param key         der eindeutige Key für den Filter
	 * @param schulform   liefert die Schulform, nach der gefiltert wird
	 */
	public constructor(key: string, schulform: () => Schulform) {
		this.key = key;
		this._schulform = schulform;
	}

	/** Bestimmt die Bezeichner der Schulformen, bei denen der Eintrag zulässig ist. Sind keine angegeben, so gilt er für alle */
	private static getSchulformen(eintrag: CoreTypeData): string[] {
		if (eintrag instanceof CoreTypeDataNurSchulformen) {
			return [...eintrag.schulformen];
		}
		if (eintrag instanceof CoreTypeDataNurSchulformenUndSchulgliederungen) {
			return [...eintrag.zulaessig].map(zulaessig => zulaessig.schulform);
		}
		return [];
	}

	/**
	 * Wendet den Filter auf die übergebenen Optionen an.
	 *
	 * @param options   die Katalogeinträge
	 *
	 * @returns die Liste der zulässigen Katalogeinträge
	 */
	public apply<T extends CoreTypeData>(options: List<T>): List<T> {
		const bezeichner = this._schulform().name();
		const result = new ArrayList<T>();
		for (const option of options) {
			const schulformen = CoreTypeSchulformSelectFilter.getSchulformen(option);
			if ((schulformen.length === 0) || schulformen.includes(bezeichner)) {
				result.add(option);
			}
		}
		return result;
	}

}
