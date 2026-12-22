// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.annotation.DrawableRes
import com.prauga.pvot.catalog.R

/** The catalog's icons: Phosphor Icons, each tab with its filled twin for the selected state. */
internal object CatalogIcons {
    @DrawableRes val home: Int = R.drawable.ic_home
    @DrawableRes val apps: Int = R.drawable.ic_apps
    @DrawableRes val catalog: Int = R.drawable.ic_catalog
    @DrawableRes val about: Int = R.drawable.ic_about
    @DrawableRes val github: Int = R.drawable.ic_github
    @DrawableRes val link: Int = R.drawable.ic_link
    @DrawableRes val homeSelected: Int = R.drawable.ic_home_fill
    @DrawableRes val appsSelected: Int = R.drawable.ic_apps_fill
    @DrawableRes val catalogSelected: Int = R.drawable.ic_catalog_fill
    @DrawableRes val aboutSelected: Int = R.drawable.ic_about_fill
}
