package io.github.goodyaoshi.lemonnursecabin.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ---------- 品牌基础色 ----------
val LeafGreen = Color(0xFF234F3D)
val LeafGreenDark = Color(0xFF173A2C)
val LeafGreenLight = Color(0xFF3B725A)
val LemonYellow = Color(0xFFF2C744)
val LemonBright = Color(0xFFF6D35F)
val LemonSoft = Color(0xFFFFF2BF)
val OnLemonSoft = Color(0xFF564300)
val Cream = Color(0xFFFFF9EC)
val CreamDeep = Color(0xFFF5EDDC)
val Ink = Color(0xFF1F2A24)
val InkMuted = Color(0xFF66736B)
val Coral = Color(0xFFC34E45)
val CoralSoft = Color(0xFFFBE7E4)
val Success = Color(0xFF2B7A57)
val SuccessSoft = Color(0xFFE1F2E9)
val Info = Color(0xFF3D6B8A)
val InfoSoft = Color(0xFFE6F0F7)
val WarmAmber = Color(0xFFB86A22)
val WarmAmberSoft = Color(0xFFFBEBD8)
val Paper = Color(0xFFFFFEFA)
val CardBorder = Color(0xFFEFE5D0)
val Track = Color(0xFFECE2CD)
val OutlineWarm = Color(0xFFD9CDB4)

@Immutable
data class CabinExtraColors(
    val lemon: Color,
    val lemonSoft: Color,
    val onLemonSoft: Color,
    val success: Color,
    val successSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val heroAccent: Color,
    val paper: Color,
    val cardBorder: Color,
    val track: Color,
    val optionDefault: Color,
    val optionDimmed: Color,
    val scrim: Color
)

val LightCabinColors = CabinExtraColors(
    lemon = LemonYellow,
    lemonSoft = LemonSoft,
    onLemonSoft = OnLemonSoft,
    success = Success,
    successSoft = SuccessSoft,
    danger = Coral,
    dangerSoft = CoralSoft,
    info = Info,
    infoSoft = InfoSoft,
    amber = WarmAmber,
    amberSoft = WarmAmberSoft,
    heroStart = Color(0xFF1D4636),
    heroEnd = Color(0xFF33705A),
    onHero = Color(0xFFFFF9E8),
    onHeroMuted = Color(0xFFCBE3D4),
    heroAccent = LemonBright,
    paper = Paper,
    cardBorder = CardBorder,
    track = Track,
    optionDefault = Paper,
    optionDimmed = Color(0xFFFBF7EE),
    scrim = Color(0xFF0B130F)
)

val DarkCabinColors = CabinExtraColors(
    lemon = Color(0xFFF2CF63),
    lemonSoft = Color(0xFF3C3519),
    onLemonSoft = Color(0xFFFFE9A3),
    success = Color(0xFF7FD2A8),
    successSoft = Color(0xFF1C3A2C),
    danger = Color(0xFFFF9F95),
    dangerSoft = Color(0xFF45211E),
    info = Color(0xFF9CC8E5),
    infoSoft = Color(0xFF1D3343),
    amber = Color(0xFFF0B67C),
    amberSoft = Color(0xFF42301D),
    heroStart = Color(0xFF1C3F31),
    heroEnd = Color(0xFF2B5944),
    onHero = Color(0xFFFFF7E2),
    onHeroMuted = Color(0xFFBFD9C8),
    heroAccent = Color(0xFFF3D16A),
    paper = Color(0xFF19231D),
    cardBorder = Color(0xFF2E3B33),
    track = Color(0xFF2B382F),
    optionDefault = Color(0xFF1B261F),
    optionDimmed = Color(0xFF151E18),
    scrim = Color(0xFF000000)
)
