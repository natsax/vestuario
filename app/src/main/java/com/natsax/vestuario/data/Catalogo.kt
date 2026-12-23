package com.natsax.vestuario.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un tipo de prenda: los de fábrica y los que agrega la usuaria en Ajustes. */
data class Tipo(
    val nombre: String,
    val prefijo: String,
    val capa: String,
    val propio: Boolean = false,
    /** Subgrupo dentro del menú, por ejemplo Bolsas o Joyería. */
    val subgrupo: String = "",
)

/** Un color: los de fábrica y los que agrega la usuaria. argb 0 = estampado. */
data class ColorPrenda(val nombre: String, val argb: Long, val propio: Boolean = false)

@Entity(tableName = "tipos_propios")
data class TipoPropio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val prefijo: String,
    val capa: String,
)

@Entity(tableName = "colores_propios")
data class ColorPropio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val argb: Long,
)

object Opciones {
    val climas = listOf("Calor", "Templado", "Frío", "Lluvia")

    /** Categoría que se ve en la ficha (Tops, Bottoms, Zapatos, Accesorios) según la capa. */
    fun categoriaDe(capa: String): String = when (capa) {
        "Abajo" -> "Bottoms"
        "Pies" -> "Zapatos"
        "Accesorio" -> "Accesorios"
        else -> "Tops"
    }

    /** Para prendas que sirven en cualquier clima. */
    const val CUALQUIERA = "Cualquiera"

    val capas = listOf("Arriba", "Abajo", "Cuerpo completo", "Encima", "Pies", "Accesorio")

    val tipos: List<Tipo> = listOf(
        // Arriba
        Tipo("Blusa", "BLU", "Arriba"),
        Tipo("Camisa", "CAM", "Arriba"),
        Tipo("Playera", "PLA", "Arriba"),
        Tipo("Top", "TOP", "Arriba"),
        Tipo("Body", "BOD", "Arriba"),
        Tipo("Suéter", "SUE", "Arriba"),
        Tipo("Sudadera", "SUD", "Arriba"),
        Tipo("Polo", "POL", "Arriba"),
        Tipo("Cuello de tortuga", "CTO", "Arriba"),
        // Abajo
        Tipo("Pantalón", "PAN", "Abajo"),
        Tipo("Jeans", "JEA", "Abajo"),
        Tipo("Falda", "FAL", "Abajo"),
        Tipo("Short", "SHO", "Abajo"),
        Tipo("Leggings", "LEG", "Abajo"),
        Tipo("Jogger o pants", "JOG", "Abajo"),
        // Cuerpo completo
        Tipo("Vestido", "VES", "Cuerpo completo"),
        Tipo("Overol", "OVE", "Cuerpo completo"),
        Tipo("Enterizo", "ENT", "Cuerpo completo"),
        Tipo("Traje de baño", "TBA", "Cuerpo completo"),
        Tipo("Pijama", "PIJ", "Cuerpo completo"),
        // Encima
        Tipo("Abrigo", "ABR", "Encima"),
        Tipo("Chamarra", "CHA", "Encima"),
        Tipo("Blazer", "BLA", "Encima"),
        Tipo("Chaleco", "CHL", "Encima"),
        Tipo("Cárdigan", "CAR", "Encima"),
        Tipo("Gabardina", "GAB", "Encima"),
        Tipo("Impermeable", "IMP", "Encima"),
        // Pies
        Tipo("Zapatos", "ZAP", "Pies"),
        Tipo("Tenis", "TEN", "Pies"),
        Tipo("Botas", "BOT", "Pies"),
        Tipo("Botines", "BTN", "Pies"),
        Tipo("Sandalias", "SAN", "Pies"),
        Tipo("Tacones", "TAC", "Pies"),
        Tipo("Flats", "FLA", "Pies"),
        Tipo("Mocasines", "MCS", "Pies"),
        Tipo("Derby u oxford", "DER", "Pies"),
        Tipo("Botas de lluvia", "BLL", "Pies"),
        // Bolsas
        Tipo("Bolsa", "BOL", "Accesorio", subgrupo = "Bolsas"),
        Tipo("Mochila", "MOC", "Accesorio", subgrupo = "Bolsas"),
        Tipo("Cangurera", "CNG", "Accesorio", subgrupo = "Bolsas"),
        Tipo("Clutch o cartera de mano", "CLU", "Accesorio", subgrupo = "Bolsas"),
        Tipo("Tote o bolsa de playa", "TOT", "Accesorio", subgrupo = "Bolsas"),
        Tipo("Monedero o cartera", "MON", "Accesorio", subgrupo = "Bolsas"),
        // Joyería
        Tipo("Aretes", "ARE", "Accesorio", subgrupo = "Joyería"),
        Tipo("Collar", "COL", "Accesorio", subgrupo = "Joyería"),
        Tipo("Pulsera", "PUL", "Accesorio", subgrupo = "Joyería"),
        Tipo("Anillo", "ANI", "Accesorio", subgrupo = "Joyería"),
        Tipo("Reloj", "REL", "Accesorio", subgrupo = "Joyería"),
        Tipo("Broche", "BRO", "Accesorio", subgrupo = "Joyería"),
        Tipo("Joyería", "JOY", "Accesorio", subgrupo = "Joyería"),
        // Complementos
        Tipo("Cinturón", "CIN", "Accesorio", subgrupo = "Complementos"),
        Tipo("Bufanda", "BUF", "Accesorio", subgrupo = "Complementos"),
        Tipo("Pañuelo", "PNU", "Accesorio", subgrupo = "Complementos"),
        Tipo("Sombrero o gorra", "SOM", "Accesorio", subgrupo = "Complementos"),
        Tipo("Gorro o boina", "GOR", "Accesorio", subgrupo = "Complementos"),
        Tipo("Paraguas", "PAR", "Accesorio", subgrupo = "Complementos"),
        Tipo("Guantes", "GUA", "Accesorio", subgrupo = "Complementos"),
        Tipo("Medias o mallas", "MED", "Accesorio", subgrupo = "Complementos"),
        Tipo("Calcetines", "CAL", "Accesorio", subgrupo = "Complementos"),
        Tipo("Lentes", "LEN", "Accesorio", subgrupo = "Complementos"),
        Tipo("Accesorio", "ACC", "Accesorio", subgrupo = "Complementos"),
    )

