package com.vedic.app.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vedic.app.R
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.core.ui.ScriptureArtworkThumbnail
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicFloatingGlassBottomBar
import com.vedic.app.core.ui.VedicNavItem
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.feature.settings.SettingsAboutRouteScreen
import com.vedic.app.feature.settings.SettingsAppMetadata
import com.vedic.app.feature.settings.SettingsDashboardScreen
import com.vedic.app.feature.settings.SettingsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Generates crisp, authentic Light-theme Jetpack Compose showcase screenshots for README.md
 * using Vedic's actual M3 Expressive design system, bundled classical sacred artworks,
 * Noto Indic typography, and Modern floating pill navigation chrome.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class ReadmeShowcaseCaptureTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.v2.createComposeRule()

    private val lightModernConfig = UserThemeConfig(
        designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
        navigationBarStyle = NavigationBarStyle.MODERN,
        themePreset = ThemePreset.SAFFRON,
        appearanceMode = AppearanceMode.LIGHT,
    )

    private val navItems = listOf(
        VedicNavItem("home", "Home", Icons.Outlined.Home),
        VedicNavItem("library", "Library", Icons.AutoMirrored.Outlined.LibraryBooks),
        VedicNavItem("study", "Study", Icons.Outlined.School),
        VedicNavItem("notes", "Notes", Icons.Outlined.Book),
        VedicNavItem("ai", "AI", Icons.Outlined.AutoAwesome),
    )

    @Test
    fun capture01HomeLight() {
        capturePhone("../docs/assets/screenshots/01_home_light.png", selectedTab = "home") {
            HomeShowcaseContent()
        }
    }

    @Test
    fun capture02LibraryLight() {
        capturePhone("../docs/assets/screenshots/02_library_light.png", selectedTab = "library") {
            LibraryShowcaseContent()
        }
    }

    @Test
    fun capture03ReaderLight() {
        capturePhone("../docs/assets/screenshots/03_reader_light.png", selectedTab = null) {
            ReaderShowcaseContent()
        }
    }

    @Test
    fun capture04StudyLight() {
        capturePhone("../docs/assets/screenshots/04_study_light.png", selectedTab = "study") {
            StudyShowcaseContent()
        }
    }

    @Test
    fun capture05NotesLight() {
        capturePhone("../docs/assets/screenshots/05_notes_light.png", selectedTab = "notes") {
            NotesShowcaseContent()
        }
    }

    @Test
    fun capture06AiLight() {
        capturePhone("../docs/assets/screenshots/06_ai_light.png", selectedTab = "ai") {
            AiShowcaseContent()
        }
    }

    @Test
    fun capture07SettingsLight() {
        capturePhone("../docs/assets/screenshots/07_settings_light.png", selectedTab = null) {
            SettingsDashboardScreen(
                uiState = SettingsUiState(
                    themeConfig = lightModernConfig.copy(designStyle = DesignStyle.LIQUID_GLASS),
                ),
                appMetadata = SettingsAppMetadata(versionName = "0.2.0-alpha", versionCode = 2L),
                onBack = {},
                onOpenCategory = {},
            )
        }
    }

    @Test
    fun capture08AboutLight() {
        capturePhone("../docs/assets/screenshots/08_about_light.png", selectedTab = null) {
            SettingsAboutRouteScreen(
                appMetadata = SettingsAppMetadata(versionName = "0.2.0-alpha", versionCode = 2L),
                onBack = {},
                onOpenChangelog = {},
                onOpenLicences = {},
            )
        }
    }

    private fun capturePhone(
        filePath: String,
        selectedTab: String?,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            VedicTheme(themeConfig = lightModernConfig) {
                val bgBrush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
                    ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .background(bgBrush)
                        .testTag("capture_root"),
                ) {
                    content()
                    if (selectedTab != null) {
                        VedicFloatingGlassBottomBar(
                            items = navItems,
                            selectedId = selectedTab,
                            onSelect = {},
                            navBarStyle = NavigationBarStyle.MODERN,
                            selectedLabelBesideIcon = true,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp),
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("capture_root").captureRoboImage(filePath)
    }
}

@Composable
private fun HomeShowcaseContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VedicDynamicAppLogo(size = 40.dp, shape = RoundedCornerShape(12.dp))
                Column {
                    Text(
                        text = "Vedic",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Sanatan Dharma Library",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            VedicTopBarActions(onOpenSearch = {}, onOpenSettings = {})
        }

        // Metrics Strip
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MetricCell("41", "Scriptures")
                MetricCell("143.9k", "Passages")
                MetricCell("14d", "Streak")
                MetricCell("100%", "Offline")
            }
        }

        // Verse of the Day Card
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "VERSE OF THE DAY · GITA 2.47",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    ProvenanceBadge(ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY)
                }
                Text(
                    text = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 26.sp,
                )
                Text(
                    text = "karmaṇy evādhikāras te mā phaleṣu kadācana · mā karma-phala-hetur bhūr mā te saṅgo 'stv akarmaṇi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "You have a right to action alone, never to its fruits. Let not the fruits of action be your motive, nor let your attachment be to inaction.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Text(
            text = "Continue Reading",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeBookRow(
                id = "bhagavad-gita",
                category = "ITIHASA_EPICS",
                title = "Srimad Bhagavad Gita",
                subtitle = "Chapter 2 · Sankhya Yoga · Verse 47 of 701",
                progress = "42%",
            )
            HomeBookRow(
                id = "hanuman-chalisa",
                category = "DEVOTIONAL_REGIONAL",
                title = "Shri Hanuman Chalisa",
                subtitle = "Goswami Tulsidas · 43 Verses · EN & HI",
                progress = "100%",
            )
            HomeBookRow(
                id = "valmiki-ramayana",
                category = "ITIHASA_EPICS",
                title = "Valmiki Ramayana",
                subtitle = "Bala Kanda · Sarga 1 · 23,592 Shlokas",
                progress = "18%",
            )
        }
    }
}

