package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AutoReplyLogEntry
import com.example.data.model.BillStatus
import com.example.data.model.CustomerSubscriber
import com.example.data.model.SupportTicket
import com.example.data.model.TeamWorkspace
import com.example.data.model.TicketStatus
import com.example.ui.theme.SkynetCyanBright
import com.example.ui.theme.SkynetEmerald
import com.example.ui.theme.SkynetNavy
import com.example.ui.theme.SkynetSkyDeep
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AutoReplyHomeScreen(
    workspace: TeamWorkspace,
    isAdmin: Boolean,
    isNotificationAccessEnabled: Boolean,
    tickets: List<SupportTicket>,
    customers: List<CustomerSubscriber>,
    logs: List<AutoReplyLogEntry>,
    totalReplyCount: Long,
    lastSimulatedReply: String?,
    onSaveSettings: (
        businessName: String,
        whatsappNumber: String,
        paymentNumber: String,
        facebookPageUrl: String,
        welcomeMessage: String,
        autoReplyEnabled: Boolean,
        replyWhatsAppBusiness: Boolean,
        replyWhatsAppPersonal: Boolean,
        cooldownSeconds: Long,
        installationFee: Long,
        packageReplyMessage: String,
        issueReplyMessage: String,
        newConnectionReplyMessage: String,
        billingReplyMessage: String,
        callbackReplyMessage: String,
        closingReplyMessage: String,
        feedbackReplyMessage: String
    ) -> Unit,
    onSimulateMessage: (sender: String, text: String) -> Unit,
    onOpenTicketsTab: () -> Unit,
    onClearLogs: () -> Unit
) {
    val context = LocalContext.current
    var welcomeMessage by remember(workspace.id) { mutableStateOf(workspace.welcomeMessage) }
    var packageReplyMessage by remember(workspace.id) { mutableStateOf(workspace.packageReplyMessage) }
    var issueReplyMessage by remember(workspace.id) { mutableStateOf(workspace.issueReplyMessage) }
    var newConnectionReplyMessage by remember(workspace.id) { mutableStateOf(workspace.newConnectionReplyMessage) }
    var billingReplyMessage by remember(workspace.id) { mutableStateOf(workspace.billingReplyMessage) }
    var callbackReplyMessage by remember(workspace.id) { mutableStateOf(workspace.callbackReplyMessage) }
    var closingReplyMessage by remember(workspace.id) { mutableStateOf(workspace.closingReplyMessage) }
    var feedbackReplyMessage by remember(workspace.id) { mutableStateOf(workspace.feedbackReplyMessage) }
    var autoReplyEnabled by remember(workspace.id) { mutableStateOf(workspace.autoReplyEnabled) }
    var replyWaBusiness by remember(workspace.id) { mutableStateOf(workspace.replyWhatsAppBusiness) }
    var replyWaPersonal by remember(workspace.id) { mutableStateOf(workspace.replyWhatsAppPersonal) }
    var cooldownSeconds by remember(workspace.id) { mutableLongStateOf(workspace.cooldownSeconds) }
    var cooldownText by remember(workspace.id) { mutableStateOf(workspace.cooldownSeconds.toString()) }

    LaunchedEffect(workspace) {
        welcomeMessage = workspace.welcomeMessage
        packageReplyMessage = workspace.packageReplyMessage
        issueReplyMessage = workspace.issueReplyMessage
        newConnectionReplyMessage = workspace.newConnectionReplyMessage
        billingReplyMessage = workspace.billingReplyMessage
        callbackReplyMessage = workspace.callbackReplyMessage
        closingReplyMessage = workspace.closingReplyMessage
        feedbackReplyMessage = workspace.feedbackReplyMessage
        autoReplyEnabled = workspace.autoReplyEnabled
        replyWaBusiness = workspace.replyWhatsAppBusiness
        replyWaPersonal = workspace.replyWhatsAppPersonal
        cooldownSeconds = workspace.cooldownSeconds
        cooldownText = workspace.cooldownSeconds.toString()
    }

    var simSender by remember { mutableStateOf("রাহিম আহমেদ") }
    var simMessage by remember { mutableStateOf("Hi") }
    var showClearLogsDialog by remember { mutableStateOf(false) }

    val openTicketsCount = remember(tickets) {
        tickets.count { TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED }
    }
    val dueCustomersCount = remember(customers) {
        customers.count { BillStatus.fromRaw(it.billStatus) == BillStatus.DUE }
    }

    if (showClearLogsDialog) {
        AlertDialog(
            onDismissRequest = { showClearLogsDialog = false },
            title = { Text("সব অটো-রিপ্লাই লগ মুছবেন?") },
            text = { Text("এই ডিভাইসের সকল অটো-রিপ্লাই history এবং মোট reply count মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLogs()
                        showClearLogsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("সব মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearLogsDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_fiber_hero_1797285663424),
                    contentDescription = "Skynet Broadband Network Hero",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SkynetSkyDeep.copy(alpha = 0.90f),
                                    SkynetSkyDeep.copy(alpha = 0.65f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = if (isAdmin) SkynetCyanBright.copy(alpha = 0.22f)
                                else SkynetEmerald.copy(alpha = 0.28f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (isAdmin) "ADMIN কন্ট্রোল" else "TEAM টেকনিশিয়ান",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = if (isNotificationAccessEnabled && autoReplyEnabled) {
                                    SkynetEmerald.copy(alpha = 0.9f)
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (isNotificationAccessEnabled && autoReplyEnabled) "অটো-রিপ্লাই সক্রিয়" else "সেটআপ প্রয়োজন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = workspace.businessName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "কলে ব্যস্ত থাকলে WhatsApp Business মেসেজে স্বয়ংক্রিয় মেনু ও টিকেট সিস্টেম",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Notification Listener Permission Banner
        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNotificationAccessEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isNotificationAccessEnabled) {
                            Icons.Filled.NotificationsActive
                        } else {
                            Icons.Filled.NotificationsOff
                        },
                        contentDescription = "Notification Access Status",
                        tint = if (isNotificationAccessEnabled) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isNotificationAccessEnabled) {
                                "WhatsApp নোটিফিকেশন অনুমতি চালু আছে"
                            } else {
                                "WhatsApp অটো-রিপ্লাই চালু করতে অনুমতি দিন"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isNotificationAccessEnabled) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                        Text(
                            text = if (isNotificationAccessEnabled) {
                                "হোয়াটসঅ্যাপ বিজনেসে নতুন মেসেজ এলেই অটো রিপ্লাই চলে যাবে।"
                            } else {
                                "APK ইনস্টল করলে প্রথমে App Info (⋮ মেনু) থেকে 'Allow restricted settings' অন করে 'Skynet WhatsApp অটো-রিপ্লাই' চালু করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isNotificationAccessEnabled) {
                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            }
                        )
                        if (!isNotificationAccessEnabled) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Button(
                                    onClick = { ExternalIntents.openNotificationListenerSettings(context) },
                                    modifier = Modifier.testTag("grant_notification_access_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("নোটিফিকেশন সেটিংস", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { ExternalIntents.openAppInfoSettings(context) },
                                    modifier = Modifier.testTag("open_app_info_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("App Info", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    if (isNotificationAccessEnabled) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Active",
                            tint = SkynetEmerald
                        )
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = "অটো রিপ্লাই",
                    value = "$totalReplyCount",
                    accent = SkynetEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
                StatTile(
                    label = "খোলা সাপোর্ট",
                    value = "$openTicketsCount",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTicketsTab
                )
                StatTile(
                    label = "বকেয়া বিল",
                    value = "$dueCustomersCount",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }
        }

        // Auto-Reply Configuration Card
        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "স্বয়ংক্রিয় WhatsApp রিপ্লাই",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "প্রথম মেসেজ আসলেই মেনু ও সমস্যার ফর্ম পাঠাবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoReplyEnabled,
                            onCheckedChange = { if (isAdmin) autoReplyEnabled = it },
                            enabled = isAdmin,
                            modifier = Modifier.testTag("auto_reply_master_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WhatsApp Business (com.whatsapp.w4b)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = replyWaBusiness,
                            onCheckedChange = { if (isAdmin) replyWaBusiness = it },
                            enabled = isAdmin,
                            modifier = Modifier.testTag("wa_business_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সাধারণ WhatsApp (com.whatsapp)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = replyWaPersonal,
                            onCheckedChange = { if (isAdmin) replyWaPersonal = it },
                            enabled = isAdmin,
                            modifier = Modifier.testTag("wa_personal_switch")
                        )
                    }

                    Text(
                        text = "একই কাস্টমারকে পুনরায় রিপ্লাই দেওয়ার বিরতি (Cooldown)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(15L to "১৫ সে.", 30L to "৩০ সে.", 60L to "১ মি.", 300L to "৫ মি.").forEach { (sec, label) ->
                            FilterChip(
                                selected = cooldownSeconds == sec,
                                onClick = {
                                    if (isAdmin) {
                                        cooldownSeconds = sec
                                        cooldownText = sec.toString()
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = cooldownText,
                        onValueChange = { input ->
                            if (isAdmin) {
                                val digits = input.filter { it.isDigit() }.take(4)
                                cooldownText = digits
                                val n = digits.toLongOrNull()
                                if (n != null && n in 5L..3600L) cooldownSeconds = n
                            }
                        },
                        label = { Text("নিজের মতো সময় (সেকেন্ড, ৫ থেকে ৩৬০০)") },
                        singleLine = true,
                        enabled = isAdmin,
                        isError = cooldownText.toLongOrNull()?.let { it !in 5L..3600L } ?: true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = welcomeMessage,
                        onValueChange = { if (isAdmin) welcomeMessage = it },
                        label = { Text("প্রথম মেসেজের স্বাগতম বার্তা") },
                        minLines = 3,
                        maxLines = 5,
                        enabled = isAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("welcome_message_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (isAdmin) {
                        Text("রিপ্লাই মেসেজ এডিট", style = MaterialTheme.typography.titleSmall)
                        listOf(
                            "প্যাকেজ ও সংযোগ রিপ্লাই" to packageReplyMessage,
                            "ইন্টারনেট সমস্যা রিপ্লাই" to issueReplyMessage,
                            "নতুন সংযোগ রিপ্লাই" to newConnectionReplyMessage,
                            "বিল পেমেন্ট রিপ্লাই" to billingReplyMessage,
                            "কলব্যাক রিপ্লাই" to callbackReplyMessage,
                            "চ্যাট শেষ/ধন্যবাদ রিপ্লাই" to closingReplyMessage,
                            "রেটিং ফিডব্যাক রিপ্লাই" to feedbackReplyMessage
                        ).forEachIndexed { index, (label, value) ->
                            val setter: (String) -> Unit = when (index) {
                                0 -> ({ packageReplyMessage = it })
                                1 -> ({ issueReplyMessage = it })
                                2 -> ({ newConnectionReplyMessage = it })
                                3 -> ({ billingReplyMessage = it })
                                4 -> ({ callbackReplyMessage = it })
                                5 -> ({ closingReplyMessage = it })
                                else -> ({ feedbackReplyMessage = it })
                            }
                            OutlinedTextField(
                                value = value,
                                onValueChange = setter,
                                label = { Text(label) },
                                minLines = 2,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    if (isAdmin) {
                        Button(
                            onClick = {
                                onSaveSettings(
                                    workspace.businessName,
                                    workspace.whatsappNumber,
                                    workspace.paymentNumber,
                                    workspace.facebookPageUrl,
                                    welcomeMessage,
                                    autoReplyEnabled,
                                    replyWaBusiness,
                                    replyWaPersonal,
                                    cooldownSeconds,
                                    workspace.installationFee,
                                    packageReplyMessage,
                                    issueReplyMessage,
                                    newConnectionReplyMessage,
                                    billingReplyMessage,
                                    callbackReplyMessage,
                                    closingReplyMessage,
                                    feedbackReplyMessage
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_auto_reply_settings_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("অটো-রিপ্লাই সেটিংস সংরক্ষণ করুন")
                        }
                    } else {
                        Text(
                            text = "শুধুমাত্র এডমিন অটো-রিপ্লাই সেটিংস পরিবর্তন করতে পারবেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Interactive Simulator Card
        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "অটো-রিপ্লাই লাইভ টেস্ট (সিমুলেটর)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "কাস্টমার কী লিখলে কী রিপ্লাই যাবে এবং কীভাবে সাপোর্ট টিকেট তৈরি হবে তা পরীক্ষা করুন:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Hi", "1", "রাউটারে লাল বাতি", "3", "4").forEach { preset ->
                            OutlinedButton(
                                onClick = {
                                    simMessage = preset
                                    onSimulateMessage(simSender, preset)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(preset, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = simMessage,
                            onValueChange = { simMessage = it },
                            label = { Text("কাস্টমারের মেসেজ") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("simulator_message_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = { onSimulateMessage(simSender, simMessage) },
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("simulator_send_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkynetEmerald)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Simulate")
                        }
                    }

                    AnimatedVisibility(visible = !lastSimulatedReply.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "পাঠানো অটো-রিপ্লাই:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lastSimulatedReply.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Logs Header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সাম্প্রতিক অটো-রিপ্লাই লগ",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${logs.size} টি",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isAdmin && logs.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearLogsDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "সব লগ মুছুন",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "এখনো কোনো অটো-রিপ্লাই পাঠানো হয়নি। উপরের সিমুলেটর দিয়ে টেস্ট করতে পারেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(logs.take(10), key = { it.id }) { log ->
                Card(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = log.senderName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatShortTime(log.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "মেসেজ: ${log.incomingMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = log.sentReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatShortTime(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("bn", "BD")).format(Date(millis))
}
