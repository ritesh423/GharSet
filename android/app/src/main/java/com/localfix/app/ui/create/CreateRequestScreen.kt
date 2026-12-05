package com.localfix.app.ui.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.localfix.app.data.model.AccessWindow
import com.localfix.app.data.model.ServiceCategory
import com.localfix.app.data.model.UrgencySuggestion
import com.localfix.app.ui.components.persistPhotoAccess
import com.localfix.app.ui.components.issuePhotoSelectionError
import com.localfix.app.ui.components.releasePhotoAccess
import com.localfix.app.ui.theme.LocalFixRadius
import com.localfix.app.ui.theme.LocalFixSpacing
import com.localfix.app.ui.theme.LocalFixTheme

@Composable
fun CreateRequestScreen(
    uiState: CreateRequestUiState,
    onBack: () -> Unit,
    onDiscard: () -> Unit,
    onCategorySelected: (ServiceCategory) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onUrgencySelected: (UrgencySuggestion) -> Unit,
    onAccessWindowSelected: (AccessWindow) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onPhotoRemoved: () -> Unit,
    onPhotoSelectionFailed: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val handleBack = {
        if (uiState.step == CreateRequestStep.PROBLEM) onBack() else onPrevious()
    }
    BackHandler(onBack = handleBack)
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            val previousPhotoUri = uiState.draft.photoUri
            val photoError = issuePhotoSelectionError(context, uri)
            if (photoError != null) {
                onPhotoSelectionFailed(photoError)
            } else if (persistPhotoAccess(context, uri)) {
                onPhotoSelected(uri.toString())
                if (previousPhotoUri != null && previousPhotoUri != uri.toString()) {
                    releasePhotoAccess(context, previousPhotoUri)
                }
            } else {
                onPhotoSelectionFailed("Couldn't keep access to that photo. Choose another one.")
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("create-request-list"),
        contentPadding = PaddingValues(bottom = LocalFixSpacing.large),
    ) {
        item {
            CreateRequestHeader(step = uiState.step, onBack = handleBack)
        }
        item {
            when (uiState.step) {
                CreateRequestStep.PROBLEM -> ProblemStep(
                    uiState = uiState,
                    onCategorySelected = onCategorySelected,
                    onTitleChanged = onTitleChanged,
                    onDescriptionChanged = onDescriptionChanged,
                )
                CreateRequestStep.EVIDENCE -> EvidenceStep(
                    uiState = uiState,
                    onUrgencySelected = onUrgencySelected,
                    onChoosePhoto = {
                        photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    },
                    onRemovePhoto = {
                        uiState.draft.photoUri?.let { uri -> releasePhotoAccess(context, uri) }
                        onPhotoRemoved()
                    },
                )
                CreateRequestStep.VISIT -> VisitStep(
                    uiState = uiState,
                    onAccessWindowSelected = onAccessWindowSelected,
                )
            }
        }
        item {
            CreateRequestActions(
                uiState = uiState,
                onNext = onNext,
                onPrevious = onPrevious,
                onSubmit = onSubmit,
                onDiscard = {
                    uiState.draft.photoUri?.let { uri -> releasePhotoAccess(context, uri) }
                    onDiscard()
                },
            )
        }
    }
}

@Composable
private fun ProblemStep(
    uiState: CreateRequestUiState,
    onCategorySelected: (ServiceCategory) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
) {
    Column(modifier = Modifier.testTag("request-step-problem")) {
        FormSection(
            title = "Service category",
            supportingText = "Choose the team most likely to handle this.",
        ) {
            CategoryPicker(selected = uiState.draft.category, onSelected = onCategorySelected)
            uiState.errors.category?.let { error -> FormError(error) }
        }
        FormSection(
            title = "What is happening?",
            supportingText = "Keep the title short, then add useful detail.",
        ) {
            OutlinedTextField(
                value = uiState.draft.title,
                onValueChange = onTitleChanged,
                modifier = Modifier.fillMaxWidth().testTag("request-title"),
                label = { Text("Short title") },
                placeholder = { Text("Leaking tap under the sink") },
                supportingText = {
                    Text(uiState.errors.title ?: "${uiState.draft.title.length}/80")
                },
                isError = uiState.errors.title != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.small))
            OutlinedTextField(
                value = uiState.draft.description,
                onValueChange = onDescriptionChanged,
                modifier = Modifier.fillMaxWidth().testTag("request-description"),
                label = { Text("Description") },
                placeholder = { Text("Tell the worker what you noticed and where.") },
                supportingText = {
                    Text(
                        uiState.errors.description
                            ?: "${uiState.draft.description.length}/500",
                    )
                },
                isError = uiState.errors.description != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                minLines = 4,
                maxLines = 6,
            )
        }
    }
}

