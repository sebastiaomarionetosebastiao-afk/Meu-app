package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object BundledCatalog {

    val defaultCategories: List<CategoryItem> = listOf(
        CategoryItem(
            id = "anime",
            name = "Anime",
            description = "Cenas épicas, samurais neon e arte japonesa em alta definição.",
            iconKey = "auto_awesome",
            accentColorHex = "#A855F7",
            sortOrder = 1
        ),
        CategoryItem(
            id = "filmes",
            name = "Filmes",
            description = "Cinematografia escura, sci-fi e grandes produções de cinema.",
            iconKey = "movie",
            accentColorHex = "#3B82F6",
            sortOrder = 2
        ),
        CategoryItem(
            id = "series",
            name = "Séries",
            description = "Atmosferas marcantes e cenários icónicos das melhores séries.",
            iconKey = "live_tv",
            accentColorHex = "#EC4899",
            sortOrder = 3
        ),
        CategoryItem(
            id = "jogos",
            name = "Jogos",
            description = "Mundos futuristas, portais cósmicos e concept art gamer.",
            iconKey = "sports_esports",
            accentColorHex = "#00D4FF",
            sortOrder = 4
        ),
        CategoryItem(
            id = "carros",
            name = "Carros",
            description = "Hipercarros, estética noturna e reflexos neon em asfalto molhado.",
            iconKey = "directions_car",
            accentColorHex = "#6366F1",
            sortOrder = 5
        ),
        CategoryItem(
            id = "futebol",
            name = "Futebol",
            description = "Estádios iluminados, jogadas memoráveis e paixão desportiva.",
            iconKey = "sports_soccer",
            accentColorHex = "#10B981",
            sortOrder = 6
        ),
        CategoryItem(
            id = "natureza",
            name = "Natureza",
            description = "Auroras boreais, picos nevados e paisagens em qualidade 4K.",
            iconKey = "landscape",
            accentColorHex = "#06B6D4",
            sortOrder = 7
        ),
        CategoryItem(
            id = "tecnologia",
            name = "Tecnologia",
            description = "Metrópoles cyberpunk, circuitos luminosos e design futurista.",
            iconKey = "memory",
            accentColorHex = "#8B5CF6",
            sortOrder = 8
        ),
        CategoryItem(
            id = "personagens",
            name = "Personagens",
            description = "Retratos estilizados, heróis e silhuetas de universos digitais.",
            iconKey = "face",
            accentColorHex = "#F43F5E",
            sortOrder = 9
        ),
        CategoryItem(
            id = "hd_4k",
            name = "HD e 4K",
            description = "Coleção selecionada com máxima nitidez para qualquer ecrã.",
            iconKey = "high_quality",
            accentColorHex = "#38BDF8",
            sortOrder = 10
        )
    )

    val defaultWallpapers: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "cyber_metropolis_4k",
            title = "Cyber Metropolis",
            description = "Horizonte cyberpunk chuvoso com torres holográficas em roxo neon e azul elétrico.",
            categoryId = "tecnologia",
            categoryName = "Tecnologia",
            imageUrl = "bundled:img_hero_cyber_city",
            resolution = "4K",
            tags = listOf("tecnologia", "cyberpunk", "cidade", "neon", "4k", "filme", "futuro"),
            downloadCount = 0,
            favoriteCount = 0,
            featured = true,
            active = true
        ),
        WallpaperItem(
            id = "neon_ronin_4k",
            title = "Neon Ronin",
            description = "Guerreiro samurai sob lua violeta gigante e pétalas luminosas em estilo anime.",
            categoryId = "anime",
            categoryName = "Anime",
            imageUrl = "bundled:img_wall_anime",
            resolution = "4K Vertical",
            tags = listOf("anime", "samurai", "ronin", "personagem", "neon", "roxo", "4k"),
            downloadCount = 0,
            favoriteCount = 0,
            featured = true,
            active = true
        ),
        WallpaperItem(
            id = "obsidian_hypercar_4k",
            title = "Obsidian Hypercar",
            description = "Hipercarro preto fosco em túnel de betão iluminado por feixes ciano e violeta.",
            categoryId = "carros",
            categoryName = "Carros",
            imageUrl = "bundled:img_wall_car",
            resolution = "4K Vertical",
            tags = listOf("carros", "hipercarro", "neon", "noite", "4k", "hd"),
            downloadCount = 0,
            favoriteCount = 0,
            featured = true,
            active = true
        ),
        WallpaperItem(
            id = "aurora_glacial_4k",
            title = "Aurora Glacial",
            description = "Aurora boreal azul elétrica e violeta refletida em lago alpino espelhado.",
            categoryId = "natureza",
            categoryName = "Natureza",
            imageUrl = "bundled:img_wall_nature",
            resolution = "4K Vertical",
            tags = listOf("natureza", "aurora", "montanha", "noite", "4k", "hd"),
            downloadCount = 0,
            favoriteCount = 0,
            featured = false,
            active = true
        ),
        WallpaperItem(
            id = "quantum_portal_4k",
            title = "Quantum Portal",
            description = "Portal energético flutuante sobre falésias de obsidiana sob nebulosa cósmica.",
            categoryId = "jogos",
            categoryName = "Jogos",
            imageUrl = "bundled:img_wall_gaming",
            resolution = "4K Vertical",
            tags = listOf("jogos", "sci-fi", "portal", "espaco", "serie", "4k", "hd"),
            downloadCount = 0,
            favoriteCount = 0,
            featured = true,
            active = true
        )
    )

    val availableIconKeys: List<Pair<String, String>> = listOf(
        "auto_awesome" to "Anime / Destaque",
        "movie" to "Filmes",
        "live_tv" to "Séries",
        "sports_esports" to "Jogos",
        "directions_car" to "Carros",
        "sports_soccer" to "Futebol",
        "landscape" to "Natureza",
        "memory" to "Tecnologia",
        "face" to "Personagens",
        "high_quality" to "HD e 4K"
    )

    val availableAccentHexes: List<String> = listOf(
        "#A855F7", "#00D4FF", "#3B82F6", "#EC4899",
        "#6366F1", "#10B981", "#06B6D4", "#8B5CF6",
        "#F43F5E", "#38BDF8"
    )

    fun resolveBundledDrawableRes(imageUrl: String): Int? = when (imageUrl.trim()) {
        "bundled:img_hero_cyber_city" -> R.drawable.img_hero_cyber_city
        "bundled:img_wall_anime" -> R.drawable.img_wall_anime
        "bundled:img_wall_car" -> R.drawable.img_wall_car
        "bundled:img_wall_nature" -> R.drawable.img_wall_nature
        "bundled:img_wall_gaming" -> R.drawable.img_wall_gaming
        else -> null
    }

    fun resolveCategoryIcon(iconKey: String): ImageVector = when (iconKey) {
        "auto_awesome" -> Icons.Rounded.AutoAwesome
        "movie" -> Icons.Rounded.Movie
        "live_tv" -> Icons.Rounded.LiveTv
        "sports_esports" -> Icons.Rounded.SportsEsports
        "directions_car" -> Icons.Rounded.DirectionsCar
        "sports_soccer" -> Icons.Rounded.SportsSoccer
        "landscape" -> Icons.Rounded.Landscape
        "memory" -> Icons.Rounded.Memory
        "face" -> Icons.Rounded.Face
        "high_quality" -> Icons.Rounded.HighQuality
        else -> Icons.Rounded.AutoAwesome
    }

    fun parseAccentColor(hex: String): Color = try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color(0xFFA855F7)
    }

    fun slugifyCategoryId(name: String): String {
        val cleaned = name.lowercase()
            .replace("á", "a").replace("à", "a").replace("ã", "a").replace("â", "a")
            .replace("é", "e").replace("ê", "e")
            .replace("í", "i")
            .replace("ó", "o").replace("ô", "o").replace("õ", "o")
            .replace("ú", "u")
            .replace("ç", "c")
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        return cleaned.ifBlank { "cat_${System.currentTimeMillis()}" }.take(40)
    }
}
