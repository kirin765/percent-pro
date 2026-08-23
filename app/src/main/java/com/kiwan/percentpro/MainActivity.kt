package com.kiwan.percentpro

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AdManager.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                PercentProApp()
            }
        }
    }
}

private fun activityOf(context: Context): Activity? = context as? Activity

private val moneyFmt = DecimalFormat("#,##0.##")
private val pctFmt = DecimalFormat("#,##0.##")

private fun parse(s: String): Double? = s.trim().replace(",", "").toDoubleOrNull()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PercentProApp() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { HistoryStore(ctx) }

    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringRes(R.string.tab_discount),
        stringRes(R.string.tab_percent),
        stringRes(R.string.tab_vat)
    )

    fun record(entry: String) {
        scope.launch { store.add(entry) }
        activityOf(ctx)?.let { AdManager.onResultAction(it) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringRes(R.string.app_name)) }) },
        bottomBar = { BannerAd() }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, title ->
                    Tab(
                        selected = tab == i,
                        onClick = {
                            tab = i
                            activityOf(ctx)?.let { AdManager.onResultAction(it) }
                        },
                        text = { Text(title) }
                    )
                }
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (tab) {
                    0 -> DiscountTab(::record)
                    1 -> PercentTab(::record)
                    else -> VatTab(::record)
                }
                Spacer(Modifier.height(8.dp))
                HistorySection(store)
            }
        }
    }
}

@Composable
private fun DiscountTab(record: (String) -> Unit) {
    var price by remember { mutableStateOf("") }
    var pct by remember { mutableStateOf("") }
    val p = parse(price)
    val r = parse(pct)
    val result = if (p != null && r != null) PercentEngine.discount(p, r) else null

    NumberField(price, { price = it }, stringRes(R.string.hint_list_price))
    NumberField(pct, { pct = it }, stringRes(R.string.hint_percent_off))
    ResultCard {
        if (result == null) {
            EmptyResult()
        } else {
            BigLine(stringRes(R.string.label_final_price), moneyFmt.format(result.finalPrice))
            SubLine(stringRes(R.string.label_saved), moneyFmt.format(result.saved))
        }
    }
    if (result != null) {
        val template = stringRes(R.string.hist_discount)
        SaveButton {
            record(template.format(moneyFmt.format(p), pctFmt.format(r), moneyFmt.format(result.finalPrice)))
        }
    }
}

@Composable
private fun PercentTab(record: (String) -> Unit) {
    var part by remember { mutableStateOf("") }
    var whole by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }

    val partN = parse(part)
    val wholeN = parse(whole)
    val portion = if (partN != null && wholeN != null) PercentEngine.percentOf(partN, wholeN) else null

    val fromN = parse(from)
    val toN = parse(to)
    val change = if (fromN != null && toN != null) PercentEngine.changeRate(fromN, toN) else null

    SectionTitle(stringRes(R.string.section_portion))
    NumberField(part, { part = it }, stringRes(R.string.hint_part))
    NumberField(whole, { whole = it }, stringRes(R.string.hint_whole))
    ResultCard {
        if (portion == null) EmptyResult()
        else BigLine(stringRes(R.string.label_percent), pctFmt.format(portion) + "%")
    }
    if (portion != null) {
        val template = stringRes(R.string.hist_percent)
        SaveButton {
            record(template.format(moneyFmt.format(partN), moneyFmt.format(wholeN), pctFmt.format(portion)))
        }
    }

    Spacer(Modifier.height(8.dp))
    SectionTitle(stringRes(R.string.section_change))
    NumberField(from, { from = it }, stringRes(R.string.hint_before))
    NumberField(to, { to = it }, stringRes(R.string.hint_after))
    ResultCard {
        if (change == null) {
            EmptyResult()
        } else {
            val key = if (change >= 0) R.string.label_increase else R.string.label_decrease
            BigLine(stringRes(key), pctFmt.format(kotlin.math.abs(change)) + "%")
        }
    }
    if (change != null) {
        val template = stringRes(R.string.hist_change)
        SaveButton {
            record(template.format(moneyFmt.format(fromN), moneyFmt.format(toN), pctFmt.format(change)))
        }
    }
}

@Composable
private fun VatTab(record: (String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    val a = parse(amount)
    val added = a?.let { PercentEngine.addVat(it) }
    val removed = a?.let { PercentEngine.removeVat(it) }

    NumberField(amount, { amount = it }, stringRes(R.string.hint_amount))

    SectionTitle(stringRes(R.string.section_vat_add))
    ResultCard {
        if (added == null) {
            EmptyResult()
        } else {
            BigLine(stringRes(R.string.label_gross), moneyFmt.format(added.gross))
            SubLine(stringRes(R.string.label_vat), moneyFmt.format(added.vat))
        }
    }

    SectionTitle(stringRes(R.string.section_vat_remove))
    ResultCard {
        if (removed == null) {
            EmptyResult()
        } else {
            BigLine(stringRes(R.string.label_net), moneyFmt.format(removed.net))
            SubLine(stringRes(R.string.label_vat), moneyFmt.format(removed.vat))
        }
    }
    if (added != null && removed != null) {
        val template = stringRes(R.string.hist_vat)
        SaveButton {
            record(template.format(moneyFmt.format(a), moneyFmt.format(added.gross), moneyFmt.format(removed.net)))
        }
    }
}

@Composable
private fun HistorySection(store: HistoryStore) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var history by remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(Unit) { store.flow.collect { history = it } }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle(stringRes(R.string.section_history))
        if (history.isNotEmpty()) {
            TextButton(onClick = { scope.launch { store.clear() } }) {
                Text(stringRes(R.string.action_clear))
            }
        }
    }
    if (history.isEmpty()) {
        Text(
            stringRes(R.string.history_empty),
            color = MaterialTheme.colorScheme.outline,
            fontSize = 14.sp
        )
    } else {
        history.forEach { line ->
            Card(Modifier.fillMaxWidth()) {
                Text(line, Modifier.padding(12.dp), fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun NumberField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultCard(content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) { content() }
    }
}

@Composable
private fun EmptyResult() {
    Text(
        stringRes(R.string.enter_values),
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.outline
    )
}

@Composable
private fun BigLine(label: String, value: String) {
    Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.outline)
    Text(value, fontSize = 40.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun SubLine(label: String, value: String) {
    Text("$label: $value", fontSize = 16.sp, fontWeight = FontWeight.Medium)
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(stringRes(R.string.action_save)) }
}

@Composable
private fun stringRes(id: Int): String = LocalContext.current.getString(id)
