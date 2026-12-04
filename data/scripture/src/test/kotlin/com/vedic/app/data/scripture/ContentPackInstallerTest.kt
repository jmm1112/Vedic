package com.vedic.app.data.scripture

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.AnnotationTargetKind
import com.vedic.app.core.model.ScriptOption
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContentPackInstallerTest {

    private lateinit var context: Context
    private lateinit var corpusDb: VedicCorpusDatabase
    private lateinit var userDb: VedicUserDatabase
    private lateinit var installer: ContentPackInstaller
    private lateinit var repo: OfflineScriptureRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        corpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        installer = ContentPackInstaller(
            context = context,
            corpusDb = corpusDb,
            corpusDao = corpusDb.corpusDao(),
            userDao = userDb.userKnowledgeDao(),
            ioDispatcher = Dispatchers.Unconfined,
        )
        repo = OfflineScriptureRepository(
            corpusDao = corpusDb.corpusDao(),
            userDao = userDb.userKnowledgeDao(),
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @After
    fun tearDown() {
        corpusDb.close()
        userDb.close()
    }

    @Test
    fun rejectsTamperedSha256ZipSlipAndBlockedSources() = runBlocking {
        val validZip = buildTestVpack(
            filename = "valid.vpack",
            scriptureId = "odia-bhagabata",
            licenseId = "cc-by-sa-4.0",
            repoUrl = "https://or.wikisource.org/",
            verseText = "ବନ୍ଦଇ ଦେବ ଲମ୍ବୋଦର । ପାଶ ଅଙ୍କୁଶ ବେନିକର ॥୧",
        )
        val wrongHash = "0".repeat(64)
        val hashFailure = runCatching { installer.installVpackFile(validZip, expectedSha256 = wrongHash) }
        assertThat(hashFailure.exceptionOrNull()).isInstanceOf(SecurityException::class.java)

        val zipSlip = File(context.cacheDir, "slip.vpack")
        ZipOutputStream(FileOutputStream(zipSlip)).use { zos ->
            zos.putNextEntry(ZipEntry("../../evil.txt"))
            zos.write("bad".toByteArray())
            zos.closeEntry()
        }
        val slipFailure = runCatching { installer.installVpackFile(zipSlip, expectedSha256 = null) }
        assertThat(slipFailure.exceptionOrNull()).isInstanceOf(SecurityException::class.java)

        val vedicHeritageZip = buildTestVpack(
            filename = "vh.vpack",
            scriptureId = "rigveda-blocked",
            licenseId = "odbl-1.0",
            repoUrl = "https://vedicheritage.gov.in/samhita",
            verseText = "अग्निमीळे पुरोहितम्",
        )
        val vhFailure = runCatching { installer.installVpackFile(vedicHeritageZip, expectedSha256 = null) }
        assertThat(vhFailure.exceptionOrNull()).isInstanceOf(SecurityException::class.java)

        val heldOutZip = buildTestVpack(
            filename = "heldout.vpack",
            scriptureId = "modern-blocked",
            licenseId = "held-out-restricted",
            repoUrl = "https://github.com/example/modern",
            verseText = "test verse",
        )
        val heldFailure = runCatching { installer.installVpackFile(heldOutZip, expectedSha256 = null) }
        assertThat(heldFailure.exceptionOrNull()).isInstanceOf(SecurityException::class.java)
    }

    @Test
    fun installReconcilesExistingAnchorsAndPreservesNativeOdiaScript() = runBlocking {
        val v1 = buildTestVpack(
            filename = "odia_v1.vpack",
            scriptureId = "odia-bhagabata",
            licenseId = "cc-by-sa-4.0",
            repoUrl = "https://or.wikisource.org/",
            verseText = "ବନ୍ଦଇ ଦେବ ଲମ୍ବୋଦର । ପାଶ ଅଙ୍କୁଶ ବେନିକର ॥୧",
        )
        val sha1 = sha256File(v1)
        val res1 = installer.installVpackFile(v1, expectedSha256 = sha1)
        assertThat(res1.verseCount).isEqualTo(1)

        // Confirm non-Devanagari Odia scripture stays in native Orya script even under IAST global pref
        val passages = repo.observePassagesInSection(
            scriptureId = "odia-bhagabata",
            sectionId = "odia-bhagabata-core:ch:1",
            displayScript = ScriptOption.IAST,
        ).first()
        assertThat(passages).hasSize(1)
        assertThat(passages.single().displayScriptCode).isEqualTo("Orya")
        assertThat(passages.single().displayScriptIsTransliterated).isFalse()
        assertThat(passages.single().displayScriptText).contains("ଲମ୍ବୋଦର")

        // User anchors quote inside v1 verse
        userDb.userKnowledgeDao().insertAnchor(
            AnnotationAnchorEntity(
                id = "a1",
                targetKind = AnnotationTargetKind.TEXT_RANGE.name,
                scriptureId = "odia-bhagabata",
                editionId = "odia-bhagabata-core",
                sectionId = "odia-bhagabata-core:ch:1",
                passageUrn = "vedic:ob@orws:1.1",
                endPassageUrn = null,
                lineNumber = null,
                languageCode = "or",
                scriptCode = "Orya",
                translationId = null,
                translatorId = null,
                commentaryId = null,
                targetField = "original_text",
                startOffset = 6,
                endOffset = 10,
                exactQuote = "ଦେବ",
                prefixContext = "",
                suffixContext = "",
                contentVersion = "1.0.0",
                contentChecksum = passages.single().contentChecksum,
                anchorStatus = AnchorStatus.VALID.name,
                createdAtEpochMs = 1L,
            ),
        )

        // Upgrade pack shifts text offset by inserting invocation prefix
        val v2 = buildTestVpack(
            filename = "odia_v2.vpack",
            scriptureId = "odia-bhagabata",
            licenseId = "cc-by-sa-4.0",
            repoUrl = "https://or.wikisource.org/",
            verseText = "ଶ୍ରୀଗଣେଶାୟ ନମଃ । ବନ୍ଦଇ ଦେବ ଲମ୍ବୋଦର । ପାଶ ଅଙ୍କୁଶ ବେନିକର ॥୧",
        )
        val res2 = installer.installVpackFile(v2, expectedSha256 = null)
        assertThat(res2.reconciledAnchors).isEqualTo(1)

        val updatedAnchor = userDb.userKnowledgeDao().getAnchorsForEdition("odia-bhagabata-core").single()
        assertThat(updatedAnchor.anchorStatus).isEqualTo(AnchorStatus.RELOCATED.name)
        assertThat(updatedAnchor.startOffset).isGreaterThan(6)
    }

    private fun buildTestVpack(
        filename: String,
        scriptureId: String,
        licenseId: String,
        repoUrl: String,
        verseText: String,
    ): File {
        val file = File(context.cacheDir, filename)
        val metaJson = """
            {
              "scripture": {
                "id": "$scriptureId",
                "category": "DEVOTIONAL_REGIONAL",
                "originalTitle": "ଓଡ଼ିଆ ଭାଗବତ",
                "romanTitle": "Odia Bhagabata",
                "subtitle": "Test edition",
                "primaryLanguageCode": "or",
                "primaryScriptCode": "Orya",
                "hierarchyTemplate": "SKANDHA_ADHYAYA_SHLOKA",
                "totalVerses": 1,
                "availabilityStatus": "BUNDLED"
              },
              "edition": {
                "id": "$scriptureId-core",
                "scriptureId": "$scriptureId",
                "slug": "test",
                "title": "Test Edition",
                "recension": "Standard",
                "sourceId": "src-test",
                "licenseId": "$licenseId",
                "contentVersion": "1.0.0"
              },
              "sources": [
                {
                  "sourceId": "src-test",
                  "name": "Test Source",
                  "repositoryUrl": "$repoUrl",
                  "retrievedAt": "2026-12-04T00:00:00Z"
                }
              ],
              "licenses": [
                {
                  "license_id": "$licenseId",
                  "spdx_id": "CC-BY-SA-4.0",
                  "name": "Test License",
                  "url": "https://creativecommons.org/licenses/by-sa/4.0/",
                  "is_public_domain": false,
                  "allows_commercial": true,
                  "requires_attribution": true,
                  "requires_share_alike": true
                }
              ],
              "sections": [
                {
                  "id": "$scriptureId-core:ch:1",
                  "editionId": "$scriptureId-core",
                  "levelName": "Skandha",
                  "sectionNumber": 1,
                  "code": "1",
                  "titleOriginal": "ପ୍ରଥମ ସ୍କନ୍ଧ",
                  "titleEn": "Skandha 1",
                  "verseCount": 1,
                  "displayOrder": 1
                }
              ]
            }
        """.trimIndent()
        val checksum = sha256String(verseText)
        val passagesJson = """
            [
              {
                "passageUrn": "vedic:ob@orws:1.1",
                "scriptureId": "$scriptureId",
                "editionId": "$scriptureId-core",
                "sectionNumber": 1,
                "canonicalRef": "1.1",
                "verseOrder": 1,
                "primaryLanguage": "or",
                "primaryScript": "Orya",
                "originalText": "$verseText",
                "normalizedSearchText": "$verseText",
                "contentChecksum": "$checksum",
                "isVariantRecension": false
              }
            ]
        """.trimIndent()
        ZipOutputStream(FileOutputStream(file)).use { zos ->
            zos.putNextEntry(ZipEntry("meta.json"))
            zos.write(metaJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
            zos.putNextEntry(ZipEntry("passages.json"))
            zos.write(passagesJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return file
    }

    private fun sha256File(f: File): String =
        MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") { "%02x".format(it) }

    private fun sha256String(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
