package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.VolumePreferencesRepository
import com.example.model.ColorableElement
import com.example.model.ElementColorConfig
import com.example.model.ElementColorMode
import com.example.model.VolumePanelConfig
import com.example.ui.components.CustomColorPickerTabs
import com.example.ui.components.ExpressiveSingleCard
import com.example.ui.components.MonetHsbSlidersSection
import com.example.ui.components.groupedCardShape
import com.example.ui.components.horizontalSegmentShape
import com.example.ui.theme.ExpressiveTheme
import com.example.ui.theme.VolCraftTheme
import com.example.ui.theme.resolveElementColor
import com.example.ui.theme.summaryText
import kotlinx.coroutines.launch

class PerElementColorsActivity : ComponentActivity() {

    companion object {
        const val EXTRA_INITIAL_DARK_MODE = "extra_initial_dark_mode"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val hasExplicitInitialMode = intent.hasExtra(EXTRA_INITIAL_DARK_MODE)
        val explicitDark = intent.getBooleanExtra(EXTRA_INITIAL_DARK_MODE, false)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var editingDarkMode by rememberSaveable {
                mutableStateOf(if (hasExplicitInitialMode) explicitDark else systemDark)
            }
            val repository = remember(applicationContext) { VolumePreferencesRepository(applicationContext) }
            val config by repository.configFlow.collectAsStateWithLifecycle(initialValue = VolumePanelConfig())
            val scope = rememberCoroutineScope()

            VolCraftTheme(darkTheme = systemDark) {
                PerElementColorsScreen(
                    config = config,
                    editingDarkMode = editingDarkMode,
                    onSelectEditingMode = { editingDarkMode = it },
                    onUpdateElementColor = { element, updated ->
                        scope.launch {
                            repository.updateElementColor(
                                isDark = editingDarkMode,
                                element = element,
                                config = updated,
                            )
                        }
                    },
                    onBack = { finish() },
                )
            }
        }
    }
}

