package kpt.feature.flashcard.wizard.steps.soundStep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kpt.core.designsystem.icon.AppIcons
import kpt.core.designsystem.theme.spacing
import kpt.core.model.flashcard.SoundInput
import kpt.core.platform.clipboard.ClipboardReader
import kpt.feature.flashcard.generated.resources.Res
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_add_sound
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_add_sound_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_add_sounds
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_cancel
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_dictionary_page_url_label
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_dictionary_page_url_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_dictionary_url_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_extract_from_url
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_extract_mp3_failed
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_extract_mp3_links
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_extracted_links_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_extracting
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_import_json_description
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_import_json_title
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_json_expected_format
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_json_invalid_error
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_json_label
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_json_list
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_json_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_no_mp3_links_found
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_paste
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_paste_json_cd
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_single_sound
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_title_label
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_title_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_title_required
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_url_label
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_url_placeholder
import kpt.feature.flashcard.generated.resources.screens_home_flashcard_url_required
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class AddSoundMode {
    Single,
    Json,
    ExtractFromUrl,
}

@Composable
fun AddSoundDialogRoute(
    onDismiss: () -> Unit,
    onAddSounds: (List<SoundInput>) -> Unit,
    onExtractFromUrl: suspend (String) -> String,
) {
    val clipboardReader = koinInject<ClipboardReader>()

    AddSoundDialog(
        onDismiss = onDismiss,
        onAddSounds = onAddSounds,
        onExtractFromUrl = onExtractFromUrl,
        onPaste = {
            clipboardReader.readText()
        },
    )
}

@Composable
fun AddSoundDialog(
    onDismiss: () -> Unit,
    onAddSounds: (List<SoundInput>) -> Unit,
    onExtractFromUrl: suspend (String) -> String,
    onPaste: suspend () -> String?,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
        ),
    ) {
        AddSoundDialogContent(
            onDismiss = onDismiss,
            onAddSounds = onAddSounds,
            onExtractFromUrl = onExtractFromUrl,
            onPaste = onPaste,
        )
    }
}

