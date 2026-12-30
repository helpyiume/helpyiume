package com.example.data

import androidx.compose.ui.graphics.Color

enum class RomaniaRegion(
    val id: String,
    val displayName: String,
    val rhythmLabel: String,
    val speechRate: Float,
    val pitch: Float,
    val colorHex: Long,
    val aiStyleGuidance: String,
) {
    ARDEAL(
        id = "ardeal",
        displayName = "Ardeal (Transilvania)",
        rhythmLabel = "Calm, așezat și cald",
        speechRate = 0.87f,
        pitch = 1.02f,
        colorHex = 0xFF2563EB,
        aiStyleGuidance = "Vorbește într-un ritm calm, așezat, cald și răbdător, cu farmec ardelenesc blând (poți folosi rar și natural cuvinte ca „fain”, „no”, „amu”, „drag”, dar păstrează textul foarte clar și ușor de citit pentru copii).",
    ),
    MOLDOVA(
        id = "moldova",
        displayName = "Moldova",
        rhythmLabel = "Melodios, dulce și primitor",
        speechRate = 0.93f,
        pitch = 1.06f,
        colorHex = 0xFF059669,
        aiStyleGuidance = "Vorbește cu o intonație caldă, melodioasă, blândă și primitoare, specifică Moldovei (poți presăra ușor și respectuos cuvinte ca „dragă”, „strașnic”, „acuși”, fără exagerări sau caricature).",
    ),
    BUCOVINA(
        id = "bucovina",
        displayName = "Bucovina",
        rhythmLabel = "Liniștit, poetic și politicos",
        speechRate = 0.89f,
        pitch = 1.04f,
        colorHex = 0xFF0D9488,
        aiStyleGuidance = "Vorbește domol, cald, foarte politicos și poetic, cu liniștea și ospitalitatea specifică Bucovinei.",
    ),
    BANAT(
        id = "banat",
        displayName = "Banat",
        rhythmLabel = "Echilibrat, limpede și prietenos",
        speechRate = 0.92f,
        pitch = 1.03f,
        colorHex = 0xFF7C3AED,
        aiStyleGuidance = "Vorbește clar, echilibrat, mândru și prietenos, cu ritmul domol și ordonat specific Banatului (poți folosi rar „fain” sau „amu”).",
    ),
    CRISANA(
        id = "crisana",
        displayName = "Crișana",
        rhythmLabel = "Domol, senin și deschis",
        speechRate = 0.90f,
        pitch = 1.04f,
        colorHex = 0xFF4F46E5,
        aiStyleGuidance = "Vorbește senin, liniștit și deschis, cu inflexiuni calde din vestul țării.",
    ),
    MARAMURES(
        id = "maramures",
        displayName = "Maramureș",
        rhythmLabel = "Vesel, cald și ospitalier",
        speechRate = 0.91f,
        pitch = 1.06f,
        colorHex = 0xFF0891B2,
        aiStyleGuidance = "Vorbește vesel, cald și apropiat, cu drag de tradiție și voie bună ca în Maramureș (poți folosi rar „drăguț” sau „fain”).",
    ),
    OLTENIA(
        id = "oltenia",
        displayName = "Oltenia",
        rhythmLabel = "Energic, sprinten și isteț",
        speechRate = 1.06f,
        pitch = 1.08f,
        colorHex = 0xFFEA580C,
        aiStyleGuidance = "Vorbește cu energie, ritm sprinten, istețime și umor cald specific Olteniei (poți folosi din când în când o formulă jucăușă și vie, fără să fie greu de înțeles).",
    ),
    MUNTENIA(
        id = "muntenia",
        displayName = "Muntenia",
        rhythmLabel = "Natural, alert și clar",
        speechRate = 0.99f,
        pitch = 1.05f,
        colorHex = 0xFF1A73E8,
        aiStyleGuidance = "Vorbește natural, alert, prietenos și foarte clar, în ritmul cursiv al Munteniei.",
    ),
    DOBROGEA(
        id = "dobrogea",
        displayName = "Dobrogea",
        rhythmLabel = "Relaxat, luminos și aerisit",
        speechRate = 0.96f,
        pitch = 1.05f,
        colorHex = 0xFF0284C7,
        aiStyleGuidance = "Vorbește relaxat, luminos, deschis și primitor, ca o briză calmă de vară la mare în Dobrogea.",
    ),
    BUCURESTI(
        id = "bucuresti",
        displayName = "București",
        rhythmLabel = "Modern, dinamic și direct",
        speechRate = 1.04f,
        pitch = 1.05f,
        colorHex = 0xFFDB2777,
        aiStyleGuidance = "Vorbește modern, dinamic, clar și direct, cu energie urbană prietenoasă și respectuoasă specifică Bucureștiului.",
    );

    val color: Color get() = Color(colorHex)
}

/**
 * All 41 counties of Romania + București, with accurate normalized map coordinates (0..1)
 * corresponding to the silhouette of Romania drawn in RomaniaMapCard.
 */
data class RomaniaCounty(
    val code: String,
    val name: String,
    val region: RomaniaRegion,
    val mapX: Float,
    val mapY: Float,
)

