package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BillStatus
import com.example.data.model.CustomerSubscriber
import com.example.data.model.IspPackage
import com.example.data.model.TeamWorkspace
import com.example.ui.theme.SkynetEmerald
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun BillingCustomersScreen(
    workspace: TeamWorkspace,
    customers: List<CustomerSubscriber>,
    packages: List<IspPackage>,
    isAdmin: Boolean,
    onSaveCustomer: (
        customerId: String?,
        name: String,
        phone: String,
        area: String,
        packageName: String,
        monthlyFeeBdt: Long,
        billingDay: Long,
        billStatus: BillStatus
    ) -> Unit,
    onToggleBillStatus: (CustomerSubscriber) -> Unit,
    onRecordReminderSent: (customerId: String) -> Unit,
    onDeleteCustomer: (customerId: String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<BillStatus?>(null) }
    var showCreateCustomer by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerSubscriber?>(null) }

    val dueList = remember(customers) {
        customers.filter { BillStatus.fromRaw(it.billStatus) == BillStatus.DUE }
    }
    val paidList = remember(customers) {
        customers.filter { BillStatus.fromRaw(it.billStatus) == BillStatus.PAID }
    }
    val dueAmount = remember(dueList) { dueList.sumOf { it.monthlyFeeBdt } }
    val paidAmount = remember(paidList) { paidList.sumOf { it.monthlyFeeBdt } }

    val filteredCustomers = remember(customers, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase()
        customers.filter { cust ->
            val statusOk = statusFilter == null || BillStatus.fromRaw(cust.billStatus) == statusFilter
            val searchOk = q.isEmpty() ||
                cust.name.lowercase().contains(q) ||
                cust.phone.lowercase().contains(q) ||
                cust.area.lowercase().contains(q)
            statusOk && searchOk
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showCreateCustomer = true },
                    modifier = Modifier.testTag("add_customer_fab"),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "নতুন গ্রাহক যোগ করুন")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Billing Summary Row
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "বকেয়া বিল (${dueList.size} জন)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "৳$dueAmount",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "আদায় হয়েছে (${paidList.size} জন)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "৳$paidAmount",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Search & Filter
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("গ্রাহকের নাম, ফোন বা এলাকা খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_search_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("সবাই (${customers.size})") }
                        )
                        FilterChip(
                            selected = statusFilter == BillStatus.DUE,
                            onClick = {
                                statusFilter = if (statusFilter == BillStatus.DUE) null else BillStatus.DUE
                            },
                            label = { Text("বকেয়া (${dueList.size})") }
                        )
                        FilterChip(
                            selected = statusFilter == BillStatus.PAID,
                            onClick = {
                                statusFilter = if (statusFilter == BillStatus.PAID) null else BillStatus.PAID
                            },
                            label = { Text("পরিশোধিত (${paidList.size})") }
                        )
                    }
                }
            }

            if (filteredCustomers.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "কোনো গ্রাহক যোগ করা হয়নি",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "'+' বাটনে ক্লিক করে গ্রাহক যোগ করুন এবং ১ ক্লিকে WhatsApp-এ ইন্টারনেট বিলের রিমাইন্ডার পাঠান।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredCustomers, key = { it.id }) { customer ->
                    val isDue = BillStatus.fromRaw(customer.billStatus) == BillStatus.DUE
                    val reminderText = remember(customer, workspace) {
                        ExternalIntents.buildBillReminderMessage(customer, workspace)
                    }

                    Card(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = listOf(customer.phone, customer.area)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = if (isDue) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        SkynetEmerald.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isDue) "বকেয়া" else "পরিশোধিত",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isDue) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            SkynetEmerald
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${customer.packageName} • প্রতি মাসের ${customer.billingDay} তারিখ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "৳${customer.monthlyFeeBdt}/মাস",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (customer.lastRemindedAt != null) {
                                val fmt = remember {
                                    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                                }
                                Text(
                                    text = "শেষ রিমাইন্ডার পাঠানো হয়েছে: ${fmt.format(customer.lastRemindedAt.toDate())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkynetEmerald
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        onRecordReminderSent(customer.id)
                                        ExternalIntents.openWhatsAppChat(
                                            context = context,
                                            phone = customer.phone,
                                            message = reminderText
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("send_bill_reminder_${customer.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SkynetEmerald),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("WA বিল রিমাইন্ডার", style = MaterialTheme.typography.labelMedium)
                                }

                                OutlinedButton(
                                    onClick = { onToggleBillStatus(customer) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDue) Icons.Filled.CheckCircle else Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = if (isDue) "পেইড করুন" else "বকেয়া করুন",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = { ExternalIntents.dialPhone(context, customer.phone) }
                                ) {
                                    Icon(Icons.Filled.Call, contentDescription = "কল করুন", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = {
                                        onRecordReminderSent(customer.id)
                                        ExternalIntents.shareText(context, "বিল রিমাইন্ডার শেয়ার করুন", reminderText)
                                    }
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = "রিমাইন্ডার শেয়ার করুন")
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { editingCustomer = customer }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "এডিট করুন")
                                    }
                                    IconButton(onClick = { onDeleteCustomer(customer.id) }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "মুছে ফেলুন",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCreateCustomer || editingCustomer != null) {
        CustomerEditorDialog(
            existing = editingCustomer,
            packages = packages,
            onDismiss = {
                showCreateCustomer = false
                editingCustomer = null
            },
            onSave = { name, phone, area, pkgName, fee, day, status ->
                onSaveCustomer(editingCustomer?.id, name, phone, area, pkgName, fee, day, status)
                showCreateCustomer = false
                editingCustomer = null
            }
        )
    }
}

@Composable
private fun CustomerEditorDialog(
    existing: CustomerSubscriber?,
    packages: List<IspPackage>,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        area: String,
        packageName: String,
        fee: Long,
        billingDay: Long,
        status: BillStatus
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var area by remember { mutableStateOf(existing?.area ?: "") }
    var packageName by remember {
        mutableStateOf(existing?.packageName ?: packages.firstOrNull()?.name ?: "২০ Mbps")
    }
    var feeText by remember {
        mutableStateOf(existing?.monthlyFeeBdt?.toString() ?: packages.firstOrNull()?.priceBdt?.toString() ?: "500")
    }
    var dayText by remember { mutableStateOf(existing?.billingDay?.toString() ?: "5") }
    var billStatus by remember {
        mutableStateOf(existing?.let { BillStatus.fromRaw(it.billStatus) } ?: BillStatus.DUE)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "নতুন গ্রাহক যোগ করুন" else "গ্রাহকের তথ্য আপডেট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("গ্রাহকের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp / মোবাইল নম্বর *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("এলাকা / বাসা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (packages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(packages, key = { it.id }) { pkg ->
                            FilterChip(
                                selected = packageName == pkg.name,
                                onClick = {
                                    packageName = pkg.name
                                    feeText = pkg.priceBdt.toString()
                                },
                                label = { Text("${pkg.speedMbps}M (৳${pkg.priceBdt})") }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("মাসিক বিল (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("বিলের তারিখ (১-৩১)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BillStatus.entries.forEach { st ->
                        FilterChip(
                            selected = billStatus == st,
                            onClick = { billStatus = st },
                            label = { Text(st.labelBn) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fee = feeText.toLongOrNull() ?: 500L
                    val day = (dayText.toLongOrNull() ?: 5L).coerceIn(1L, 31L)
                    if (name.isNotBlank() && phone.isNotBlank() && packageName.isNotBlank()) {
                        onSave(name, phone, area, packageName, fee, day, billStatus)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank() && packageName.isNotBlank()
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
