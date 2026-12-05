package com.hermes.android.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.core.model.MediaAttachment

/**
 * The chat input surface.
 *
 * Layout follows a three-band composer: a horizontally scrollable context chip strip, a bare
 * text field, then an action row with "+" on the left and mic / send on the right. Everything
 * lives inside one outlined, rounded card so the transcript reads as scrolling behind it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatComposer(
    composerText: String,
    onComposerTextChange: (String) -> Unit,
    pendingAttachments: List<MediaAttachment>,
    onRemoveAttachment: (MediaAttachment) -> Unit,
    isRunning: Boolean,
    modelLabel: String,
    profileLabel: String,
    onSubmit: () -> Unit,
    onStop: () -> Unit,
    onOpenSlash: () -> Unit,
    onPickImage: () -> Unit,
    onOpenModel: () -> Unit,
    onVoice: () -> Unit,
) {
    val p = HermesColors
    val canSend = composerText.isNotBlank() || pendingAttachments.isNotEmpty()

    Column(modifier = Modifier.fillMaxWidth()) {

        // ---- context chips: a separate segmented bar above the input card ----
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(p.secondaryBg.copy(alpha = 0.85f))
                .height(38.dp)
                .horizontalScroll(rememberScrollState()),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClick = onOpenModel)
                    .padding(start = 12.dp, end = 8.dp),
            ) {
                Text(
                    "Model",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.primaryText,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Rounded.ExpandMore,
                    contentDescription = "Choose model",
                    tint = p.secondaryText,
                    modifier = Modifier.size(15.dp),
                )
            }

            ChipRule()

            Text(
                modelLabel,
                fontSize = 13.5.sp,
                color = p.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp).widthIn(max = 180.dp),
            )

            ChipRule()

            Text(
                profileLabel,
                fontSize = 13.5.sp,
                color = p.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp).widthIn(max = 120.dp),
            )
        }

        // ---- the input card: filled surface, no border ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(p.secondaryBg.copy(alpha = 0.55f)),
        ) {
            // ---- pending attachments ----
            AnimatedVisibility(visible = pendingAttachments.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(top = 10.dp),
                ) {
                    pendingAttachments.forEach { att ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.cardBg)
                                .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                        ) {
                            Icon(
                                Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = p.secondaryText,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                att.fileName,
                                fontSize = 12.sp,
                                color = p.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 130.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveAttachment(att) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove attachment",
                                    tint = p.secondaryText,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            // ---- the field ----
            BasicTextField(
                value = composerText,
                onValueChange = onComposerTextChange,
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = p.primaryText,
                ),
                cursorBrush = SolidColor(p.accent),
                maxLines = 6,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                decorationBox = { inner ->
                    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp)) {
                        if (composerText.isEmpty()) {
                            Text(
                                text = if (isRunning) "Steer the running turn, or /stop" else "Ask anything...",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = p.tertiaryText,
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
            )

            // ---- actions: + on the left, mic then send on the right ----
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 10.dp, bottom = 8.dp, top = 2.dp),
            ) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).clickable(enabled = !isRunning, onClick = onPickImage),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Attach image",
                        tint = if (isRunning) p.tertiaryText else p.primaryText.copy(alpha = 0.85f),
                        modifier = Modifier.size(23.dp),
                    )
                }

                Spacer(Modifier.weight(1f))

                if (isRunning) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(p.danger)
                            .clickable(onClick = onStop),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                }

                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onVoice),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Mic,
                        contentDescription = "Voice input",
                        tint = p.primaryText.copy(alpha = 0.85f),
                        modifier = Modifier.size(21.dp),
                    )
                }

                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (canSend) p.accent else p.primaryText.copy(alpha = 0.13f))
                        .clickable(enabled = canSend, onClick = onSubmit),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.ArrowUpward,
                        contentDescription = "Send",
                        tint = if (canSend) Color.White else p.secondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipRule() {
    val p = HermesColors
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(16.dp)
            .background(p.border.copy(alpha = 0.75f))
    )
}
