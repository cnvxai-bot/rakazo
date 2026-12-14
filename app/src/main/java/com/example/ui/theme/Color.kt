package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class RakazoColors(
    val background: Color,
    val sidebar: Color,
    val dialog: Color,
    val card: Color,
    val muted: Color,
    val popover: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val faintForeground: Color,
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val chatUser: Color,
    val chatUserForeground: Color,
    val border: Color,
    val input: Color,
    val destructive: Color,
    val destructiveFill: Color,
    val success: Color,
    val warning: Color,
    val statusWorking: Color,
    val unread: Color,
    val workingDot: Color,
    val eyeDark: Color,
    val eyeLight: Color,
    val isDark: Boolean
)

val DarkRakazoColors = RakazoColors(
    background = Color(0xFF141414),
    sidebar = Color(0xFF1E1E1E),
    dialog = Color(0xFF1E1E1E),
    card = Color(0xFF202020),
    muted = Color(0xFF202020),
    popover = Color(0xFF202020),
    foreground = Color(0xFFFFFFFF),
    mutedForeground = Color(0x99EBEBF5),
    faintForeground = Color(0x73EBEBF5),
    primary = Color(0xFFFFFFFF),
    primaryForeground = Color(0xFF000000),
    secondary = Color(0x3D767680),
    chatUser = Color(0xFF5C5C5C),
    chatUserForeground = Color(0xFFFFFFFF),
    border = Color(0x1EFCFCFC),
    input = Color(0x99545458),
    destructive = Color(0xFFFF9592),
    destructiveFill = Color(0xFFE5484D),
    success = Color(0xFF3FA266),
    warning = Color(0xFFDB941E),
    statusWorking = Color(0xFF459FFE),
    unread = Color(0xFF006CEB),
    workingDot = Color(0xFF3FA266),
    eyeDark = Color(0xFF141414),
    eyeLight = Color(0xFFFFFFFF),
    isDark = true
)

val LightRakazoColors = RakazoColors(
    background = Color(0xFFFCFCFC),
    sidebar = Color(0xFFF7F7F7),
    dialog = Color(0xFFFFFFFF),
    card = Color(0xFFEFEFEF),
    muted = Color(0xFFF2F2F1),
    popover = Color(0xFFFFFFFF),
    foreground = Color(0xFF000000),
    mutedForeground = Color(0xB33C3C43),
    faintForeground = Color(0x943C3C43),
    primary = Color(0xFF000000),
    primaryForeground = Color(0xFFFFFFFF),
    secondary = Color(0x1F767680),
    chatUser = Color(0xFF0B0B0B),
    chatUserForeground = Color(0xFFFFFFFF),
    border = Color(0x18141414),
    input = Color(0x4A3C3C43),
    destructive = Color(0xFFCE2C31),
    destructiveFill = Color(0xFFE5484D),
    success = Color(0xFF007041),
    warning = Color(0xFF885A07),
    statusWorking = Color(0xFF0C64C1),
    unread = Color(0xFF006CEB),
    workingDot = Color(0xFF3FA266),
    eyeDark = Color(0xFF000000),
    eyeLight = Color(0xFFFCFCFC),
    isDark = false
)

val LocalRakazoColors = staticCompositionLocalOf { DarkRakazoColors }
