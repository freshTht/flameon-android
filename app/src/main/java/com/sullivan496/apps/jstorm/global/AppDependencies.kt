package com.sullivan496.apps.jstorm.global

import com.sullivan496.apps.jstorm.data.settings.SettingsDataSource
import com.sullivan496.apps.jstorm.data.settings.SettingsDataSourceImpl

object AppDependencies {
    object data {
        val settings: SettingsDataSource = SettingsDataSourceImpl()
    }
}
