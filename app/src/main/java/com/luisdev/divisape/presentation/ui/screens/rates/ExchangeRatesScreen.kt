package com.luisdev.divisape.presentation.ui.screens.rates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.luisdev.divisape.presentation.ui.theme.CardBorder
import com.luisdev.divisape.presentation.ui.theme.LightGrayBackground
import com.luisdev.divisape.presentation.ui.theme.TextGray
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeRatesScreen(
    viewModel: RatesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        BaseCurrencyCard(
            baseCurrency = state.baseCurrency,
            amount = state.amount,
            currencies = state.currencies,
            onAmountChange = { viewModel.onAmountChange(it) },
            onCurrencyChange = { viewModel.onCurrencyChange(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Últimas Conversiones",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.error?.let {
            Text(it, color = Color.Red, modifier = Modifier.padding(8.dp))
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(state.rates.toList()) { (code, rate) ->
                if(state.baseCurrency != code) {
                    val baseAmount = state.amount.toDoubleOrNull() ?: 0.0
                    val convertedAmount = baseAmount * rate
                    ConversionItem(
                        ConversionData(
                            code = code,
                            name = viewModel.getCurrencyName(code),
                            symbol = getCurrencySymbol(code),
                            amount = String.format(Locale.US, "%,.2f", convertedAmount),
                            rate = "1 ${state.baseCurrency} = $rate $code",
                            rateColor = if (rate > 1) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                        )
                    )
                }
            }
        }
    }
}

data class ConversionData(
    val code: String,
    val name: String,
    val symbol: String,
    val amount: String,
    val rate: String,
    val rateColor: Color
)

@Composable
fun ConversionItem(data: ConversionData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE8EAED), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlagImage(code = data.code, size = 40.dp)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(data.code, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    if (data.symbol.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F3F4), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(data.symbol, fontSize = 10.sp, color = TextGray)
                        }
                    }
                }
                Text(data.name, color = TextGray, fontSize = 12.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(data.amount, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(data.rate, color = data.rateColor, fontSize = 11.sp)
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

fun getCurrencySymbol(code: String): String {
    return when (code) {
        "EUR" -> "€"
        "GBP" -> "£"
        "JPY" -> "¥"
        "CAD" -> "$"
        "AUD" -> "$"
        "CHF" -> "Fr"
        "USD" -> "$"
        else -> ""
    }
}

@Composable
fun BaseCurrencyCard(
    baseCurrency: String,
    amount: String,
    currencies: Map<String, String>,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Moneda", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8F9FA), RoundedCornerShape(8.dp))
                        .clickable { expanded = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlagImage(code = baseCurrency, size = 24.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "$baseCurrency - ${currencies[baseCurrency] ?: ""}",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = TextGray
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    currencies.forEach { (code, name) ->
                        DropdownMenuItem(
                            text = { 
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FlagImage(code = code, size = 20.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("$code - $name")
                                }
                            },
                            onClick = {
                                onCurrencyChange(code)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Monto", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            TextField(
                value = amount,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() || it == '.' }) {
                        onAmountChange(newValue)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = LightGrayBackground,
                    unfocusedContainerColor = LightGrayBackground,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )
        }
    }
}
