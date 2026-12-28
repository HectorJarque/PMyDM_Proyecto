package com.example.fbcv.ui.screens.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcv.R
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvGrey
import com.example.fbcv.ui.theme.FbcvOrange

@Composable
fun HomeScreen(
    onProfile: () -> Unit,
    onClubs: () -> Unit,
    onCompetitions: () -> Unit,
    onLive: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
    // Con poca altura (móvil girado) los tres accesos van en fila.
    val landscape = maxWidth > maxHeight
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(Modifier.padding(top = 6.dp), color = FbcvBlue)
        Box(
            modifier = Modifier.fillMaxWidth().height(88.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = FbcvGrey,
                border = BorderStroke(2.dp, FbcvOrange),
                modifier = Modifier.size(64.dp).clip(CircleShape).clickable(onClick = onProfile)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Perfil", tint = FbcvBlue)
                }
            }
        }
        HorizontalDivider(color = FbcvBlue)

        val blocks: @Composable (Modifier) -> Unit = { block ->
            HomeBlock("CLUBS", R.drawable.ic_ball, FbcvGrey, FbcvBlue, block, onClubs)
            HomeBlock("COMPETICIONES", R.drawable.ic_trophy, FbcvOrange, FbcvBlue, block, onCompetitions)
            HomeBlock("PARTIDOS EN DIRECTO", R.drawable.ic_live, FbcvBlue, FbcvOrange, block, onLive)
        }
        if (landscape) {
            Row(Modifier.fillMaxSize()) { blocks(Modifier.weight(1f).fillMaxHeight()) }
        } else {
            blocks(Modifier.weight(1f).fillMaxWidth())
        }
    }
    }
}

/** Franja diagonal de lado a lado con un círculo del mismo color y el rótulo debajo. */
@Composable
private fun HomeBlock(
    text: String,
    @DrawableRes icon: Int,
    color: Color,
    iconColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clipToBounds().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().drawBehind {
                val rise = size.width * 0.11f
                drawLine(
                    color = color,
                    start = Offset(0f, center.y + rise),
                    end = Offset(size.width, center.y - rise),
                    strokeWidth = 30.dp.toPx()
                )
            },
            contentAlignment = Alignment.Center
        ) {
            // El círculo se encoge si no cabe (pantallas pequeñas o en horizontal).
            BoxWithConstraints(
                Modifier.fillMaxSize().padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                val circle = minOf(104.dp, maxWidth, maxHeight)
                Box(
                    Modifier.size(circle).clip(CircleShape).background(color),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(icon), null, Modifier.size(circle * 0.42f), tint = iconColor)
                }
            }
        }
        Text(text, color = FbcvBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
    }
}
