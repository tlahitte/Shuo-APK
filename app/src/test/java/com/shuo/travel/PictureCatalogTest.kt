package com.shuo.travel

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.shuo.travel.domain.Language
import com.shuo.travel.ui.inLanguage
import com.shuo.travel.ui.pictures.pictureSections
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [27], application = android.app.Application::class)
class PictureCatalogTest {
    @Test fun eachPictureHasAUniqueGridKeyAndMatchingCaptionResource() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pictures = pictureSections.flatMap { it.pictures }
        assertEquals(11, pictureSections.map { it.id }.distinct().size)
        assertTrue(pictureSections.all { it.pictures.isNotEmpty() })
        assertTrue(pictures.size >= 677)
        assertEquals(pictures.size, pictures.map { it.image }.distinct().size)
        for (picture in pictures) {
            assertEquals(context.resources.getResourceEntryName(picture.image),
                context.resources.getResourceEntryName(picture.label))
        }
        for (language in Language.entries) {
            val localized = context.inLanguage(language)
            assertTrue(pictureSections.all { localized.getString(it.title).isNotBlank() })
            assertTrue(pictures.all { localized.getString(it.label).isNotBlank() })
        }
    }
}
