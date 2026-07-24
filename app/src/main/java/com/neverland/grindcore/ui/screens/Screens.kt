package com.neverland.grindcore.ui.screens

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.neverland.grindcore.domain.BlockingLevel
import com.neverland.grindcore.domain.FocusSettings
import com.neverland.grindcore.domain.LevelCalculator
import com.neverland.grindcore.domain.PracticeSession
import com.neverland.grindcore.domain.PulseMode
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.SortDirection
import com.neverland.grindcore.domain.SortMode
import com.neverland.grindcore.domain.StoryMetric
import com.neverland.grindcore.domain.Subskill
import com.neverland.grindcore.domain.toComposeColor
import com.neverland.grindcore.domain.toPersistedArgb
import com.neverland.grindcore.ui.viewmodel.ActivePracticeUiState
import com.neverland.grindcore.ui.viewmodel.EditSkillViewModel
import com.neverland.grindcore.ui.viewmodel.HistoryViewModel
import com.neverland.grindcore.ui.viewmodel.HomeViewModel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val AppBackground = Color(0xFF080808)
private val CardBackground = Color(0xFF111111)
private val BorderColor = Color(0xFF252525)
private val SecondaryText = Color(0xFF8D8D8D)
private val NeonColors = listOf(
    Color(0xFF2ED3FF),
    Color(0xFF2CFF9B),
    Color(0xFFFF3DF2),
    Color(0xFF9C6BFF),
    Color(0xFFFF8A2A)
)

@Composable
fun HomeScreen(
    onAddSkill: () -> Unit,
    onEditSkill: (Skill) -> Unit,
    onHistory: (Skill, Subskill?) -> Unit,
    onSettings: () -> Unit,
    onPractice: (Skill, Subskill?) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var expanded by remember { mutableStateOf(setOf<Long>()) }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopBar(
                sortMode = state.settings.sortMode,
                direction = state.settings.sortDirection,
                onSort = viewModel::setSortMode,
                onToggleDirection = viewModel::toggleSortDirection,
                onSettings = onSettings
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSkill,
                containerColor = NeonColors[1],
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.size(68.dp)
            ) {
                Text("+", fontSize = 38.sp, fontWeight = FontWeight.Light)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
            contentPadding = PaddingValues(14.dp, 10.dp, 14.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.skills, key = { it.id }) { skill ->
                SkillCard(
                    skill = skill,
                    expanded = skill.id in expanded,
                    onExpand = { expanded = if (skill.id in expanded) expanded - skill.id else expanded + skill.id },
                    onPractice = { onPractice(skill, null) },
                    onHistory = { onHistory(skill, null) },
                    onEdit = { onEditSkill(skill) },
                    onSubPractice = { onPractice(skill, it) },
                    onSubHistory = { onHistory(skill, it) },
                    onAddSubskill = { viewModel.addSubskill(skill) },
                    onSaveSubskill = viewModel::saveSubskill,
                    onDeleteSubskill = viewModel::deleteSubskill,
                    onDeleteSkill = viewModel::deleteSkill
                )
            }
        }
    }
}

@Composable
private fun TopBar(
    sortMode: SortMode,
    direction: SortDirection,
    onSort: (SortMode) -> Unit,
    onToggleDirection: () -> Unit,
    onSettings: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().background(Color.Black).padding(12.dp, 34.dp, 12.dp, 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            NeonButton(sortMode.label(), NeonColors[0]) { open = true }
            DropdownMenu(open, { open = false }) {
                SortMode.entries.forEach { mode ->
                    DropdownMenuItem(text = { Text(mode.label()) }, onClick = {
                        onSort(mode)
                        open = false
                    })
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        IconButtonBox(NeonColors[1], onToggleDirection) {
            Text(if (direction == SortDirection.Ascending) "Asc" else "Desc", color = Color.White, fontSize = 11.sp)
        }
        Spacer(Modifier.weight(1f))
        IconButtonBox(NeonColors[2], onSettings) { GearIcon() }
    }
}

@Composable
private fun SkillCard(
    skill: Skill,
    expanded: Boolean,
    onExpand: () -> Unit,
    onPractice: () -> Unit,
    onHistory: () -> Unit,
    onEdit: () -> Unit,
    onSubPractice: (Subskill) -> Unit,
    onSubHistory: (Subskill) -> Unit,
    onAddSubskill: () -> Unit,
    onSaveSubskill: (Subskill) -> Unit,
    onDeleteSubskill: (Subskill) -> Unit,
    onDeleteSkill: (Skill) -> Unit
) {
    val color = skill.color.toComposeColor()
    var confirmDelete by remember { mutableStateOf(false) }
    val levelProgress = LevelCalculator.progressFor(skill.totalDurationSeconds, skill.totalScore, skill.focusSettings.allowScore, skill.focusSettings.scoreMax)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(22.dp))
                .background(CardBackground).border(1.dp, BorderColor, RoundedCornerShape(22.dp))
        ) {
            Column(
                Modifier.weight(0.7f).fillMaxHeight().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(skill.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButtonBox(color, onExpand) { ArrowIcon(expanded) }
                        IconButtonBox(color, onHistory) { Text("Lv.${levelProgress.level}", color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        IconButtonBox(color, onEdit) { GearIcon() }
                        IconButtonBox(Color(0xFFFF5E6C), { confirmDelete = true }) { Text("Del", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                    LevelProgressLine(color, levelProgress.fractionToNext, Modifier.fillMaxWidth(0.86f))
                }
            }
            PracticeStartButton(
                color = color,
                pulseMode = skill.pulseMode,
                onPractice = onPractice,
                modifier = Modifier.weight(0.3f).fillMaxHeight()
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                skill.subskills.forEach { subskill ->
                    SubskillCard(
                        color = color,
                        subskill = subskill,
                        scoreEnabled = skill.focusSettings.allowScore,
                        scoreMax = skill.focusSettings.scoreMax,
                        onPractice = onSubPractice,
                        onHistory = onSubHistory,
                        onSave = onSaveSubskill,
                        onDelete = onDeleteSubskill
                    )
                }
                AddSubskillButton(color, onAddSubskill)
            }
        }
    }
    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = "Delete skill?",
            message = "Are you sure you want to delete \"${skill.title}\"? Practice history will be kept.",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                onDeleteSkill(skill)
            }
        )
    }
}

