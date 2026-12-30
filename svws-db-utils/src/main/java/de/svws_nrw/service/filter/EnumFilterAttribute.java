package de.svws_nrw.service.filter;

import de.svws_nrw.core.types.filter.FilterAttributeType;

/**
 * Ein Filterattribut, dessen Werte aus einem Enum stammen.
 */
public class EnumFilterAttribute implements FilterAttribute {

	private final FilterAttributeKey key;
	private final String label;
	private final String enumName;

	private final FilterCategoryKey keyCategory;
	private final FilterSection section;

	private final AttributeTarget target;

	/**
	 * Erzeugt ein neues {@link EnumFilterAttribute}.
	 *
	 * @param key Schlüssel des Attributes
	 * @param label Anzeigename des Attributes
	 * @param enumName Name des Enums
	 * @param keyCategory Schlüssel der Kategorie
	 * @param section Abschnitt innerhalb der Kategorie oder {@code null}, wenn das Attribut zu keinem Abschnitt gehört
	 * @param target Zuordnung zum Entity-Feld, aus dem der zu filternde Wert ermittelt wird
	 */
	public EnumFilterAttribute(
			final FilterAttributeKey key,
			final String label,
			final String enumName,
			final FilterCategoryKey keyCategory,
			final FilterSection section,
			final AttributeTarget target) {
		this.key = key;
		this.label = label;
		this.enumName = enumName;
		this.keyCategory = keyCategory;
		this.section = section;
		this.target = target;
	}

	/**
	 * Liefert den Schlüssel des Filterattributes zurück.
	 *
	 * @return Schlüssel
	 */
	@Override
	public FilterAttributeKey getKey() {
		return this.key;
	}

	/**
	 * Liefert den Anzeigename des Filterattributes zurück.
	 *
	 * @return Anzeigename
	 */
	@Override
	public String getLabel() {
		return this.label;
	}

	/**
	 * Liefert den Schlüssel der Kategorie zurück.
	 *
	 * @return Schlüssel
	 */
	@Override
	public FilterCategoryKey getKeyCategory() {
		return this.keyCategory;
	}

	/**
	 * Liefert den Abschnitt zurück, unter dem das Filterattribut innerhalb seiner Kategorie steht.
	 *
	 * @return Abschnitt oder {@code null}, wenn das Filterattribut zu keinem Abschnitt gehört
	 */
	@Override
	public FilterSection getSection() {
		return this.section;
	}

	/**
	 * Liefert den Typ des Filterattributes zurück.
	 *
	 * @return {@link FilterAttributeType#ENUM}
	 */
	@Override
	public FilterAttributeType getType() {
		return FilterAttributeType.ENUM;
	}

	/**
	 * Liefert den Namen des Enums zurück, aus dem die Werte stammen.
	 *
	 * @return Name des Enums
	 */
	@Override
	public String getSource() {
		return this.enumName;
	}

	/**
	 * Liefert die technische Zuordnung dieses Filterattributs zu dem Entity-Feld, aus dem der zu filternde Wert ermittelt wird.
	 *
	 * <p>Die Zuordnung ist ein internes Implementierungsdetail und nicht die stabile fachliche Identität des Filterattributs.
	 * Dafür ist der {@link FilterCategoryKey} vorgesehen.</p>
	 *
	 * @return die Entity-Zuordnung; darf nicht {@code null} sein
	 */
	@Override
	public AttributeTarget getTarget() {
		return this.target;
	}

	/**
	 * Liefert den Namen des Enums zurück.
	 *
	 * @return Name des Enums
	 */
	public String getEnumName() {
		return enumName;
	}

}
