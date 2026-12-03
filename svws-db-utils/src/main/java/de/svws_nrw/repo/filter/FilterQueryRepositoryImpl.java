package de.svws_nrw.repo.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.svws_nrw.db.DBEntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * Implementierung von {@link FilterQueryRepository}, die Filterabfragen mit der Criteria API über den {@link DBEntityManager} ausführt.
 *
 * <p>Neben dem Filter wird immer auf die dem Schuljahresabschnitt zugeordneten Datensätze eingeschränkt und, falls die Entity einen Löschvermerk hat, auf nicht
 * gelöschte Datensätze.</p>
 */
public final class FilterQueryRepositoryImpl implements FilterQueryRepository {

	private final DBEntityManager conn;

	/**
	 * Erzeugt ein neues Repository für die übergebene Datenbankverbindung.
	 *
	 * @param conn die Datenbankverbindung
	 *
	 * @throws NullPointerException wenn die Verbindung {@code null} ist
	 */
	public FilterQueryRepositoryImpl(final DBEntityManager conn) {
		this.conn = Objects.requireNonNull(conn, "Die Verbindung darf nicht null sein.");
	}

	@Override
	public List<Long> findIds(final FilterEntityDescriptor descriptor, final FilterQuery query) {
		Objects.requireNonNull(descriptor, "Der Descriptor darf nicht null sein.");
		Objects.requireNonNull(query, "Die Filterabfrage darf nicht null sein.");

		final var cb = conn.getCriteriaBuilder();
		final var criteriaQuery = cb.createQuery(Long.class);
		final Root<?> root = criteriaQuery.from(descriptor.entityClass());
		criteriaQuery.select(root.<Long>get(descriptor.idProperty()));
		criteriaQuery.where(buildRestrictions(cb, criteriaQuery, root, descriptor, query));

		return conn.query(criteriaQuery).getResultList();
	}

	private static Predicate[] buildRestrictions(final CriteriaBuilder cb, final CriteriaQuery<Long> criteriaQuery, final Root<?> root,
			final FilterEntityDescriptor descriptor, final FilterQuery query) {
		final List<Predicate> restrictions = new ArrayList<>();
		restrictions.add(buildSchuljahresabschnittRestriction(cb, criteriaQuery, root, descriptor, query.idSchuljahresabschnitt()));
		if (descriptor.hasLoeschvermerk()) {
			restrictions.add(buildNotDeletedRestriction(cb, root, descriptor.loeschvermerkProperty()));
		}
		if (!query.root().isEmpty()) {
			restrictions.add(new FilterPredicateBuilder(cb, root).build(query.root()));
		}

		return restrictions.toArray(Predicate[]::new);
	}

	/*
	 * Beschränkt auf Datensätze, die dem Schuljahresabschnitt zugeordnet sind, d. h. zu denen in der Entity der Abschnittszuordnung
	 * ein passender Eintrag existiert (EXISTS-Unterabfrage). So werden auch Datensätze gefunden, deren aktueller Abschnitt ein anderer ist.
	 */
	private static Predicate buildSchuljahresabschnittRestriction(final CriteriaBuilder cb, final CriteriaQuery<Long> criteriaQuery,
			final Root<?> root, final FilterEntityDescriptor descriptor, final long idSchuljahresabschnitt) {
		final var relation = descriptor.schuljahresabschnittRelation();
		final var subquery = criteriaQuery.subquery(Long.class);
		final Root<?> relationRoot = subquery.from(relation.entityClass());
		final Path<Long> reference = relationRoot.get(relation.referenceProperty());
		subquery.select(reference)
				.where(cb.equal(reference, root.get(descriptor.idProperty())),
						cb.equal(relationRoot.get(relation.schuljahresabschnittProperty()), idSchuljahresabschnitt));

		return cb.exists(subquery);
	}

	/* Schließt Datensätze mit gesetztem Löschvermerk aus. Ein fehlender Löschvermerk (null) gilt wie im Bestand als nicht gelöscht. */
	private static Predicate buildNotDeletedRestriction(final CriteriaBuilder cb, final Root<?> root, final String loeschvermerkProperty) {
		final Path<Boolean> loeschvermerk = root.get(loeschvermerkProperty);

		return cb.or(cb.isNull(loeschvermerk), cb.equal(loeschvermerk, Boolean.FALSE));
	}
}