@Composable
private fun PracticeStartButton(
    color: Color,
    pulseMode: PulseMode,
    onPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var glow by remember(pulseMode) { mutableFloatStateOf(if (pulseMode == PulseMode.Off) 0f else 0.5f) }

    LaunchedEffect(pulseMode) {
        if (pulseMode == PulseMode.Off) {
            glow = 0f
            return@LaunchedEffect
        }
        val cycleMs = when (pulseMode) {
            PulseMode.Breathe -> 4_000f
            PulseMode.Slow -> 8_000f
            PulseMode.Off -> return@LaunchedEffect
        }
        while (true) {
            val frame = withFrameNanos { it }
            val cyclePosition = (frame / 1_000_000f % cycleMs) / cycleMs
            glow = ((sin(cyclePosition * Math.PI * 2.0 - Math.PI / 2.0) + 1.0) / 2.0).toFloat()
        }
    }

    val baseAlpha = 0.78f + glow * 0.22f
    Box(
        modifier
            .drawBehind {
                drawRect(color.copy(alpha = 0.20f + glow * 0.38f))
                drawRect(color.copy(alpha = glow * 0.22f))
            }
            .background(color.copy(alpha = baseAlpha))
            .clickable(onClick = onPractice),
        contentAlignment = Alignment.Center
    ) {
        Text("Start", color = Color.Black, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SubskillCard(
    color: Color,
    subskill: Subskill,
    scoreEnabled: Boolean,
    scoreMax: Double,
    onPractice: (Subskill) -> Unit,
    onHistory: (Subskill) -> Unit,
    onSave: (Subskill) -> Unit,
    onDelete: (Subskill) -> Unit
) {
    var editing by remember(subskill.id) { mutableStateOf(false) }
    var title by remember(subskill.title) { mutableStateOf(subskill.title) }
    var deadlineDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val levelProgress = LevelCalculator.progressFor(subskill.totalDurationSeconds, subskill.totalScore, scoreEnabled, scoreMax)
    Row(
        Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(20.dp))
            .background(CardBackground).border(1.dp, BorderColor, RoundedCornerShape(20.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (editing) {
                    OutlinedTextField(title, { title = it }, modifier = Modifier.weight(1f), singleLine = true)
                    TextButton({
                        editing = false
                        onSave(subskill.copy(title = title))
                    }) { Text("Save", color = color) }
                } else {
                    Text(title, color = Color.White, modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), maxLines = 1)
                    TextButton({ editing = true }) { Text("Edit", color = color, fontSize = 12.sp) }
                }
            }
            TextButton({ deadlineDialog = true }, contentPadding = PaddingValues(0.dp)) {
                Text(subskill.deadlineAt?.remainingLabel() ?: "+", color = color)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButtonBox(color, { onHistory(subskill) }) {
                    Text("Lv.${levelProgress.level}", color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Button(
                    onClick = { onPractice(subskill) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("Go", fontWeight = FontWeight.Bold) }
                IconButtonBox(Color(0xFFFF5E6C), { confirmDelete = true }) {
                    Text("Del", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            LevelProgressLine(color, levelProgress.fractionToNext, Modifier.width(132.dp))
        }
    }
    if (deadlineDialog) {
        DeadlineDialog(subskill, color, onDismiss = { deadlineDialog = false }) {
            onSave(it)
            deadlineDialog = false
        }
    }
    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = "Delete subskill?",
            message = "Are you sure you want to delete \"${subskill.title}\"? Existing sessions will stay in history.",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                onDelete(subskill)
            }
        )
    }
}

@Composable
private fun LevelProgressLine(color: Color, fraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(3.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.08f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color)
        )
    }
}

@Composable
private fun AddSubskillButton(color: Color, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.36f), Color.Transparent)))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text("+", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Light) }
}

