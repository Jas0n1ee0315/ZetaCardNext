package io.github.hxfuxyy.zetacard.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hxfuxyy.zetacard.R
import io.github.hxfuxyy.zetacard.core.CropGeometry
import io.github.hxfuxyy.zetacard.core.TileColors
import io.github.hxfuxyy.zetacard.data.CardItem

/** Wallet 尚未回報原始底色時，預覽用的中性灰 */
private const val UNKNOWN_ORIGINAL = 0xFF5F6368.toInt()

/** 磚塊在選色器中顯示的顏色：自訂色，否則原始底色 */
fun CardItem.effectiveTileColor(): Int = when {
    tileColor != TileColors.NONE -> tileColor
    originalTileColor != TileColors.NONE -> originalTileColor
    else -> UNKNOWN_ORIGINAL
}

/**
 * [ZetaCardNext] 交通卡磚塊底色選擇器。
 *
 * <p>上方模擬 Wallet 的交通卡磚塊（底色加卡面縮圖），下方提供原始底色、預設顏色與色碼輸入。
 * 選 [TileColors.NONE] 代表恢復 Wallet 的原始底色。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TileColorDialog(card: CardItem, onDismiss: () -> Unit, onApply: (Int) -> Unit) {
    // selected 為 NONE 表示原始底色
    var selected by remember(card.id) { mutableIntStateOf(card.tileColor) }
    var hex by remember(card.id) { mutableStateOf(TileColors.format(card.tileColor)) }
    val original = if (card.originalTileColor != TileColors.NONE) card.originalTileColor else UNKNOWN_ORIGINAL
    val shown = if (selected == TileColors.NONE) original else selected
    val hexInvalid = hex.isNotBlank() && TileColors.parse(hex) == TileColors.NONE

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tile_color_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    stringResource(R.string.tile_color_message, cardTitle(card)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TilePreview(card, shown)
                val originalLabel = stringResource(R.string.tile_color_original)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Swatch(original, selected == TileColors.NONE, originalLabel, ring = true) {
                        selected = TileColors.NONE
                        hex = ""
                    }
                    TileColors.PRESETS.forEach { color ->
                        Swatch(color, selected == color, TileColors.format(color)) {
                            selected = color
                            hex = TileColors.format(color)
                        }
                    }
                }
                OutlinedTextField(
                    value = hex,
                    onValueChange = { value ->
                        hex = value.take(7)
                        val parsed = TileColors.parse(hex)
                        if (parsed != TileColors.NONE) selected = parsed
                    },
                    label = { Text(stringResource(R.string.tile_color_hex)) },
                    isError = hexInvalid,
                    supportingText = if (hexInvalid) {
                        { Text(stringResource(R.string.tile_color_invalid)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !hexInvalid,
                onClick = {
                    onDismiss()
                    if (selected != card.tileColor) onApply(selected)
                },
            ) { Text(stringResource(R.string.action_apply)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** 模擬 Wallet 交通卡磚塊：底色由上往下漸暗，中間放卡面縮圖 */
@Composable
private fun TilePreview(card: CardItem, argb: Int) {
    val base by animateColorAsState(Color(argb), label = "tileColor")
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(base, lerp(base, Color.Black, 0.35f))))
            .padding(horizontal = 56.dp, vertical = 18.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val design = card.hasCustom
        Artwork(
            file = if (design) card.custom else card.stock,
            revision = if (design) card.customRevision else card.stockRevision,
            placeholder = stringResource(R.string.placeholder_unavailable),
            caption = if (design) card.caption else null,
            shape = RoundedCornerShape(10.dp),
            borderColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth().aspectRatio(CropGeometry.CARD_RATIO),
        )
    }
}

@Composable
private fun Swatch(argb: Int, selected: Boolean, label: String, ring: Boolean = false, onClick: () -> Unit) {
    val color = Color(argb)
    val outline = MaterialTheme.colorScheme.outline
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (ring || selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else outline, CircleShape)
            .bouncyClickable(onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = null,
                tint = if (TileColors.isLight(argb)) Color.Black else Color.White,
                modifier = Modifier.size(20.dp),
            )
        } else if (ring) {
            Text("A", fontWeight = FontWeight.Bold, color = if (TileColors.isLight(argb)) Color.Black else Color.White)
        }
    }
}

/** 卡片編輯器上的底色按鈕：圓形色塊顯示目前底色 */
@Composable
fun TileColorButtonContent(card: CardItem) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(card.effectiveTileColor()))
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        )
        Text(stringResource(R.string.action_tile_color), maxLines = 1)
    }
}
