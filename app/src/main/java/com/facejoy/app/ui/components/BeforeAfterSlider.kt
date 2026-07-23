package com.facejoy.app.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.facejoy.app.ui.theme.NeonCyan
import com.facejoy.app.ui.theme.VoidBlack

@Composable
fun BeforeAfterSlider(
    beforeUri: Uri?,
    afterUri: Uri,
    modifier: Modifier = Modifier
) {
    var sliderPosition by remember { mutableStateOf(0.5f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(VoidBlack)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    val newPos = change.position.x / size.width
                    sliderPosition = newPos.coerceIn(0.05f, 0.95f)
                }
            }
    ) {
        // Transformed (After) Image - Full width background
        AsyncImage(
            model = afterUri,
            contentDescription = "Transformed Avatar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Original (Before) Image - Clipped to slider width
        if (beforeUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(sliderPosition)
                    .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
            ) {
                AsyncImage(
                    model = beforeUri,
                    contentDescription = "Original Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Vertical Divider line with indicator
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(sliderPosition)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(NeonCyan)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 14.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NeonCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.UnfoldMore,
                    contentDescription = "Drag slider",
                    tint = VoidBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Labels
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("ORIGINAL", color = Color.White, fontSize = 10.sp)
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("RECIPE EDIT", color = NeonCyan, fontSize = 10.sp)
        }
    }
}
