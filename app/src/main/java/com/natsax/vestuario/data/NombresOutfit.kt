package com.natsax.vestuario.data

/** Nombres que la app sugiere para los outfits: flores, piedras preciosas, aromas y palabras de Laura. */
object NombresOutfit {
    private val flores = listOf(
        "Rosa", "Tulipán", "Orquídea", "Lirio", "Margarita", "Girasol", "Dalia", "Peonía", "Gardenia", "Jazmín",
        "Magnolia", "Camelia", "Azucena", "Violeta", "Lavanda", "Amapola", "Hortensia", "Gladiola", "Begonia", "Azalea",
        "Clavel", "Nardo", "Alcatraz", "Bugambilia", "Cempasúchil", "Nochebuena", "Jacaranda", "Flor de loto", "Nenúfar", "Anémona",
        "Ranúnculo", "Fresia", "Lila", "Glicinia", "Iris", "Narciso", "Jacinto", "Crisantemo", "Gerbera", "Lisianthus",
        "Protea", "Estrella federal", "Flor de cerezo", "Azahar", "Buganvilla", "Malva", "Caléndula", "Edelweiss", "Camomila", "Siempreviva",
    )
    private val piedras = listOf(
        "Diamante", "Rubí", "Zafiro", "Esmeralda", "Amatista", "Topacio", "Ópalo", "Perla", "Aguamarina", "Turquesa",
        "Granate", "Ónix", "Jade", "Ámbar", "Cuarzo rosa", "Citrino", "Peridoto", "Tanzanita", "Turmalina", "Lapislázuli",
        "Ágata", "Obsidiana", "Malaquita", "Coral", "Alejandrita", "Espinela", "Morganita", "Circón", "Labradorita", "Piedra luna",
        "Ojo de tigre", "Jaspe", "Rodocrosita", "Amazonita", "Calcedonia", "Cornalina", "Hematita", "Pirita", "Fluorita", "Kunzita",
        "Iolita", "Larimar", "Sodalita", "Crisoprasa", "Heliotropo", "Aventurina", "Azurita", "Berilo", "Rodonita", "Selenita",
    )
    private val aromas = listOf(
        "Vainilla", "Canela", "Sándalo", "Almizcle", "Pachulí", "Bergamota", "Ámbar gris", "Cedro", "Vetiver", "Incienso",
        "Mirra", "Café tostado", "Cacao", "Coco", "Miel", "Azahar", "Brisa marina", "Lluvia", "Tierra mojada", "Pino",
        "Eucalipto", "Menta", "Hierbabuena", "Romero", "Jengibre", "Cardamomo", "Clavo", "Anís", "Toronja", "Limón",
        "Mandarina", "Higo", "Frambuesa", "Cereza", "Durazno", "Pera", "Almendra", "Pistache", "Haba tonka", "Cuero",
        "Tabaco", "Oud", "Talco", "Algodón", "Té verde", "Té negro", "Musgo", "Ciprés", "Cashmere", "Caramelo",
    )
    private val deLaura = listOf(
        "Luna", "Estrella", "Galaxia", "Gota", "Lluvia", "Primavera", "Verano", "Invierno", "Otoño", "Arcoíris",
        "Brisa", "Tormenta", "Rocío", "Brizna", "Ceniza", "Arcilla", "Barro", "Fuego", "Brasa", "Luz",
        "Diamantina", "Fugaz", "Serendipia", "Sombra", "Melodía", "Alegría", "Nostalgia", "Vapor", "Arena", "Cristal",
        "Euforia", "Medianoche", "Mediodía",
    )

    /** Todos los nombres, sin repetir. */
    val todos: List<String> = (flores + piedras + aromas + deLaura).distinct()

    /** Un nombre al azar que no se haya usado todavía (si ya se usaron todos, uno cualquiera). */
    fun sugerir(usados: Collection<String>, excepto: String? = null): String {
        val ocupados = usados.map { it.lowercase() }.toSet()
        val libres = todos.filter { it.lowercase() !in ocupados && it != excepto }
        return (libres.ifEmpty { todos.filter { it != excepto } }).random()
    }
}
