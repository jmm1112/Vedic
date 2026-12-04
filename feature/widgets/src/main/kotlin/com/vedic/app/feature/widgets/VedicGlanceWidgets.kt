package com.vedic.app.feature.widgets

import android.content.ComponentName
import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class VedicDailyVerseWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = runCatching {
            EntryPointAccessors.fromApplication(context, VedicWidgetsEntryPoint::class.java).scriptureRepository()
        }.getOrNull()
        val daily = runCatching { repo?.observeDailyVerse()?.first() }.getOrNull()

        val title = daily?.let { "Bhagavad Gita ${it.canonicalRef}" } ?: "Vedic · Today's Verse"
        val sanskrit = daily?.originalText?.lineSequence()?.firstOrNull()
            ?: "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।"
        val meaning = daily?.primaryTranslation?.take(140)
            ?: "Thy right is to work only, but never to its fruits."
        val targetUrn = daily?.passageUrn ?: "vedic:bg:2.47"
        val targetScriptureId = daily?.scriptureId ?: "bhagavad-gita"

        provideContent {
            GlanceTheme {
                val clickAction = actionStartActivity(
                    componentName = ComponentName(context.packageName, "com.vedic.app.MainActivity"),
                    parameters = actionParametersOf(
                        ActionParameters.Key<String>(WidgetNavigationExtras.EXTRA_SCRIPTURE_ID) to targetScriptureId,
                        ActionParameters.Key<String>(WidgetNavigationExtras.EXTRA_PASSAGE_URN) to targetUrn,
                    ),
                )
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(20.dp)
                        .background(GlanceTheme.colors.surface)
                        .clickable(clickAction)
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = title.uppercase(),
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = sanskrit,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 2,
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = meaning,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        ),
                        maxLines = 3,
                    )
                }
            }
        }
    }
}

class DailyVerseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VedicDailyVerseWidget()
}

class VedicReadingStreakWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = runCatching {
            EntryPointAccessors.fromApplication(context, VedicWidgetsEntryPoint::class.java).scriptureRepository()
        }.getOrNull()
        val stats = runCatching { repo?.observeReadingStats()?.first() }.getOrNull()

        val streakDays = stats?.currentStreakDays ?: 0
        val completedVerses = stats?.totalVersesCompleted ?: 0

        provideContent {
            GlanceTheme {
                val clickAction = actionStartActivity(
                    componentName = ComponentName(context.packageName, "com.vedic.app.MainActivity"),
                )
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(20.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(clickAction)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "VEDIC STUDY STREAK",
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = "$streakDays d",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(GlanceModifier.padding(horizontal = 6.dp))
                        Text(
                            text = "· $completedVerses verses read",
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 13.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

class ReadingStreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VedicReadingStreakWidget()
}
