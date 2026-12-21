package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core chrome palette (matches generated mascot dark charcoal #1A1820)
val InkDark = Color(0xFF1A1820)
val InkDeep = Color(0xFF121016)
val InkSurface = Color(0xFF24212D)
val InkSurfaceHigh = Color(0xFF302C3B)
val InkOutline = Color(0xFF433D52)

val ChalkWhite = Color(0xFFF6F2EA)
val ChalkMuted = Color(0xFFB5AEB8)

val GabeGold = Color(0xFFF5B638)
val GabeGoldDeep = Color(0xFFD98A1A)
val HazardRed = Color(0xFFFF3B4E)
val HazardRedSoft = Color(0xFFFF6B7A)
val PortalMint = Color(0xFF00E5B4)
val PortalMintDeep = Color(0xFF00A884)
val GravityCyan = Color(0xFF38D4FF)

// Per-level high-contrast stage themes (Level Devil aesthetic)
data class LevelPalette(
  val background: Color,
  val backgroundAccent: Color,
  val wall: Color,
  val wallHighlight: Color,
  val hazard: Color,
  val portal: Color,
  val player: Color,
  val gridLine: Color,
)

val LevelPalettes =
  listOf(
    // 1. Warm Ochre
    LevelPalette(
      background = Color(0xFFF0BE46),
      backgroundAccent = Color(0xFFE0A72C),
      wall = Color(0xFF1E1A24),
      wallHighlight = Color(0xFF352F3E),
      hazard = Color(0xFFE82D42),
      portal = Color(0xFF00B894),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 2. Coral Peach
    LevelPalette(
      background = Color(0xFFF57D6A),
      backgroundAccent = Color(0xFFE06250),
      wall = Color(0xFF1D1721),
      wallHighlight = Color(0xFF3A2E3F),
      hazard = Color(0xFFFFE156),
      portal = Color(0xFF00E5B4),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 3. Mint Sage
    LevelPalette(
      background = Color(0xFF42C4A0),
      backgroundAccent = Color(0xFF2EA886),
      wall = Color(0xFF161F22),
      wallHighlight = Color(0xFF2A3B40),
      hazard = Color(0xFFFF3652),
      portal = Color(0xFFFFE04A),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 4. Electric Sky
    LevelPalette(
      background = Color(0xFF56AEEB),
      backgroundAccent = Color(0xFF3B92D0),
      wall = Color(0xFF141C2B),
      wallHighlight = Color(0xFF283750),
      hazard = Color(0xFFFF3B4E),
      portal = Color(0xFF22F0B4),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 5. Lavender Dusk
    LevelPalette(
      background = Color(0xFFA680E0),
      backgroundAccent = Color(0xFF8C62C9),
      wall = Color(0xFF1B1526),
      wallHighlight = Color(0xFF352A4A),
      hazard = Color(0xFFFF4261),
      portal = Color(0xFF3CF2C8),
      player = Color(0xFFFFF8E8),
      gridLine = Color(0x1A000000),
    ),
    // 6. Acid Lime
    LevelPalette(
      background = Color(0xFFB1DC4E),
      backgroundAccent = Color(0xFF94C032),
      wall = Color(0xFF1A1E15),
      wallHighlight = Color(0xFF313A28),
      hazard = Color(0xFFE62849),
      portal = Color(0xFF00C2FF),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 7. Sunset Tangerine
    LevelPalette(
      background = Color(0xFFF69644),
      backgroundAccent = Color(0xFFDF7925),
      wall = Color(0xFF1F161D),
      wallHighlight = Color(0xFF3D2C39),
      hazard = Color(0xFFE01F47),
      portal = Color(0xFF00E5C8),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 8. Arctic Cyan
    LevelPalette(
      background = Color(0xFF4AD0DD),
      backgroundAccent = Color(0xFF2CB5C4),
      wall = Color(0xFF141D26),
      wallHighlight = Color(0xFF27394A),
      hazard = Color(0xFFFF2E55),
      portal = Color(0xFFFFD84D),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 9. Crimson Alert
    LevelPalette(
      background = Color(0xFFEB5468),
      backgroundAccent = Color(0xFFD1384D),
      wall = Color(0xFF19121B),
      wallHighlight = Color(0xFF38273B),
      hazard = Color(0xFFFFE54C),
      portal = Color(0xFF00F0C2),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x18000000),
    ),
    // 10. Finale Gold on Obsidian
    LevelPalette(
      background = Color(0xFF2A2438),
      backgroundAccent = Color(0xFF1E1929),
      wall = Color(0xFFF5B638),
      wallHighlight = Color(0xFFFFD46E),
      hazard = Color(0xFFFF3855),
      portal = Color(0xFF00F0BE),
      player = Color(0xFFFFFFFF),
      gridLine = Color(0x14FFFFFF),
    ),
  )
