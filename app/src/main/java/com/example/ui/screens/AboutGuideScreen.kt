package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.util.AboutSectionItem
import com.example.data.util.GuideStepItem
import com.example.data.util.DateFilterPreset
import com.example.data.util.LocalAppStrings
import com.example.data.util.aboutContentFor
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.HesabLogoMark
import com.example.ui.components.NoticeBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme

private enum class AboutFilter {
    ALL, WHATS_NEW, VISION, PRIVACY, DISCLAIMER, GUIDE, CONTACT
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutGuideScreen(
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    searchQuery: String = "",
    datePreset: DateFilterPreset = DateFilterPreset.ALL,
    specificDateIso: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val content = remember(str.lang) { aboutContentFor(str.lang) }
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(AboutFilter.ALL) }
    val aq = searchQuery.trim().lowercase()

    val filteredWhatsNew = remember(content.whatsNewItems, aq) {
        if (aq.isEmpty()) content.whatsNewItems
        else content.whatsNewItems.filter { it.title.lowercase().contains(aq) || it.description.lowercase().contains(aq) }
    }
    val filteredPrivacy = remember(content.privacyItems, aq) {
        if (aq.isEmpty()) content.privacyItems
        else content.privacyItems.filter { it.title.lowercase().contains(aq) || it.description.lowercase().contains(aq) }
    }
    val filteredDisclaimer = remember(content.disclaimerItems, aq) {
        if (aq.isEmpty()) content.disclaimerItems
        else content.disclaimerItems.filter { it.title.lowercase().contains(aq) || it.description.lowercase().contains(aq) }
    }
    val filteredGuideSteps = remember(content.guideSteps, aq) {
        if (aq.isEmpty()) content.guideSteps
        else content.guideSteps.filter {
            it.title.lowercase().contains(aq) || it.summary.lowercase().contains(aq) || it.tip.lowercase().contains(aq)
        }
    }
    val visionMatches = aq.isEmpty() || listOf(
        content.brandTitle, content.brandSubtitle, content.sloganText, content.visionTitle, content.visionBody, content.missionTitle, content.missionBody
    ).any { it.lowercase().contains(aq) }
    val contactMatches = aq.isEmpty() || listOf(
        str.devInfoTitle, "bm.2026.soft@gmail.com", "967717806060", "BM_2026_SOFT", "BM-SOFT"
    ).any { it.lowercase().contains(aq) }

