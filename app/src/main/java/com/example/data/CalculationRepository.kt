package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppThemeMode
import com.example.domain.UnitInputStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.postCalcDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "postcalc_preferences"
)

data class UserPreferences(
    val includeOddStockLengths: Boolean = false,
    val unitInputStyle: UnitInputStyle = UnitInputStyle.FEET_INCHES,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)

class CalculationRepository(
    context: Context,
    private val dao: SavedCalculationDao
) {
    private val dataStore = context.applicationContext.postCalcDataStore

    private object Keys {
        val INCLUDE_ODD_STOCK = booleanPreferencesKey("include_odd_stock")
        val UNIT_INPUT_STYLE = stringPreferencesKey("unit_input_style")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val savedCalculations: Flow<List<SavedCalculationEntity>> = dao.getAllCalculations()

    val preferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        val includeOdd = prefs[Keys.INCLUDE_ODD_STOCK] ?: false
        val unitStyle = prefs[Keys.UNIT_INPUT_STYLE]?.let {
            runCatching { UnitInputStyle.valueOf(it) }.getOrNull()
        } ?: UnitInputStyle.FEET_INCHES
        val themeMode = prefs[Keys.THEME_MODE]?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrNull()
        } ?: AppThemeMode.SYSTEM

        UserPreferences(
            includeOddStockLengths = includeOdd,
            unitInputStyle = unitStyle,
            themeMode = themeMode
        )
    }

    suspend fun saveCalculation(entity: SavedCalculationEntity): Long {
        return dao.insertCalculation(entity)
    }

    suspend fun deleteCalculation(id: Long) {
        dao.deleteById(id)
    }

    suspend fun setIncludeOddStockLengths(include: Boolean) {
        dataStore.edit { it[Keys.INCLUDE_ODD_STOCK] = include }
    }

    suspend fun setUnitInputStyle(style: UnitInputStyle) {
        dataStore.edit { it[Keys.UNIT_INPUT_STYLE] = style.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }
}
