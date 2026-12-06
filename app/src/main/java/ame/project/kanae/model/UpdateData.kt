/*
 * KanaePlayer -
 * Copyright (C) 2026 KanaePlayer Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed WITHOUT ANY WARRANTY; see the
 * GNU General Public License for more details: <https://www.gnu.org/licenses/>.
 */

package ame.project.kanae.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import ame.project.kanae.BuildConfig

@Keep
data class UpdateData(
    @SerializedName("versionCode") val versionCode: Int = 0,
    @SerializedName("versionName") val versionName: String = "",
    @SerializedName("forceUpdate") val forceUpdate: Boolean = false,
    @SerializedName("updateUrl") val updateUrl: String = "",
    @SerializedName("updateKlukai") val updateKlukai: String = "",
    @SerializedName("changelog") val changelog: String? = null
) {
    fun getEffectiveUpdateUrl(): String {
        return if (BuildConfig.DEBUG) {
            updateUrl.ifBlank { updateKlukai }
        } else {
            updateKlukai.ifBlank { updateUrl }
        }
    }
}
