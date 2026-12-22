package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.EgyptianVoiceCoach
import com.example.data.local.ChatMessageEntity
import com.example.data.model.UserProfile
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.EnergyAmberContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeContainer
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val quickCoachPrompts = listOf(
    "قولي ألعب إيه النهاردة وبأوزان كام؟",
    "نومي قليل ومجهد، ظبّط يومي",
    "سجلي شربت كوبايتين مية",
    "خلّي وقت الراحة 60 ثانية",
    "ابعتلي رسالة تشجيع دلوقتي",
    "حلّل أرقامي واقترح أزود إيه"
)

@Composable
fun AiCoachScreen(
    messages: List<ChatMessageEntity>,
    streamingPreview: String?,
    isGenerating: Boolean,
    errorMessage: String?,
    isLiveGeminiAvailable: Boolean,
    userProfile: UserProfile,
    todayFocusAr: String,
    prefilledPrompt: String?,
    onConsumePrefilledPrompt: () -> Unit,
    onSendMessage: (String, Bitmap?) -> Unit,
    onSendRecordsSummary: () -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onOpenPlanBuilder: () -> Unit = {},
    onReportInfo: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }
    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isUploadingRecord by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val voiceCoach = remember(context) { EgyptianVoiceCoach(context) }
    var speakingMessageId by remember { mutableLongStateOf(-1L) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    DisposableEffect(voiceCoach) {
        onDispose { voiceCoach.release() }
    }

    // Zero-permission Photo Picker for attaching workout/record/machine photos
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = decodeChatImage(context, uri)
                if (bmp != null) {
                    pendingBitmap = bmp
                } else {
                    onReportInfo("تعذّر قراءة الصورة المختارة، جرّب صورة تانية.")
                }
            }
        }
    }

    // Zero-permission system voice-to-text (Egyptian Arabic)
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
            }
        }
    }

    LaunchedEffect(isGenerating) {
        if (!isGenerating) isUploadingRecord = false
    }

    LaunchedEffect(prefilledPrompt) {
        if (!prefilledPrompt.isNullOrBlank()) {
            onSendMessage(prefilledPrompt, null)
            onConsumePrefilledPrompt()
        }
    }

    LaunchedEffect(messages.size, streamingPreview) {
        val total = messages.size + (if (streamingPreview != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top Coach Header
            Surface(
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NeonLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "الكوتش الذكي",
                                tint = OnNeonLime,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "الكوتش الذكي",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isLiveGeminiAvailable) NeonLimeContainer else EnergyAmberContainer
                                ) {
                                    Text(
                                        text = if (isLiveGeminiAvailable) "يشرف على تطبيقك" else "غير متصل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLiveGeminiAvailable) NeonLime else EnergyAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${userProfile.firstNameOrDefault} • ${userProfile.weightKg.toInt()} كجم • ${userProfile.heightCm.toInt()} سم • BMI ${String.format(Locale.US, "%.1f", userProfile.bmi)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                voiceCoach.stop()
                                speakingMessageId = -1L
                                onClearChat()
                            },
                            modifier = Modifier.testTag("clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "مسح المحادثة",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            if (!isLiveGeminiAvailable) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EnergyAmberContainer,
                    border = BorderStroke(1.dp, EnergyAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = EnergyAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "لتشغيل ردود Gemini المباشرة باللهجة المصرية، تأكد من الاتصال بالإنترنت. سجل المحادثات محفوظ أوفلاين.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Action Banners: Plan Builder + Upload My Records / PRs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonLime.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenPlanBuilder() }
                        .testTag("open_ai_plan_builder_from_coach")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = NeonLime, modifier = Modifier.size(18.dp))
                        Text(
                            text = "صمّم جدولي",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HydrationCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1.25f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isGenerating) {
                            isUploadingRecord = true
                            onSendRecordsSummary()
                        }
                        .testTag("upload_records_to_coach_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isUploadingRecord && isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = HydrationCyan
                            )
                            Text(
                                text = "جاري رفع السجلات...",
                                style = MaterialTheme.typography.labelMedium,
                                color = HydrationCyan,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.Default.EmojiEvents, null, tint = HydrationCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = "ارفع أرقامي للكوتش",
                                style = MaterialTheme.typography.labelLarge,
                                color = HydrationCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && streamingPreview == null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = NeonLime, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "إزيك يا ${userProfile.firstNameOrDefault}! جاهز نبدأ؟",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = NeonLime
                                    )
                                }
                                Text(
                                    text = "أنا مشرف على جدولك وسعراتك وأرقامك القياسية! ابعتلي سؤالك بالكتابة أو بالمايك، أو ارفعلي صورة جهاز/تمرين/ركورد، أو اضغط «ارفع أرقامي للكوتش» وهقولك بالظبط تلعب إيه النهاردة.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    val isThisSpeaking = speakingMessageId == msg.id
                    ChatBubble(
                        text = msg.text,
                        isUser = isUser,
                        isNotice = msg.isNotice,
                        isSpeaking = isThisSpeaking,
                        voiceStatus = if (isThisSpeaking) voiceStatus else null,
                        onSpeakToggle = if (!isUser && !msg.isNotice) {
                            {
                                if (isThisSpeaking) {
                                    voiceCoach.stop()
                                    speakingMessageId = -1L
                                    voiceStatus = null
                                } else {
                                    speakingMessageId = msg.id
                                    scope.launch {
                                        voiceCoach.speak(msg.text) { playing, status ->
                                            voiceStatus = status
                                            if (!playing && speakingMessageId == msg.id) {
                                                speakingMessageId = -1L
                                            }
                                        }
                                    }
                                }
                            }
                        } else null
                    )
                }

                if (streamingPreview != null) {
                    item(key = "streaming_bubble") {
                        ChatBubble(
                            text = streamingPreview,
                            isUser = false,
                            isNotice = !isLiveGeminiAvailable
                        )
                    }
                } else if (isGenerating) {
                    item(key = "thinking_indicator") {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(SurfaceElevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonLime
                            )
                            Text(
                                text = if (isUploadingRecord) "الكوتش بيراجع أرقامك وحالة عضلاتك..." else "الكوتش بيفكرلك في أحسن رد...",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Error Banner with Retry
            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorRedContainer,
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (lastFailedPrompt != null) {
                            TextButton(
                                onClick = {
                                    val p = lastFailedPrompt ?: return@TextButton
                                    onDismissError()
                                    onSendMessage(p, null)
                                }
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إعادة", color = ErrorRed)
                            }
                        }
                    }
                }
            }

            // Quick Egyptian Dialect Prompt Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickCoachPrompts) { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isGenerating) {
                                lastFailedPrompt = prompt
                                onSendMessage(prompt, null)
                            }
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Attached Image Preview Chip
            val attached = pendingBitmap
            if (attached != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        bitmap = attached.asImageBitmap(),
                        contentDescription = "صورة مرفقة",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = "تم إرفاق صورة — اضغط إرسال لتحليلها",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonLime,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { pendingBitmap = null }) {
                        Icon(Icons.Default.Close, contentDescription = "إزالة الصورة", tint = TextSecondary)
                    }
                }
            }

            // Message Input Bar with Photo Attach + Voice Mic + Send
            Surface(
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isGenerating,
                        modifier = Modifier.testTag("ai_attach_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "إرفاق صورة",
                            tint = if (pendingBitmap != null) NeonLime else TextSecondary
                        )
                    }

                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "اتكلم مع Nawar كوتش بالمصري...")
                            }
                            runCatching { speechLauncher.launch(intent) }
                                .onFailure {
                                    onReportInfo("الإملاء الصوتي غير متوفر على هذا الجهاز حاليًا.")
                                }
                        },
                        enabled = !isGenerating,
                        modifier = Modifier.testTag("ai_voice_input_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "التحدث بالميكروفون",
                            tint = HydrationCyan
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "اسأل الكوتش بالمصري...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = BorderSubtle,
                            focusedContainerColor = BgObsidian,
                            unfocusedContainerColor = BgObsidian
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )

                    val canSend = (inputText.isNotBlank() || pendingBitmap != null) && !isGenerating
                    Surface(
                        shape = CircleShape,
                        color = if (canSend) NeonLime else SurfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canSend) {
                                val toSend = inputText.trim().ifBlank { "حلّل الصورة دي وقولي رأيك يا كوتش." }
                                val img = pendingBitmap
                                inputText = ""
                                pendingBitmap = null
                                lastFailedPrompt = toSend
                                onSendMessage(toSend, img)
                            }
                            .testTag("ai_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال السؤال",
                                tint = if (canSend) OnNeonLime else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    text: String,
    isUser: Boolean,
    isNotice: Boolean = false,
    isSpeaking: Boolean = false,
    voiceStatus: String? = null,
    onSpeakToggle: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 4.dp else 18.dp,
                bottomEnd = if (isUser) 18.dp else 4.dp
            ),
            color = when {
                isUser -> NeonLime
                isNotice -> EnergyAmberContainer
                else -> SurfaceElevated
            },
            border = when {
                isUser -> null
                isNotice -> BorderStroke(1.dp, EnergyAmber.copy(alpha = 0.45f))
                else -> BorderStroke(1.dp, BorderSubtle)
            },
            modifier = Modifier.widthIn(max = 315.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) OnNeonLime else TextPrimary,
                    fontWeight = if (isUser) FontWeight.Medium else FontWeight.Normal
                )
                if (onSpeakToggle != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSpeakToggle() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) "إيقاف الصوت" else "اسمع بصوت مصري",
                            tint = if (isSpeaking) ErrorRed else NeonLime,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isSpeaking) (voiceStatus ?: "إيقاف") else "اسمع بصوت مصري",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSpeaking) ErrorRed else NeonLime
                        )
                    }
                }
            }
        }
    }
}

private suspend fun decodeChatImage(context: android.content.Context, uri: Uri): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.applicationContext.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = 1024
            val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (largest / (sample * 2) >= maxDim) sample *= 2
            val raw = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null

            val orientation = resolver.openInputStream(uri)?.use {
                runCatching {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees != 0f) {
                val matrix = Matrix().apply { postRotate(degrees) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                    .also { if (it !== raw) raw.recycle() }
            } else raw
        }.getOrNull()
    }
