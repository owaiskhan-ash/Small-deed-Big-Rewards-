package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HadithsData
import com.example.model.Hadith
import com.example.viewmodel.HadithViewModel
import kotlin.math.roundToInt

/**
 * In-reader "Aa" Appearance Bottom Sheet so readers can adjust typography,
 * theme, and display toggles instantly without leaving the current Hadith.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderAppearanceBottomSheet(
    viewModel: HadithViewModel,
    activeColor: Color,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val fontSizeOpt by viewModel.fontSize.collectAsState()
    val arabicSizeOpt by viewModel.arabicSize.collectAsState()
    val fontStyleOpt by viewModel.fontStyle.collectAsState()
    val lineHeightOpt by viewModel.lineHeight.collectAsState()
    val currentTheme by viewModel.theme.collectAsState()
    val showArabic by viewModel.showArabicEnabled.collectAsState()
    val showNarrator by viewModel.showNarratorEnabled.collectAsState()
    val autoRead by viewModel.autoReadEnabled.collectAsState()

    val fontSizes = listOf(14 to "Small", 16 to "Medium", 18 to "Large", 22 to "XL")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Reading Appearance",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Changes apply live to your reading view",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_appearance_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close appearance settings"
                    )
                }
            }

            // Theme selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "THEME",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val themes = listOf(
                        Triple("light", "Cream", Color(0xFFFAFAF8)),
                        Triple("white", "White", Color(0xFFFFFFFF)),
                        Triple("dark", "Dark", Color(0xFF141210)),
                        Triple("system", "Auto", MaterialTheme.colorScheme.surfaceVariant)
                    )
                    themes.forEach { (key, label, swatchColor) ->
                        val selected = currentTheme == key
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) activeColor.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { viewModel.updateTheme(key) }
                                .padding(vertical = 10.dp)
                                .testTag("reader_theme_$key"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (key == "dark") Color.White else activeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) activeColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            // Translation Font Size
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Translation Size",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${fontSizeOpt}sp",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = activeColor
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fontSizes.forEach { (sizeVal, label) ->
                        val selected = fontSizeOpt == sizeVal
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) activeColor
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                )
                                .clickable { viewModel.updateFontSize(sizeVal) }
                                .testTag("reader_font_size_$sizeVal"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Arabic Font Size
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Arabic Size",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${arabicSizeOpt}sp",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = activeColor
                    )
                }
                Slider(
                    value = arabicSizeOpt.toFloat(),
                    onValueChange = { viewModel.updateArabicSize(it.roundToInt()) },
                    valueRange = 18f..32f,
                    colors = SliderDefaults.colors(
                        activeTrackColor = activeColor,
                        thumbColor = activeColor
                    ),
                    modifier = Modifier.testTag("reader_arabic_size_slider")
                )
            }

            // Font Style & Line Height
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Font Style
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Font",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(3.dp)
                    ) {
                        listOf("sans" to "Sans", "serif" to "Serif").forEach { (key, label) ->
                            val selected = fontStyleOpt == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) activeColor else Color.Transparent)
                                    .clickable { viewModel.updateFontStyle(key) }
                                    .testTag("reader_font_style_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = if (key == "serif") FontFamily.Serif else FontFamily.SansSerif,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Line Spacing
                Column(
                    modifier = Modifier.weight(1.3f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Line Spacing",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(3.dp)
                    ) {
                        listOf("compact" to "Tight", "normal" to "Normal", "relaxed" to "Wide").forEach { (key, label) ->
                            val selected = lineHeightOpt == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) activeColor else Color.Transparent)
                                    .clickable { viewModel.updateLineHeight(key) }
                                    .testTag("reader_line_height_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            // Quick display toggles
            Column {
                TriggerOptionSwitchRow("Show Arabic Text", showArabic) {
                    viewModel.updateShowArabic(it)
                }
                TriggerOptionSwitchRow("Show Narrator", showNarrator) {
                    viewModel.updateShowNarrator(it)
                }
                TriggerOptionSwitchRow("Smart Auto-Mark as Read", autoRead) {
                    viewModel.updateAutoRead(it)
                }
            }
        }
    }
}

/**
 * Interactive Quick Jump Bottom Sheet triggered by tapping "X / 100" in the reader header.
 * Features a live 1..100 scrubber slider, chapter filter pills, and a direct jump list
 * with read/favorite indicators.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickJumpHadithBottomSheet(
    currentHadithId: Int,
    readHadiths: Set<Int>,
    favorites: Set<Int>,
    activeColor: Color,
    onSelectHadith: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allHadiths = HadithsData.hadiths
    val maxId = allHadiths.size.coerceAtLeast(1)

    var sliderValue by remember(currentHadithId) {
        mutableFloatStateOf(currentHadithId.coerceIn(1, maxId).toFloat())
    }
    var selectedChapterId by remember { mutableStateOf<Int?>(null) }

    val previewId = sliderValue.roundToInt().coerceIn(1, maxId)
    val previewHadith = remember(previewId) {
        allHadiths.firstOrNull { it.id == previewId } ?: allHadiths.first()
    }

    val displayedHadiths = remember(selectedChapterId) {
        if (selectedChapterId == null) allHadiths
        else allHadiths.filter { it.chapter == selectedChapterId }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Jump to Hadith",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${readHadiths.size} of $maxId read",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_quick_jump_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close quick jump"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Scrubber Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HADITH #$previewId • ${previewHadith.chapterName.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = getChapterColor(previewHadith.chapter),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = previewHadith.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onSelectHadith(previewId) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("quick_jump_go_button")
                        ) {
                            Text("Go", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        valueRange = 1f..maxId.toFloat(),
                        colors = SliderDefaults.colors(
                            activeTrackColor = activeColor,
                            thumbColor = activeColor
                        ),
                        modifier = Modifier.testTag("quick_jump_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Chapter quick-filter pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    val isAll = selectedChapterId == null
                    QuickJumpFilterChip(
                        label = "All ($maxId)",
                        selected = isAll,
                        accentColor = activeColor,
                        onClick = { selectedChapterId = null }
                    )
                }
                items(HadithsData.chapters, key = { it.id }) { chapter ->
                    val isSelected = selectedChapterId == chapter.id
                    QuickJumpFilterChip(
                        label = "Ch ${chapter.id}: ${chapter.rangeIds.first}–${chapter.rangeIds.last}",
                        selected = isSelected,
                        accentColor = getChapterColor(chapter.id),
                        onClick = { selectedChapterId = chapter.id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Direct Jump List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(displayedHadiths, key = { it.id }) { item ->
                    QuickJumpHadithRow(
                        hadith = item,
                        isCurrent = item.id == currentHadithId,
                        isRead = readHadiths.contains(item.id),
                        isFavorite = favorites.contains(item.id),
                        activeColor = activeColor,
                        onClick = { onSelectHadith(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickJumpFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickJumpHadithRow(
    hadith: Hadith,
    isCurrent: Boolean,
    isRead: Boolean,
    isFavorite: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val chapColor = getChapterColor(hadith.chapter)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isCurrent) activeColor.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
            )
            .border(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = if (isCurrent) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("quick_jump_item_${hadith.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isCurrent) activeColor else chapColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hadith.id.toString(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCurrent) Color.White else chapColor
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hadith.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = hadith.chapterName,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isFavorite) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Favorited",
                tint = Color(0xFFE11D48),
                modifier = Modifier.size(16.dp)
            )
        }

        if (isRead) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Read",
                tint = Color(0xFF059669),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
