package ir.ghestyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight

data class Loan(val title: String, val bank: String, val installment: Long, val due: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GhestYarApp() }
    }
}

@Composable
fun GhestYarApp() {
    var loans by remember { mutableStateOf(listOf<Loan>()) }
    var showAdd by remember { mutableStateOf(false) }
    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(
                floatingActionButton = { FloatingActionButton(onClick = { showAdd = true }) { Text("+") } }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                    Text("قسط‌یار", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("مدیریت اقساط و یادآوری پرداخت‌ها")
                    Spacer(Modifier.height(20.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("تعداد وام‌های ثبت‌شده: ${loans.size}")
                            Text("مجموع مبلغ قسط‌ها: ${loans.sumOf { it.installment }} تومان")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("وام‌های من", style = MaterialTheme.typography.titleLarge)
                    if (loans.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("هنوز وامی ثبت نکرده‌اید. برای افزودن وام، دکمه + را بزنید.")
                        }
                    } else {
                        LazyColumn { items(loans) { loan ->
                            ListItem(
                                headlineContent = { Text(loan.title) },
                                supportingContent = { Text("${loan.bank} • قسط ${loan.installment} تومان • سررسید ${loan.due}") }
                            )
                            HorizontalDivider()
                        } }
                    }
                }
            }
            if (showAdd) {
                AddLoanDialog(
                    onDismiss = { showAdd = false },
                    onSave = { loan -> loans = loans + loan; showAdd = false }
                )
            }
        }
    }
}

@Composable
fun AddLoanDialog(onDismiss: () -> Unit, onSave: (Loan) -> Unit) {
    var title by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن وام") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("نام وام") }, singleLine = true)
                OutlinedTextField(bank, { bank = it }, label = { Text("نام بانک") }, singleLine = true)
                OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("مبلغ هر قسط (تومان)") }, singleLine = true)
                OutlinedTextField(due, { due = it }, label = { Text("تاریخ اولین قسط (مثلاً ۱۴۰۵/۰۱/۱۵)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amount.toLongOrNull()
                if (title.isNotBlank() && bank.isNotBlank() && value != null && due.isNotBlank()) {
                    onSave(Loan(title.trim(), bank.trim(), value, due.trim()))
                }
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
