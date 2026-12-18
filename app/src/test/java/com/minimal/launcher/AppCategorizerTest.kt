package com.minimal.launcher.data

import android.content.pm.ApplicationInfo
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppCategorizerTest {

    private val defaultIds = DefaultCategories.initial.map { it.id }.toSet()

    @Test
    fun `suggests banking for banking and payment apps`() {
        assertEquals(
            "banking",
            AppCategorizer.suggestCategoryId(
                packageName = "com.google.android.apps.nbu.paisa.user",
                label = "GPay",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
        assertEquals(
            "banking",
            AppCategorizer.suggestCategoryId(
                packageName = "com.chase.sig.android",
                label = "Chase Mobile",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `suggests shopping for marketplace and delivery apps`() {
        assertEquals(
            "shopping",
            AppCategorizer.suggestCategoryId(
                packageName = "in.amazon.mShop.android.shopping",
                label = "Amazon Shopping",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `suggests utilities for mini-Launcher browsers and password managers`() {
        assertEquals(
            "utilities",
            AppCategorizer.suggestCategoryId(
                packageName = "com.minimal.launcher",
                label = "mini-Launcher",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
        assertEquals(
            "utilities",
            AppCategorizer.suggestCategoryId(
                packageName = "org.mozilla.firefox",
                label = "Firefox",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `falls back to Android category on API 26 plus and ignores it safely on API 24`() {
        assertEquals(
            "entertainment",
            AppCategorizer.suggestCategoryId(
                packageName = "com.unknown.puzzle",
                label = "Puzzle Quest",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds,
                sdkInt = Build.VERSION_CODES.N
            )
        )
        assertEquals(
            "entertainment",
            AppCategorizer.suggestCategoryId(
                packageName = "com.example.foobar",
                label = "Foobar App",
                androidCategory = ApplicationInfo.CATEGORY_GAME,
                availableCategoryIds = defaultIds,
                sdkInt = Build.VERSION_CODES.O
            )
        )
        assertNull(
            AppCategorizer.suggestCategoryId(
                packageName = "com.example.foobar",
                label = "Foobar App",
                androidCategory = ApplicationInfo.CATEGORY_GAME,
                availableCategoryIds = defaultIds,
                sdkInt = Build.VERSION_CODES.N
            )
        )
    }

    @Test
    fun `returns null when suggested category was removed by user`() {
        val withoutBanking = defaultIds - "banking"
        assertNull(
            AppCategorizer.suggestCategoryId(
                packageName = "com.hdfc.bank",
                label = "HDFC Bank",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = withoutBanking
            )
        )
    }
}
