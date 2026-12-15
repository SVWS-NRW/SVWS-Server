[# th:with="schueler = ${Schueler}, anzahl = ${#lists.size(schueler)}"]
    Schueler-Leistungsuebersicht-Detailliert
    [# th:if="${anzahl == 1}"]
        _[(${ #strings.replace(schueler[0].nachname(), ' ', '_') })]__[(${ #strings.replace(schueler[0].vorname(), ' ', '_') })]_([(${ schueler[0].id() })])
    [/]
[/]
[# th:if="${VorlageParameter.get('dateinameMitZeitstempel')}"]_[(${ #aktuell.formatiert('yyyyMMdd-HHmm') })][/]