@Composable
fun EditSkillScreen(
    onDone: () -> Unit,
    viewModel: EditSkillViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }
    Scaffold(
        containerColor = AppBackground,
        floatingActionButton = {
            Button(
                onClick = viewModel::save,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonColors[1], contentColor = Color.Black)
            ) { Text("Save", modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp), fontWeight = FontWeight.Bold) }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(14.dp)) {
            Header(if (state.draft.id == 0L) "New skill" else "Edit skill", onDone)
            TabRow(tab, containerColor = Color.Transparent, contentColor = state.draft.color.toComposeColor()) {
                Tab(tab == 0, { tab = 0 }, text = { Text("Visual") })
                Tab(tab == 1, { tab = 1 }, text = { Text("Focus mode") })
            }
            Spacer(Modifier.height(12.dp))
            if (tab == 0) {
                VisualEditor(
                    title = state.draft.title,
                    color = state.draft.color.toComposeColor(),
                    pulse = state.draft.pulseMode,
                    onTitle = viewModel::updateTitle,
                    onColor = { viewModel.updateColor(it.toPersistedArgb()) },
                    onPulse = viewModel::updatePulse
                )
            } else {
                FocusEditor(
                    focus = state.draft.focusSettings,
                    apps = state.installedApps,
                    accent = state.draft.color.toComposeColor(),
                    onChange = viewModel::updateFocus
                )
            }
        }
    }
}