@Composable
private fun PerElementColorsScreen(
    config: VolumePanelConfig,
    editingDarkMode: Boolean,
    onSelectEditingMode: (Boolean) -> Unit,
    onUpdateElementColor: (ColorableElement, ElementColorConfig) -> Unit,
    onBack: () -> Unit,
) {
    val activeThemeColors = if (editingDarkMode) config.darkElementColors else config.lightElementColors
    var expandedElement by rememberSaveable { mutableStateOf<ColorableElement?>(ColorableElement.SLIDER_COLOR) }

    Scaffold(
        containerColor = ExpressiveTheme.colors.appBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("per_element_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ExpressiveTheme.colors.textPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Per-Element Accent Colors",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ExpressiveTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Light / Dark Mode Selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ThemeModePillButton(
                            label = "Light",
                            icon = Icons.Rounded.LightMode,
                            selected = !editingDarkMode,
                            onClick = { onSelectEditingMode(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_toggle_light"),
                        )
                        ThemeModePillButton(
                            label = "Dark",
                            icon = Icons.Rounded.DarkMode,
                            selected = editingDarkMode,
                            onClick = { onSelectEditingMode(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_toggle_dark"),
                        )
                    }
                }

                // Info / Overview Card
                item {
                    ExpressiveSingleCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = ExpressiveTheme.colors.buttonPrimary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Per-Element Color & Accent Customization",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpressiveTheme.colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Customize Monet accents with Hue, Saturation & Brightness sliders, or pick exact custom colors using the 2-tab color picker for ${if (editingDarkMode) "Dark" else "Light"} mode.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ExpressiveTheme.colors.textSecondary,
                                )
                            }
                        }
                    }
                }

                // Only 2 Colorable Elements: Slider Color and Card Background Color
                ColorableElement.entries.forEach { element ->
                    item(key = element.name) {
                        val elementConfig = activeThemeColors.forElement(element)
                        val isExpanded = expandedElement == element
                        ColorableElementAccordionCard(
                            element = element,
                            elementConfig = elementConfig,
                            editingDarkMode = editingDarkMode,
                            expanded = isExpanded,
                            onToggleExpand = {
                                expandedElement = if (isExpanded) null else element
                            },
                            onUpdateConfig = { updated ->
                                onUpdateElementColor(element, updated)
                            },
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ThemeModePillButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            ExpressiveTheme.colors.buttonPrimary
        } else {
            ExpressiveTheme.colors.cardSurface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "themeModePillBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            ExpressiveTheme.colors.textPrimary
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "themeModePillFg",
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.height(52.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ColorableElementAccordionCard(
    element: ColorableElement,
    elementConfig: ElementColorConfig,
    editingDarkMode: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onUpdateConfig: (ElementColorConfig) -> Unit,
) {
    val resolvedDotColor = resolveElementColor(
        element = element,
        elementConfig = elementConfig,
        isDarkTheme = editingDarkMode,
        defaultColorOverride = if (element == ColorableElement.CARD_BACKGROUND && editingDarkMode) {
            ExpressiveTheme.colors.monetOverlayDarkCard
        } else {
            null
        },
    )
    val tagPrefix = "element_${element.name.lowercase()}"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Header Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(groupedCardShape(index = 0, count = if (expanded) 2 else 1))
                .clickable(onClick = onToggleExpand)
                .testTag("${tagPrefix}_header"),
            shape = groupedCardShape(index = 0, count = if (expanded) 2 else 1),
            color = ExpressiveTheme.colors.cardSurface,
            contentColor = ExpressiveTheme.colors.textPrimary,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${element.number}. ${element.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = element.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpressiveTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(resolvedDotColor)
                                .border(
                                    width = 1.dp,
                                    color = ExpressiveTheme.colors.textSecondary.copy(alpha = 0.35f),
                                    shape = CircleShape,
                                ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = elementConfig.summaryText(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ExpressiveTheme.colors.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) {
                        Icons.Rounded.KeyboardArrowUp
                    } else {
                        Icons.Rounded.KeyboardArrowDown
                    },
                    contentDescription = if (expanded) "Collapse ${element.title}" else "Expand ${element.title}",
                    tint = ExpressiveTheme.colors.textPrimary,
                )
            }
        }

        // Expanded Controls Card
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = groupedCardShape(index = 1, count = 2),
                color = ExpressiveTheme.colors.cardSurface,
                contentColor = ExpressiveTheme.colors.textPrimary,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = "Color Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ExpressiveTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ColorModeSegmentedSelector(
                        selectedMode = elementConfig.mode,
                        onSelectMode = { mode ->
                            onUpdateConfig(elementConfig.copy(mode = mode))
                        },
                        testTagPrefix = "${tagPrefix}_mode",
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (elementConfig.mode == ElementColorMode.CUSTOM) {
                        CustomColorPickerTabs(
                            elementConfig = elementConfig,
                            onUpdateConfig = onUpdateConfig,
                            testTagPrefix = tagPrefix,
                        )
                    } else {
                        MonetHsbSlidersSection(
                            elementConfig = elementConfig,
                            onUpdateConfig = onUpdateConfig,
                            testTagPrefix = tagPrefix,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorModeSegmentedSelector(
    selectedMode: ElementColorMode,
    onSelectMode: (ElementColorMode) -> Unit,
    testTagPrefix: String,
) {
    val options = ElementColorMode.entries
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, mode ->
            val selected = mode == selectedMode
            val shape = horizontalSegmentShape(index, options.size, selected)
            val containerColor by animateColorAsState(
                targetValue = if (selected) {
                    ExpressiveTheme.colors.selectorSelected
                } else {
                    ExpressiveTheme.colors.nestedElementSurface
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "colorModeBg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    ExpressiveTheme.colors.textPrimary
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "colorModeFg",
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(containerColor)
                    .clickable(role = Role.RadioButton) { onSelectMode(mode) }
                    .testTag("${testTagPrefix}_${mode.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.label,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                )
            }
        }
    }
}
