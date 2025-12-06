package com.sullivan496.apps.jstorm.data.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface SettingsDataSource {
    var enableBlur: Flow<Boolean>
}

class SettingsDataSourceImpl: SettingsDataSource {
    override var enableBlur: Flow<Boolean> = flowOf(false)
}