    val colores: List<ColorPrenda> = listOf(
        ColorPrenda("Blanco", 0xFFFFFFFF),
        ColorPrenda("Marfil", 0xFFFFF8E7),
        ColorPrenda("Crema", 0xFFF3E9D2),
        ColorPrenda("Beige", 0xFFE3D3B8),
        ColorPrenda("Arena", 0xFFD8C3A0),
        ColorPrenda("Caqui", 0xFFB9A57A),
        ColorPrenda("Camel", 0xFFC19A6B),
        ColorPrenda("Café", 0xFF795548),
        ColorPrenda("Chocolate", 0xFF4E342E),
        ColorPrenda("Gris claro", 0xFFCFCFCF),
        ColorPrenda("Gris", 0xFF9E9E9E),
        ColorPrenda("Gris oscuro", 0xFF555555),
        ColorPrenda("Negro", 0xFF1C1C1C),
        ColorPrenda("Azul marino", 0xFF1F2D5A),
        ColorPrenda("Azul", 0xFF3F7DD1),
        ColorPrenda("Azul rey", 0xFF2448C4),
        ColorPrenda("Celeste", 0xFFA8D4F2),
        ColorPrenda("Mezclilla", 0xFF5B7BA6),
        ColorPrenda("Turquesa", 0xFF2BB5B0),
        ColorPrenda("Verde menta", 0xFFAEE3C8),
        ColorPrenda("Verde", 0xFF4C8C4A),
        ColorPrenda("Verde olivo", 0xFF6B6E3A),
        ColorPrenda("Verde militar", 0xFF4B5320),
        ColorPrenda("Verde esmeralda", 0xFF1F8A5B),
        ColorPrenda("Amarillo", 0xFFF2D04B),
        ColorPrenda("Mostaza", 0xFFCDA434),
        ColorPrenda("Naranja", 0xFFF08A3C),
        ColorPrenda("Terracota", 0xFFC0603E),
        ColorPrenda("Coral", 0xFFF27B6B),
        ColorPrenda("Rojo", 0xFFC8303A),
        ColorPrenda("Vino", 0xFF6E1E2B),
        ColorPrenda("Rosa palo", 0xFFE8C3C3),
        ColorPrenda("Rosa", 0xFFF2A7BF),
        ColorPrenda("Fucsia", 0xFFD6247A),
        ColorPrenda("Lila", 0xFFC8A9DE),
        ColorPrenda("Morado", 0xFF7E57C2),
        ColorPrenda("Dorado", 0xFFC9A54A),
        ColorPrenda("Plateado", 0xFFC7CBD1),
        ColorPrenda("Multicolor", 0L),
        ColorPrenda("Estampado", 0L),
    )

    /** Muestras para elegir al crear un color propio. */
    val paleta: List<Long> = listOf(
        0xFFFFFFFF, 0xFFF5F5DC, 0xFFE0C9A6, 0xFFA0785A, 0xFF5D4037, 0xFF000000,
        0xFFBDBDBD, 0xFF757575, 0xFFFFCDD2, 0xFFE57373, 0xFFD32F2F, 0xFF880E4F,
        0xFFF8BBD0, 0xFFEC407A, 0xFFE1BEE7, 0xFFAB47BC, 0xFF6A1B9A, 0xFF311B92,
        0xFFC5CAE9, 0xFF5C6BC0, 0xFF0D47A1, 0xFF81D4FA, 0xFF0288D1, 0xFF006064,
        0xFF80CBC4, 0xFF00897B, 0xFFC5E1A5, 0xFF7CB342, 0xFF33691E, 0xFF827717,
        0xFFFFF59D, 0xFFFDD835, 0xFFFFB300, 0xFFFF8A65, 0xFFE64A19, 0xFFBF360C,
    )
}

/** Quita acentos y deja solo letras, para proponer el prefijo de una clave. */
fun prefijoSugerido(nombre: String, usados: Set<String>): String {
    val limpio = java.text.Normalizer.normalize(nombre, java.text.Normalizer.Form.NFD)
        .replace(Regex("[^A-Za-z]"), "")
        .uppercase()
    if (limpio.isEmpty()) return ""
    val base = limpio.take(3).padEnd(3, 'X')
    if (base !in usados) return base
    // Prueba con otras letras del nombre
    for (i in 3 until limpio.length) {
        val intento = limpio.take(2) + limpio[i]
        if (intento !in usados) return intento
    }
    for (c in 'A'..'Z') {
        val intento = limpio.take(2).padEnd(2, 'X') + c
        if (intento !in usados) return intento
    }
    return base
}
