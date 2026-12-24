package com.opentune.ui.welcome

import com.opentune.ui.theme.AppShapes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.opentune.BuildConfig
import com.opentune.R
import com.opentune.ui.components.GlassPerformance
import com.opentune.ui.components.GlassQuality
import com.opentune.ui.components.Support
import com.opentune.ui.theme.AppIcons
import com.opentune.ui.theme.Icon
import com.opentune.ui.theme.LocalZuraColors
import com.opentune.ui.theme.Text

/** Open-source project references retained for attribution and compatibility. */
internal object CommunityLinks {
    val github: String get() = Support.REPO
    val discord: String get() = Support.DISCORD

    fun intent(url: String): Intent = Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)

    fun open(context: Context, url: String): Boolean = try {
        context.startActivity(intent(url))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    fun shown(url: String): String = url.substringAfter("://").removePrefix("www.").trimEnd('/')
}

/**
 * ZURA's final onboarding step: pick an optical glass quality tier and review
 * ZURA's local-first identity with clear GPL-3.0 upstream attribution.
 */
@Composable
internal fun CommunityStep(reduceMotion: Boolean) {
    val context = LocalContext.current
    val zura = LocalZuraColors.current
    val currentQuality = GlassPerformance.quality
    var unopenable by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(topInset()))
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            StepTitle(
                "Ready for ZURA",
                "Choose how optical glass renders on this phone. You can fine-tune every setting later in Appearance and Motion.",
            )
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Brand identity card.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppShapes.extraLarge)
                        .background(zura.surfaceCard)
                        .border(1.dp, zura.divider, AppShapes.extraLarge)
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Image(
                        painterResource(R.drawable.zura_symbol_color),
                        contentDescription = "ZURA",
                        modifier = Modifier.size(48.dp),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "ZURA ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = zura.textPrimary,
                        )
                        Text(
                            "By Ngoprek Digital. No telemetry, private local credentials, full offline downloads.",
                            style = MaterialTheme.typography.bodySmall,
                            color = zura.textSecondary,
                        )
                    }
                }

                // Optical glass quality selector.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Optical glass quality",
                        style = MaterialTheme.typography.titleSmall,
                        color = zura.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                    GlassQuality.entries.forEach { tier ->
                        val active = currentQuality == tier
                        val shape = RoundedCornerShape(16.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tile(shape, reduceMotion) { GlassPerformance.select(tier) }
                                .background(if (active) zura.selectionFill else zura.surfaceElevated, shape)
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) zura.selectionBorder else zura.divider,
                                    shape = shape,
                                )
                                .semantics(mergeDescendants = true) {
                                    role = Role.RadioButton
                                    selected = active
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        tier.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = zura.textPrimary,
                                    )
                                    if (tier == GlassQuality.BALANCED) {
                                        Text(
                                            "Recommended",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = zura.navActive,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                Text(
                                    tier.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = zura.textSecondary,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            Icon(
                                ImageVector.vectorResource(if (active) AppIcons.CheckCircle else AppIcons.RadioButtonUnchecked),
                                null,
                                Modifier.size(22.dp),
                                tint = if (active) zura.actionPrimary else zura.textMuted,
                            )
                        }
                    }
                }

                // Upstream GPL-3.0 open-source attribution footnote.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tile(RoundedCornerShape(14.dp), reduceMotion) {
                            unopenable = !CommunityLinks.open(context, CommunityLinks.github)
                        }
                        .background(zura.surfaceElevated, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(ImageVector.vectorResource(AppIcons.Code), null, Modifier.size(20.dp), tint = zura.textSecondary)
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Open-source attribution (GPL-3.0)",
                            style = MaterialTheme.typography.labelLarge,
                            color = zura.textPrimary,
                        )
                        Text(
                            if (unopenable) "Built on NepTune. Visit ${CommunityLinks.shown(CommunityLinks.github)} for upstream source."
                            else "Derived from NepTune under GNU GPL v3. Full licenses are offline in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = zura.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(ImageVector.vectorResource(AppIcons.OpenInNew), null, Modifier.size(18.dp), tint = zura.textMuted)
                }
            }
        }
        Spacer(Modifier.height(bottomInset() + 16.dp))
    }
}
