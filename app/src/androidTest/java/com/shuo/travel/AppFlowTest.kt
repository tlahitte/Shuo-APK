package com.shuo.travel

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.shuo.travel.data.Appearance
import com.shuo.travel.domain.Phrase
import com.shuo.travel.domain.Language
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.io.File

class AppFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = compose.activity.application as ShuoApplication
    @Before fun reset() {
        runBlocking {
            app.database.clearAllTables()
            app.library.seedOnce(app.assets.open("starter-library.json").bufferedReader().use { it.readText() })
            app.preferences.appearance(Appearance.LIGHT)
            app.preferences.scale(1f)
            app.preferences.language(Language.FRENCH)
        }
        compose.waitUntil(15_000) { compose.onAllNodesWithText("Bonjour, la Chine !").fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("phrase-metro").fetchSemanticsNodes().isNotEmpty() }
    }
    private fun search(query: String) {
        compose.onNodeWithText("Chercher une phrase en français").performClick()
        compose.onNodeWithTag("search-input").performTextReplacement(query)
        compose.activityRule.scenario.onActivity { activity ->
            androidx.core.view.WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .hide(androidx.core.view.WindowInsetsCompat.Type.ime())
        }
        compose.waitUntil(5000) { compose.onAllNodes(SemanticsMatcher("phrase result") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("phrase-") == true
        }).fetchSemanticsNodes().isNotEmpty() }
        compose.waitForIdle()
    }
    private fun screenshot(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        val image = instrumentation.uiAutomation.takeScreenshot()
        val folder = File(app.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        val file = File(folder, "$name.png")
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // The connected test runner may uninstall the app after the suite.
        // Keep evidence in the emulator shell's temporary directory before teardown.
        for (command in listOf("mkdir -p /data/local/tmp/shuo-verification",
            "cp ${file.absolutePath} /data/local/tmp/shuo-verification/$name.png")) {
            val output = android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
                .use { it.readBytes().toString(Charsets.UTF_8) }
            assertTrue("Screenshot retention failed: $output", output.isBlank())
        }
    }

    @Test fun pictureNegationAndReturnPosition() {
        compose.onNodeWithTag("nav-pictures").performClick()
        compose.onNodeWithTag("section-travel").assertIsSelected()
        compose.onNodeWithText("Taxi").assertIsDisplayed()
        screenshot("pictures-travel")
        compose.onNodeWithTag("picture-grid").performScrollToNode(hasText("Téléphérique"))
        compose.onNodeWithTag("section-meals").performClick()
        compose.onNodeWithTag("picture-grid").performScrollToNode(hasText("Fromage"))
        val cheese = compose.onNodeWithText("Fromage")
        cheese.assertIsOff().performClick()
        cheese.assertIsOn()
        compose.onNodeWithTag("nav-pictures").assertIsSelected()
        screenshot("pictures-no-cheese")
        compose.onNodeWithText("Piment").performClick()
        cheese.assertIsOn().performClick()
        cheese.assertIsOff()
        compose.onNodeWithText("Piment").assertIsOn()
        compose.onNodeWithContentDescription("Masquer les noms").performClick()
        compose.onNodeWithText("Piment").assertDoesNotExist()
        compose.onNodeWithContentDescription("Piment").assertIsOn()
        screenshot("pictures-meals")
        compose.onNodeWithTag("nav-favorites").performClick()
        compose.onNodeWithTag("nav-pictures").performClick()
        compose.onNodeWithTag("section-meals").assertIsSelected()
        compose.onNodeWithContentDescription("Piment").assertIsOff()
        compose.onNodeWithTag("section-travel").performClick()
        compose.onNodeWithContentDescription("Téléphérique").assertIsDisplayed()
    }

    @Test fun picturesSearchAndDarkMode() {
        compose.onNodeWithTag("nav-pictures").performClick()
        compose.onNodeWithContentDescription("Chercher une image").performClick()
        compose.onNodeWithTag("picture-search").performTextInput("hopital")
        compose.onNodeWithText("Hôpital").performClick()
        compose.onNodeWithText("Hôpital").assertIsOn()
        compose.onNodeWithTag("picture-search").assertTextContains("hopital")
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.onNodeWithTag("section-help").performClick()
        compose.onNodeWithText("Hôpital").assertIsOn()
        runBlocking { app.preferences.appearance(Appearance.DARK) }
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Ambulance").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("section-help").assertIsSelected()
        compose.onNodeWithText("Hôpital").assertIsOn()
        screenshot("pictures-emergency-dark")
    }

    @Test fun searchPresentationFavoritesRotationAndHistory() {
        search("bu yao")
        compose.onNodeWithTag("search-list").performScrollToNode(hasTestTag("phrase-no-spice"))
        compose.onNodeWithTag("phrase-no-spice").assertIsDisplayed().performClick()
        compose.onNodeWithText("Sans piment, s'il vous plaît.").assertDoesNotExist()
        compose.onNodeWithText("请不要放辣椒。").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tourner la carte à 180 degrés").performClick()
        assertTrue(compose.activity.window.decorView.findViewById<android.view.View>(android.R.id.content).keepScreenOn ||
            compose.activity.window.decorView.keepScreenOn || run { var found = false
                fun walk(v: android.view.View) { if (v.keepScreenOn) found = true; if (v is android.view.ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i)) }
                walk(compose.activity.window.decorView); found })
        compose.onNodeWithContentDescription("Retirer des favoris").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Ajouter aux favoris").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Ajouter aux favoris").assertExists()
        compose.onNodeWithText("Afficher la traduction").performClick()
        compose.onNodeWithText("Sans piment, s'il vous plaît.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Masquer la traduction").performClick()
        compose.onNodeWithText("Sans piment, s'il vous plaît.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.onNodeWithText("Historique").performClick()
        compose.onNodeWithTag("phrase-no-spice").assertExists()
        runBlocking { assertNotNull(app.database.libraryDao().phrase("no-spice")!!.content.lastUsedAt) }
    }

    @Test fun addEditDeleteAndActivityRecreation() {
        compose.onNodeWithContentDescription("Ajouter une carte").performClick()
        compose.onNodeWithTag("french-input").performTextInput("Ma carte de test")
        compose.onNodeWithTag("chinese-input").performTextInput("谢谢你的帮助")
        compose.onNodeWithTag("pinyin-input").performTextInput("Xièxie nǐ de bāngzhù")
        compose.onNodeWithTag("save-phrase").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Bonjour, la Chine !").fetchSemanticsNodes().isNotEmpty() }
        search("Ma carte de test")
        val id = runBlocking { app.database.libraryDao().phrases().first { it.content.french == "Ma carte de test" }.content.id }
        compose.onNodeWithTag("phrase-$id").performClick()
        compose.onNodeWithText("Modifier").performClick()
        compose.onNodeWithTag("french-input").performTextReplacement("Carte modifiée")
        compose.onNodeWithTag("save-phrase").performClick()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("MONTRER LA CARTE").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Afficher la traduction").performClick()
        compose.waitUntil(5_000) { compose.onNodeWithText("Carte modifiée").isDisplayed() }
        compose.onNodeWithText("Carte modifiée").assertIsDisplayed()
        compose.onNodeWithText("Modifier").performClick()
        compose.onNodeWithText("Supprimer cette carte").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        runBlocking { assertNull(app.database.libraryDao().phrase(id)) }
    }

    @Test fun capturesScreensInBothThemes() {
        runBlocking { app.library.markUsed("price") }
        for ((appearance, suffix) in listOf(Appearance.LIGHT to "light", Appearance.DARK to "dark")) {
            runBlocking { app.preferences.appearance(appearance) }
            compose.waitForIdle()
            screenshot("home-$suffix")
            search("restaurant")
            screenshot("search-$suffix")
            compose.onNodeWithTag("search-list").performScrollToNode(hasTestTag("phrase-no-spice"))
            compose.onNodeWithTag("phrase-no-spice").performClick()
            screenshot("presentation-$suffix")
            compose.onNodeWithText("Modifier").performClick()
            screenshot("edit-$suffix")
            compose.onNodeWithContentDescription("Retour").performClick()
            compose.onNodeWithContentDescription("Retour").performClick()
            compose.onNodeWithTag("nav-favorites").performClick()
            screenshot("favorites-$suffix")
            compose.onNodeWithTag("nav-settings").performClick()
            screenshot("settings-$suffix")
            compose.onNodeWithTag("nav-home").performClick()
        }
    }

    @Test fun longChinesePhraseAndIncreasedTextSize() {
        val longText = "你好，我不会说中文。请问你可以帮我找到最近的地铁站吗？非常感谢你的帮助。"
        runBlocking {
            app.library.savePhrase(Phrase("long-test", longText, "Nǐ hǎo, wǒ bú huì shuō Zhōngwén. Qǐngwèn nǐ kěyǐ bāng wǒ zhǎodào zuìjìn de dìtiězhàn ma? Fēicháng gǎnxiè nǐ de bāngzhù.", "Longue phrase de test", categoryId = "communication"))
            app.preferences.scale(1.5f)
        }
        search("Longue phrase de test")
        compose.onNodeWithTag("phrase-long-test").performClick()
        compose.onNodeWithText(longText).assertIsDisplayed()
        screenshot("presentation-long-150-percent")
    }

    @Test fun categoryManagementThemePersistenceAndUnsavedFormGuard() {
        compose.onNodeWithTag("nav-settings").performClick()
        compose.onNodeWithContentDescription("Créer une catégorie").performClick()
        compose.onNodeWithText("Nom").performTextInput("Personnel")
        compose.onNodeWithText("Enregistrer", useUnmergedTree = true).performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Personnel").fetchSemanticsNodes().isNotEmpty() }
        val id = runBlocking { app.database.libraryDao().categories().first { it.content.name == "Personnel" }.content.id }
        compose.onNodeWithText("Personnel").performScrollTo().performClick()
        compose.onNodeWithText("Nom").performTextReplacement("Mes cartes")
        compose.onNodeWithText("Enregistrer", useUnmergedTree = true).performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Mes cartes").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Sombre").performScrollTo().performClick()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Votre bibliothèque").fetchSemanticsNodes().isNotEmpty() }
        runBlocking { assertEquals(Appearance.DARK, app.preferences.preferences.first().appearance) }
        compose.onNodeWithText("Mes cartes").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer la catégorie").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        runBlocking { assertTrue(app.database.libraryDao().categories().none { it.content.id == id }) }
        compose.onNodeWithTag("nav-home").performClick()
        compose.onNodeWithContentDescription("Ajouter une carte").performClick()
        compose.onNodeWithTag("french-input").performTextInput("Brouillon")
        compose.onNodeWithTag("nav-favorites").performClick()
        compose.onNodeWithText("Quitter sans enregistrer ?").assertIsDisplayed()
        compose.onNodeWithText("Continuer").performClick()
        compose.onNodeWithTag("french-input").assertTextEquals("Brouillon")
        compose.onNodeWithTag("nav-favorites").performClick()
        compose.onNodeWithText("Quitter", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Vos favoris").assertIsDisplayed()
    }
    @Test fun languageSelectionPersistsAndTranslatesCardsAndSearch() {
        for ((language, greeting, query) in listOf(
            Triple(Language.ENGLISH, "Hello, China!", "No chili"),
            Triple(Language.SPANISH, "¡Hola, China!", "Sin chile"),
            Triple(Language.ITALIAN, "Ciao, Cina!", "Senza peperoncino"),
            Triple(Language.FRENCH, "Bonjour, la Chine !", "Sans piment"))) {
            compose.onNodeWithTag("nav-settings").performClick()
            compose.onNodeWithTag("language-${language.tag}").performScrollTo().performClick()
            compose.waitUntil(5000) { runBlocking { app.preferences.preferences.first().language == language } }
            val libraryTitle = listOf("Votre bibliothèque", "Your library", "Tu biblioteca", "La tua raccolta")[language.ordinal]
            compose.waitUntil(10000) { compose.onAllNodesWithText(libraryTitle).fetchSemanticsNodes().isNotEmpty() }
            if (BuildConfig.FLAVOR == "play") {
                compose.onNodeWithTag("privacy").performScrollTo().assertIsDisplayed().performClick()
                compose.onNodeWithTag("privacy-body").assertIsDisplayed()
                compose.onNodeWithTag("privacy-close").performClick()
            } else {
                compose.onNodeWithText(listOf("Mises à jour", "Updates", "Actualizaciones", "Aggiornamenti")[language.ordinal]).performScrollTo().assertIsDisplayed()
            }
            screenshot("language-${language.tag}")
            compose.activityRule.scenario.recreate()
            compose.waitUntil(10000) { compose.onAllNodesWithText(libraryTitle).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(listOf("Créer une catégorie", "Create a category", "Crear categoría", "Crea categoria")[language.ordinal]).performScrollTo().performClick()
            compose.onNodeWithText(listOf("Nom", "Name", "Nombre", "Nome")[language.ordinal]).assertExists()
            screenshot("dialog-${language.tag}")
            compose.onNodeWithText(listOf("Annuler", "Cancel", "Cancelar", "Annulla")[language.ordinal]).performClick()
            compose.onNodeWithTag("nav-home").performClick()
            compose.onNodeWithText(greeting).assertIsDisplayed()
            val hint = when(language) {
                Language.ENGLISH -> "Search for a phrase in English"
                Language.SPANISH -> "Buscar una frase en español"
                Language.ITALIAN -> "Cerca una frase in italiano"
                Language.FRENCH -> "Chercher une phrase en français"
            }
            compose.onNodeWithText(hint).performClick()
            compose.onNodeWithTag("search-input").performTextReplacement(query)
            compose.waitUntil(5000) { compose.onAllNodesWithTag("phrase-no-spice").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("phrase-no-spice").assertExists()
            compose.onNodeWithTag("phrase-no-spice").assert(hasText(query, substring = true))
            screenshot("search-${language.tag}")
            compose.onNodeWithTag("nav-home").performClick()
        }
    }

}
