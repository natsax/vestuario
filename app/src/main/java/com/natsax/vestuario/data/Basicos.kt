package com.natsax.vestuario.data

/** Cómo se dibuja una pieza en la ilustración de un outfit básico. */
enum class Forma {
    PLAYERA, TOP, CAMISA, BLUSA_MONO, SUETER, CUELLO_TORTUGA, POLO, CARDIGAN, CHALECO,
    BLAZER, ABRIGO, GABARDINA, CHAMARRA, CHAMARRA_CUERO, IMPERMEABLE,
    PANTALON_ANCHO, JEANS, LEGGINGS, JOGGER, FALDA_PLISADA, FALDA_LARGA, FALDA_CORTA, SHORT,
    VESTIDO, VESTIDO_PUNTO,
    BOTAS_ALTAS, BOTINES, MOCASINES, TENIS, TACONES, FLATS, BOTAS_LLUVIA,
    BOLSA, TOTE, MOCHILA, BUFANDA, BOINA, GORRO, LENTES, CINTURON, PARAGUAS, MEDIAS,
}

enum class Patron { LISO, RAYAS, CUADROS, ROMBOS }

/** Una pieza de un outfit básico: tipo y color como en la ficha de una prenda. */
data class PiezaBasica(
    val tipo: String,
    val color: String,
    val forma: Forma,
    val patron: Patron = Patron.LISO,
) {
    val texto: String get() = "$tipo ${color.lowercase()}" + when (patron) {
        Patron.LISO -> ""
        Patron.RAYAS -> " a rayas"
        Patron.CUADROS -> " a cuadros"
        Patron.ROMBOS -> " de rombos"
    }
}

/** Outfit clásico que viene con la app, dibujado como ilustración (sin fotos de nadie). */
data class OutfitBasico(
    val id: String,
    val nombre: String,
    val coleccion: String,
    val estilo: String,
    val clima: String,
    val piezas: List<PiezaBasica>,
)

/**
 * Outfits básicos y atemporales que vienen con la app. Inspirados en cápsulas clásicas
 * (acogedor, dark academia, old money, prendas atemporales, invierno, lluvias y
 * "pocas prendas, muchos looks"), con combinaciones propias.
 */
object Basicos {
    const val ACOGEDOR = "Acogedor"
    const val DARK = "Dark academia"
    const val OLD = "Old money"
    const val ATEMPORAL = "Atemporales"
    const val INVIERNO = "Cápsula de invierno"
    const val LLUVIAS = "Cápsula de lluvias"
    const val DOCE = "12 prendas, muchos looks"

    val colecciones = listOf(ACOGEDOR, DARK, OLD, ATEMPORAL, INVIERNO, LLUVIAS, DOCE)

    private fun p(tipo: String, color: String, forma: Forma, patron: Patron = Patron.LISO) =
        PiezaBasica(tipo, color, forma, patron)

