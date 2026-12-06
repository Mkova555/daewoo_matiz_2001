package com.example.data

enum class DiagramType {
    NONE,
    IGNITION,
    WHEEL,
    FUSES,
    BULBS
}

data class EncyclopediaSpec(
    val label: String,
    val value: String
)

data class EncyclopediaChapter(
    val id: String,
    val category: String,
    val title: String,
    val keywords: List<String>,
    val summary: String,
    val specs: List<EncyclopediaSpec>,
    val steps: List<String>,
    val warnings: List<String>,
    val videoQuery: String,
    val diagram: DiagramType
)

data class EncyclopediaMatch(
    val chapter: EncyclopediaChapter,
    val score: Int,
    val matchedIn: List<String>
)

object EncyclopediaData {
    val CATEGORIES = listOf("Sve", "Motor", "Servis", "Elektrika", "Kvarovi", "Podvozje", "Njega", "Propisi")

    val QUICK_HINTS = listOf("ulje", "osiguraci", "H4", "zupcasti", "ler gas", "gume", "pranje", "tehnicki")

    private val SYNONYMS = listOf(
        listOf("ler", "okretaji", "gasi", "iac", "iacv", "ventil"),
        listOf("far", "svjetlo", "svjetla", "zarulja", "h4", "dugo", "kratko"),
        listOf("remen", "zupcasti", "razvod", "pumpa vode"),
        listOf("tehnicki", "registracija", "pregled", "polica", "eko"),
        listOf("guma", "gume", "felga", "felge", "kotac", "tlak", "dimenzija"),
        listOf("osigurac", "osiguraci", "relej", "struja", "ne pali"),
        listOf("antifriz", "hladenje", "temperatura", "termostat", "prokuhao"),
        listOf("razvodnik", "paljenje", "iskra", "kablovi", "svjecice", "trokira"),
        listOf("pranje", "poliranje", "vosak", "hrda", "pragovi", "lak")
    )

    fun normalizeCroatian(input: String): String {
        return input.lowercase()
            .replace('č', 'c')
            .replace('ć', 'c')
            .replace('ž', 'z')
            .replace('š', 's')
            .replace('đ', 'd')
    }

    private fun expandTerms(token: String): List<String> {
        val group = SYNONYMS.find { arr ->
            arr.any { word -> word.contains(token) || token.contains(word) }
        }
        return if (group != null) (listOf(token) + group).distinct() else listOf(token)
    }

    fun search(query: String, category: String = "Sve"): List<EncyclopediaMatch> {
        val pool = if (category == "Sve") CHAPTERS else CHAPTERS.filter { it.category == category }
        val clean = normalizeCroatian(query.trim())
        if (clean.isEmpty()) {
            return pool.map { EncyclopediaMatch(chapter = it, score = 1, matchedIn = emptyList()) }
        }

        val tokens = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val results = mutableListOf<EncyclopediaMatch>()

        for (ch in pool) {
            val nTitle = normalizeCroatian(ch.title)
            val nCat = normalizeCroatian(ch.category)
            val nKeys = ch.keywords.map { normalizeCroatian(it) }
            val nSum = normalizeCroatian(ch.summary)
            val nSteps = ch.steps.map { normalizeCroatian(it) }
            val nWarn = ch.warnings.map { normalizeCroatian(it) }

            var totalScore = 0
            val where = mutableListOf<String>()
            var allTokensMatched = true

            for (tok in tokens) {
                val vars = expandTerms(tok)
                var s = 0
                if (vars.any { nTitle.contains(it) }) {
                    s += 12
                    if ("Naslov" !in where) where.add("Naslov")
                }
                if (vars.any { v -> nKeys.any { it.contains(v) } }) {
                    s += 9
                    if ("Ključne riječi" !in where) where.add("Ključne riječi")
                }
                if (vars.any { nCat.contains(it) }) {
                    s += 6
                    if ("Kategorija" !in where) where.add("Kategorija")
                }
                if (vars.any { nSum.contains(it) }) {
                    s += 5
                    if ("Opis" !in where) where.add("Opis")
                }
                val hitSpec = ch.specs.find { pair ->
                    val txt = normalizeCroatian("${pair.label} ${pair.value}")
                    vars.any { txt.contains(it) }
                }
                if (hitSpec != null) {
                    s += 7
                    val lbl = "Podatak: ${hitSpec.label}"
                    if (lbl !in where) where.add(lbl)
                }
                if (vars.any { v -> nSteps.any { it.contains(v) } }) {
                    s += 4
                    if ("Koraci" !in where) where.add("Koraci")
                }
                if (vars.any { v -> nWarn.any { it.contains(v) } }) {
                    s += 4
                    if ("Upozorenje" !in where) where.add("Upozorenje")
                }

                if (s == 0) {
                    allTokensMatched = false
                    break
                }
                totalScore += s
            }

            if (allTokensMatched && totalScore > 0) {
                if (nTitle.contains(clean)) totalScore += 15
                results.add(
                    EncyclopediaMatch(
                        chapter = ch,
                        score = totalScore,
                        matchedIn = where.take(3)
                    )
                )
            }
        }

        return results.sortedByDescending { it.score }
    }

