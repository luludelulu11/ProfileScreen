package com.example.profilescreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import com.example.profilescreen.ui.theme.ProfileScreenTheme
// ─────────────────────────────────────────────────────────────
//  Data models
// ─────────────────────────────────────────────────────────────

data class InfoItem(val icon: ImageVector, val label: String, val value: String)

// ─────────────────────────────────────────────────────────────
//  Root screen (owns the dark-mode state)
// ─────────────────────────────────────────────────────────────

@Composable
fun ProfileScreenRoot() {
    var isDark by remember { mutableStateOf(false) }

    ProfileScreenTheme(darkTheme = isDark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color    = MaterialTheme.colorScheme.background
        ) {
            ProfileScreen(
                isDark        = isDark,
                onToggleDark  = { isDark = it }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Main screen
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isDark:       Boolean,
    onToggleDark: (Boolean) -> Unit
) {
    // ── Reto extra: avatar color animation ──────────────────
    val avatarColors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.errorContainer,
    )
    var colorIndex  by remember { mutableIntStateOf(0) }
    val avatarColor by animateColorAsState(
        targetValue  = avatarColors[colorIndex],
        animationSpec = tween(durationMillis = 400),
        label        = "avatarColor"
    )

    // ── Reto extra: cards AnimatedVisibility ────────────────
    var cardsVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(200)
        cardsVisible = true
    }

    Scaffold(
        // ── 01 Scaffold: TopAppBar ───────────────────────────
        topBar = {
            TopAppBar(
                title  = { Text("Mi Perfil") },
                actions = {
                    IconButton(onClick = { /* TODO: open edit screen */ }) {
                        Icon(
                            imageVector        = Icons.Default.Edit,
                            contentDescription = "Editar perfil"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        // ── 01 Scaffold: FAB ────────────────────────────────
        floatingActionButton = {
            FloatingActionButton(
                onClick            = { /* TODO: pick photo */ },
                containerColor     = MaterialTheme.colorScheme.primaryContainer,
                contentColor       = MaterialTheme.colorScheme.onPrimaryContainer,
                shape              = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Cambiar foto")
            }
        }
    ) { innerPadding ->

        // ── 05 LazyColumn ────────────────────────────────────
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── 02 Avatar section ────────────────────────────
            item {
                AvatarSection(
                    initials    = "AL",
                    name        = "Alejandro López",
                    subtitle    = "Ingeniería de Sistemas · PUCMM",
                    avatarColor = avatarColor,
                    onAvatarClick = {
                        colorIndex = (colorIndex + 1) % avatarColors.size
                    }
                )
            }

            // ── 03 Cards ─────────────────────────────────────
            item {
                // Reto extra: AnimatedVisibility on card 1
                AnimatedVisibility(
                    visible = cardsVisible,
                    enter   = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 4 }
                ) {
                    InfoCard(
                        title = "Información personal",
                        items = listOf(
                            InfoItem(Icons.Default.Edit,      "Nombre",   "Alejandro López Martínez"),
                            InfoItem(Icons.Default.Edit,      "Carrera",  "Ingeniería de Sistemas"),
                            InfoItem(Icons.Default.Edit,      "Semestre", "7mo semestre · 2026"),
                        )
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = cardsVisible,
                    enter   = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 4 }
                ) {
                    ContactCard()
                }
            }

            item {
                AnimatedVisibility(
                    visible = cardsVisible,
                    enter   = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 }
                ) {
                    SkillsCard()
                }
            }

            // ── 04 Dark mode toggle ──────────────────────────
            item {
                DarkModeToggle(isDark = isDark, onToggle = onToggleDark)
            }

            // Extra bottom padding so FAB doesn't overlap
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  02 – Avatar section
// ─────────────────────────────────────────────────────────────

@Composable
fun AvatarSection(
    initials:      String,
    name:          String,
    subtitle:      String,
    avatarColor:   Color,
    onAvatarClick: () -> Unit
) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular avatar with clip(CircleShape) — Reto extra: color animates on tap
        Box(
            modifier          = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(avatarColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication        = null,
                    onClick           = onAvatarClick
                ),
            contentAlignment  = Alignment.Center
        ) {
            Text(
                text      = initials,
                style     = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Medium,
                color      = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text  = name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text  = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─────────────────────────────────────────────────────────────
//  03 – Cards
// ─────────────────────────────────────────────────────────────

@Composable
fun InfoCard(title: String, items: List<InfoItem>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = title.uppercase(),
                style      = MaterialTheme.typography.labelSmall,
                color      = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(10.dp))
            items.forEachIndexed { i, item ->
                Row(
                    modifier     = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector        = item.icon,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text  = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text  = item.value,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (i < items.lastIndex) HorizontalDivider(
                    color     = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Composable
fun ContactCard() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text      = "CONTACTO",
                style     = MaterialTheme.typography.labelSmall,
                color     = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(10.dp))

            val rows = listOf(
                Triple("Correo",   "alopez@estudiante.pucmm.edu.do", Icons.Default.Edit),
                Triple("Teléfono", "+1 (849) 555-0197",              Icons.Default.Edit),
                Triple("GitHub",   "@alejandrolopezdev",             Icons.Default.Edit),
            )
            rows.forEachIndexed { i, (label, value, icon) ->
                Row(
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(value,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                if (i < rows.lastIndex) HorizontalDivider(
                    color     = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Composable
fun SkillsCard() {
    val skills = listOf("Kotlin", "Jetpack Compose", "Android", "Firebase", "Material 3", "REST APIs")

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text      = "ACTIVIDAD Y HABILIDADES",
                style     = MaterialTheme.typography.labelSmall,
                color     = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(12.dp))

            // Stats row
            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBox(number = "24",    label = "Proyectos", modifier = Modifier.weight(1f))
                StatBox(number = "1,342", label = "Commits",   modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))

            // Skill chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                skills.forEach { skill ->
                    SuggestionChip(
                        onClick = {},
                        label   = { Text(skill, style = MaterialTheme.typography.labelMedium) },
                        colors  = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor     = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        border  = SuggestionChipDefaults.suggestionChipBorder(
                            enabled             = true,
                            borderColor         = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            borderWidth         = 0.5.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StatBox(number: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape    = RoundedCornerShape(8.dp),
        color    = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier            = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text       = number,
                style      = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color      = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text  = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  04 – Dark mode toggle row
// ─────────────────────────────────────────────────────────────

@Composable
fun DarkModeToggle(isDark: Boolean, onToggle: (Boolean) -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector        = Icons.Default.Edit,  // replace with a moon icon if you add material-icons-extended
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.primary
                )
                Text(
                    text  = "Modo oscuro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Switch(
                checked         = isDark,
                onCheckedChange = onToggle,
                colors          = SwitchDefaults.colors(
                    checkedThumbColor      = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor      = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor    = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor    = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}