@Composable
private fun MetricCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HomeBookRow(
    id: String,
    category: String,
    title: String,
    subtitle: String,
    progress: String,
) {
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScriptureArtworkThumbnail(
                scriptureId = id,
                category = category,
                romanTitle = title,
                fallbackGlyph = "ॐ",
                size = 54.dp,
                shape = RoundedCornerShape(14.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SmallPill(progress)
        }
    }
}

@Composable
private fun LibraryShowcaseContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Scripture Library",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "41 offline scriptures · 143,997 passages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp).size(20.dp),
                    )
                }
                VedicTopBarActions(onOpenSearch = {}, onOpenSettings = {})
            }
        }

        val items = listOf(
            Triple("bhagavad-gita", "ITIHASA_EPICS", "Srimad Bhagavad Gita" to "श्रीमद्भगवद्गीता · 18 Chapters · 701 Shlokas"),
            Triple("hanuman-chalisa", "DEVOTIONAL_REGIONAL", "Shri Hanuman Chalisa" to "श्री हनुमान चालीसा · 43 Verses · EN & HI"),
            Triple("valmiki-ramayana", "ITIHASA_EPICS", "Valmiki Ramayana" to "श्रीमद्वाल्मीकीयरामायणम् · 7 Kandas · 23,592 Shlokas"),
            Triple("rigveda", "SHRUTI_VEDAS", "Rigveda Samhita" to "ऋग्वेदः · 10 Mandalas · 5,357 Mantras"),
            Triple("odia-bhagabata", "DEVOTIONAL_REGIONAL", "Odia Bhagabata (Jagannatha Dasa)" to "ଓଡ଼ିଆ ଭାଗବତ · 12 Skandhas · 52,899 Verses"),
            Triple("patanjali-yoga-sutras", "PHILOSOPHY_YOGA", "Patanjali Yoga Sutras" to "पातञ्जलयोगसूत्राणि · 4 Padas · 195 Sutras"),
            Triple("chanakya-niti", "DHARMA_SMRITI", "Chanakya Niti" to "चाणक्यनीतिः · 17 Adhyayas · 343 Shlokas"),
        )
        items.forEach { (id, cat, pair) ->
            VedicSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ScriptureArtworkThumbnail(
                        scriptureId = id,
                        category = cat,
                        romanTitle = pair.first,
                        fallbackGlyph = "ॐ",
                        size = 56.dp,
                        shape = RoundedCornerShape(14.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = pair.first,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = pair.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderShowcaseContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Column {
                    Text("Srimad Bhagavad Gita", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Chapter 2 · Sankhya Yoga · Shloka 47", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(22.dp))
                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(22.dp))
                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(22.dp))
            }
        }

        // Contextual Sacred Artwork Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(RoundedCornerShape(22.dp)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.art_bhagavad_gita_1796662580103),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = "Sri Krishna & Arjuna at Kurukshetra",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Classical Indian Miniature Tradition · Bundled Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }

        // Original Sanskrit Card
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "ORIGINAL SANSKRIT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp,
                )
            }
        }

        // Transliteration Card
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "TRANSLITERATION (IAST)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "karmaṇy evādhikāras te mā phaleṣu kadācana\nmā karma-phala-hetur bhūr mā te saṅgo 'stv akarmaṇi",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Language & Script Support Card
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Language & Script Support",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    ProvenanceBadge(ExplanationClassification.SCHOLAR_REVIEWED)
                }
                Text(
                    text = "11 Indic Scripts · Swami Sivananda & Shri Purohit Swami (PD) · 13 Classical Commentators",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Universal Word Meaning Card
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "WORD MEANING",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                WordMeaningRow("karmaṇi", "in prescribed duty / action")
                WordMeaningRow("eva adhikāraḥ te", "only is your right / authority")
                WordMeaningRow("mā phaleṣu", "never in the fruits / outcomes")
                WordMeaningRow("kadācana", "at any time")
            }
        }
    }
}