    val CHAPTERS: List<EncyclopediaChapter> = listOf(
        EncyclopediaChapter(
            id = "engine",
            category = "Motor",
            title = "1. Motor 0.8 F8CV — Specifikacije, ulje i svjećice",
            keywords = listOf("ulje", "5w30", "10w40", "2.7", "karter", "filter ulja", "svjecice", "ventili", "zazor", "snaga", "f8cv"),
            summary = "Trocilindrični SOHC motor od 796 ccm sa 6 ventila i MPI ubrizgavanjem. Uz redovitu izmjenu ulja vrlo je pouzdan.",
            specs = listOf(
                EncyclopediaSpec("Kod motora i zapremnina", "F8CV — 796 ccm, 3 cilindra, 6 ventila (SOHC)"),
                EncyclopediaSpec("Snaga / Okretni moment", "38 kW (52 KS) @ 6000 o/min | 68,6 Nm @ 4600 o/min"),
                EncyclopediaSpec("Prazan hod (ler gas)", "950 o/min (bez klime) | 1000 o/min (s klimom)"),
                EncyclopediaSpec("Motorno ulje i količina", "2,7 L s filterom (2,5 L bez) — SAE 5W-30, 10W-30 ili 10W-40"),
                EncyclopediaSpec("Zazor ventila (hladan)", "Usis: 0,13–0,17 mm | Ispuh: 0,30–0,34 mm"),
                EncyclopediaSpec("Svjećice i zazor", "NGK BPR5EY-11 (1,1 mm), Champion RN9YC4 (1,1 mm), Bosch WR8DCX (1,2 mm)"),
                EncyclopediaSpec("Redoslijed paljenja", "1 - 3 - 2")
            ),
            steps = listOf(
                "Zagrijte motor 5 minuta na ravnoj podlozi i ugasite auto.",
                "Odvrnite čep kartera (ključ 17 mm) i ispustite staro ulje.",
                "Skinite stari filter, novu gumenu brtvu namažite svježim uljem i zavrnite rukom.",
                "Vratite čep s novom podloškom, ulijte 2,5 L ulja, upalite 30 sekundi pa dopunite do MAX (cca 2,7 L).",
                "Svjećice mijenjajte svakih 30.000 km; pazite na redoslijed kablova 1-3-2."
            ),
            warnings = listOf("Ne prelijevajte ulje iznad oznake MAX kako ne bi stradale brtve."),
            videoQuery = "Daewoo Matiz 0.8 oil change spark plugs",
            diagram = DiagramType.IGNITION
        ),
        EncyclopediaChapter(
            id = "timing",
            category = "Servis",
            title = "2. Zupčasti remen, natezač i vodena pumpa",
            keywords = listOf("zupcasti", "remen", "natezac", "vodena pumpa", "razvod", "tdc", "kanalni remen"),
            summary = "Motor F8CV je interferencijski — pucanje zupčastog remena uzrokuje sudar klipova i ventila i skup kvar.",
            specs = listOf(
                EncyclopediaSpec("Interval zamjene", "Svakih 60.000–90.000 km ili najkasnije svakih 5–6 godina"),
                EncyclopediaSpec("Komplet za zamjenu", "Zupčasti remen + natezač + vodena pumpa + semeringi po potrebi"),
                EncyclopediaSpec("Kanalni remen (alternator)", "Kontrola zategnutosti i pukotina svakih 15.000 km")
            ),
            steps = listOf(
                "Odspojite minus klemu akumulatora i skinite prednji desni kotač s oblogom blatobrana.",
                "Skinite klinaste remene i donju remenicu radilice.",
                "Skinite plastične poklopce razvoda (vijci 10 mm).",
                "Poravnajte oznake bregaste i radilice na gornju mrtvu točku (TDC).",
                "Zamijenite vodenu pumpu i natezač, stavite remen i ručno okrenite motor 2 puna kruga radi provjere."
            ),
            warnings = listOf("Ako ste kupili rabljeni Matiz bez računa o zamjeni remena, zamijenite ga odmah."),
            videoQuery = "Daewoo Matiz 0.8 timing belt water pump replacement",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "cooling",
            category = "Motor",
            title = "3. Sustav hlađenja, antifriz i termostat",
            keywords = listOf("antifriz", "rashladna", "tekucina", "termostat", "hladnjak", "ventilator", "pregrijavanje", "grijanje"),
            summary = "Sustav hlađenja prima 3,8 L tekućine. Zračni čep ili neispravan termostat najčešći su uzrok pregrijavanja.",
            specs = listOf(
                EncyclopediaSpec("Kapacitet sustava", "3,8 L (antifriz + destilirana voda 50:50)"),
                EncyclopediaSpec("Otvaranje termostata", "Početno na 82 °C | Potpuno otvoren na 95 °C"),
                EncyclopediaSpec("Ventilator hladnjaka", "Uključuje se oko 93–96 °C preko ECM-a i releja")
            ),
            steps = listOf(
                "Tekućinu ispuštajte isključivo kada je motor potpuno hladan.",
                "Ispustite stari antifriz na donjem crijevu hladnjaka i isperite sustav destiliranom vodom.",
                "Napunite svježu 50:50 mješavinu do MAX na posudi.",
                "Upalite motor s grijanjem kabine na maksimum i stiskanjem crijeva odzračite dok se ne upali ventilator."
            ),
            warnings = listOf("Nikada ne otvarajte čep ekspanzijske posude dok je motor vruć!"),
            videoQuery = "Daewoo Matiz coolant flush thermostat",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "gearbox",
            category = "Servis",
            title = "4. Ručni mjenjač, kvačilo i poluosovine",
            keywords = listOf("mjenjac", "75w85", "2.1", "kvacilo", "lamela", "sajla", "poluosovina", "manzeta"),
            summary = "5-stupanjski ručni mjenjač s mehaničkom sajlom kvačila. Pravilno podešena sajla čuva lamelu i sinkrone.",
            specs = listOf(
                EncyclopediaSpec("Ulje mjenjača", "2,1 L — SAE 75W-85 (API GL-4)"),
                EncyclopediaSpec("Spojka (kvačilo)", "Jednolamelno suho kvačilo na sajlu"),
                EncyclopediaSpec("Kontrola ulja", "Svakih 30.000 km razina; izmjena svakih 60.000 km")
            ),
            steps = listOf(
                "Ako teško ulazi u 1. brzinu ili rikverc, najprije podesite maticu na sajli kvačila kod mjenjača.",
                "Pri zamjeni ulja prvo odvrnite gornji čep za punjenje, tek onda donji za ispuštanje.",
                "Pri svakom servisu provjerite gumene manžete poluosovina."
            ),
            warnings = emptyList(),
            videoQuery = "Daewoo Matiz gearbox oil change clutch cable",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "brakes",
            category = "Podvozje",
            title = "5. Kočioni sustav (diskovi, bubnjevi, DOT 4)",
            keywords = listOf("kocnice", "diskovi", "plocice", "bubnjevi", "pakne", "rucna", "dot4", "kociona"),
            summary = "Naprijed diskovi, straga bubnjevi. Kočionu tekućinu mijenjajte svake 2 godine zbog nakupljanja vlage.",
            specs = listOf(
                EncyclopediaSpec("Prednje kočnice", "Puni diskovi 236 mm"),
                EncyclopediaSpec("Stražnje kočnice", "Bubnjevi s automatskim podešavanjem"),
                EncyclopediaSpec("Kočiona tekućina", "DOT 3 ili DOT 4 (cca 0,5 L za kompletnu izmjenu)")
            ),
            steps = listOf(
                "Provjeravajte debljinu prednjih pločica svakih 10.000 km.",
                "Ako ručna lovi previsoko, očistite stražnje bubnjeve i provjerite sajlu.",
                "Odzračivanje radite od stražnjeg desnog prema prednjem lijevom kotaču."
            ),
            warnings = listOf("Nikada ne koristite staru otvorenu bocu kočione tekućine."),
            videoQuery = "Daewoo Matiz front brake pads replacement",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "wheels",
            category = "Podvozje",
            title = "6. Kotači, gume, felge i tlak",
            keywords = listOf("gume", "145/70 r13", "155/65 r13", "felge", "4x114.3", "matice", "tlak", "centriranje"),
            summary = "Tvorničke 13-colne felge s razmakom rupa 4x114,3 mm. Redovita provjera tlaka štedi gorivo i gume.",
            specs = listOf(
                EncyclopediaSpec("Tvorničke gume", "145/70 R13 ili 155/65 R13"),
                EncyclopediaSpec("Razmak rupa (PCD)", "4 x 114,3 mm | Centralna rupa: 69,1 mm"),
                EncyclopediaSpec("Matice i ET", "M12 x 1,25 | Offset ET45 | Moment stezanja: 90–100 Nm"),
                EncyclopediaSpec("Tlak u gumama", "1,9 – 2,1 bar (hladne gume)")
            ),
            steps = listOf(
                "Tlak mjerite jednom mjesečno na hladnim gumama.",
                "Matice kotača stežite unakrsno i provjerite nakon 50 km.",
                "Označite pozicije guma (PL, PD, ZL, ZD) kod sezonske zamjene."
            ),
            warnings = emptyList(),
            videoQuery = "Daewoo Matiz wheel tire change",
            diagram = DiagramType.WHEEL
        ),
        EncyclopediaChapter(
            id = "fuses",
            category = "Elektrika",
            title = "7. Elektrika, akumulator i kutije osigurača",
            keywords = listOf("osiguraci", "kutija", "ef1", "ef3", "ef15", "ef19", "relej", "akumulator", "35ah", "alternator", "upaljac"),
            summary = "Glavna kutija osigurača je u motornom prostoru (Ef1–Ef20), a pomoćna u kabini lijevo ispod armaturne ploče.",
            specs = listOf(
                EncyclopediaSpec("Akumulator i alternator", "12V 35Ah (246 CCA) | Alternator 65A"),
                EncyclopediaSpec("Ef1 / Ef2 (Glavni)", "Ef1 50A (ABS) | Ef2 40A (glavno napajanje kabine)"),
                EncyclopediaSpec("Ef3 / Ef4 / Ef19", "Ef3 10A (pumpa goriva) | Ef4 10A (injektori) | Ef19 15A (ECM i glavni relej)"),
                EncyclopediaSpec("Ef8–Ef11 (Svjetla)", "10A duga (D/L) i kratka (D/L) svjetla"),
                EncyclopediaSpec("Ef14 / Ef15 / Ef17", "Ef14 10A (klima) | Ef15 25-30A (ventilator) | Ef17 10A (sirena)"),
                EncyclopediaSpec("Kabina (I/P)", "Radio, upaljač (15A/20A), brisači, žmigavci, podizači, unutarnje svjetlo")
            ),
            steps = listOf(
                "Prije provjere osigurača izvadite ključ iz kontakt brave.",
                "Ako auto vergla a pumpa goriva se ne čuje, provjerite Ef3 (10A) i inercijski prekidač.",
                "Pregorjeli osigurač mijenjajte isključivo istom amperažom."
            ),
            warnings = listOf("Nikada ne stavljajte jači osigurač ili žicu umjesto osigurača!"),
            videoQuery = "Daewoo Matiz 2001 fuse box diagram",
            diagram = DiagramType.FUSES
        ),
        EncyclopediaChapter(
            id = "bulbs",
            category = "Elektrika",
            title = "8. Sve žarulje na Matizu (popis grla i snage)",
            keywords = listOf("zarulje", "h4", "far", "pozicija", "w5w", "zmigavac", "stop", "tablica", "rikverc", "maglenka"),
            summary = "Kompletan popis žarulja kako biste uvijek kupili ispravan model za prednje, bočne i stražnje lampe.",
            specs = listOf(
                EncyclopediaSpec("Glavni far (kratko + dugo)", "H4 12V 60/55W (grlo P43t)"),
                EncyclopediaSpec("Prednja pozicija i tablica", "W5W (T10) 12V 5W"),
                EncyclopediaSpec("Prednji/stražnji žmigavci", "PY21W (narančasta) ili P21W 12V 21W"),
                EncyclopediaSpec("Bočni žmigavac", "WY5W / W5W 12V 5W"),
                EncyclopediaSpec("Stop + stražnja pozicija", "P21/5W 12V 21/5W"),
                EncyclopediaSpec("Rikverc i maglenka", "P21W 12V 21W"),
                EncyclopediaSpec("Kabina", "C5W (31 mm) ili W5W ovisno o lampi")
            ),
            steps = listOf(
                "Staklo nove H4 žarulje ne dirajte golim prstima zbog masnoće.",
                "Stražnje lampe skidaju se nakon odvrtanja vijaka s unutarnje strane ruba prtljažnika."
            ),
            warnings = emptyList(),
            videoQuery = "Daewoo Matiz headlight bulb H4 replacement",
            diagram = DiagramType.BULBS
        ),
        EncyclopediaChapter(
            id = "faults",
            category = "Kvarovi",
            title = "9. Česti kvarovi i brza dijagnostika Matiza",
            keywords = listOf("kvar", "nece upaliti", "vergla", "gasi se", "trza", "ler", "iac", "razvodnik", "opticki senzor", "inercijski"),
            summary = "Najčešći tipični kvarovi na Matizu 2001 (0.8 F8CV) i brzi koraci za pronalazak uzroka.",
            specs = listOf(
                EncyclopediaSpec("Nemiran ler / gašenje", "Zaprljan IAC ventil ler gasa na usisu, prljava klapna ili MAP/TPS senzor"),
                EncyclopediaSpec("Trokiranje ili gašenje po kiši/vrućini", "Vlaga ili kvar optičkog senzora u razvodniku paljenja, kapa razvodnika ili bobina"),
                EncyclopediaSpec("Vergla, ne dobiva gorivo", "Aktivirani inercijski prekidač goriva, osigurač Ef3 (10A) ili pumpa goriva"),
                EncyclopediaSpec("Cviljenje pri paljenju", "Labav kanalni remen alternatora ili slab akumulator 35Ah")
            ),
            steps = listOf(
                "Skinite i očistite IAC ventil sprejem za klapne ako okretaji variraju ili se motor gasi na semaforu.",
                "Kod gašenja po kiši provjerite kondenzat u kapi razvodnika i kablove svjećica.",
                "Nakon jakog udarca u rupu pritisnite gumeni vrh inercijskog prekidača goriva."
            ),
            warnings = listOf("Ne perite motor miniwashem bez zaštite razvodnika paljenja i alternatora!"),
            videoQuery = "Daewoo Matiz idle air control valve distributor problem",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "dashboard",
            category = "Kvarovi",
            title = "10. Lampice na instrument tabli i značenje",
            keywords = listOf("lampice", "check engine", "ulje", "akumulator", "temperatura", "abs", "airbag", "rucna", "tabla"),
            summary = "Što znači svaka kontrolna lampica i kada je obavezno odmah zaustaviti vozilo.",
            specs = listOf(
                EncyclopediaSpec("Crvena kantica ulja", "HITNO STANI — prenizak tlak ulja! Odmah ugasite motor."),
                EncyclopediaSpec("Crveni termometar", "HITNO STANI — pregrijavanje motora! Provjerite rashladnu tekućinu kad se ohladi."),
                EncyclopediaSpec("Crveni akumulator", "Alternator ne puni bateriju (remen ili regler/alternator)."),
                EncyclopediaSpec("Crveni uskličnik (!)", "Podignuta ručna kočnica ili premalo kočione tekućine."),
                EncyclopediaSpec("Žuti motor (Check Engine)", "Greška senzora/ubrizgavanja — očitati OBD dijagnostiku.")
            ),
            steps = listOf(
                "Svaka crvena lampica ulja ili temperature znači momentalno zaustavljanje na sigurnom.",
                "Pri davanju kontakta sve lampice moraju zasvijetliti i ugasiti se nakon paljenja."
            ),
            warnings = emptyList(),
            videoQuery = "car dashboard warning lights explained",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "care",
            category = "Njega",
            title = "11. Enciklopedija njege: pranje, poliranje i hrđa",
            keywords = listOf("pranje", "poliranje", "vosak", "hrda", "korozija", "pragovi", "blatobrani", "zima", "sol"),
            summary = "Matiz iz 2001. najviše strada od hrđe na pragovima i stražnjim rubovima blatobrana. Redovito pranje i vosak produljuju život karoserije.",
            specs = listOf(
                EncyclopediaSpec("Pranje auta", "Svakih 14 dana (2x mjesečno), zimi svakih 7–10 dana zbog soli"),
                EncyclopediaSpec("Poliranje i vosak", "2 do 3 puta godišnje (proljeće i pred zimu)"),
                EncyclopediaSpec("Kritične točke hrđe", "Stražnji rubovi blatobrana, pragovi, donji rubovi vrata, podnica")
            ),
            steps = listOf(
                "Perite u hladu metodom dvije kante i autošamponom.",
                "Temeljito isperite blatobrane, pragove i podvozje.",
                "Nakon sušenja nanesite vosak, a pred zimu namažite gumene brtve vrata silikonom."
            ),
            warnings = emptyList(),
            videoQuery = "how to wash wax protect car from rust",
            diagram = DiagramType.NONE
        ),
        EncyclopediaChapter(
            id = "inspection",
            category = "Propisi",
            title = "12. Priprema za tehnički pregled i oprema",
            keywords = listOf("tehnicki", "registracija", "eko test", "oprema", "trokut", "prva pomoc", "prsluk", "brisaci"),
            summary = "Kontrolni popis dan prije tehničkog pregleda kako biste prošli bez ponavljanja.",
            specs = listOf(
                EncyclopediaSpec("Dokumenti", "Prometna dozvola i važeća polica osiguranja"),
                EncyclopediaSpec("Obvezna oprema", "Prsluk, trokut, prva pomoć (važeći datum), rezervne žarulje"),
                EncyclopediaSpec("Najčešći padovi", "Žarulje, ručna kočnica, eko-test, gume, pragovi")
            ),
            steps = listOf(
                "Provjerite svu rasvjetu, brisače, prskalice i trubu.",
                "Prije eko-testa vozite 15–20 minuta da se motor i katalizator zagriju.",
                "Provjerite dubinu profila guma (min 1,6 mm ljetne / 4 mm zimske)."
            ),
            warnings = emptyList(),
            videoQuery = "car inspection checklist before MOT",
            diagram = DiagramType.NONE
        )
    )
}
