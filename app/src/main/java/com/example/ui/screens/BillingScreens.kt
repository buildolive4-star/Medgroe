package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 22: IPD Billing & Invoices Overview
@Composable
fun IpdBillingScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onViewInvoice: (String) -> Unit,
    onPayInvoice: (String) -> Unit,
    onOpenPaymentHistory: () -> Unit
) {
    val ipdInvoice = uiState.invoices.first()

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Billing & Payments",
                subtitle = "IPD & OPD Invoices",
                onBack = onBack,
                actions = {
                    TextButton(onClick = onOpenPaymentHistory) {
                        Text("History")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // IPD Summary Totals Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MediTealDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("IPD Bill Summary", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            StatusPill(
                                text = if (ipdInvoice.isPaid) "Fully Paid" else "Balance Due",
                                containerColor = if (ipdInvoice.isPaid) MediSuccess else MediWarning,
                                contentColor = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            BillSummaryCol("Total Bill", formatInr(ipdInvoice.totalAmountInr))
                            BillSummaryCol("Amount Paid", formatInr(ipdInvoice.paidAmountInr))
                            BillSummaryCol("Outstanding", formatInr(ipdInvoice.outstandingAmountInr))
                        }
                        if (!ipdInvoice.isPaid) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onPayInvoice(ipdInvoice.invoiceId) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MediTealDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("ipd_billing_pay_now")
                            ) {
                                Text("Pay Outstanding ${formatInr(ipdInvoice.outstandingAmountInr)} (Demo)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Itemized IPD Charges
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Itemized IPD Charges (${ipdInvoice.invoiceId})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    ipdInvoice.items.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${line.description} • ${line.quantityLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatInr(line.amountInr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        if (idx < ipdInvoice.items.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            // All Invoices List
            item {
                SectionHeader(
                    title = "All Hospital Invoices",
                    actionLabel = "Payment History",
                    onActionClick = onOpenPaymentHistory
                )
            }

            items(uiState.invoices, key = { it.invoiceId }) { inv ->
                MediCareCard(
                    onClick = { onViewInvoice(inv.invoiceId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${inv.invoiceId} • Due ${inv.dueDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(
                            text = if (inv.isPaid) "Paid" else "Due ${formatInr(inv.outstandingAmountInr)}",
                            containerColor = if (inv.isPaid) MediSuccessBg else MediWarningBg,
                            contentColor = if (inv.isPaid) MediSuccess else MediWarning
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onViewInvoice(inv.invoiceId) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("Invoice Details") }
                        if (!inv.isPaid) {
                            Button(
                                onClick = { onPayInvoice(inv.invoiceId) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Pay Now") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillSummaryCol(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// Screen 23: Invoice Details
@Composable
fun InvoiceDetailsScreen(
    invoice: Invoice,
    patient: PatientProfile,
    onBack: () -> Unit,
    onPayNow: () -> Unit,
    onDownloadInvoice: () -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Invoice Details", subtitle = invoice.invoiceId, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(invoice.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    StatusPill(
                        text = if (invoice.isPaid) "Paid" else "Pending",
                        containerColor = if (invoice.isPaid) MediSuccessBg else MediWarningBg,
                        contentColor = if (invoice.isPaid) MediSuccess else MediWarning
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                KeyValueRow("Invoice Number", invoice.invoiceId, boldValue = true)
                KeyValueRow("Billed To", "${patient.fullName} (${patient.patientId})")
                KeyValueRow("Department", invoice.department)
                KeyValueRow("Invoice Date", invoice.date)
                KeyValueRow("Due Date", invoice.dueDate)
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Charge Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                invoice.items.forEach { item ->
                    KeyValueRow("${item.category}\n${item.quantityLabel}", formatInr(item.amountInr), boldValue = true)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Total Bill", formatInr(invoice.totalAmountInr), boldValue = true)
                KeyValueRow("Amount Paid", formatInr(invoice.paidAmountInr), valueColor = MediSuccess, boldValue = true)
                KeyValueRow(
                    "Outstanding Balance",
                    formatInr(invoice.outstandingAmountInr),
                    valueColor = if (invoice.isPaid) MediSuccess else MediDanger,
                    boldValue = true
                )
            }

            if (!invoice.isPaid) {
                Button(
                    onClick = onPayNow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("invoice_pay_button")
                ) {
                    Text("Proceed to Pay ${formatInr(invoice.outstandingAmountInr)}")
                }
            }
            OutlinedButton(
                onClick = onDownloadInvoice,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download GST Tax Invoice PDF")
            }
        }
    }
}

// Screen 24: Payment Page (Demo Mode Only)
@Composable
fun PaymentPageScreen(
    invoice: Invoice,
    isLoading: Boolean,
    onBack: () -> Unit,
    onPayNow: (amountInr: Int, method: PaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }
    var upiId by remember { mutableStateOf("rohan.sharma@okhdfcbank") }
    var cardLast4 by remember { mutableStateOf("4532 8910 2201 7741") }
    var selectedBank by remember { mutableStateOf("HDFC Bank") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val payAmount = invoice.outstandingAmountInr.takeIf { it > 0 } ?: invoice.totalAmountInr

    Scaffold(
        topBar = { MediCareTopBar(title = "Secure Payment", subtitle = "Demo Mode • No Real Charge", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = MediWarningBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = MediWarning)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Demo Payment Gateway: Simulated checkout for MediCare prototype testing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MediNavy
                    )
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Payment Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Invoice Number", invoice.invoiceId, boldValue = true)
                KeyValueRow("Description", invoice.title)
                KeyValueRow("Payable Amount", formatInr(payAmount), valueColor = MediTeal, boldValue = true)
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Select Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                PaymentMethod.entries.forEach { method ->
                    val selected = selectedMethod == method
                    Surface(
                        onClick = { selectedMethod = method; errorMsg = null },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MediTealSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = { selectedMethod = method })
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(method.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                when (selectedMethod) {
                    PaymentMethod.UPI -> {
                        OutlinedTextField(
                            value = upiId,
                            onValueChange = { upiId = it; errorMsg = null },
                            label = { Text("Enter UPI ID") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    PaymentMethod.DEBIT_CARD, PaymentMethod.CREDIT_CARD -> {
                        OutlinedTextField(
                            value = cardLast4,
                            onValueChange = { cardLast4 = it; errorMsg = null },
                            label = { Text("Demo Card Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    PaymentMethod.NET_BANKING -> {
                        val banks = listOf("HDFC Bank", "ICICI Bank", "SBI", "Axis Bank")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            banks.forEach { bank ->
                                FilterChip(
                                    selected = selectedBank == bank,
                                    onClick = { selectedBank = bank },
                                    label = { Text(bank, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = {
                    if (selectedMethod == PaymentMethod.UPI && !upiId.contains("@")) {
                        errorMsg = "Please enter a valid UPI ID (e.g., name@upi)."
                    } else if ((selectedMethod == PaymentMethod.DEBIT_CARD || selectedMethod == PaymentMethod.CREDIT_CARD) && cardLast4.filter { it.isDigit() }.length < 12) {
                        errorMsg = "Enter a valid demo card number."
                    } else {
                        onPayNow(payAmount, selectedMethod)
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("payment_pay_now_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pay Now • ${formatInr(payAmount)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Screen 25: Payment Success
@Composable
fun PaymentSuccessScreen(
    payment: PaymentRecord,
    onViewHistory: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MediSuccessBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Payment Successful", tint = MediSuccess, modifier = Modifier.size(50.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Payment Successful!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Demo transaction recorded in your payment history.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(20.dp))

        MediCareCard(modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp)) {
            KeyValueRow("Transaction ID", payment.transactionId, valueColor = MediTeal, boldValue = true)
            KeyValueRow("Invoice Number", payment.invoiceId)
            KeyValueRow("Description", payment.invoiceTitle)
            KeyValueRow("Amount Paid", formatInr(payment.amountInr), valueColor = MediSuccess, boldValue = true)
            KeyValueRow("Payment Mode", payment.method.label)
            KeyValueRow("Date & Time", payment.date)
            KeyValueRow("Status", payment.status, valueColor = MediSuccess, boldValue = true)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onViewHistory,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("View Payment History") }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBackToDashboard,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text("Return to Dashboard") }
    }
}

// Screen 26: Payment History
@Composable
fun PaymentHistoryScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onDownloadReceipt: (String) -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Payment History", subtitle = "${uiState.payments.size} transactions", onBack = onBack) }
    ) { padding ->
        if (uiState.payments.isEmpty()) {
            EmptyStateView("No Payments Yet", "Your completed hospital transactions will appear here.")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.payments, key = { it.transactionId }) { pay ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pay.invoiceTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${pay.transactionId} • ${pay.method.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(pay.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatInr(pay.amountInr), style = MaterialTheme.typography.titleMedium, color = MediSuccess, fontWeight = FontWeight.Bold)
                                StatusPill(pay.status, MediSuccessBg, MediSuccess)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { onDownloadReceipt(pay.transactionId) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download Receipt")
                        }
                    }
                }
            }
        }
    }
}
