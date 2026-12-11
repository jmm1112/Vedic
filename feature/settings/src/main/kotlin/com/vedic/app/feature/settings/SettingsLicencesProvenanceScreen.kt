package com.vedic.app.feature.settings

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsNavigationRow
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

private const val VEDIC_LICENCE_AUDIT_URL = "https://github.com/jmm1112/Vedic/blob/master/LICENCE.md"

@Immutable
internal data class DataAttributionCredit(
    val id: String,
    val title: String,
    val contributor: String,
    val licenseBadge: String,
    val description: String,
    val url: String,
    val category: CreditCategory,
)

internal enum class CreditCategory(
    val sectionTitle: String,
    val icon: ImageVector,
) {
    SCRIPTURE_CORPORA("Scripture Archives & Translations", Icons.Outlined.AutoStories),
    SCHOLARSHIP_TYPOGRAPHY("Linguistics, Standards & Typography", Icons.Outlined.Translate),
    ARTWORK_HERITAGE("Sacred Art & Cultural Heritage", Icons.Outlined.Palette),
    ARCHITECTURE_UI("Core Open-Source Engines", Icons.Outlined.Code),
}

internal val VEDIC_DATA_CREDITS: List<DataAttributionCredit> = listOf(
    // 1. Scripture Archives & Translations
    DataAttributionCredit(
        id = "sa-wikisource",
        title = "Sanskrit Wikisource (संस्कृतविकिस्रोतः)",
        contributor = "Wikimedia & Sanskrit Wikisource Contributors",
        licenseBadge = "CC BY-SA 4.0",
        description = "Primary Devanagari texts for 33 bundled classical scriptures: Rigveda, Yajurveda (Taittiriya), Atharvaveda, Principal & Mukhya Upanishads, Bhagavata / Vishnu / Markandeya Puranas, Devi Mahatmyam, Patanjali Yoga Sutras, Sankhya Karika, Nyaya Sutras, Manu / Parashara / Yajnavalkya Smritis, Brihat Parashara Hora Shastra, Brihat Jataka, Vedanga Jyotisha, Charaka & Sushruta Samhita, Chanakya Niti, Gita Govinda, Ashtavakra & Avadhuta Gita, Vivekachudamani, Yoga Vasishtha, Sri Rudrashtadhyayi, Vedic Suktas, and Stotras.",
        url = "https://sa.wikisource.org",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "or-wikisource",
        title = "Odia Wikisource (ଓଡ଼ିଆ ଉଇକିପାଠାଗାର)",
        contributor = "Atibadi Jagannatha Dasa (16th c.) · Odia Wikisource Volunteers",
        licenseBadge = "CC BY-SA 4.0",
        description = "Complete 12-Skandha Odia Bhagabata (ଓଡ଼ିଆ ଭାଗବତ, 52,899 verses) digital transcription preserving classical Odia poetic metre.",
        url = "https://or.wikisource.org",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "dharmic-data",
        title = "DharmicData Open Scripture Archive",
        contributor = "Bhavy Khatri & Open Contributors (bhavykhatri/DharmicData)",
        licenseBadge = "ODbL-1.0 · MIT · PD",
        description = "Valmiki Ramayana (7 Kandas, 23,592 shlokas), Mahabharata BORI Critical Edition (Bhishma Parva & Vana Parva Ramopakhyana), Goswami Tulsidas Ramcharitmanas (7 Kandas), Ralph T. H. Griffith Samaveda Samhita (1895 Public Domain), and Bhagavad Gita Devanagari cross-verification.",
        url = "https://github.com/bhavykhatri/DharmicData",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "gita-corpus",
        title = "Bhagavad Gita Open Corpus (gita/gita)",
        contributor = "Gita Initiative · Classical Acharyas · Shri Purohit Swami · Swami Sivananda",
        licenseBadge = "Unlicense · PD",
        description = "18-chapter, 701-verse Bhagavad Gita dataset, 13 classical public-domain Sanskrit commentaries (Adi Shankaracharya, Ramanujacharya, Madhvacharya, Sridhara Swami, Madhusudana Saraswati, Abhinavagupta, Vallabhacharya, et al.), and verified public-domain English translations.",
        url = "https://github.com/gita/gita",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "gita-hindi-mit",
        title = "Bhagavad Gita Hindi Open Dataset",
        contributor = "Deepak Rakshit (deepakrakshit/bhagavad-gita-dataset)",
        licenseBadge = "MIT",
        description = "Complete 18-chapter Devanagari Hindi Bhagavad Gita verse translations aligned across all 701 Vedic Gita passages (including Ch. 13.1/13.2 critical mapping).",
        url = "https://github.com/deepakrakshit/bhagavad-gita-dataset",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "chanakya-niti-mit",
        title = "Chanakya Niti Bilingual Dataset",
        contributor = "cyberdragon55k/ChanakyaNiti Contributors",
        licenseBadge = "MIT",
        description = "English and Hindi verse meanings aligned with the 17-chapter, 343-shloka Chanakya Niti & Vriddha Chanakyam Sanskrit edition.",
        url = "https://github.com/cyberdragon55k/ChanakyaNiti",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),
    DataAttributionCredit(
        id = "hanuman-chalisa-apache",
        title = "Shri Hanuman Chalisa Bilingual Edition",
        contributor = "Goswami Tulsidas (16th c. PD) · sanatan-learnings/hanuman-gpt",
        licenseBadge = "Apache-2.0 · PD",
        description = "Complete 43-verse Shri Hanuman Chalisa (2 opening Dohas, 40 Chaupais, 1 closing Doha) with word-by-word meanings, transliteration, English & Hindi translations, and devotional study guides.",
        url = "https://github.com/sanatan-learnings/hanuman-gpt",
        category = CreditCategory.SCRIPTURE_CORPORA,
    ),

    // 2. Linguistics, Standards & Typography
    DataAttributionCredit(
        id = "bori-gretil",
        title = "BORI Critical Edition & GRETIL Standards",
        contributor = "Bhandarkar Oriental Research Institute · Göttingen Register (GRETIL)",
        licenseBadge = "Scholarly Ref",
        description = "Canonical verse-numbering conventions, classical diacritical fidelity (Vedic svaras & dandas), and Indological provenance standards guiding Vedic's scripture schema.",
        url = "https://gretil.sub.uni-goettingen.de",
        category = CreditCategory.SCHOLARSHIP_TYPOGRAPHY,
    ),
    DataAttributionCredit(
        id = "indic-transliteration",
        title = "Indic Transliteration & Sanskrit Lexicography",
        contributor = "Indic Transliteration Project · Cologne Digital Sanskrit Lexicon (Monier-Williams / Apte)",
        licenseBadge = "MIT · CC BY-SA 4.0",
        description = "Multi-script transliteration rules across 11 Indic & Roman scripts (Devanagari, IAST, ISO-15919, Odia, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil) and classical lexical traditions informing offline word meanings.",
        url = "https://github.com/indic-transliteration/sanscript.js",
        category = CreditCategory.SCHOLARSHIP_TYPOGRAPHY,
    ),
    DataAttributionCredit(
        id = "noto-indic-fonts",
        title = "Google Fonts — Noto Indic Typefaces",
        contributor = "Google Noto Project",
        licenseBadge = "SIL OFL 1.1",
        description = "Bundled offline Noto Sans Devanagari, Noto Serif Devanagari, Noto Sans Oriya, and Noto Serif Oriya variable fonts for crisp classical script typography.",
        url = "https://fonts.google.com/noto",
        category = CreditCategory.SCHOLARSHIP_TYPOGRAPHY,
    ),

    // 3. Sacred Art & Cultural Heritage
    DataAttributionCredit(
        id = "met-smithsonian",
        title = "The Metropolitan Museum of Art & Smithsonian Open Access",
        contributor = "The Met Open Access Program · Smithsonian Institution",
        licenseBadge = "CC0 1.0",
        description = "Museum-verified Indian miniature folios, Pahari & Malwa traditions, and classical sacred iconography curated with explicit historical attribution.",
        url = "https://www.metmuseum.org/about-the-met/policies-and-documents/open-access",
        category = CreditCategory.ARTWORK_HERITAGE,
    ),
    DataAttributionCredit(
        id = "wikimedia-commons",
        title = "Wikimedia Commons Heritage Archives",
        contributor = "Wikimedia Commons Contributors",
        licenseBadge = "CC BY-SA 4.0 · PD",
        description = "Konark Sun Temple stone architecture (Puri, Odisha) and public-domain classical Indian art archives.",
        url = "https://commons.wikimedia.org",
        category = CreditCategory.ARTWORK_HERITAGE,
    ),

    // 4. Core Open-Source Engines
    DataAttributionCredit(
        id = "core-oss-engines",
        title = "Jetpack Compose, AndroidLiquidGlass & Haze",
        contributor = "Google AndroidX · Kyant0 (Backdrop) · Chris Banes (Haze)",
        licenseBadge = "Apache-2.0",
        description = "Powers Vedic Silk (Material 3 Expressive), Aether Prism (Liquid Glass refraction), Himalayan Mist (Frosted Glass blur), Room, Tink AEAD, Media3, Coil, and LiteRT-LM. Tap Open-Source Software Licences at the top for every library notice.",
        url = "https://github.com/Kyant0/AndroidLiquidGlass",
        category = CreditCategory.ARCHITECTURE_UI,
    ),
    DataAttributionCredit(
        id = "eddy-browser",
        title = "Eddy Browser (Integrated Research Browser)",
        contributor = "Arcbase Project (arcbaseproject/Eddy)",
        licenseBadge = "Apache-2.0",
        description = "Native Android System WebView browser engine integrated into Vedic as the Research Browser — providing floating Material 3 Expressive chrome, multi-tab management, ad & tracker filtering, HTTPS-only mode, site permissions, encrypted password vault, downloads, PDF/reader mode, and Mozilla Readability. Modified solely for Vedic host integration, centralized Appearance theming, and Vedic Settings hosting under Apache License 2.0.",
        url = "https://github.com/arcbaseproject/Eddy",
        category = CreditCategory.ARCHITECTURE_UI,
    ),
)