object RomaniaCounties {
    val all: List<RomaniaCounty> = listOf(
        // Maramureș & Crișana
        RomaniaCounty("SM", "Satu Mare", RomaniaRegion.MARAMURES, 0.25f, 0.14f),
        RomaniaCounty("MM", "Maramureș", RomaniaRegion.MARAMURES, 0.39f, 0.15f),
        RomaniaCounty("BH", "Bihor", RomaniaRegion.CRISANA, 0.20f, 0.30f),
        RomaniaCounty("SJ", "Sălaj", RomaniaRegion.ARDEAL, 0.31f, 0.26f),
        RomaniaCounty("AR", "Arad", RomaniaRegion.CRISANA, 0.14f, 0.44f),

        // Banat
        RomaniaCounty("TM", "Timiș", RomaniaRegion.BANAT, 0.11f, 0.56f),
        RomaniaCounty("CS", "Caraș-Severin", RomaniaRegion.BANAT, 0.18f, 0.69f),

        // Ardeal (Transilvania)
        RomaniaCounty("CJ", "Cluj", RomaniaRegion.ARDEAL, 0.34f, 0.36f),
        RomaniaCounty("BN", "Bistrița-Năsăud", RomaniaRegion.ARDEAL, 0.46f, 0.24f),
        RomaniaCounty("MS", "Mureș", RomaniaRegion.ARDEAL, 0.47f, 0.39f),
        RomaniaCounty("HR", "Harghita", RomaniaRegion.ARDEAL, 0.56f, 0.37f),
        RomaniaCounty("AB", "Alba", RomaniaRegion.ARDEAL, 0.33f, 0.49f),
        RomaniaCounty("HD", "Hunedoara", RomaniaRegion.ARDEAL, 0.27f, 0.58f),
        RomaniaCounty("SB", "Sibiu", RomaniaRegion.ARDEAL, 0.42f, 0.52f),
        RomaniaCounty("BV", "Brașov", RomaniaRegion.ARDEAL, 0.53f, 0.51f),
        RomaniaCounty("CV", "Covasna", RomaniaRegion.ARDEAL, 0.60f, 0.48f),

        // Bucovina & Moldova
        RomaniaCounty("SV", "Suceava", RomaniaRegion.BUCOVINA, 0.59f, 0.17f),
        RomaniaCounty("BT", "Botoșani", RomaniaRegion.MOLDOVA, 0.70f, 0.12f),
        RomaniaCounty("IS", "Iași", RomaniaRegion.MOLDOVA, 0.75f, 0.26f),
        RomaniaCounty("NT", "Neamț", RomaniaRegion.MOLDOVA, 0.65f, 0.29f),
        RomaniaCounty("BC", "Bacău", RomaniaRegion.MOLDOVA, 0.68f, 0.40f),
        RomaniaCounty("VS", "Vaslui", RomaniaRegion.MOLDOVA, 0.78f, 0.38f),
        RomaniaCounty("VN", "Vrancea", RomaniaRegion.MOLDOVA, 0.69f, 0.51f),
        RomaniaCounty("GL", "Galați", RomaniaRegion.MOLDOVA, 0.78f, 0.52f),

        // Oltenia
        RomaniaCounty("MH", "Mehedinți", RomaniaRegion.OLTENIA, 0.24f, 0.78f),
        RomaniaCounty("GJ", "Gorj", RomaniaRegion.OLTENIA, 0.32f, 0.69f),
        RomaniaCounty("VL", "Vâlcea", RomaniaRegion.OLTENIA, 0.41f, 0.65f),
        RomaniaCounty("DJ", "Dolj", RomaniaRegion.OLTENIA, 0.35f, 0.83f),
        RomaniaCounty("OT", "Olt", RomaniaRegion.OLTENIA, 0.45f, 0.80f),

        // Muntenia & București
        RomaniaCounty("AG", "Argeș", RomaniaRegion.MUNTENIA, 0.49f, 0.64f),
        RomaniaCounty("TR", "Teleorman", RomaniaRegion.MUNTENIA, 0.54f, 0.85f),
        RomaniaCounty("DB", "Dâmbovița", RomaniaRegion.MUNTENIA, 0.55f, 0.66f),
        RomaniaCounty("PH", "Prahova", RomaniaRegion.MUNTENIA, 0.60f, 0.61f),
        RomaniaCounty("BZ", "Buzău", RomaniaRegion.MUNTENIA, 0.68f, 0.61f),
        RomaniaCounty("BR", "Brăila", RomaniaRegion.MUNTENIA, 0.77f, 0.62f),
        RomaniaCounty("GR", "Giurgiu", RomaniaRegion.MUNTENIA, 0.61f, 0.83f),
        RomaniaCounty("IF", "Ilfov", RomaniaRegion.MUNTENIA, 0.64f, 0.74f),
        RomaniaCounty("B", "București", RomaniaRegion.BUCURESTI, 0.63f, 0.76f),
        RomaniaCounty("IL", "Ialomița", RomaniaRegion.MUNTENIA, 0.75f, 0.72f),
        RomaniaCounty("CL", "Călărași", RomaniaRegion.MUNTENIA, 0.73f, 0.80f),

        // Dobrogea
        RomaniaCounty("TL", "Tulcea", RomaniaRegion.DOBROGEA, 0.88f, 0.61f),
        RomaniaCounty("CT", "Constanța", RomaniaRegion.DOBROGEA, 0.86f, 0.77f),
    )

    fun fromCode(code: String?): RomaniaCounty? {
        if (code.isNullOrBlank()) return null
        val upper = code.trim().uppercase()
        return all.firstOrNull { it.code == upper }
    }
}