@Composable
private fun VisualEditor(
    title: String,
    color: Color,
    pulse: PulseMode,
    onTitle: (String) -> Unit,
    onColor: (Color) -> Unit,
    onPulse: (PulseMode) -> Unit
) {
    var customHex by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LabeledTextField(title, onTitle, "Skill title")
        Text("Skill color", color = SecondaryText)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(NeonColors) { choice ->
                Box(Modifier.size(46.dp).clip(CircleShape).background(choice).border(if (choice == color) 3.dp else 1.dp, Color.White, CircleShape).clickable { onColor(choice) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(customHex, { customHex = it }, label = { Text("Custom #RRGGBB") }, modifier = Modifier.weight(1f), singleLine = true)
            NeonButton("Apply", color) {
                parseHexColor(customHex)?.let(onColor)
            }
        }
        DropdownSetting("Practice button animation", pulse.name, PulseMode.entries.map { it.name }) {
            onPulse(PulseMode.valueOf(it))
        }
    }
}

@Composable
private fun FocusEditor(
    focus: FocusSettings,
    apps: List<com.neverland.grindcore.domain.InstalledApp>,
    accent: Color,
    onChange: (FocusSettings) -> Unit
) {
    val context = LocalContext.current
    var pendingBlockingLevel by remember { mutableStateOf<BlockingLevel?>(null) }
    var missingPermissions by remember { mutableStateOf(emptyList<String>()) }
    var appSearch by remember { mutableStateOf("") }
    val showAppList = focus.blockingLevel == BlockingLevel.IgnoreList || focus.blockingLevel == BlockingLevel.BlockList
    val appListTitle = when (focus.blockingLevel) {
        BlockingLevel.IgnoreList -> "Ignore list"
        BlockingLevel.BlockList -> "Block list"
        else -> ""
    }
    val filteredApps = remember(apps, appSearch) {
        val query = appSearch.trim()
        if (query.isEmpty()) {
            apps
        } else {
            apps.filter { it.label.contains(query, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier.imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            SwitchRow("Ask for opinions", focus.askOpinion) { onChange(focus.copy(askOpinion = it)) }
            if (focus.askOpinion) {
                LabeledTextField(focus.opinionQuestion, { onChange(focus.copy(opinionQuestion = it)) }, "Question")
                focus.opinionAnswers.forEachIndexed { index, answer ->
                    LabeledTextField(answer, { value ->
                        onChange(focus.copy(opinionAnswers = focus.opinionAnswers.toMutableList().also { it[index] = value }))
                    }, "Answer ${index + 1} maps to ${3 - index}")
                }
            }
        }
        item {
            SwitchRow("Allow notes", focus.allowNotes) { onChange(focus.copy(allowNotes = it)) }
            SwitchRow("Allow score", focus.allowScore) { onChange(focus.copy(allowScore = it)) }
            if (focus.allowScore) {
                NumberField("Minimum", focus.scoreMin) { onChange(focus.copy(scoreMin = it)) }
                NumberField("Maximum", focus.scoreMax) { onChange(focus.copy(scoreMax = it.coerceAtLeast(focus.scoreMin + 1.0))) }
                NumberField("Precision", focus.scorePrecision.toDouble()) { onChange(focus.copy(scorePrecision = it.toInt().coerceIn(0, 2))) }
            }
        }
        item {
            DropdownSetting("Blocking level", focus.blockingLevel.name, BlockingLevel.entries.map { it.name }) {
                val level = BlockingLevel.valueOf(it)
                onChange(focus.copy(blockingLevel = level))
                if (level != BlockingLevel.Off) {
                    val missing = missingBlockingPermissions(context, level)
                    if (missing.isNotEmpty()) {
                        pendingBlockingLevel = level
                        missingPermissions = missing
                    }
                }
            }
        }
        if (showAppList) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        appListTitle,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = appSearch,
                        onValueChange = { appSearch = it },
                        label = { Text("Search") },
                        singleLine = true,
                        trailingIcon = {
                            if (appSearch.isNotEmpty()) {
                                Text(
                                    "x",
                                    color = SecondaryText,
                                    fontSize = 12.sp,
                                    modifier = Modifier.clickable { appSearch = "" }.padding(8.dp)
                                )
                            }
                        },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(18.dp)
                    )
                }
            }
            if (filteredApps.isEmpty()) {
                item {
                    Text("No matching apps", color = SecondaryText)
                }
            }
            items(filteredApps, key = { it.packageName }) { app ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = app.packageName in focus.selectedPackages,
                        onCheckedChange = { checked ->
                            onChange(focus.copy(selectedPackages = if (checked) focus.selectedPackages + app.packageName else focus.selectedPackages - app.packageName))
                        }
                    )
                    Text(app.label, color = Color.White)
                }
            }
        }
    }

    if (pendingBlockingLevel != null) {
        AlertDialog(
            onDismissRequest = { pendingBlockingLevel = null },
            title = { Text("Enable blocking permissions") },
            text = {
                Text(
                    "This blocking level needs ${missingPermissions.joinToString()} enabled in Android settings. You can do it now, keep this choice for later, or cancel and return blocking to Off."
                )
            },
            confirmButton = {
                TextButton({
                    pendingBlockingLevel = null
                    openBlockingPermissionSettings(context, missingPermissions)
                }) { Text("OK") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton({ pendingBlockingLevel = null }) { Text("Later") }
                    TextButton({
                        onChange(focus.copy(blockingLevel = BlockingLevel.Off))
                        pendingBlockingLevel = null
                    }) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
fun PracticeDialog(
    state: ActivePracticeUiState,
    onRequestFinish: () -> Unit,
    onResumePractice: () -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    onKeepPracticeInBackground: () -> Unit,
    onReturnNotificationFinishToBackground: () -> Unit,
    onScore: (Double) -> Unit,
    onNotes: (String) -> Unit,
    onSatisfaction: (Int) -> Unit
) {
    val skill = state.skill ?: return
    val color = skill.color.toComposeColor()
    val lifecycleOwner = LocalLifecycleOwner.current
    var closePromptOpen by remember { mutableStateOf(false) }
    var stoppedForAppOnly by remember { mutableStateOf(false) }

    BackHandler {
        if (state.finishingFromNotification) {
            onReturnNotificationFinishToBackground()
        } else {
            closePromptOpen = true
        }
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner, skill.focusSettings.blockingLevel) {
        val observer = LifecycleEventObserver { _, event ->
            if (skill.focusSettings.blockingLevel == BlockingLevel.AppOnly) {
                when (event) {
                    Lifecycle.Event.ON_STOP -> stoppedForAppOnly = true
                    Lifecycle.Event.ON_START -> {
                        if (stoppedForAppOnly) {
                            stoppedForAppOnly = false
                            closePromptOpen = true
                        }
                    }
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (closePromptOpen) {
        PracticeClosePrompt(
            blockingLevel = skill.focusSettings.blockingLevel,
            onClosePractice = {
                closePromptOpen = false
                onCancel()
            },
            onKeepInBackground = {
                closePromptOpen = false
                onKeepPracticeInBackground()
            },
            onGoBack = { closePromptOpen = false }
        )
    }

    Box(Modifier.fillMaxSize().imePadding().background(Color.Black.copy(alpha = 0.62f)).blur(0.dp), contentAlignment = Alignment.Center) {
        Surface(
            color = CardBackground,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, color),
            modifier = Modifier.padding(22.dp).fillMaxWidth()
        ) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(state.subskill?.title ?: skill.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(formatStopwatch(state.elapsedSeconds), color = color, fontSize = 40.sp, fontWeight = FontWeight.Light)
                if (skill.focusSettings.allowScore) {
                    ScoreInput(
                        value = state.score,
                        min = skill.focusSettings.scoreMin,
                        max = skill.focusSettings.scoreMax,
                        precision = skill.focusSettings.scorePrecision,
                        accent = color,
                        onValue = onScore
                    )
                }
                if (state.finishing && skill.focusSettings.askOpinion) {
                    Text(skill.focusSettings.opinionQuestion, color = Color.White)
                    skill.focusSettings.opinionAnswers.forEachIndexed { index, answer ->
                        val satisfaction = 3 - index
                        val selected = state.satisfaction == satisfaction
                        Button(
                            onClick = { onSatisfaction(satisfaction) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) color else Color.White.copy(alpha = 0.08f),
                                contentColor = if (selected) Color.Black else color
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(answer, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                if (state.finishing && skill.focusSettings.allowNotes) {
                    LabeledTextField(state.notes, onNotes, "Session notes")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.finishing) {
                        Button(
                            onClick = {
                                if (state.finishingFromNotification) {
                                    onReturnNotificationFinishToBackground()
                                } else {
                                    onResumePractice()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f), contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("Back", fontWeight = FontWeight.Bold) }
                    }
                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f), contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Cancel practice", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = {
                            if (!state.finishing && (skill.focusSettings.askOpinion || skill.focusSettings.allowNotes)) onRequestFinish() else onFinish()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(if (state.finishing) "Save" else "End session", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun PracticeClosePrompt(
    blockingLevel: BlockingLevel,
    onClosePractice: () -> Unit,
    onKeepInBackground: () -> Unit,
    onGoBack: () -> Unit
) {
    val appOnly = blockingLevel == BlockingLevel.AppOnly
    AlertDialog(
        onDismissRequest = onGoBack,
        title = { Text("Close practice?") },
        text = {
            Text(
                if (appOnly) {
                    "Close this practice, or go back to it."
                } else {
                    "Close this practice, keep it running in the background, or go back to it."
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onClosePractice) {
                Text("Close practice")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!appOnly) {
                    TextButton(onClick = onKeepInBackground) {
                        Text("Keep in background")
                    }
                }
                TextButton(onClick = onGoBack) {
                    Text("Go back")
                }
            }
        }
    )
}

@Composable
fun HistoryScreen(onBack: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var addOpen by remember { mutableStateOf(false) }
    val color = state.skill?.color?.toComposeColor() ?: NeonColors[0]
    Scaffold(
        containerColor = AppBackground,
        floatingActionButton = {
            FloatingActionButton({ addOpen = true }, containerColor = color, contentColor = Color.Black) { Text("+", fontSize = 28.sp) }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(14.dp)) {
            Header(state.subskill?.title ?: state.skill?.title ?: "History", onBack)
            TabRow(tab, containerColor = Color.Transparent, contentColor = color) {
                Tab(tab == 0, { tab = 0 }, text = { Text("Calendar") })
                Tab(tab == 1, { tab = 1 }, text = { Text("Story") })
            }
            Spacer(Modifier.height(12.dp))
            if (tab == 0) CalendarTab(state.sessions) else StoryTab(state.sessions, state.metric, viewModel::setMetric)
        }
    }
    if (addOpen && state.skill != null) {
    ManualEntryDialog(state.skill!!, color, { addOpen = false }) { duration, score, notes, satisfaction ->
            viewModel.addManualEntry(state.skill!!, state.subskill, duration, score, notes, satisfaction)
            addOpen = false
        }
    }
}

@Composable
private fun CalendarTab(sessions: List<PracticeSession>) {
    var week by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val zone = ZoneId.systemDefault()
    val start = if (week) selected.minusDays((selected.dayOfWeek.value - 1).toLong()) else selected.withDayOfMonth(1)
    val count = if (week) 7 else selected.lengthOfMonth()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.fillMaxWidth().height(if (week) 96.dp else 220.dp).clip(RoundedCornerShape(20.dp)).background(CardBackground)
                .border(1.dp, BorderColor, RoundedCornerShape(20.dp)).clickable { week = !week }.padding(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0 until count).toList()) { offset ->
                    val day = start.plusDays(offset.toLong())
                    val daySessions = sessions.filter { it.startedAt.atZone(zone).toLocalDate() == day }
                    DayPill(day, daySessions, selected == day) { selected = day }
                }
            }
            Text("tap edge: month/week", color = SecondaryText, fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomEnd))
        }
        SessionList(sessions.filter { it.startedAt.atZone(zone).toLocalDate() == selected })
    }
}

@Composable
private fun StoryTab(sessions: List<PracticeSession>, metric: StoryMetric, onMetric: (StoryMetric) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DropdownSetting("Graph", metric.name, StoryMetric.entries.map { it.name }) { onMetric(StoryMetric.valueOf(it)) }
        Graph(sessions.take(20).reversed(), metric)
        SessionList(sessions)
    }
}

@Composable
private fun Graph(sessions: List<PracticeSession>, metric: StoryMetric) {
    val values = sessions.mapIndexed { index, session ->
        when (metric) {
            StoryMetric.Duration -> session.durationSeconds / 60f
            StoryMetric.Score -> session.score?.toFloat() ?: 0f
            StoryMetric.Satisfaction -> session.satisfaction?.toFloat() ?: 0f
            StoryMetric.SatisfactionDuration -> ((session.satisfaction ?: 0) * session.durationSeconds / 60f)
            StoryMetric.RecoveryTime -> if (index == 0) 0f else Duration.between(sessions[index - 1].endedAt, session.startedAt).toHours().toFloat()
        }
    }
    val maxValue = max(1f, values.maxOrNull() ?: 1f)
    Canvas(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp)).background(CardBackground).padding(12.dp)) {
        val barWidth = size.width / max(1, values.size * 2)
        values.forEachIndexed { index, value ->
            val x = index * barWidth * 2 + barWidth
            val h = value / maxValue * (size.height - 24.dp.toPx())
            drawLine(
                color = sessions[index].colorSnapshot.toComposeColor(),
                start = Offset(x, size.height - 12.dp.toPx()),
                end = Offset(x, size.height - 12.dp.toPx() - h),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(AppBackground).padding(14.dp)) {
        Header("Settings", onBack)
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 36.dp)) {
            item {
                Text("Focus permissions", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Practice starts without these, but stronger blocking needs Android-level permissions.", color = SecondaryText)
            }
            item {
                PermissionCard(
                    title = "Notifications",
                    body = "Required for the persistent practice notification while a session is running.",
                    accent = NeonColors[1],
                    button = "Open notification settings"
                ) {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                }
            }
            item {
                PermissionCard(
                    title = "Accessibility service",
                    body = "Required for AppOnly, IgnoreList, and BlockList. It lets GrindCore bring the practice popup back when a blocked app is opened.",
                    accent = NeonColors[2],
                    button = "Open accessibility"
                ) {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            }
            item {
                PermissionCard(
                    title = "Usage access",
                    body = "Lets GrindCore detect the currently used app for focus mode decisions.",
                    accent = NeonColors[0],
                    button = "Open usage access"
                ) {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                }
            }
            item {
                PermissionCard(
                    title = "Display over other apps",
                    body = "Needed for future overlay enforcement when the practice popup must appear above another app.",
                    accent = NeonColors[3],
                    button = "Open overlay settings"
                ) {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                }
            }
            item {
                PermissionCard(
                    title = "Battery optimization",
                    body = "Optional. Helps long practice sessions keep their notification and timer alive on aggressive Android builds.",
                    accent = NeonColors[4],
                    button = "Open battery settings"
                ) {
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
            item {
                Text("Backup architecture", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Text("Local encrypted export/import and optional Drive backup use a versioned encrypted backup boundary.", color = SecondaryText)
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    body: String,
    accent: Color,
    button: String,
    onClick: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(20.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(body, color = SecondaryText, fontSize = 13.sp)
        NeonButton(button, accent, onClick)
    }
}

@Composable
private fun SessionList(sessions: List<PracticeSession>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
        items(sessions, key = { it.id }) { session ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CardBackground).border(1.dp, BorderColor, RoundedCornerShape(18.dp)).padding(14.dp)) {
                Text(session.skillTitleSnapshot, color = Color.White, fontWeight = FontWeight.Bold)
                session.subskillTitleSnapshot?.let { Text(it, color = SecondaryText) }
                Text("${session.startedAt.formatLocal()} - ${session.durationSeconds}s", color = SecondaryText)
                session.score?.let { Text("Score ${it.format(2)}", color = session.colorSnapshot.toComposeColor()) }
                session.notes?.let { Text(it, color = Color.White.copy(alpha = 0.82f)) }
            }
        }
    }
}

@Composable
private fun ScoreInput(
    value: Double,
    min: Double,
    max: Double,
    precision: Int,
    accent: Color,
    onValue: (Double) -> Unit
) {
    val lowerBound = min.toFloat()
    val upperBound = max.toFloat()
    var wheelPosition by remember { mutableFloatStateOf(value.coerceIn(min, max).toFloat()) }
    var boxHeightPx by remember { mutableIntStateOf(1) }
    var isUserScrolling by remember { mutableStateOf(false) }
    var isInertiaActive by remember { mutableStateOf(false) }
    var releaseVelocity by remember { mutableFloatStateOf(0f) }
    var flingGeneration by remember { mutableIntStateOf(0) }
    var committedValue by remember { mutableIntStateOf(value.coerceIn(min, max).roundToInt()) }
    var isEditing by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf(value.coerceIn(min, max).format(precision)) }
    var lastTapTimeMs by remember { mutableStateOf(0L) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun commitNearest(position: Float) {
        val rounded = position.roundToInt().coerceIn(min.roundToInt(), max.roundToInt())
        if (rounded != committedValue) {
            committedValue = rounded
            onValue(rounded.toDouble().coerceIn(min, max))
        }
    }

    fun commitEditedValue() {
        val parsed = editText.toDoubleOrNull() ?: value
        val next = parsed.coerceIn(min, max)
        wheelPosition = next.toFloat()
        committedValue = next.roundToInt().coerceIn(min.roundToInt(), max.roundToInt())
        onValue(next)
        isEditing = false
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    LaunchedEffect(value, min, max) {
        val target = value.coerceIn(min, max).toFloat()
        if (!isUserScrolling && !isInertiaActive && target != wheelPosition) {
            wheelPosition = target.coerceIn(lowerBound, upperBound)
            commitNearest(wheelPosition)
        }
        if (!isEditing) {
            editText = value.coerceIn(min, max).format(precision)
        }
    }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    LaunchedEffect(flingGeneration) {
        if (flingGeneration == 0) return@LaunchedEffect
        val activeGeneration = flingGeneration
        if (isUserScrolling) return@LaunchedEffect
        isInertiaActive = true
        var velocity = releaseVelocity
        var lastFrame = withFrameNanos { it }
        while (activeGeneration == flingGeneration && !isUserScrolling && !isEditing && kotlin.math.abs(velocity) > 0.035f) {
            val frame = withFrameNanos { it }
            val dt = ((frame - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrame = frame
            val magneticTarget = wheelPosition.roundToInt().toFloat().coerceIn(lowerBound, upperBound)
            val magneticDistance = magneticTarget - wheelPosition
            velocity += magneticDistance * 58f * dt
            val next = (wheelPosition + velocity * dt).coerceIn(lowerBound, upperBound)
            wheelPosition = next
            commitNearest(next)
            if (next == lowerBound || next == upperBound) {
                velocity = 0f
            } else {
                velocity *= kotlin.math.exp(-4.2f * dt)
            }
        }
        if (activeGeneration != flingGeneration || isUserScrolling || isEditing) return@LaunchedEffect
        val target = wheelPosition.roundToInt().toFloat().coerceIn(lowerBound, upperBound)
        var snapVelocity = 0f
        lastFrame = withFrameNanos { it }
        while (
            activeGeneration == flingGeneration &&
            !isUserScrolling &&
            !isEditing &&
            (kotlin.math.abs(wheelPosition - target) > 0.002f || kotlin.math.abs(snapVelocity) > 0.002f)
        ) {
            val frame = withFrameNanos { it }
            val dt = ((frame - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrame = frame
            val displacement = target - wheelPosition
            snapVelocity += displacement * 78f * dt
            snapVelocity *= kotlin.math.exp(-12f * dt)
            wheelPosition = (wheelPosition + snapVelocity * dt).coerceIn(lowerBound, upperBound)
            commitNearest(wheelPosition)
        }
        if (activeGeneration != flingGeneration || isUserScrolling || isEditing) return@LaunchedEffect
        wheelPosition = target
        commitNearest(target)
        isInertiaActive = false
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Score", color = SecondaryText, fontSize = 13.sp)
        Box(
            modifier = Modifier
                .width(190.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .border(1.dp, BorderColor, RoundedCornerShape(18.dp))
                .onSizeChanged { boxHeightPx = it.height.coerceAtLeast(1) }
                .pointerInput(min, max, isEditing) {
                    if (isEditing) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (down.uptimeMillis - lastTapTimeMs <= 300L) {
                            isUserScrolling = false
                            isInertiaActive = false
                            flingGeneration += 1
                            val nearest = wheelPosition.roundToInt().toDouble().coerceIn(min, max)
                            wheelPosition = nearest.toFloat()
                            committedValue = nearest.roundToInt().coerceIn(min.roundToInt(), max.roundToInt())
                            editText = nearest.format(precision)
                            isEditing = true
                            lastTapTimeMs = 0L
                            down.consume()
                            return@awaitEachGesture
                        }
                        lastTapTimeMs = down.uptimeMillis
                        val velocityTracker = VelocityTracker()
                        var previousChange: PointerInputChange = down
                        isUserScrolling = true
                        isInertiaActive = false
                        flingGeneration += 1
                        velocityTracker.addPosition(down.uptimeMillis, down.position)

                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change != null && change.pressed) {
                                val dragAmount = change.positionChange().y
                                val nextPosition = (wheelPosition - dragAmount / boxHeightPx)
                                    .coerceIn(lowerBound, upperBound)
                                wheelPosition = nextPosition
                                commitNearest(nextPosition)
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                previousChange = change
                                change.consume()
                            }
                        } while (change?.pressed == true)

                        velocityTracker.addPosition(previousChange.uptimeMillis, previousChange.position)
                        releaseVelocity = -velocityTracker.calculateVelocity().y / boxHeightPx
                        isUserScrolling = false
                        flingGeneration += 1
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it.filter { char -> char.isDigit() || char == '.' || char == '-' } },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = accent,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (precision == 0) KeyboardType.Number else KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { commitEditedValue() }),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester),
                    shape = RoundedCornerShape(18.dp)
                )
            } else {
                val center = wheelPosition
                val base = center.roundToInt()
                for (offset in -3..3) {
                    val number = base + offset
                    if (number in min.roundToInt()..max.roundToInt()) {
                        val yOffset = ((number - center) * boxHeightPx).roundToInt()
                        val distance = kotlin.math.abs(number - center).coerceAtMost(1f)
                        Text(
                            text = number.toDouble().format(precision),
                            color = accent.copy(alpha = 1f - distance * 0.48f),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Light,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 12.dp)
                                .offset { IntOffset(0, yOffset) }
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Color.White.copy(alpha = 0.08f)))
                Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.BottomCenter).background(Color.White.copy(alpha = 0.08f)))
            }
        }
        Text("Drag up or down to adjust - double tap to type", color = SecondaryText, fontSize = 12.sp)
    }
}

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        title = { Text(title, color = Color.White) },
        text = { Text(message, color = SecondaryText) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = Color(0xFFFF5E6C), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        }
    )
}

@Composable
private fun DeadlineDialog(subskill: Subskill, color: Color, onDismiss: () -> Unit, onSave: (Subskill) -> Unit) {
    var days by remember { mutableStateOf("7") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        title = { Text("Deadline", color = Color.White) },
        text = {
            Column {
                NumberTextField(days, { days = it }, "Days from now")
                Text("Reminders: 1 month, 1 week, 1 day, 1 hour", color = SecondaryText, fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton({
                onSave(subskill.copy(deadlineAt = Instant.now().plus(Duration.ofDays(days.toLongOrNull() ?: 7))))
            }) { Text("Save", color = color) }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel", color = SecondaryText) } }
    )
}

@Composable
private fun ManualEntryDialog(skill: Skill, color: Color, onDismiss: () -> Unit, onSave: (Long, Double?, String?, Int?) -> Unit) {
    var minutes by remember { mutableStateOf("30") }
    var score by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var satisfaction by remember { mutableIntStateOf(2) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        title = { Text("Add manual entry", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(skill.title, color = SecondaryText)
                NumberTextField(minutes, { minutes = it }, "Duration minutes")
                NumberTextField(score, { score = it }, "Score")
                LabeledTextField(notes, { notes = it }, "Notes")
                Text("Satisfaction $satisfaction", color = Color.White)
                Slider(satisfaction.toFloat(), { satisfaction = it.toInt().coerceIn(0, 3) }, valueRange = 0f..3f, steps = 2)
            }
        },
        confirmButton = {
            TextButton({ onSave((minutes.toLongOrNull() ?: 0L) * 60L, score.toDoubleOrNull(), notes.takeIf { it.isNotBlank() }, satisfaction) }) {
                Text("Save", color = color)
            }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel", color = SecondaryText) } }
    )
}

@Composable
private fun Header(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButtonBox(NeonColors[0], onBack) { ArrowIcon(false, left = true) }
        Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DayPill(day: LocalDate, sessions: List<PracticeSession>, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(46.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) Color.White.copy(alpha = 0.1f) else Color.Transparent).clickable(onClick = onClick).padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day.dayOfMonth.toString(), color = Color.White)
        Row(Modifier.height(10.dp), horizontalArrangement = Arrangement.Center) {
            sessions.take(3).forEach {
                Box(Modifier.size(6.dp).clip(CircleShape).background(it.colorSnapshot.toComposeColor()))
                Spacer(Modifier.width(2.dp))
            }
        }
    }
}

@Composable
private fun IconButtonBox(color: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black.copy(alpha = 0.4f))
            .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun NeonButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.75f)),
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.16f), contentColor = color)
    ) { Text(label, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun LabeledTextField(value: String, onValue: (String) -> Unit, label: String) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp))
}

@Composable
private fun NumberTextField(value: String, onValue: (String) -> Unit, label: String) {
    OutlinedTextField(value, onValue, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true)
}

@Composable
private fun NumberField(label: String, value: Double, onValue: (Double) -> Unit) {
    NumberTextField(value.format(2).trimEnd('0').trimEnd('.'), { onValue(it.toDoubleOrNull() ?: value) }, label)
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, modifier = Modifier.weight(1f))
        Switch(checked, onChecked)
    }
}

@Composable
private fun DropdownSetting(label: String, value: String, options: List<String>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(label, color = SecondaryText, fontSize = 13.sp)
        Box {
            NeonButton(value, NeonColors[0]) { open = true }
            DropdownMenu(open, { open = false }) {
                options.forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = {
                        onPick(it)
                        open = false
                    })
                }
            }
        }
    }
}

