import { mount } from "@vue/test-utils";
import { afterEach, beforeEach, describe, expect, test, vi } from "vitest";
import { defineComponent, h, ref } from "vue";

import { useScrollToRow } from "@ui/ui/composables/useScrollToRow";

describe("useScrollToRow", () => {

	const scrollIntoView = vi.fn<Element["scrollIntoView"]>();

	beforeEach(() => {
		scrollIntoView.mockClear();
		vi.spyOn(Element.prototype, "scrollIntoView").mockImplementation(scrollIntoView);
	});

	afterEach(() => {
		vi.restoreAllMocks();
	});

	function getScrolledRows(): string[] {
		return scrollIntoView.mock.contexts.map(element => (element as unknown as Element).id);
	}

	function mountRows(initialKeys: number[]) {
		const keys = ref(initialKeys);
		const { rowRef, scrollToRow } = useScrollToRow<number>();
		const wrapper = mount(defineComponent({
			setup: () => () => h("div", keys.value.map(key => h("p", { key, id: `row-${key}`, ref: rowRef(key) }))),
		}));
		return { keys, rowRef, scrollToRow, wrapper };
	}

	test("scrollt zu einer vorhandenen Zeile", async () => {
		const { scrollToRow } = mountRows([1, 2, 3]);
		await scrollToRow(2);
		expect(getScrolledRows()).toEqual(["row-2"]);
		expect(scrollIntoView).toHaveBeenCalledWith({ block: "nearest" });
	});

	test("scrollt zu einer Zeile, die erst mit dem nächsten Rendern entsteht", async () => {
		const { keys, scrollToRow } = mountRows([1, 3]);
		keys.value = [1, 2, 3];
		await scrollToRow(2);
		expect(getScrolledRows()).toEqual(["row-2"]);
	});

	test("scrollt mehrmals nacheinander, auch zu derselben Zeile", async () => {
		const { scrollToRow } = mountRows([1, 2, 3]);
		await scrollToRow(3);
		await scrollToRow(1);
		await scrollToRow(1);
		expect(getScrolledRows()).toEqual(["row-3", "row-1", "row-1"]);
	});

	test.each([99, null])("scrollt nicht, wenn es die Zeile %s nicht gibt", async (key) => {
		const { scrollToRow } = mountRows([1, 2, 3]);
		await scrollToRow(key);
		expect(scrollIntoView).not.toHaveBeenCalled();
	});

	test("setzt das ref nach dem Scrollen zurück", async () => {
		const { rowRef, scrollToRow } = mountRows([1]);
		await scrollToRow(1);
		expect(rowRef(1)).toBeUndefined();
	});

});
