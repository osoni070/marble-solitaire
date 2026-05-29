package com.marblesolitaire.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marblesolitaire.ui.theme.AccentP1
import com.marblesolitaire.ui.theme.AccentP2
import com.marblesolitaire.ui.theme.CandyColors
import com.marblesolitaire.ui.theme.TextMuted
import com.marblesolitaire.ui.theme.TextPrimary

/** Name-entry screen. Calls [onStart] with the two (possibly defaulted) names. */
@Composable
fun SetupScreen(
    defaultName1: String,
    defaultName2: String,
    onStart: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name1 by rememberSaveable(defaultName1) { mutableStateOf(defaultName1) }
    var name2 by rememberSaveable(defaultName2) { mutableStateOf(defaultName2) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MarbleRow()

        Text(
            text = "Marble",
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 46.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Solitaire",
            color = AccentP1,
            fontWeight = FontWeight.Black,
            fontSize = 46.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "🎯 Two-Player Duel",
            color = TextMuted,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 36.dp)
        )

        NameField(value = name1, onValueChange = { name1 = it }, label = "Player 1", accent = AccentP1)
        NameField(
            value = name2,
            onValueChange = { name2 = it },
            label = "Player 2",
            accent = AccentP2,
            imeAction = ImeAction.Done,
            modifier = Modifier.padding(top = 14.dp)
        )

        Button(
            onClick = { onStart(name1, name2) },
            modifier = Modifier
                .padding(top = 32.dp)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .height(58.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF36C76F),
                contentColor = Color.White
            )
        ) {
            Text("▶  Play", fontWeight = FontWeight.Black, fontSize = 19.sp)
        }

        Text(
            text = "Take turns jumping marbles — each jump you make is yours. " +
                "When no moves are left, the most marbles wins!",
            color = TextMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

/** A cheerful row of candy marbles as a header decoration. */
@Composable
private fun MarbleRow() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(bottom = 18.dp)
    ) {
        CandyColors.forEach { c ->
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.9f), c),
                            radius = 38f
                        )
                    )
            )
        }
    }
}

@Composable
private fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    accent: Color,
    imeAction: ImeAction = ImeAction.Next,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = TextMuted.copy(alpha = 0.4f),
            focusedLabelColor = accent,
            unfocusedLabelColor = TextMuted,
            cursorColor = accent,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        )
    )
}
