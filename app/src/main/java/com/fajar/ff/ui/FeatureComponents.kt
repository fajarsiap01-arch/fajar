package com.fajar.ff.ui

// Komponen reusable buat layar Features: FeatureCard, LabeledField, PillButton, BottomNav
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fajar.ff.ui.theme.Palette

enum class NavTab { FEATURES, HOME, PROFILE }

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Palette.CardBg)
            .border(1.dp, Palette.CardBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Palette.TextDim, fontSize = 12.sp)
            }
            trailing?.invoke()
        }
        content()
    }
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboard: KeyboardType = KeyboardType.Decimal
) {
    Column(modifier) {
        Text(label, color = Palette.TextDim, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text(placeholder, color = Palette.TextFaint) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Palette.Text,
                unfocusedTextColor = Palette.Text,
                focusedContainerColor = Palette.FieldBg,
                unfocusedContainerColor = Palette.FieldBg,
                focusedBorderColor = Palette.Red,
                unfocusedBorderColor = Palette.CardBorder,
                cursorColor = Palette.Red
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Palette.RedBtn else Palette.FieldBg
        ),
        border = if (primary) null else BorderStroke(1.dp, Palette.CardBorder)
    ) {
        Text(text, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun BottomNav(
    selected: NavTab,
    onFeatures: () -> Unit,
    onHome: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .padding(horizontal = 32.dp, vertical = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))
            .background(Palette.NavBg)
            .border(1.dp, Palette.CardBorder, RoundedCornerShape(40.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(Icons.Default.Tune, "Features", selected == NavTab.FEATURES, onFeatures, Modifier.weight(1.8f))
        NavItem(Icons.Default.Home, null, selected == NavTab.HOME, onHome, Modifier.weight(1f))
        NavItem(Icons.Default.Person, null, selected == NavTab.PROFILE, onProfile, Modifier.weight(1f))
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Row(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(if (selected) Palette.RedBtn else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = if (selected) Palette.Text else Palette.TextDim)
        if (selected && label != null) {
            Spacer(Modifier.width(8.dp))
            Text(label, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
