package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.ExpressivePillButton
import com.example.ui.components.ExpressiveSingleCard
import com.example.ui.theme.ExpressiveTheme

private const val TELEGRAM_URL = "https://t.me/allphonecustomization"
private const val TELEGRAM_DISPLAY = "t.me/allphonecustomization"

private val VOLUME_PANEL_FEATURES = listOf(
    "Material 3 dynamic Monet theming & per-element HSB and hex color customization",
    "Four authentic overlay styles: Android 9, Android 8, Android 6, and Android 4.4.4",
    "Five customizable slider styles including wavy, vertical bar, and full-card tracks",
    "Built-in 5-band Equalizer and live Media Playback controller with interactive seekbar",
    "Configurable screen edge placement, sizing, opacity, and quick ringer toggle",
)

@Composable
fun AboutTab(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. APP INFORMATION
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AboutSectionHeader(
                    icon = Icons.Outlined.Info,
                    title = "APP INFORMATION",
                )
                ExpressiveSingleCard(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.buttonPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = ExpressiveTheme.colors.buttonPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "VolumePanel",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ExpressiveTheme.colors.textPrimary,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.nestedElementSurface)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Version ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ExpressiveTheme.colors.textSecondary,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "VolumePanel is a modern, highly customizable volume panel replacement for Android. Personalize classic and modern overlay styles, custom slider tracks, per-element Monet accents, equalizer bands, and media playback controls with fluid Material 3 design.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ExpressiveTheme.colors.textSecondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // 2. DEVELOPER & CREATOR
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AboutSectionHeader(
                    icon = Icons.Rounded.Person,
                    title = "DEVELOPER & CREATOR",
                )
                ExpressiveSingleCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.buttonPrimary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = ExpressiveTheme.colors.buttonPrimary,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Developer",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ExpressiveTheme.colors.buttonPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Maxim Tarna",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpressiveTheme.colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Creator & Lead Developer",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ExpressiveTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // 3. COMMUNITY & SUPPORT
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AboutSectionHeader(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    title = "COMMUNITY & SUPPORT",
                )
                ExpressiveSingleCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(ExpressiveTheme.colors.buttonPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = ExpressiveTheme.colors.buttonPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Telegram Channel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpressiveTheme.colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = TELEGRAM_DISPLAY,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ExpressiveTheme.colors.buttonPrimary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Join our Telegram community for custom themes, setup guides, exclusive updates, and feedback!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpressiveTheme.colors.textSecondary,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ExpressivePillButton(
                            text = "Join Channel",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL)),
                                    )
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "Unable to open Telegram link",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            },
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            testTag = "about_join_channel_button",
                        )

                        Surface(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("Telegram Channel", TELEGRAM_URL),
                                )
                                Toast.makeText(
                                    context,
                                    "Copied $TELEGRAM_DISPLAY",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = ExpressiveTheme.colors.nestedElementSurface,
                            contentColor = ExpressiveTheme.colors.textPrimary,
                            modifier = Modifier
                                .size(width = 58.dp, height = 54.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("about_copy_telegram_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy Telegram channel link",
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. FEATURES OVERVIEW
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AboutSectionHeader(
                    icon = Icons.Rounded.Star,
                    title = "FEATURES OVERVIEW",
                )
                ExpressiveSingleCard {
                    Text(
                        text = "Key Features",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ExpressiveTheme.colors.textPrimary,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        VOLUME_PANEL_FEATURES.forEach { feature ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = ExpressiveTheme.colors.buttonPrimary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = feature,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ExpressiveTheme.colors.textSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AboutSectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ExpressiveTheme.colors.textSecondary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = ExpressiveTheme.colors.textSecondary,
        )
    }
}