@Composable
private fun AddSoundDialogContent(
    onDismiss: () -> Unit,
    onAddSounds: (List<SoundInput>) -> Unit,
    onExtractFromUrl: suspend (String) -> String,
    onPaste: suspend () -> String?,
) {
    val sp = MaterialTheme.spacing
    val scope = rememberCoroutineScope()

    val dictionaryUrlRequiredMessage = stringResource(
        Res.string.screens_home_flashcard_dictionary_url_required,
    )

    val noMp3LinksFoundMessage = stringResource(
        Res.string.screens_home_flashcard_no_mp3_links_found,
    )

    val extractMp3FailedMessage = stringResource(
        Res.string.screens_home_flashcard_extract_mp3_failed,
    )

    var sourceUrl by remember {
        mutableStateOf("")
    }

    var isExtracting by remember {
        mutableStateOf(false)
    }

    var extractionError by remember {
        mutableStateOf<String?>(null)
    }

    var mode by remember {
        mutableStateOf(AddSoundMode.ExtractFromUrl)
    }

    var title by remember {
        mutableStateOf("")
    }

    var url by remember {
        mutableStateOf("")
    }

    var json by remember {
        mutableStateOf("")
    }

    var showTitleError by remember {
        mutableStateOf(false)
    }

    var showUrlError by remember {
        mutableStateOf(false)
    }

    var showJsonError by remember {
        mutableStateOf(false)
    }

    Surface(
        modifier = Modifier.widthIn(
            min = 460.dp,
            max = 620.dp,
        ),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Text(
                text = stringResource(
                    Res.string.screens_home_flashcard_add_sound,
                ),
                style = MaterialTheme.typography.headlineSmall,
            )

            Text(
                text = stringResource(
                    Res.string.screens_home_flashcard_add_sound_description,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(sp.sm),
            ) {
                FilterChip(
                    selected = mode == AddSoundMode.Single,
                    onClick = {
                        mode = AddSoundMode.Single
                        showTitleError = false
                        showUrlError = false
                        showJsonError = false
                    },
                    label = {
                        Text(
                            stringResource(
                                Res.string.screens_home_flashcard_single_sound,
                            ),
                        )
                    },
                )

                FilterChip(
                    selected = mode == AddSoundMode.Json,
                    onClick = {
                        mode = AddSoundMode.Json
                        showTitleError = false
                        showUrlError = false
                        showJsonError = false
                    },
                    label = {
                        Text(
                            stringResource(
                                Res.string.screens_home_flashcard_json_list,
                            ),
                        )
                    },
                )

                FilterChip(
                    selected = mode == AddSoundMode.ExtractFromUrl,
                    onClick = {
                        mode = AddSoundMode.ExtractFromUrl
                        showTitleError = false
                        showUrlError = false
                        showJsonError = false
                        extractionError = null
                    },
                    label = {
                        Text(
                            stringResource(
                                Res.string.screens_home_flashcard_extract_from_url,
                            ),
                        )
                    },
                )
            }

            when (mode) {
                AddSoundMode.Single -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(sp.md),
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                showTitleError = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_title_label,
                                    ),
                                )
                            },
                            placeholder = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_title_placeholder,
                                    ),
                                )
                            },
                            singleLine = true,
                            isError = showTitleError,
                            supportingText = {
                                if (showTitleError) {
                                    Text(
                                        stringResource(
                                            Res.string.screens_home_flashcard_title_required,
                                        ),
                                    )
                                }
                            },
                        )

                        OutlinedTextField(
                            value = url,
                            onValueChange = {
                                url = it
                                showUrlError = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_url_label,
                                    ),
                                )
                            },
                            placeholder = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_url_placeholder,
                                    ),
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                            ),
                            isError = showUrlError,
                            supportingText = {
                                if (showUrlError) {
                                    Text(
                                        stringResource(
                                            Res.string.screens_home_flashcard_url_required,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }

                AddSoundMode.Json -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(sp.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = stringResource(
                                        Res.string.screens_home_flashcard_import_json_title,
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                )

                                Text(
                                    text = stringResource(
                                        Res.string.screens_home_flashcard_import_json_description,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(sp.sm),
                            )

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val clipboardText = onPaste()

                                        if (!clipboardText.isNullOrBlank()) {
                                            json = clipboardText
                                            showJsonError = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(
                                    imageVector = AppIcons.ContentPaste,
                                    contentDescription = stringResource(
                                        Res.string.screens_home_flashcard_paste_json_cd,
                                    ),
                                )

                                Spacer(
                                    modifier = Modifier.width(sp.xs),
                                )

                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_paste,
                                    ),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = json,
                            onValueChange = {
                                json = it
                                showJsonError = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            label = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_json_label,
                                    ),
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(
                                        Res.string.screens_home_flashcard_json_placeholder,
                                    ),
                                    fontSize = 13.sp,
                                )
                            },
                            isError = showJsonError,
                            supportingText = {
                                if (showJsonError) {
                                    Text(
                                        stringResource(
                                            Res.string.screens_home_flashcard_json_invalid_error,
                                        ),
                                    )
                                }
                            },
                        )

                        Text(
                            text = stringResource(
                                Res.string.screens_home_flashcard_json_expected_format,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                AddSoundMode.ExtractFromUrl -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(sp.md),
                    ) {
                        OutlinedTextField(
                            value = sourceUrl,
                            onValueChange = {
                                sourceUrl = it
                                extractionError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_dictionary_page_url_label,
                                    ),
                                )
                            },
                            placeholder = {
                                Text(
                                    stringResource(
                                        Res.string.screens_home_flashcard_dictionary_page_url_placeholder,
                                    ),
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                            ),
                        )

                        extractionError?.let { error ->
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        Text(
                            text = stringResource(
                                Res.string.screens_home_flashcard_extracted_links_description,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(sp.xs),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                ) {
                    Text(
                        stringResource(
                            Res.string.screens_home_flashcard_cancel,
                        ),
                    )
                }

                Spacer(
                    modifier = Modifier.width(sp.sm),
                )

                Button(
                    enabled = !isExtracting,
                    onClick = {
                        when (mode) {
                            AddSoundMode.Single -> {
                                val titleValid = title.isNotBlank()
                                val urlValid = url.isNotBlank()

                                showTitleError = !titleValid
                                showUrlError = !urlValid

                                if (titleValid && urlValid) {
                                    onAddSounds(
                                        listOf(
                                            SoundInput(
                                                title = title.trim(),
                                                url = url.trim(),
                                            ),
                                        ),
                                    )

                                    onDismiss()
                                }
                            }

                            AddSoundMode.Json -> {
                                if (json.isBlank()) {
                                    showJsonError = true
                                } else {
                                    parseSoundsFromJson(json.trim())
                                        .onSuccess { sounds ->
                                            if (sounds.isNotEmpty()) {
                                                onAddSounds(sounds)
                                                onDismiss()
                                            } else {
                                                showJsonError = true
                                            }
                                        }
                                        .onFailure {
                                            showJsonError = true
                                        }
                                }
                            }

                            AddSoundMode.ExtractFromUrl -> {
                                scope.launch {
                                    if (sourceUrl.isBlank()) {
                                        extractionError =
                                            dictionaryUrlRequiredMessage
                                        return@launch
                                    }

                                    isExtracting = true
                                    extractionError = null

                                    try {
                                        val extractedJson =
                                            onExtractFromUrl(sourceUrl.trim())

                                        if (extractedJson.isBlank()) {
                                            extractionError =
                                                noMp3LinksFoundMessage
                                        } else {
                                            json = extractedJson
                                            mode = AddSoundMode.Json
                                            showJsonError = false
                                        }
                                    } catch (e: Exception) {
                                        extractionError = e.message
                                            ?: extractMp3FailedMessage
                                    } finally {
                                        isExtracting = false
                                    }
                                }
                            }
                        }
                    },
                ) {
                    Text(
                        text = when (mode) {
                            AddSoundMode.Single -> {
                                stringResource(
                                    Res.string.screens_home_flashcard_add_sound,
                                )
                            }

                            AddSoundMode.Json -> {
                                stringResource(
                                    Res.string.screens_home_flashcard_add_sounds,
                                )
                            }

                            AddSoundMode.ExtractFromUrl -> {
                                if (isExtracting) {
                                    stringResource(
                                        Res.string.screens_home_flashcard_extracting,
                                    )
                                } else {
                                    stringResource(
                                        Res.string.screens_home_flashcard_extract_mp3_links,
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 700,
    heightDp = 700,
)
@Composable
private fun AddSoundDialogPreview() {
    AddSoundDialogContent(
        onDismiss = {},
        onAddSounds = {},
        onPaste = {
            """
            [
              {
                "title": "Song 1",
                "url": "https://example.com/song1.mp3"
              },
              {
                "title": "Song 2",
                "url": "https://example.com/song2.mp3"
              }
            ]
            """.trimIndent()
        },
        onExtractFromUrl = { _ -> "" },
    )
}