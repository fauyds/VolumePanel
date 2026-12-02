package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveTheme

/**
 * Grouped card corner geometry:
 * Outer exposed corners = 16.dp, inner adjacent corners = 4.dp.
 */
fun groupedCardShape(index: Int, count: Int): RoundedCornerShape {
    return when {
        count <= 1 -> RoundedCornerShape(16.dp)
        index == 0 -> RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 4.dp,
            bottomEnd = 4.dp,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 4.dp,
            bottomStart = 16.dp,
            bottomEnd = 16.dp,
        )
        else -> RoundedCornerShape(4.dp)
    }
}

/**
 * Horizontal segmented selector item geometry:
 * Selected = fully rounded pill (50%).
 * Unselected = inner corners 4.dp, outer exposed corners 50%.
 */
fun horizontalSegmentShape(index: Int, count: Int, selected: Boolean): Shape {
    if (selected || count <= 1) return RoundedCornerShape(percent = 50)
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = CornerSize(50),
            bottomStart = CornerSize(50),
            topEnd = CornerSize(4.dp),
            bottomEnd = CornerSize(4.dp),
        )
        count - 1 -> RoundedCornerShape(
            topStart = CornerSize(4.dp),
            bottomStart = CornerSize(4.dp),
            topEnd = CornerSize(50),
            bottomEnd = CornerSize(50),
        )
        else -> RoundedCornerShape(4.dp)
    }
}

/**
 * Vertical segmented selector item geometry:
 * Selected = fully rounded pill (50%).
 * Unselected = inner corners 4.dp, outer exposed corners 50%.
 */
fun verticalSegmentShape(index: Int, count: Int, selected: Boolean): Shape {
    if (selected || count <= 1) return RoundedCornerShape(percent = 50)
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = CornerSize(50),
            topEnd = CornerSize(50),
            bottomStart = CornerSize(4.dp),
            bottomEnd = CornerSize(4.dp),
        )
        count - 1 -> RoundedCornerShape(
            topStart = CornerSize(4.dp),
            topEnd = CornerSize(4.dp),
            bottomStart = CornerSize(50),
            bottomEnd = CornerSize(50),
        )
        else -> RoundedCornerShape(4.dp)
    }
}

@Composable
fun ExpressiveSingleCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ExpressiveTheme.colors.cardSurface,
        contentColor = ExpressiveTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun ExpressiveGroupedCardItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = groupedCardShape(index, count),
        color = ExpressiveTheme.colors.cardSurface,
        contentColor = ExpressiveTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun ExpressiveGroupedSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = ExpressiveTheme.colors.textSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}

@Composable
fun ExpressivePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = true,
    enabled: Boolean = true,
    testTag: String = "",
) {
    val containerColor = if (isPrimary) {
        ExpressiveTheme.colors.buttonPrimary
    } else {
        ExpressiveTheme.colors.buttonTertiarySubtle
    }
    val contentColor = if (isPrimary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 54.dp)
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Nested pill button/badge placed INSIDE a card. Uses nestedElementSurface (#D6D6D6 light / #262626 dark).
 */
@Composable
fun ExpressiveNestedActionPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "",
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(percent = 50),
        color = ExpressiveTheme.colors.nestedElementSurface,
        contentColor = ExpressiveTheme.colors.textPrimary,
        modifier = modifier
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun <T> ExpressiveSegmentedSelectorHorizontal(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    insideCard: Boolean = false,
    testTagPrefix: String = "segment",
) {
    val unselectedColor = if (insideCard) {
        ExpressiveTheme.colors.nestedElementSurface
    } else {
        ExpressiveTheme.colors.selectorUnselected
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = option == selectedOption
            val shape = horizontalSegmentShape(index, options.size, selected)
            val containerColor by animateColorAsState(
                targetValue = if (selected) ExpressiveTheme.colors.selectorSelected else unselectedColor,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "segmentColor",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else ExpressiveTheme.colors.textPrimary,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "segmentTextColor",
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(containerColor)
                    .clickable(role = Role.RadioButton) { onOptionSelected(option) }
                    .testTag("${testTagPrefix}_${index}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelProvider(option),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
fun <T> ExpressiveSegmentedSelectorVertical(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    insideCard: Boolean = false,
    testTagPrefix: String = "vsegment",
) {
    val unselectedColor = if (insideCard) {
        ExpressiveTheme.colors.nestedElementSurface
    } else {
        ExpressiveTheme.colors.selectorUnselected
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = option == selectedOption
            val shape = verticalSegmentShape(index, options.size, selected)
            val containerColor by animateColorAsState(
                targetValue = if (selected) ExpressiveTheme.colors.selectorSelected else unselectedColor,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "vSegmentColor",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else ExpressiveTheme.colors.textPrimary,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "vSegmentTextColor",
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(containerColor)
                    .clickable(role = Role.RadioButton) { onOptionSelected(option) }
                    .testTag("${testTagPrefix}_${index}"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = labelProvider(option),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
fun ExpressiveSliderControl(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String = "",
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ExpressiveTheme.colors.textPrimary,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpressiveTheme.colors.textSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(ExpressiveTheme.colors.nestedElementSurface)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = ExpressiveTheme.colors.textPrimary,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ExpressiveTheme.colors.buttonPrimary,
                activeTrackColor = ExpressiveTheme.colors.buttonPrimary,
                inactiveTrackColor = ExpressiveTheme.colors.nestedElementSurface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        )
    }
}

@Composable
fun ExpressiveSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(ExpressiveTheme.colors.nestedElementSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ExpressiveTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = ExpressiveTheme.colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = ExpressiveTheme.colors.textSecondary,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = ExpressiveTheme.colors.buttonPrimary,
                uncheckedThumbColor = ExpressiveTheme.colors.textSecondary,
                uncheckedTrackColor = ExpressiveTheme.colors.nestedElementSurface,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}
