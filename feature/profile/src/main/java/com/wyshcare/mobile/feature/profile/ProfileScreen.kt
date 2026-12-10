package com.wyshcare.mobile.feature.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wyshcare.mobile.core.designsystem.component.ErrorState
import com.wyshcare.mobile.core.designsystem.component.LoadingState
import com.wyshcare.mobile.core.designsystem.component.ResponsiveContent
import com.wyshcare.mobile.core.designsystem.component.ScreenHeader
import com.wyshcare.mobile.core.designsystem.component.SectionHeader
import com.wyshcare.mobile.core.designsystem.component.WyshCareCard
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences

@Composable
internal fun ProfileRoute(
    appVersion: String,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nameEdit by viewModel.nameEdit.collectAsStateWithLifecycle()
    ProfileScreen(
        uiState = uiState,
        nameEdit = nameEdit,
        appVersion = appVersion,
        onEditName = viewModel::startEditingName,
        onSaveName = viewModel::saveName,
        onCancelEditName = viewModel::cancelEditingName,
        onThemeSelected = viewModel::selectTheme,
        onTemperatureUnitSelected = viewModel::selectTemperatureUnit,
        onRetry = viewModel::retry,
    )
}

@Composable
internal fun ProfileScreen(
    uiState: ProfileUiState,
    nameEdit: NameEditState,
    appVersion: String,
    onEditName: () -> Unit,
    onSaveName: (String) -> Unit,
    onCancelEditName: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = WyshCareTheme.spacing
    ResponsiveContent(modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.screenHorizontal, bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            item {
                ScreenHeader(
                    title = stringResource(R.string.profile_title),
                    subtitle = stringResource(R.string.profile_subtitle),
                )
            }
            when (uiState) {
                ProfileUiState.Loading -> item { LoadingState() }
                ProfileUiState.Error -> item {
                    ErrorState(
                        title = stringResource(R.string.profile_error_title),
                        message = stringResource(R.string.profile_error_message),
                        onRetry = onRetry,
                    )
                }
                is ProfileUiState.Success -> {
                    val prefs = uiState.preferences
                    item { NameCard(name = prefs.displayName, onEdit = onEditName) }
                    item { SectionHeader(stringResource(R.string.profile_appearance)) }
                    item {
                        ChoiceRow(
                            options = ThemeMode.entries,
                            selected = prefs.themeMode,
                            label = { stringResource(it.labelRes()) },
                            onSelected = onThemeSelected,
                        )
                    }
                    item { SectionHeader(stringResource(R.string.profile_units)) }
                    item {
                        Text(
                            stringResource(R.string.profile_temperature_unit),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = spacing.sm),
                        )
                        ChoiceRow(
                            options = TemperatureUnit.entries,
                            selected = prefs.temperatureUnit,
                            label = { stringResource(it.labelRes()) },
                            onSelected = onTemperatureUnitSelected,
                        )
                    }
                    item { SectionHeader(stringResource(R.string.profile_about)) }
                    item {
                        InfoCard(
                            icon = WyshCareIcons.Shield,
                            title = stringResource(R.string.profile_privacy_title),
                            body = stringResource(R.string.profile_privacy_body),
                        )
                    }
                    item {
                        InfoCard(
                            icon = WyshCareIcons.Info,
                            title = stringResource(R.string.profile_disclaimer_title),
                            body = stringResource(R.string.profile_disclaimer_body),
                        )
                    }
                    item {
                        Text(
                            stringResource(R.string.profile_version, appVersion),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = spacing.md),
                        )
                    }
                }
            }
        }
    }

    if (uiState is ProfileUiState.Success && nameEdit is NameEditState.Editing) {
        EditNameDialog(
            initialName = uiState.preferences.displayName,
            tooLong = nameEdit.tooLong,
            onSave = onSaveName,
            onDismiss = onCancelEditName,
        )
    }
}

@Composable
private fun NameCard(name: String, onEdit: () -> Unit) {
    WyshCareCard(onClick = onEdit) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                val initial = name.firstOrNull()?.uppercaseChar()
                if (initial != null) {
                    Text(initial.toString(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                } else {
                    Icon(painterResource(WyshCareIcons.Person), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    name.ifBlank { stringResource(R.string.profile_add_name) },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    stringResource(R.string.profile_name_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    painterResource(WyshCareIcons.Edit),
                    contentDescription = stringResource(R.string.profile_edit_name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun <T> ChoiceRow(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelected(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(label(option))
            }
        }
    }
}

@Composable
private fun InfoCard(@DrawableRes icon: Int, title: String, body: String) {
    WyshCareCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.sm),
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = WyshCareTheme.spacing.sm),
        )
    }
}

@Composable
private fun EditNameDialog(
    initialName: String,
    tooLong: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_name)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.profile_name_label)) },
                singleLine = true,
                isError = tooLong,
                supportingText = if (tooLong) {
                    {
                        val max = UserPreferences.MAX_DISPLAY_NAME_LENGTH
                        Text(pluralStringResource(R.plurals.profile_name_too_long, max, max))
                    }
                } else {
                    null
                },
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.profile_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.profile_cancel)) } },
    )
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.DARK -> R.string.profile_theme_dark
    ThemeMode.LIGHT -> R.string.profile_theme_light
    ThemeMode.SYSTEM -> R.string.profile_theme_system
}

private fun TemperatureUnit.labelRes(): Int = when (this) {
    TemperatureUnit.CELSIUS -> com.wyshcare.mobile.core.ui.R.string.ui_unit_celsius
    TemperatureUnit.FAHRENHEIT -> com.wyshcare.mobile.core.ui.R.string.ui_unit_fahrenheit
}

@Preview(widthDp = 400, heightDp = 900)
@Composable
private fun ProfilePreview() {
    WyshCareTheme {
        ProfileScreen(
            uiState = ProfileUiState.Success(UserPreferences(displayName = "Asha")),
            nameEdit = NameEditState.Closed,
            appVersion = "0.2.0",
            onEditName = {},
            onSaveName = {},
            onCancelEditName = {},
            onThemeSelected = {},
            onTemperatureUnitSelected = {},
            onRetry = {},
        )
    }
}