@Composable
private fun EvidenceStep(
    uiState: CreateRequestUiState,
    onUrgencySelected: (UrgencySuggestion) -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    Column(modifier = Modifier.testTag("request-step-evidence")) {
        FormSection(
            title = "Add a photo",
            supportingText = "A clear photo helps the maintenance team prepare before arrival.",
        ) {
            PhotoEvidencePicker(
                photoUri = uiState.draft.photoUri,
                error = uiState.photoError,
                onChoosePhoto = onChoosePhoto,
                onRemovePhoto = onRemovePhoto,
            )
        }
        FormSection(
            title = "How soon does it need attention?",
            supportingText = "This is your suggestion. The manager sets final priority.",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
            ) {
                UrgencySuggestion.entries.forEach { urgency ->
                    FilterChip(
                        selected = uiState.draft.urgencySuggestion == urgency,
                        onClick = { onUrgencySelected(urgency) },
                        label = { Text(urgency.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VisitStep(
    uiState: CreateRequestUiState,
    onAccessWindowSelected: (AccessWindow) -> Unit,
) {
    Column(modifier = Modifier.testTag("request-step-visit")) {
        FormSection(
            title = "Preferred access time",
            supportingText = "Choose when maintenance can enter the apartment.",
        ) {
            AccessWindow.entries.forEach { accessWindow ->
                Surface(
                    onClick = { onAccessWindowSelected(accessWindow) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(LocalFixRadius.medium),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = LocalFixSpacing.small,
                            vertical = LocalFixSpacing.extraSmall,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.draft.accessWindow == accessWindow,
                            onClick = null,
                        )
                        Text(
                            text = accessWindow.label,
                            modifier = Modifier.padding(start = LocalFixSpacing.small),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
        FormSection(
            title = "Review request",
            supportingText = "Check the main details before sending.",
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(LocalFixRadius.large),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(LocalFixSpacing.medium)) {
                    ReviewRow("Service", uiState.draft.category?.label ?: "Not selected")
                    ReviewRow("Issue", uiState.draft.title)
                    ReviewRow("Urgency", uiState.draft.urgencySuggestion.label)
                    ReviewRow(
                        "Photo",
                        if (uiState.draft.photoUri == null) "Not attached" else "Attached",
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Text(
        text = label,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Text(
        text = value,
        modifier = Modifier.padding(bottom = LocalFixSpacing.small),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun CreateRequestActions(
    uiState: CreateRequestUiState,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit,
    onDiscard: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = LocalFixSpacing.medium)) {
        uiState.submissionError?.let { error ->
            FormError(error)
            Spacer(modifier = Modifier.height(LocalFixSpacing.small))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
        ) {
            if (uiState.step != CreateRequestStep.PROBLEM) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier.weight(1f).testTag("previous-request-step"),
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(LocalFixRadius.medium),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    Text("Back")
                }
            }
            Button(
                onClick = if (uiState.step == CreateRequestStep.VISIT) onSubmit else onNext,
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .weight(if (uiState.step == CreateRequestStep.PROBLEM) 2f else 1f)
                    .testTag(
                        if (uiState.step == CreateRequestStep.VISIT) {
                            "submit-request"
                        } else {
                            "next-request-step"
                        },
                    ),
                shape = RoundedCornerShape(LocalFixRadius.medium),
                contentPadding = PaddingValues(vertical = 14.dp),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        if (uiState.step == CreateRequestStep.VISIT) {
                            "Submit request"
                        } else {
                            "Continue"
                        },
                    )
                }
            }
        }
        TextButton(
            onClick = onDiscard,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("Discard draft")
        }
        Text(
            text = "Your draft and selected photo are saved automatically.",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun PhotoEvidencePicker(
    photoUri: String?,
    error: String?,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    if (photoUri == null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(LocalFixRadius.large),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(LocalFixSpacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.padding(LocalFixSpacing.small),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(LocalFixSpacing.small))
                Text(
                    text = "Show the issue clearly",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Choose one photo from this device, up to 5 MB.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(LocalFixSpacing.medium))
                OutlinedButton(
                    onClick = onChoosePhoto,
                    modifier = Modifier.testTag("choose-request-photo"),
                ) {
                    Text("Choose photo")
                }
            }
        }
    } else {
        Column {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "Selected maintenance photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(LocalFixRadius.large))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("request-photo-preview"),
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Photo attached",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Saved with this draft",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                TextButton(
                    onClick = onChoosePhoto,
                    modifier = Modifier.testTag("replace-request-photo"),
                ) {
                    Text("Replace")
                }
                IconButton(
                    onClick = onRemovePhoto,
                    modifier = Modifier.testTag("remove-request-photo"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove photo",
                    )
                }
            }
        }
    }

    error?.let { message ->
        Spacer(modifier = Modifier.height(LocalFixSpacing.small))
        FormError(message)
    }
}

@Composable
private fun CreateRequestHeader(
    step: CreateRequestStep,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "New request",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Column(
            modifier = Modifier.padding(
                start = LocalFixSpacing.large,
                end = LocalFixSpacing.large,
                top = LocalFixSpacing.small,
                bottom = LocalFixSpacing.large,
            ),
        ) {
            Text(
                text = step.title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
            Text(
                text = step.supportingText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.medium))
            Text(
                text = "Step ${step.number} of ${CreateRequestStep.entries.size}",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(LocalFixSpacing.small))
            LinearProgressIndicator(
                progress = { step.number.toFloat() / CreateRequestStep.entries.size },
                modifier = Modifier.fillMaxWidth().testTag("request-step-progress"),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    supportingText: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.padding(
            horizontal = LocalFixSpacing.medium,
            vertical = LocalFixSpacing.medium,
        ),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(LocalFixSpacing.extraSmall))
        Text(
            text = supportingText,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(LocalFixSpacing.medium))
        content()
    }
}

@Composable
private fun CategoryPicker(
    selected: ServiceCategory?,
    onSelected: (ServiceCategory) -> Unit,
) {
    ServiceCategory.entries.chunked(2).forEach { rowCategories ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(LocalFixSpacing.small),
        ) {
            rowCategories.forEach { category ->
                FilterChip(
                    selected = selected == category,
                    onClick = { onSelected(category) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("request-category-${category.name.lowercase()}"),
                    label = { Text(category.label) },
                )
            }
        }
    }
}

@Composable
private fun FormError(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}

private val UrgencySuggestion.label: String
    get() = when (this) {
        UrgencySuggestion.ROUTINE -> "Routine"
        UrgencySuggestion.SOON -> "Soon"
        UrgencySuggestion.URGENT -> "Urgent"
    }

private val AccessWindow.label: String
    get() = when (this) {
        AccessWindow.ANYTIME -> "Any time today"
        AccessWindow.MORNING -> "Morning · 8 AM–12 PM"
        AccessWindow.AFTERNOON -> "Afternoon · 12–4 PM"
        AccessWindow.EVENING -> "Evening · 4–8 PM"
    }

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CreateRequestPreview() {
    LocalFixTheme(darkTheme = false) {
        CreateRequestScreen(
            uiState = CreateRequestUiState(),
            onBack = {},
            onDiscard = {},
            onCategorySelected = {},
            onTitleChanged = {},
            onDescriptionChanged = {},
            onUrgencySelected = {},
            onAccessWindowSelected = {},
            onPhotoSelected = {},
            onPhotoRemoved = {},
            onPhotoSelectionFailed = {},
            onNext = {},
            onPrevious = {},
            onSubmit = {},
        )
    }
}
