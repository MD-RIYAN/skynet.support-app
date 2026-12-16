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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.IspPackage
import com.example.data.model.MemberRole
import com.example.data.model.SupportTicket
import com.example.data.model.TeamMember
import com.example.data.model.TeamWorkspace
import com.example.data.model.TicketStatus
import com.example.ui.theme.SkynetEmerald
import com.example.util.ExternalIntents

@Composable
fun TeamAndLinksScreen(
    workspace: TeamWorkspace,
    teamMembers: List<TeamMember>,
    tickets: List<SupportTicket>,
    packages: List<IspPackage>,
    isAdmin: Boolean,
    currentUserEmail: String,
    onSaveLinks: (
        businessName: String,
        whatsappNumber: String,
        paymentNumber: String,
        facebookPageUrl: String
    ) -> Unit,
    onSaveTeamMember: (
        memberId: String?,
        name: String,
        phone: String,
        email: String,
        area: String,
        active: Boolean,
        password: String,
        designation: String,
        salary: Long,
        promotionStatus: String,
        promotionNote: String
    ) -> Unit,
    onDeleteTeamMember: (TeamMember) -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    var businessName by remember(workspace.id) { mutableStateOf(workspace.businessName) }
    var whatsappNumber by remember(workspace.id) { mutableStateOf(workspace.whatsappNumber) }
    var paymentNumber by remember(workspace.id) { mutableStateOf(workspace.paymentNumber) }
    var facebookPageUrl by remember(workspace.id) { mutableStateOf(workspace.facebookPageUrl) }

    LaunchedEffect(workspace) {
        businessName = workspace.businessName
        whatsappNumber = workspace.whatsappNumber
        paymentNumber = workspace.paymentNumber
        facebookPageUrl = workspace.facebookPageUrl
    }

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<TeamMember?>(null) }

    val clickToWaLink = remember(whatsappNumber, businessName) {
        ExternalIntents.buildWhatsAppClickLink(
            whatsappNumber,
            "আসসালামু আলাইকুম, আমি $businessName থেকে ইন্টারনেট সাপোর্ট/সংযোগ নিতে চাই।"
        )
    }

    val fbPromoPost = remember(workspace, packages, whatsappNumber, facebookPageUrl) {
        val tempWs = workspace.copy(
            businessName = businessName,
            whatsappNumber = whatsappNumber,
            facebookPageUrl = facebookPageUrl
        )
        ExternalIntents.buildPackageCatalogText(tempWs, packages)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Section 1: Team Roster (Admin + 10+ Team Members)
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "টিম মেম্বার ও সাপোর্ট টিম (${teamMembers.size} জন)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "এডমিন ১০+ টিম মেম্বার যুক্ত করতে পারবেন এবং সবাই দেখতে পারবেন কার কোন সাপোর্ট আছে",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (isAdmin) {
                        Button(
                            onClick = { showAddMemberDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_team_member_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("নতুন টিম মেম্বার যুক্ত করুন")
                        }
                    }
                }
            }
        }

        items(teamMembers, key = { it.id }) { member ->
            val role = MemberRole.fromRaw(member.role)
            val activeTickets = tickets.count {
                it.assignedMemberId == member.id &&
                    TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED
            }
            val resolvedTickets = tickets.count {
                it.assignedMemberId == member.id &&
                    TicketStatus.fromRaw(it.status) == TicketStatus.RESOLVED
            }

            Card(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = if (role == MemberRole.ADMIN) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = role.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (role == MemberRole.ADMIN) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val sub = listOf(member.phone, member.area, member.email)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                        if (sub.isNotBlank()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "চলমান সাপোর্ট: $activeTickets টি | সমাধান: $resolvedTickets টি",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activeTickets > 0) MaterialTheme.colorScheme.primary else SkynetEmerald
                        )
                        if (member.ratingCount > 0L) {
                            Text(
                                text = "কাস্টমার রেটিং: ${"%.1f".format(java.util.Locale("bn", "BD"), member.ratingAverage)} / ৫ (${member.ratingCount}টি)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (isAdmin) {
                            Text(
                                text = "${member.designation} • বেতন: ${member.salary} টাকা • ${member.promotionStatus}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row {
                        if (member.phone.isNotBlank()) {
                            IconButton(onClick = { ExternalIntents.dialPhone(context, member.phone) }) {
                                Icon(Icons.Filled.Call, contentDescription = "কল করুন", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (isAdmin && role != MemberRole.ADMIN) {
                            IconButton(onClick = { editingMember = member }) {
                                Icon(Icons.Filled.Edit, contentDescription = "এডিট")
                            }
                            IconButton(onClick = { onDeleteTeamMember(member) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "মুছুন",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Facebook & WhatsApp Contact Link Hub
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = SkynetEmerald)
                        Text(
                            text = "Facebook ও WhatsApp কন্টাক্ট লিংক",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { if (isAdmin) businessName = it },
                        label = { Text("প্রতিষ্ঠানের নাম") },
                        enabled = isAdmin,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = whatsappNumber,
                        onValueChange = { if (isAdmin) whatsappNumber = it },
                        label = { Text("WhatsApp Business নম্বর (যেমন: 017XXXXXXXX)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        enabled = isAdmin,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_number_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = paymentNumber,
                        onValueChange = { if (isAdmin) paymentNumber = it },
                        label = { Text("বিল পেমেন্ট নম্বর (bKash / Nagad)") },
                        enabled = isAdmin,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_number_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = facebookPageUrl,
                        onValueChange = { if (isAdmin) facebookPageUrl = it },
                        label = { Text("Facebook পেজ / Messenger লিংক") },
                        enabled = isAdmin,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("facebook_url_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (isAdmin) {
                        Button(
                            onClick = {
                                onSaveLinks(businessName, whatsappNumber, paymentNumber, facebookPageUrl)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_links_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("নম্বর ও লিংক সংরক্ষণ করুন")
                        }
                    }

                    if (clickToWaLink.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Facebook অ্যাড ও বায়োতে দেওয়ার জন্য Click-to-WhatsApp লিংক:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = clickToWaLink,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            ExternalIntents.copyToClipboard(context, "WhatsApp Link", clickToWaLink)
                                            onShowMessage("WhatsApp লিংক কপি করা হয়েছে")
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("লিংক কপি")
                                    }
                                    Button(
                                        onClick = {
                                            ExternalIntents.openWhatsAppChat(
                                                context,
                                                whatsappNumber,
                                                "আসসালামু আলাইকুম, আমি $businessName সাপোর্ট টেস্ট করছি।"
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SkynetEmerald)
                                    ) {
                                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("টেস্ট করুন")
                                    }
                                }
                            }
                        }
                    }

                    // Facebook Ad / Post Copy Card
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Facebook পোস্ট / বিজ্ঞাপন টেক্সট (রেডিমেড)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = fbPromoPost,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        ExternalIntents.copyToClipboard(context, "FB Post", fbPromoPost)
                                        onShowMessage("Facebook পোস্ট টেক্সট কপি করা হয়েছে")
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("টেক্সট কপি")
                                }
                                Button(
                                    onClick = {
                                        ExternalIntents.shareText(context, "Facebook-এ শেয়ার করুন", fbPromoPost)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("শেয়ার করুন")
                                }
                            }
                            if (facebookPageUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { ExternalIntents.openUrl(context, facebookPageUrl) },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Facebook পেজ খুলুন")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Account & Sign Out Card
        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdmin) "এডমিন একাউন্ট" else "টিম একাউন্ট",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentUserEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOutClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("লগ আউট")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showAddMemberDialog || editingMember != null) {
        TeamMemberEditorDialog(
            existing = editingMember,
            onDismiss = {
                showAddMemberDialog = false
                editingMember = null
            },
            onSave = { name, phone, email, area, active, password, designation, salary, promotionStatus, promotionNote ->
                onSaveTeamMember(editingMember?.id, name, phone, email, area, active, password, designation, salary, promotionStatus, promotionNote)
                showAddMemberDialog = false
                editingMember = null
            }
        )
    }
}

@Composable
private fun TeamMemberEditorDialog(
    existing: TeamMember?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, area: String, active: Boolean, password: String, designation: String, salary: Long, promotionStatus: String, promotionNote: String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var area by remember { mutableStateOf(existing?.area ?: "") }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var password by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf(existing?.designation ?: "টেকনিশিয়ান") }
    var salaryText by remember { mutableStateOf(if ((existing?.salary ?: 0L) > 0L) existing?.salary.toString() else "") }
    var promotionStatus by remember { mutableStateOf(existing?.promotionStatus ?: "সমীক্ষাধীন") }
    var promotionNote by remember { mutableStateOf(existing?.promotionNote ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "নতুন টিম মেম্বার যোগ করুন" else "টিম মেম্বার আপডেট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("টেকনিশিয়ানের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Google ইমেইল (ঐচ্ছিক)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(if (existing == null) "টিম লগইন পাসওয়ার্ড *" else "নতুন পাসওয়ার্ড (খালি রাখলে পরিবর্তন হবে না)")
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("দায়িত্বপ্রাপ্ত এলাকা / জোন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text("পদবী") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it.filter(Char::isDigit) },
                    label = { Text("মাসিক বেতন (টাকা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = promotionStatus,
                    onValueChange = { promotionStatus = it },
                    label = { Text("পদোন্নতি অবস্থা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = promotionNote,
                    onValueChange = { promotionNote = it },
                    label = { Text("এডমিন নোট") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("সক্রিয় টেকনিশিয়ান")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() &&
                        (
                            (existing != null && (password.isBlank() || password.length >= 6)) ||
                            (existing == null && phone.isNotBlank() && password.length >= 6)
                        )
                    ) {
                        onSave(
                            name,
                            phone,
                            email,
                            area,
                            active,
                            password,
                            designation,
                            salaryText.toLongOrNull() ?: 0L,
                            promotionStatus,
                            promotionNote
                        )
                    }
                },
                enabled = name.isNotBlank() &&
                    (
                        (existing != null && (password.isBlank() || password.length >= 6)) ||
                        (existing == null && phone.isNotBlank() && password.length >= 6)
                    )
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
