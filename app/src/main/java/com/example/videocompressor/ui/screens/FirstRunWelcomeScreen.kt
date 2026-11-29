package com.example.videocompressor.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.videocompressor.R
import com.example.videocompressor.ui.theme.Champagne
import com.example.videocompressor.ui.theme.Ivory
import com.example.videocompressor.ui.theme.Navy
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay

@Composable
fun FirstRunWelcomeScreen(onFinished: () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            view.context.findActivity()?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        delay(2_200L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val goldStroke = Stroke(width = 4.dp.toPx())

            val topWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.12f)
                cubicTo(w * 0.77f, h * 0.22f, w * 0.35f, h * 0.12f, 0f, h * 0.34f)
                close()
            }
            drawPath(topWave, Navy)
            val topEdge = Path().apply {
                moveTo(w, h * 0.12f)
                cubicTo(w * 0.77f, h * 0.22f, w * 0.35f, h * 0.12f, 0f, h * 0.34f)
            }
            drawPath(topEdge, Champagne, style = goldStroke)

            val bottomWave = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.19f, h * 0.70f, w * 0.51f, h * 0.87f, w, h * 0.74f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(bottomWave, Navy)
            val bottomEdge = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.19f, h * 0.70f, w * 0.51f, h * 0.87f, w, h * 0.74f)
            }
            drawPath(bottomEdge, Champagne, style = goldStroke)
        }

        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val logoSize = (maxWidth * 0.39f).coerceIn(112.dp, 154.dp)
            val topPadding = maxHeight * 0.22f
            val bottomPadding = maxHeight * 0.055f
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 30.dp)
                    .padding(top = topPadding, bottom = bottomPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(logoSize)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 37.sp
                    ),
                    color = Navy,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.splash_tagline),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = Navy.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.weight(1f))
                CircularProgressIndicator(
                    modifier = Modifier.size(38.dp),
                    color = Champagne,
                    trackColor = Ivory.copy(alpha = 0.25f),
                    strokeWidth = 3.dp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.splash_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ivory,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StartupLoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(Ivory),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(84.dp)
            )
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Champagne,
                trackColor = Navy.copy(alpha = 0.12f),
                strokeWidth = 3.dp
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current != null) {
        if (current is Activity) return current
        current = (current as? ContextWrapper)?.baseContext
    }
    return null
}