@Composable
private fun WordMeaningRow(term: String, meaning: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = term,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text("—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(meaning, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StudyShowcaseContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Study", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Sanskrit Learning Academy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            VedicTopBarActions(onOpenSearch = {}, onOpenSettings = {})
        }

        VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Daily Sanskrit Practice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("6 Guided Lessons · 48 Varṇamālā · 12 Sandhi Rules · SM-2 Spaced Repetition", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SmallPill("82% XP")
            }
        }

        Text("Academy Curriculum", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        val cards = listOf(
            Triple(Icons.Outlined.AutoStories, "Guided Lessons", "6 structured Sanskrit modules"),
            Triple(Icons.Outlined.Abc, "Varṇamālā", "48 Devanāgarī sounds & script"),
            Triple(Icons.Outlined.Translate, "Sandhi & Tables", "12 rules, Vibhakti & Lakāra"),
            Triple(Icons.Outlined.Style, "Flashcards", "SM-2 spaced repetition deck"),
            Triple(Icons.Outlined.Spellcheck, "Word Lab", "50 curated vocabulary roots"),
            Triple(Icons.Outlined.Quiz, "Practice Quiz", "12 interactive mastery checks"),
            Triple(Icons.Outlined.AutoAwesome, "AI Sanskrit Guru", "Inline grammar & śloka tutor"),
            Triple(Icons.Outlined.CalendarMonth, "Study Plans", "Gita 18-day & daily tracks"),
        )
        cards.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { (icon, title, subtitle) ->
                    VedicSurfaceCard(
                        modifier = Modifier.weight(1f).height(126.dp),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(13.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesShowcaseContent() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Vedic Notes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Knowledge Hub · 13 PKM Sections", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(22.dp))
                    VedicTopBarActions(onOpenSearch = {}, onOpenSettings = {})
                }
            }

            Text(
                text = "PINNED",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KeepCard(
                    title = "Karma Yoga Insights",
                    body = "Anchored to BG 2.47 · Nishkama Karma is acting with full devotion while surrendering attachment to anxiety over outcomes.",
                    tag = "vedic:bg:2.47",
                    bg = Color(0xFFFFF3E0),
                    pinned = true,
                    modifier = Modifier.weight(1f),
                )
                KeepCard(
                    title = "Morning Recitation",
                    body = null,
                    checklist = listOf(
                        true to "Hanuman Chalisa (43)",
                        true to "Gita Ch. 2 Shlokas",
                        false to "Vishnu Sahasranama",
                    ),
                    tag = "#sadhana",
                    bg = Color(0xFFE8F5E9),
                    pinned = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = "OTHERS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KeepCard(
                    title = "Patanjali Citta-Vritti",
                    body = "YS 1.2: yogaś citta-vṛtti-nirodhaḥ. Compare with Gita 6.26 on steadying the wandering mind.",
                    tag = "[[Sankhya Yoga]]",
                    bg = Color(0xFFEDE7F6),
                    pinned = false,
                    modifier = Modifier.weight(1f),
                )
                KeepCard(
                    title = "Odia Bhagabata Notes",
                    body = "Skandha 11 · Jagannatha Dasa's lyrical Navakshari metre renders Advaita devotion accessible to all.",
                    tag = "#odia",
                    bg = Color(0xFFFCE4EC),
                    pinned = false,
                    modifier = Modifier.weight(1f),
                )
            }

            KeepCard(
                title = "Chanakya Niti — Ethics & Leadership",
                body = "Key aphorisms on discernment (Viveka), lifelong learning, and noble companionship across Adhyayas 1–17.",
                tag = "vedic:cn:3.8",
                bg = Color(0xFFE3F2FD),
                pinned = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        FloatingActionButton(
            onClick = {},
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 104.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
        }
    }
}

@Composable
private fun KeepCard(
    title: String,
    body: String?,
    tag: String,
    bg: Color,
    pinned: Boolean,
    modifier: Modifier = Modifier,
    checklist: List<Pair<Boolean, String>> = emptyList(),
) {
    Surface(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = bg,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (pinned) {
                    Icon(Icons.Outlined.PushPin, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (body != null) {
                Text(body, style = MaterialTheme.typography.bodySmall, color = Color(0xFF3E3026))
            }
            checklist.forEach { (done, text) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (done) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(text, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            SmallPill(tag)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiShowcaseContent() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    VedicDynamicAppLogo(size = 36.dp, shape = RoundedCornerShape(10.dp))
                    Column {
                        Text("Vedic AI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Scripture-Grounded RAG · Citation Verified", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                VedicTopBarActions(onOpenSearch = {}, onOpenSettings = {})
            }

            // User prompt bubble
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "How do Bhagavad Gita 2.47 and Patanjali Yoga Sutra 1.12 teach detachment (Vairāgya)?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            // Citation-verified AI Answer Card
            VedicSurfaceCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Verified Citations · Offline RAG", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        SmallPill("English · Strict")
                    }

                    Text(
                        text = "Both texts unite disciplined effort with non-attachment rather than passive withdrawal:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "• Karma Yoga (Gita 2.47): Perform right action with full sincerity while releasing craving for outcomes (phala-hetu).",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "• Abhyāsa & Vairāgya (Yoga Sutra 1.12): Patanjali pairs steady practice (abhyāsa) with dispassion (vairāgya) as twin wings for calming mental fluctuations.",
                        style = MaterialTheme.typography.bodySmall,
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text("Verified Corpus Passages", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallPill("BG 2.47 · Verified")
                        SmallPill("Yoga Sutra 1.12 · Verified")
                        SmallPill("BG 6.35 · Verified")
                    }
                }
            }
        }

        // Floating Multimodal Composer Bar
        VedicSurfaceCard(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 100.dp),
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallPill("Language: English")
                    SmallPill("Web Grounding")
                    SmallPill("RAG: On")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Ask about any verse, sanskrit root, or note…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(8.dp).size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
