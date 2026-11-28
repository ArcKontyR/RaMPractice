package ru.arckontyr.profile.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.koin.compose.viewmodel.koinViewModel
import ru.arckontyr.profile.R
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: EditProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val canSave by viewModel.canSave.collectAsStateWithLifecycle()
    val timeError by viewModel.timeError.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()

    var showTimePicker by remember { mutableStateOf(false) }

    val context = LocalContext.current

    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) pendingCameraUri?.let(viewModel::onAvatarChange)
        pendingCameraUri = null
    }

    val exactAlarmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (viewModel.canScheduleExactAlarm()) viewModel.onApply(onDone)
        else viewModel.showError(R.string.profile_exact_alarm_required)
    }

    fun applyWithExactAlarmAccess() {
        if (viewModel.canScheduleExactAlarm()) {
            viewModel.onApply(onDone)
        } else {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.fromParts("package", context.packageName, null)
            )
            runCatching { exactAlarmLauncher.launch(intent) }
                .onFailure { viewModel.showError(R.string.profile_exact_alarm_required) }
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) applyWithExactAlarmAccess()
        else viewModel.showError(R.string.profile_notifications_required)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(viewModel::onAvatarChange) }

    var showChooser by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                })
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showChooser = true },
                contentAlignment = Alignment.Center
            ) {
                if (state.avatarUri.isNotBlank()) {
                    AsyncImage(
                        model = state.avatarUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, Modifier.size(48.dp))
                }
            }

            if (showChooser) {
                AlertDialog(
                    onDismissRequest = { showChooser = false },
                    title = { Text("Выбрать источник") },
                    text = {
                        Column {
                            TextButton(onClick = {
                                showChooser = false
                                runCatching {
                                    val uri = createTempUri(context)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                }.onFailure {
                                    pendingCameraUri = null
                                    viewModel.showError(R.string.profile_camera_unavailable)
                                }
                            }) { Text("Камера") }
                            TextButton(onClick = {
                                showChooser = false
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }) { Text("Галерея") }
                        }
                    },
                    confirmButton = {}
                )
            }

            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.job,
                onValueChange = viewModel::onJobChange,
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.resumeUrl,
                onValueChange = viewModel::onResumeChange,
                label = { Text("Ссылка на резюме") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.lessonTime,
                onValueChange = viewModel::onLessonTimeChange,
                label = { Text("Время любимой пары") },
                placeholder = { Text("HH:mm") },
                singleLine = true,
                isError = timeError != null,
                supportingText = timeError?.let { { Text(stringResource(it)) } },
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Default.Schedule, contentDescription = "Выбрать время")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (showTimePicker) {
                TimePickerDialog(
                    context = context,
                    initialHour = state.lessonTime.substringBefore(":").toIntOrNull() ?: 9,
                    initialMinute = state.lessonTime.substringAfter(":", "0").toIntOrNull() ?: 0,
                    onDismiss = { showTimePicker = false },
                    onConfirm = { hour, minute ->
                        viewModel.onLessonTimeChange("%02d:%02d".format(hour, minute))
                        showTimePicker = false
                    }
                )
            }


            error?.let {
                Text(stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        applyWithExactAlarmAccess()
                    }
                },
                enabled = canSave && !saving,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Готово") }
        }
    }
}

fun createTempUri(context: Context): Uri {
    val dir = File(context.cacheDir, "images").apply { mkdirs() }
    val file = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
