package com.luisdev.divisape.presentation.ui.screens.convert

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.luisdev.divisape.presentation.ui.theme.PrimaryBlue
import com.luisdev.divisape.presentation.ui.theme.TextGray
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertScreen(
    viewModel: ConvertViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }
    var selectingForFrom by remember { mutableStateOf(true) }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(state.currencies.toList()) { (code, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectingForFrom) {
                                    viewModel.onFromCurrencyChange(code)
                                } else {
                                    viewModel.onToCurrencyChange(code)
                                }
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        showSheet = false
                                    }
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlagImage(code = code, size = 32.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = code, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = name, color = TextGray, fontSize = 14.sp)
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF1F3F4))
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                CurrencyCard(
                    label = "De",
                    currencyCode = state.fromCurrency,
                    amount = state.fromAmount,
                    isSource = true,
                    onClick = {
                        selectingForFrom = true
                        showSheet = true
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CurrencyCard(
                    label = "A",
                    currencyCode = state.toCurrency,
                    amount = state.toAmount,
                    isSource = false,
                    amountColor = PrimaryBlue,
                    onClick = {
                        selectingForFrom = false
                        showSheet = true
                    }
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-4).dp)
                    .size(44.dp),
                shape = CircleShape,
                color = PrimaryBlue,
                shadowElevation = 2.dp,
                onClick = { viewModel.onSwapCurrencies() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.SwapVert,
                        contentDescription = "Swap",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        InfoRow(label = "Tipo de Cambio", value = "1 ${state.fromCurrency} = ${state.currentRate} ${state.toCurrency}")

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        }

        state.error?.let {
            Text(it, color = Color.Red, modifier = Modifier.padding(8.dp), fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        NumericKeypad(onKeyClick = { key ->
            if (key == "delete") {
                if (state.fromAmount.isNotEmpty()) {
                    viewModel.onAmountChange(state.fromAmount.dropLast(1))
                }
            } else {
                if (key == "." && state.fromAmount.contains(".")) return@NumericKeypad
                viewModel.onAmountChange(state.fromAmount + key)
            }
        })

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CurrencyCard(
    label: String,
    currencyCode: String,
    amount: String,
    isSource: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    amountColor: Color = Color.Black
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE8EAED), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = TextGray, fontSize = 14.sp)
                Text(currencyCode, color = if (isSource) TextGray else PrimaryBlue, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE8EAED), RoundedCornerShape(8.dp))
                        .clickable { onClick() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    FlagImage(code = currencyCode, size = 24.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(currencyCode, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }

                Text(
                    text = amount,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun FlagImage(code: String, size: Dp) {
    val countryCode = when (code) {
        "EUR" -> "eu"
        "USD" -> "us"
        "GBP" -> "gb"
        "JPY" -> "jp"
        "AUD" -> "au"
        "CAD" -> "ca"
        "CHF" -> "ch"
        else -> code.take(2).lowercase()
    }
    AsyncImage(
        model = "https://flagcdn.com/w80/$countryCode.png",
        contentDescription = "Flag of $code",
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.LightGray),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextGray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Composable
fun NumericKeypad(onKeyClick: (String) -> Unit) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "delete")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        keys.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    KeypadButton(
                        text = if (key == "delete") "" else key,
                        icon = if (key == "delete") painterResource(R.drawable.ic_input_delete) else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onKeyClick(key) }
                    )
                }
            }
        }
    }
}

@Composable
fun KeypadButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8F9FA)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = "Delete")
            } else {
                Text(text, fontSize = 24.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
