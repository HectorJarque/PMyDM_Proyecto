package com.example.fbcv.ui.screens.clubs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvGrey
import com.example.fbcv.ui.theme.FbcvOrange

/** Escudo provisional: la inicial del nombre (los datos aún no traen imágenes). */
@Composable
fun Crest(name: String, size: Dp = 56.dp) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(2.dp, FbcvOrange),
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            val initial = name.removePrefix("CB ").take(1).uppercase()
            Text(initial, color = FbcvBlue, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        color = FbcvBlue,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        modifier = Modifier.fillMaxWidth().background(FbcvGrey).padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

@Composable
fun Message(text: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text, textAlign = TextAlign.Center)
        if (onRetry != null) {
            TextButton(onClick = onRetry) { Text("Reintentar", color = FbcvOrange) }
        }
    }
}

@Composable
fun Spinner() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = FbcvOrange)
    }
}

/** Pinta [content] cuando los datos llegan; mientras, la carga o el error. */
@Composable
fun <T> LoadContent(load: Load<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (load) {
        Load.Loading -> Spinner()
        is Load.Error -> Message(load.message, onRetry)
        is Load.Ready -> content(load.data)
    }
}