    val showWhatsNew = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.WHATS_NEW) && filteredWhatsNew.isNotEmpty()
    val showVision = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.VISION) && visionMatches
    val showPrivacy = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.PRIVACY) && filteredPrivacy.isNotEmpty()
    val showDisclaimer = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.DISCLAIMER) && filteredDisclaimer.isNotEmpty()
    val showGuide = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.GUIDE) && filteredGuideSteps.isNotEmpty()
    val showContact = (selectedFilter == AboutFilter.ALL || selectedFilter == AboutFilter.CONTACT) && contactMatches
    val hasAnyAboutMatch = showWhatsNew || showVision || showPrivacy || showDisclaimer || showGuide || showContact

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg)
            .testTag("about_guide_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "about_search_bar") {
            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                CompactDateSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    datePreset = datePreset,
                    specificDateIso = specificDateIso,
                    onPresetChange = onDatePresetChange,
                    onClearAll = onClearSearchAndDate,
                    placeholder = str.searchScreenHint,
                    testTagPrefix = "about",
                    onDismissSearch = onDismissSearch
                )
            }
        }
        item {
            val filters = listOf(
                AboutFilter.ALL to content.filterAll,
                AboutFilter.WHATS_NEW to content.filterWhatsNew,
                AboutFilter.VISION to content.filterVision,
                AboutFilter.PRIVACY to content.filterPrivacy,
                AboutFilter.DISCLAIMER to content.filterDisclaimer,
                AboutFilter.GUIDE to content.filterGuide,
                AboutFilter.CONTACT to content.filterContact
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (filter, label) ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = hc.gold,
                            selectedLabelColor = hc.onGold,
                            containerColor = hc.card,
                            labelColor = hc.textSecondary
                        ),
                        modifier = Modifier
                            .heightIn(min = 46.dp)
                            .testTag("about_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (!hasAnyAboutMatch) {
            item(key = "about_empty_search") {
                SectionCard {
                    EmptyStateBox(
                        icon = Icons.Rounded.Search,
                        message = str.noSearchResults
                    )
                }
            }
        }

        if (showVision) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (hc.isDark) 0.dp else 3.dp),
                    border = BorderStroke(1.dp, hc.gold.copy(alpha = 0.45f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daftar_vision_banner),
                            contentDescription = content.brandTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xDE0B131E),
                                            Color(0xD9142030),
                                            Color(0xEE0B131E)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                HesabLogoMark(size = 68.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = content.brandTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFF8FAFC)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = content.brandSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF142030).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, hc.gold.copy(alpha = 0.65f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = hc.gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = content.sloganLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = hc.gold
                                        )
                                    }
                                    Text(
                                        text = content.sloganText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFF8FAFC)
                                    )
                                    Text(
                                        text = content.sloganSubtext,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = content.visionCardTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = hc.surfaceElevated,
                            border = BorderStroke(1.dp, hc.goldBadgeBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = content.visionTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.gold
                                )
                                Text(
                                    text = content.visionBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = hc.textPrimary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = hc.surfaceElevated,
                            border = BorderStroke(1.dp, hc.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = content.missionTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = hc.gold
                                )
                                Text(
                                    text = content.missionBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = hc.textPrimary
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            content.pillars.forEachIndexed { idx, pillar ->
                                val (bg, border, fg) = when (idx % 3) {
                                    0 -> Triple(hc.goldBadgeBg, hc.goldBadgeBorder, hc.gold)
                                    1 -> Triple(hc.greenBadgeBg, hc.greenBadgeBorder, hc.green)
                                    else -> Triple(hc.neutralBadgeBg, hc.neutralBadgeBorder, hc.textPrimary)
                                }
                                StatusBadgePill(
                                    text = pillar,
                                    containerColor = bg,
                                    contentColor = fg,
                                    borderColor = border
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showWhatsNew) {
            item {
                SectionCard(
                    title = content.whatsNewTitle,
                    borderColor = hc.goldBadgeBorder,
                    trailing = {
                        StatusBadgePill(
                            text = content.whatsNewBadge,
                            containerColor = hc.goldBadgeBg,
                            contentColor = hc.gold,
                            borderColor = hc.goldBadgeBorder
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = content.whatsNewIntro,
                            style = MaterialTheme.typography.bodyMedium,
                            color = hc.textSecondary
                        )
                        filteredWhatsNew.forEachIndexed { idx, item ->
                            AboutPolicyRow(
                                icon = Icons.Rounded.NewReleases,
                                iconBg = hc.goldBadgeBg,
                                iconTint = hc.gold,
                                item = item
                            )
                            if (idx < filteredWhatsNew.lastIndex) {
                                HorizontalDivider(color = hc.cardBorder)
                            }
                        }
                    }
                }
            }
        }

        if (showPrivacy) {
            item {
                val privacyIcons = listOf(
                    Icons.Rounded.Lock,
                    Icons.Rounded.VisibilityOff,
                    Icons.Rounded.EnhancedEncryption,
                    Icons.Rounded.Fingerprint,
                    Icons.Rounded.VerifiedUser
                )
                SectionCard(
                    title = content.privacyTitle,
                    borderColor = hc.greenBadgeBorder,
                    trailing = {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = hc.green
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NoticeBanner(
                            text = content.privacyIntro,
                            tone = NoticeTone.OK
                        )
                        filteredPrivacy.forEachIndexed { index, item ->
                            AboutPolicyRow(
                                icon = privacyIcons.getOrElse(index) { Icons.Rounded.VerifiedUser },
                                iconBg = hc.greenBadgeBg,
                                iconTint = hc.green,
                                item = item
                            )
                            if (index < filteredPrivacy.lastIndex) {
                                HorizontalDivider(color = hc.cardBorder)
                            }
                        }
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("about_quick_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(content.quickSettingsBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showDisclaimer) {
            item {
                SectionCard(
                    title = content.disclaimerTitle,
                    borderColor = hc.goldBadgeBorder,
                    trailing = {
                        StatusBadgePill(
                            text = content.disclaimerBadge,
                            containerColor = hc.goldBadgeBg,
                            contentColor = hc.gold,
                            borderColor = hc.goldBadgeBorder
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NoticeBanner(
                            text = content.acceptAcknowledgeLabel,
                            tone = NoticeTone.WARN
                        )
                        filteredDisclaimer.forEachIndexed { index, item ->
                            AboutPolicyRow(
                                icon = if (index == 0) Icons.Rounded.Gavel else Icons.Rounded.Policy,
                                iconBg = hc.goldBadgeBg,
                                iconTint = hc.gold,
                                item = item
                            )
                            if (index < filteredDisclaimer.lastIndex) {
                                HorizontalDivider(color = hc.cardBorder)
                            }
                        }
                    }
                }
            }
        }

        if (showGuide) {
            item {
                SectionCard(
                    title = content.guideTitle,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = hc.gold
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = content.guideIntro,
                            style = MaterialTheme.typography.bodyMedium,
                            color = hc.textSecondary
                        )
                        filteredGuideSteps.forEach { step ->
                            GuideStepCard(step = step)
                        }
                    }
                }
            }
        }

        if (showContact) {
            item {
                SectionCard(title = str.devInfoTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:bm.2026.soft@gmail.com"))
                                    )
                                }.onFailure {
                                    onNotify("bm.2026.soft@gmail.com", false)
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Email: bm.2026.soft@gmail.com", color = hc.gold)
                        }
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/967717806060"))
                                    )
                                }.onFailure {
                                    onNotify("+967717806060", false)
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("WhatsApp: +967717806060", color = hc.green)
                        }
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/BM_2026_SOFT"))
                                    )
                                }.onFailure {
                                    onNotify("@BM_2026_SOFT", false)
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Telegram: @BM_2026_SOFT", color = hc.gold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        BmSoftBrandText(
                            prefix = "${str.devRights.replace("BM-SOFT®", "").trim()} ",
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutPolicyRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    item: AboutSectionItem
) {
    val hc = HesabTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = iconBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = hc.textPrimary
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = hc.textSecondary
            )
        }
    }
}

@Composable
private fun GuideStepCard(step: GuideStepItem) {
    val hc = HesabTheme.colors
    var expanded by remember(step.stepNumber) { mutableStateOf(step.stepNumber == 1) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .testTag("guide_step_${step.stepNumber}"),
        shape = RoundedCornerShape(14.dp),
        color = hc.surfaceElevated,
        border = BorderStroke(1.dp, hc.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = hc.bg,
                    border = BorderStroke(1.dp, hc.goldBadgeBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = step.stepNumber.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = hc.gold
                        )
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = hc.gold
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = step.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = hc.textSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = hc.goldBadgeBg,
                        border = BorderStroke(1.dp, hc.goldBadgeBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = hc.gold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = step.tip,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = hc.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