@Composable
private fun ArrowIcon(down: Boolean, left: Boolean = false) {
    Canvas(Modifier.size(20.dp)) {
        val path = Path()
        when {
            left -> {
                path.moveTo(size.width * 0.7f, size.height * 0.2f)
                path.lineTo(size.width * 0.3f, size.height * 0.5f)
                path.lineTo(size.width * 0.7f, size.height * 0.8f)
            }
            down -> {
                path.moveTo(size.width * 0.2f, size.height * 0.35f)
                path.lineTo(size.width * 0.5f, size.height * 0.7f)
                path.lineTo(size.width * 0.8f, size.height * 0.35f)
            }
            else -> {
                path.moveTo(size.width * 0.35f, size.height * 0.2f)
                path.lineTo(size.width * 0.7f, size.height * 0.5f)
                path.lineTo(size.width * 0.35f, size.height * 0.8f)
            }
        }
        drawPath(path, Color.White, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun GearIcon() {
    Canvas(Modifier.size(22.dp)) {
        drawCircle(Color.White, size.minDimension * 0.28f, style = Stroke(2.2.dp.toPx()))
        repeat(6) { index ->
            val angle = Math.toRadians((index * 60).toDouble())
            val center = Offset(size.width / 2, size.height / 2)
            drawLine(
                Color.White,
                Offset(center.x + kotlin.math.cos(angle).toFloat() * size.width * 0.34f, center.y + kotlin.math.sin(angle).toFloat() * size.height * 0.34f),
                Offset(center.x + kotlin.math.cos(angle).toFloat() * size.width * 0.46f, center.y + kotlin.math.sin(angle).toFloat() * size.height * 0.46f),
                2.dp.toPx(),
                StrokeCap.Round
            )
        }
    }
}

private fun SortMode.label(): String = when (this) {
    SortMode.LastUsed -> "Last used"
    SortMode.Alphabetical -> "Alphabetical"
    SortMode.Manual -> "Manual"
}

private fun Instant.remainingLabel(): String {
    val duration = Duration.between(Instant.now(), this)
    if (duration.isNegative) return "Expired"
    val hours = duration.toMinutes() / 60.0
    return when {
        hours >= 168 -> "${(hours / 168.0).format(1)} weeks"
        hours >= 24 -> "${(hours / 24.0).format(0)} days"
        else -> "${hours.format(0)} hours"
    }
}

private fun Instant.formatLocal(): String = atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM d, HH:mm"))
private fun Double.format(decimals: Int): String = "%.${decimals.coerceIn(0, 2)}f".format(this)
private fun formatStopwatch(seconds: Long): String = "%02d:%02d".format(seconds / 60, seconds % 60)

private fun parseHexColor(value: String): Color? {
    val cleaned = value.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    return runCatching { Color(("FF$cleaned").toLong(16).toInt()) }.getOrNull()
}

private fun missingBlockingPermissions(context: Context, level: BlockingLevel): List<String> {
    val missing = mutableListOf<String>()
    if (!context.hasNotificationPermission()) {
        missing += "Notifications"
    }
    if (level != BlockingLevel.Off && !context.hasAccessibilityServiceEnabled()) {
        missing += "Accessibility service"
    }
    return missing
}

private fun Context.hasNotificationPermission(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

private fun Context.hasAccessibilityServiceEnabled(): Boolean {
    val enabledServices = Settings.Secure.getString(
        contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    val component = ComponentName(packageName, "$packageName.focus.GrindCoreAccessibilityService")
    val expectedNames = setOf(component.flattenToString(), component.flattenToShortString())
    return enabledServices.split(':').any { enabled ->
        expectedNames.any { expected -> enabled.equals(expected, ignoreCase = true) }
    }
}

private fun openBlockingPermissionSettings(context: Context, missingPermissions: List<String>) {
    val intent = when {
        "Accessibility service" in missingPermissions -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        else -> Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    }
    context.startActivity(intent)
}
