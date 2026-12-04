package com.vedic.app.data.learning

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class Sm2AndGrammarTest {

    @Test
    fun sm2SchedulerProgressesIntervalsAndResetsOnAgain() {
        val dayMs = 24L * 60L * 60L * 1000L
        val t0 = 1_000_000L

        val first = Sm2Scheduler.scheduleNext(Sm2State(), ReviewQuality.GOOD, t0)
        assertThat(first.repetitions).isEqualTo(1)
        assertThat(first.intervalDays).isEqualTo(1)
        assertThat(first.dueEpochMs).isEqualTo(t0 + dayMs)

        val second = Sm2Scheduler.scheduleNext(first, ReviewQuality.GOOD, first.dueEpochMs)
        assertThat(second.repetitions).isEqualTo(2)
        assertThat(second.intervalDays).isEqualTo(6)

        val third = Sm2Scheduler.scheduleNext(second, ReviewQuality.EASY, second.dueEpochMs)
        assertThat(third.repetitions).isEqualTo(3)
        assertThat(third.intervalDays).isGreaterThan(10)

        // Again resets repetitions to 0 and interval back to 1 day while keeping ease >= 1.3
        var state = third
        repeat(6) {
            state = Sm2Scheduler.scheduleNext(state, ReviewQuality.AGAIN, t0)
        }
        assertThat(state.repetitions).isEqualTo(0)
        assertThat(state.intervalDays).isEqualTo(1)
        assertThat(state.easeFactor).isAtLeast(1.3)
    }

    @Test
    fun grammarAnalyzerSeparatesCuratedLexiconFromHeuristicBreakdowns() {
        val exactSandhi = SanskritGrammarAnalyzer.analyze("कर्मण्येवाधिकारस्ते")
        assertThat(exactSandhi.provenance).isEqualTo(GrammarProvenance.CURATED_LEXICON)
        assertThat(exactSandhi.rootOrStem).contains("karmaṇi + eva")

        val curated = SanskritGrammarAnalyzer.analyze("फलेषु")
        assertThat(curated.provenance).isEqualTo(GrammarProvenance.CURATED_LEXICON)
        assertThat(curated.odiaScript).isEqualTo("ଫଲେଷୁ")
        assertThat(curated.meaningOr).isNotNull()

        val heuristic = SanskritGrammarAnalyzer.analyze("अर्जुन-उवाच")
        assertThat(heuristic.provenance).isEqualTo(GrammarProvenance.HEURISTIC_MORPHOLOGY)
        assertThat(heuristic.morphologicalNotes).contains("Compound")
    }
}