/**
 * Professional Licence, Open-Source Software & Data Source Attribution screen.
 * Places Open-Source Software Licences prominently at the top, followed by the app's
 * legal/provenance notice, categorized external data-source credits with clickable links,
 * and an expandable index of all installed bundled scripture editions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsLicencesProvenanceRouteScreen(
    onBack: () -> Unit,
    onOpenOssLicenses: () -> Unit,
    modifier: Modifier = Modifier,
    infoViewModel: SettingsInfoViewModel = hiltViewModel(),
) {
    val infoState by infoViewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val uriHandler = LocalUriHandler.current
    var editionsExpanded by rememberSaveable { mutableStateOf(false) }

    val openUrl: (String) -> Unit = { url ->
        if (url.isNotBlank()) {
            runCatching { uriHandler.openUri(url) }
        }
    }

    val groupedCredits = remember {
        CreditCategory.entries.mapNotNull { category ->
            val items = VEDIC_DATA_CREDITS.filter { it.category == category }
            if (items.isEmpty()) null else category to items
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Licences & Credits",
                subtitle = "Open-source software, app notice & data sources",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("licences_provenance_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Open-Source Software Licences — prominently at the TOP
            item(key = "oss_licenses_top") {
                VedicSettingsGroup(
                    modifier = Modifier.testTag("licence_oss_top_card"),
                ) {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Gavel,
                        title = "Open-Source Software Licences",
                        subtitle = "Inspect all third-party libraries, Jetpack Compose, Backdrop, Haze, Tink, Room & font notices",
                        onClick = onOpenOssLicenses,
                    )
                }
            }

            // 2. Application Licence & Provenance Policy Card
            item(key = "app_licence_notice") {
                AppLicenceNoticeCard(
                    installedScriptureCount = infoState.bundledScriptures.size,
                    onViewRepository = { openUrl(VEDIC_LICENCE_AUDIT_URL) },
                )
            }

            // 3. Categorized Data Sources & Attribution Credits
            groupedCredits.forEach { (category, credits) ->
                item(key = "credit_header_${category.name}") {
                    VedicSettingsSectionHeader(category.sectionTitle)
                }
                item(key = "credit_group_${category.name}") {
                    VedicSettingsGroup {
                        credits.forEachIndexed { index, credit ->
                            DataCreditRow(
                                credit = credit,
                                leadingIcon = when (credit.id) {
                                    "noto-indic-fonts" -> Icons.Outlined.FontDownload
                                    "met-smithsonian", "wikimedia-commons" -> Icons.Outlined.Brush
                                    else -> category.icon
                                },
                                onClick = { openUrl(credit.url) },
                            )
                            if (index < credits.lastIndex) {
                                VedicSettingsDivider()
                            }
                        }
                    }
                }
            }

            // 4. Expandable Per-Scripture Installed Corpus Registry
            if (infoState.bundledScriptures.isNotEmpty()) {
                item(key = "installed_corpus_header") {
                    VedicSettingsSectionHeader("Installed Corpus Registry")
                }

                item(key = "installed_corpus_toggle") {
                    InstalledEditionsAccordionCard(
                        count = infoState.bundledScriptures.size,
                        expanded = editionsExpanded,
                        onToggle = { editionsExpanded = !editionsExpanded },
                    )
                }

                if (editionsExpanded) {
                    items(infoState.bundledScriptures, key = { "installed_${it.id}" }) { sc ->
                        VedicSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = sc.romanTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    sc.licenseName?.takeIf { it.isNotBlank() }?.let { lic ->
                                        Spacer(Modifier.width(8.dp))
                                        LicencePill(label = lic)
                                    }
                                }
                                Text(
                                    text = "Edition: ${sc.editionTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Source: ${sc.sourceName ?: "Verified canonical archive"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "prov_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppLicenceNoticeCard(
    installedScriptureCount: Int,
    onViewRepository: () -> Unit,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("licence_app_notice_card"),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vedic Software & Content Governance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryInk,
                    )
                    Text(
                        text = "© 2026 Jagamohan Mahapatra · All source & corpus licences audited",
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryInk,
                    )
                }
            }

            Text(
                text = "Vedic separates application source code, third-party open-source libraries, fonts, museum artwork, and classical scripture editions under independent licences. Every bundled text ($installedScriptureCount installed editions) uses verified Public Domain, CC0, Unlicense, MIT, Apache-2.0, ODbL-1.0, or CC BY-SA 4.0 scholarship.",
                style = MaterialTheme.typography.bodySmall,
                color = primaryInk,
            )

            Text(
                text = "Strict Provenance Policy: Modern copyrighted institutional translations and restricted government scrapes (such as vedicheritage.gov.in without written permission) are intentionally excluded. AI-generated study aids are always clearly labeled and never mixed with canonical verse text.",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryInk,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LicencePill(label = "Clean-Room Kotlin")
                LicencePill(label = "Verified Provenance")
                LicencePill(label = "Zero Copyrighted Scrapes")
            }

            FilledTonalButton(
                onClick = onViewRepository,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text("View Full Licence & Data Audit on GitHub")
            }
        }
    }
}

@Composable
private fun DataCreditRow(
    credit: DataAttributionCredit,
    leadingIcon: ImageVector,
    onClick: () -> Unit,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("licence_credit_${credit.id}"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = credit.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryInk,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                LicencePill(label = credit.licenseBadge)
            }
            Text(
                text = credit.contributor,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = credit.description,
                style = MaterialTheme.typography.bodySmall,
                color = secondaryInk,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = credit.url.removePrefix("https://"),
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "Open source link",
                    tint = secondaryInk,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@Composable
private fun InstalledEditionsAccordionCard(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "installedEditionsChevron",
    )

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("licence_installed_editions_toggle"),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Bundled Scripture Editions ($count)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryInk,
                )
                Text(
                    text = if (expanded) "Tap to hide individual scripture provenance" else "Tap to inspect edition, source & licence per scripture",
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryInk,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse editions" else "Expand editions",
                tint = secondaryInk,
                modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
            )
        }
    }
}

@Composable
private fun LicencePill(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
