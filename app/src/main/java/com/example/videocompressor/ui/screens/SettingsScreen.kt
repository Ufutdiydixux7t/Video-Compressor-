package com.example.videocompressor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Info
import androidx.compose.ui.text.font.FontWeight
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.CompressionSpeed
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.SettingsDataStore
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: SettingsDataStore) {
    val language by settings.language.collectAsState(initial = "system")
    val systemLanguage = LocalConfiguration.current.locales[0]?.language.orEmpty()
    val developerCreditResource = when {
        language == "ar" -> R.string.developer_credit_ar
        language == "en" -> R.string.developer_credit_en
        systemLanguage.startsWith("ar", ignoreCase = true) -> R.string.developer_credit_ar
        else -> R.string.developer_credit_en
    }
    val theme by settings.theme.collectAsState(initial = "system")
    val defaultPreset by settings.defaultPreset.collectAsState(initial = CompressionPreset.BALANCED.name)
    val defaultFormat by settings.defaultFormat.collectAsState(initial = OutputFormat.MP4.name)
    val defaultSpeed by settings.defaultSpeed.collectAsState(initial = CompressionSpeed.NORMAL.name)
    val scope = rememberCoroutineScope()

    val presets = CompressionPreset.entries.map { it.name to stringResource(it.labelRes) }
    val formats = OutputFormat.entries.map { it.name to it.label }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(
            stringResource(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        PreferenceCard(title = stringResource(R.string.language)) {
            ChoiceRow(
                choices = listOf(
                    "system" to stringResource(R.string.follow_system),
                    "ar" to stringResource(R.string.language_arabic),
                    "en" to stringResource(R.string.language_english)
                ),
                selected = language,
                onSelected = {
                    value -> scope.launch {
                        settings.setLanguage(value)
                        applyAppLanguage(value)
                    }
                }
            )
        }

        PreferenceCard(title = stringResource(R.string.theme)) {
            ChoiceRow(
                choices = listOf(
                    "system" to stringResource(R.string.follow_system),
                    "light" to stringResource(R.string.theme_light),
                    "dark" to stringResource(R.string.theme_dark)
                ),
                selected = theme,
                onSelected = { value -> scope.launch { settings.setTheme(value) } }
            )
        }

        PreferenceCard(title = stringResource(R.string.default_compression)) {
            PreferenceDropdown(
                selected = defaultPreset,
                options = presets,
                onSelected = { value -> scope.launch { settings.setDefaultPreset(value) } }
            )
        }

        PreferenceCard(title = stringResource(R.string.default_compression_speed)) {
            PreferenceDropdown(
                selected = defaultSpeed,
                options = CompressionSpeed.entries.map { it.name to stringResource(it.labelRes) },
                onSelected = { value -> scope.launch { settings.setDefaultSpeed(value) } }
            )
        }

        PreferenceCard(title = stringResource(R.string.default_output_format)) {
            PreferenceDropdown(
                selected = defaultFormat,
                options = formats,
                onSelected = { value -> scope.launch { settings.setDefaultFormat(value) } }
            )
        }

        PreferenceCard(title = stringResource(R.string.about_app)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(stringResource(R.string.settings_info), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(developerCreditResource),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.version_label, "1.1"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun applyAppLanguage(language: String) {
    val requested = if (language == "system") {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(language)
    }
    if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != requested.toLanguageTags()) {
        AppCompatDelegate.setApplicationLocales(requested)
    }
}

@Composable
private fun PreferenceCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

@Composable
private fun ChoiceRow(
    choices: List<Pair<String, String>>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        choices.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelected(value) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)) }
            )
        }
    }
}

@Composable
private fun PreferenceDropdown(
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: options.first().second
    Column {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selectedLabel, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        expanded = false
                        onSelected(value)
                    }
                )
            }
        }
    }
}