    val todos: List<OutfitBasico> = listOf(
        // Acogedor
        OutfitBasico("aco1", "Café de la mañana", ACOGEDOR, "Casual", "Frío", listOf(
            p("Abrigo", "Chocolate", Forma.ABRIGO),
            p("Cuello de tortuga", "Chocolate", Forma.CUELLO_TORTUGA),
            p("Pantalón", "Crema", Forma.PANTALON_ANCHO),
            p("Tenis", "Blanco", Forma.TENIS),
            p("Bolsa", "Chocolate", Forma.TOTE),
        )),
        OutfitBasico("aco2", "Temporada de botas", ACOGEDOR, "Casual", "Frío", listOf(
            p("Suéter", "Crema", Forma.SUETER),
            p("Falda", "Gris", Forma.FALDA_PLISADA, Patron.CUADROS),
            p("Medias o mallas", "Negro", Forma.MEDIAS),
            p("Botas", "Chocolate", Forma.BOTAS_ALTAS),
            p("Bolsa", "Vino", Forma.BOLSA),
        )),
        OutfitBasico("aco3", "Días de bufanda", ACOGEDOR, "Casual", "Frío", listOf(
            p("Suéter", "Gris oscuro", Forma.SUETER),
            p("Jeans", "Gris oscuro", Forma.JEANS),
            p("Bufanda", "Vino", Forma.BUFANDA),
            p("Tenis", "Blanco", Forma.TENIS),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),
        OutfitBasico("aco4", "Del día a la noche", ACOGEDOR, "Elegante", "Templado", listOf(
            p("Blusa", "Vino", Forma.SUETER),
            p("Pantalón", "Café", Forma.PANTALON_ANCHO),
            p("Cinturón", "Negro", Forma.CINTURON),
            p("Mocasines", "Negro", Forma.MOCASINES),
            p("Bolsa", "Café", Forma.BOLSA),
        )),
        OutfitBasico("aco5", "Chica de ciudad", ACOGEDOR, "Casual", "Frío", listOf(
            p("Suéter", "Crema", Forma.SUETER, Patron.RAYAS),
            p("Short", "Negro", Forma.SHORT),
            p("Medias o mallas", "Negro", Forma.MEDIAS),
            p("Botas", "Negro", Forma.BOTAS_ALTAS),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),
        OutfitBasico("aco6", "Mañana fría", ACOGEDOR, "Casual", "Frío", listOf(
            p("Abrigo", "Camel", Forma.ABRIGO),
            p("Suéter", "Chocolate", Forma.SUETER),
            p("Jeans", "Mezclilla", Forma.JEANS),
            p("Bufanda", "Chocolate", Forma.BUFANDA),
            p("Botines", "Camel", Forma.BOTINES),
        )),
        OutfitBasico("aco7", "Simple y chic", ACOGEDOR, "Elegante", "Templado", listOf(
            p("Suéter", "Gris oscuro", Forma.SUETER),
            p("Falda", "Negro", Forma.FALDA_LARGA),
            p("Flats", "Vino", Forma.FLATS),
            p("Bolsa", "Vino", Forma.BOLSA),
        )),
        OutfitBasico("aco8", "Clima de suéter", ACOGEDOR, "Casual", "Frío", listOf(
            p("Suéter", "Gris", Forma.SUETER),
            p("Falda", "Gris oscuro", Forma.FALDA_PLISADA),
            p("Calcetines", "Blanco", Forma.MEDIAS),
            p("Mocasines", "Negro", Forma.MOCASINES),
            p("Bolsa", "Vino", Forma.BOLSA),
        )),

        // Dark academia
        OutfitBasico("dar1", "Biblioteca antigua", DARK, "Trabajo", "Frío", listOf(
            p("Abrigo", "Chocolate", Forma.ABRIGO),
            p("Blusa", "Beige", Forma.CAMISA),
            p("Falda", "Negro", Forma.FALDA_PLISADA),
            p("Botines", "Negro", Forma.BOTINES),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),
        OutfitBasico("dar2", "Clase de literatura", DARK, "Casual", "Templado", listOf(
            p("Chaleco", "Café", Forma.CHALECO, Patron.ROMBOS),
            p("Camisa", "Crema", Forma.CAMISA),
            p("Falda", "Gris oscuro", Forma.FALDA_PLISADA, Patron.CUADROS),
            p("Mocasines", "Negro", Forma.MOCASINES),
            p("Bolsa", "Chocolate", Forma.BOLSA),
        )),
        OutfitBasico("dar3", "Moño y tinta", DARK, "Elegante", "Templado", listOf(
            p("Blusa", "Blanco", Forma.BLUSA_MONO),
            p("Falda", "Café", Forma.FALDA_PLISADA),
            p("Gorro o boina", "Chocolate", Forma.BOINA),
            p("Flats", "Negro", Forma.FLATS),
            p("Mochila", "Negro", Forma.MOCHILA),
        )),
        OutfitBasico("dar4", "Tarde de estudio", DARK, "Casual", "Frío", listOf(
            p("Cuello de tortuga", "Negro", Forma.CUELLO_TORTUGA),
            p("Pantalón", "Beige", Forma.PANTALON_ANCHO),
            p("Derby u oxford", "Negro", Forma.MOCASINES),
            p("Bolsa", "Beige", Forma.TOTE),
            p("Lentes", "Negro", Forma.LENTES),
        )),
        OutfitBasico("dar5", "Gabardina y cuadros", DARK, "Trabajo", "Lluvia", listOf(
            p("Gabardina", "Beige", Forma.GABARDINA),
            p("Cárdigan", "Café", Forma.CARDIGAN),
            p("Falda", "Gris oscuro", Forma.FALDA_LARGA, Patron.CUADROS),
            p("Botines", "Negro", Forma.BOTINES),
            p("Bufanda", "Café", Forma.BUFANDA, Patron.CUADROS),
        )),

        // Old money
        OutfitBasico("old1", "Club de campo", OLD, "Elegante", "Calor", listOf(
            p("Polo", "Azul marino", Forma.POLO),
            p("Falda", "Blanco", Forma.FALDA_PLISADA),
            p("Flats", "Crema", Forma.FLATS),
            p("Bolsa", "Camel", Forma.BOLSA),
            p("Cinturón", "Café", Forma.CINTURON),
        )),
        OutfitBasico("old2", "Herencia", OLD, "Trabajo", "Templado", listOf(
            p("Blazer", "Camel", Forma.BLAZER),
            p("Cuello de tortuga", "Crema", Forma.CUELLO_TORTUGA),
            p("Pantalón", "Negro", Forma.PANTALON_ANCHO),
            p("Mocasines", "Chocolate", Forma.MOCASINES),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),
        OutfitBasico("old3", "Paseo en velero", OLD, "Casual", "Calor", listOf(
            p("Suéter", "Azul marino", Forma.CARDIGAN),
            p("Top", "Blanco", Forma.TOP),
            p("Short", "Beige", Forma.SHORT),
            p("Mocasines", "Café", Forma.MOCASINES),
        )),
        OutfitBasico("old4", "Invierno en la ciudad", OLD, "Elegante", "Frío", listOf(
            p("Abrigo", "Gris", Forma.ABRIGO),
            p("Suéter", "Camel", Forma.SUETER),
            p("Pantalón", "Crema", Forma.PANTALON_ANCHO),
            p("Botines", "Chocolate", Forma.BOTINES),
            p("Bolsa", "Chocolate", Forma.BOLSA),
        )),
        OutfitBasico("old5", "Vestido de tarde", OLD, "Elegante", "Calor", listOf(
            p("Vestido", "Azul marino", Forma.VESTIDO),
            p("Cárdigan", "Crema", Forma.CARDIGAN),
            p("Flats", "Negro", Forma.FLATS),
            p("Bolsa", "Crema", Forma.BOLSA),
        )),

        // Atemporales
        OutfitBasico("ate1", "Camisa blanca", ATEMPORAL, "Trabajo", "Templado", listOf(
            p("Blazer", "Negro", Forma.BLAZER),
            p("Camisa", "Blanco", Forma.CAMISA),
            p("Jeans", "Mezclilla", Forma.JEANS),
            p("Tacones", "Negro", Forma.TACONES),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),
        OutfitBasico("ate2", "Cuero y rayas", ATEMPORAL, "Casual", "Templado", listOf(
            p("Chamarra", "Negro", Forma.CHAMARRA_CUERO),
            p("Playera", "Blanco", Forma.PLAYERA, Patron.RAYAS),
            p("Jeans", "Azul", Forma.JEANS),
            p("Tenis", "Blanco", Forma.TENIS),
        )),
        OutfitBasico("ate3", "Abrigo camel", ATEMPORAL, "Elegante", "Frío", listOf(
            p("Abrigo", "Camel", Forma.ABRIGO),
            p("Cuello de tortuga", "Negro", Forma.CUELLO_TORTUGA),
            p("Pantalón", "Negro", Forma.PANTALON_ANCHO),
            p("Botines", "Negro", Forma.BOTINES),
            p("Bolsa", "Chocolate", Forma.BOLSA),
        )),
        OutfitBasico("ate4", "Cárdigan crema", ATEMPORAL, "Casual", "Templado", listOf(
            p("Cárdigan", "Crema", Forma.CARDIGAN),
            p("Top", "Negro", Forma.TOP),
            p("Jeans", "Mezclilla", Forma.JEANS),
            p("Flats", "Negro", Forma.FLATS),
            p("Bolsa", "Camel", Forma.BOLSA),
        )),
        OutfitBasico("ate5", "Vestido negro", ATEMPORAL, "Fiesta", "Templado", listOf(
            p("Vestido", "Negro", Forma.VESTIDO),
            p("Blazer", "Beige", Forma.BLAZER),
            p("Tacones", "Negro", Forma.TACONES),
            p("Clutch o cartera de mano", "Dorado", Forma.BOLSA),
        )),

        // Cápsula de invierno
        OutfitBasico("inv1", "Nieve suave", INVIERNO, "Casual", "Frío", listOf(
            p("Abrigo", "Gris", Forma.ABRIGO),
            p("Suéter", "Gris claro", Forma.SUETER),
            p("Leggings", "Negro", Forma.LEGGINGS),
            p("Botas", "Negro", Forma.BOTAS_ALTAS),
            p("Gorro o boina", "Beige", Forma.GORRO),
            p("Bufanda", "Gris oscuro", Forma.BUFANDA),
        )),
        OutfitBasico("inv2", "Domingo en casa", INVIERNO, "Deportivo", "Frío", listOf(
            p("Sudadera", "Gris claro", Forma.SUETER),
            p("Jogger o pants", "Gris", Forma.JOGGER),
            p("Tenis", "Blanco", Forma.TENIS),
            p("Gorro o boina", "Negro", Forma.GORRO),
        )),
        OutfitBasico("inv3", "Vestido de punto", INVIERNO, "Casual", "Frío", listOf(
            p("Vestido", "Gris", Forma.VESTIDO_PUNTO),
            p("Medias o mallas", "Negro", Forma.MEDIAS),
            p("Botines", "Negro", Forma.BOTINES),
            p("Bolsa", "Café", Forma.TOTE),
        )),
        OutfitBasico("inv4", "Oficina en diciembre", INVIERNO, "Trabajo", "Frío", listOf(
            p("Blazer", "Gris", Forma.BLAZER),
            p("Cuello de tortuga", "Café", Forma.CUELLO_TORTUGA),
            p("Pantalón", "Verde olivo", Forma.PANTALON_ANCHO),
            p("Botines", "Café", Forma.BOTINES),
            p("Bolsa", "Negro", Forma.TOTE),
        )),
        OutfitBasico("inv5", "Cárdigan de rayas", INVIERNO, "Casual", "Frío", listOf(
            p("Cárdigan", "Negro", Forma.CARDIGAN, Patron.RAYAS),
            p("Camisa", "Celeste", Forma.CAMISA),
            p("Falda", "Azul marino", Forma.FALDA_LARGA),
            p("Botas", "Negro", Forma.BOTAS_ALTAS),
        )),

        // Cápsula de lluvias
        OutfitBasico("llu1", "Llovizna", LLUVIAS, "Casual", "Lluvia", listOf(
            p("Impermeable", "Negro", Forma.IMPERMEABLE),
            p("Suéter", "Beige", Forma.SUETER),
            p("Jeans", "Azul", Forma.JEANS),
            p("Botas de lluvia", "Negro", Forma.BOTAS_LLUVIA),
            p("Paraguas", "Gris oscuro", Forma.PARAGUAS),
        )),
        OutfitBasico("llu2", "Trench clásico", LLUVIAS, "Trabajo", "Lluvia", listOf(
            p("Gabardina", "Beige", Forma.GABARDINA),
            p("Playera", "Negro", Forma.PLAYERA),
            p("Pantalón", "Negro", Forma.PANTALON_ANCHO),
            p("Mocasines", "Negro", Forma.MOCASINES),
            p("Bolsa", "Café", Forma.TOTE),
        )),
        OutfitBasico("llu3", "Mezclilla y nubes", LLUVIAS, "Casual", "Lluvia", listOf(
            p("Chamarra", "Mezclilla", Forma.CHAMARRA),
            p("Playera", "Blanco", Forma.PLAYERA, Patron.RAYAS),
            p("Leggings", "Negro", Forma.LEGGINGS),
            p("Botines", "Negro", Forma.BOTINES),
            p("Paraguas", "Azul marino", Forma.PARAGUAS),
        )),
        OutfitBasico("llu4", "Tarde gris", LLUVIAS, "Elegante", "Lluvia", listOf(
            p("Blazer", "Beige", Forma.BLAZER),
            p("Vestido", "Negro", Forma.VESTIDO),
            p("Botines", "Negro", Forma.BOTINES),
            p("Bolsa", "Negro", Forma.BOLSA),
        )),

        // 12 prendas, muchos looks
        OutfitBasico("doc1", "Básico 1: blazer y jeans", DOCE, "Trabajo", "Templado", listOf(
            p("Blazer", "Negro", Forma.BLAZER),
            p("Playera", "Blanco", Forma.PLAYERA),
            p("Jeans", "Azul", Forma.JEANS),
            p("Tenis", "Blanco", Forma.TENIS),
        )),
        OutfitBasico("doc2", "Básico 2: trench y falda", DOCE, "Elegante", "Templado", listOf(
            p("Gabardina", "Beige", Forma.GABARDINA),
            p("Camisa", "Blanco", Forma.CAMISA),
            p("Falda", "Negro", Forma.FALDA_CORTA),
            p("Tacones", "Negro", Forma.TACONES),
        )),
        OutfitBasico("doc3", "Básico 3: mezclilla", DOCE, "Casual", "Templado", listOf(
            p("Chamarra", "Mezclilla", Forma.CHAMARRA),
            p("Playera", "Blanco", Forma.PLAYERA),
            p("Pantalón", "Negro", Forma.PANTALON_ANCHO),
            p("Tenis", "Blanco", Forma.TENIS),
        )),
        OutfitBasico("doc4", "Básico 4: cuero y tacón", DOCE, "Fiesta", "Templado", listOf(
            p("Chamarra", "Negro", Forma.CHAMARRA_CUERO),
            p("Top", "Negro", Forma.TOP),
            p("Jeans", "Azul", Forma.JEANS),
            p("Tacones", "Negro", Forma.TACONES),
        )),
        OutfitBasico("doc5", "Básico 5: todo negro", DOCE, "Trabajo", "Templado", listOf(
            p("Blazer", "Negro", Forma.BLAZER),
            p("Camisa", "Blanco", Forma.CAMISA),
            p("Pantalón", "Negro", Forma.PANTALON_ANCHO),
            p("Tacones", "Negro", Forma.TACONES),
        )),
        OutfitBasico("doc6", "Básico 6: falda y tenis", DOCE, "Casual", "Calor", listOf(
            p("Playera", "Blanco", Forma.PLAYERA),
            p("Falda", "Negro", Forma.FALDA_CORTA),
            p("Tenis", "Blanco", Forma.TENIS),
        )),
    )

    fun porId(id: String) = todos.firstOrNull { it.id == id }
}
