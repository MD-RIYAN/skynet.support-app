package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportTicket
import com.example.data.model.TeamMember
import com.example.data.model.TicketCategory
import com.example.data.model.TicketSource
import com.example.data.model.TicketStatus
import com.example.ui.theme.SkynetEmerald
import com.example.util.ExternalIntents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportTicketsScreen(
    tickets: List<SupportTicket>,
    teamMembers: List<TeamMember>,
    isAdmin: Boolean,
    currentMemberId: String,
    currentUserEmail: String,
    onCreateTicket: (
        customerName: String,
        customerPhone: String,
        area: String,
        issueSummary: String,
        category: TicketCategory,
        assignedMember: TeamMember?
    ) -> Unit,
    onAssignTicket: (ticketId: String, member: TeamMember?) -> Unit,
    onShareTicket: (ticketId: String, member: TeamMember) -> Unit,
    onUpdateStatus: (ticketId: String, status: TicketStatus) -> Unit,
    onDeleteTicket: (ticketId: String) -> Unit,
    onOpenTeamTab: () -> Unit
) {
    val context = LocalContext.current
    var selectedMemberFilter by remember { mutableStateOf("ALL") } // "ALL", "UNASSIGNED", or member.id
    var selectedStatusFilter by remember { mutableStateOf<TicketStatus?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var assignSheetTicket by remember { mutableStateOf<SupportTicket?>(null) }

    val filteredTickets = remember(tickets, selectedMemberFilter, selectedStatusFilter, isAdmin, currentMemberId) {
        tickets.filter { ticket ->
            val roleVisible = isAdmin ||
                ticket.assignedMemberId.isBlank() ||
                ticket.assignedMemberId == currentMemberId ||
                ticket.assignedMemberEmail.equals(currentUserEmail, ignoreCase = true) ||
                ticket.helperMemberIds.contains(currentMemberId) ||
                ticket.helperMemberEmails.any { it.equals(currentUserEmail, ignoreCase = true) }
            val memberMatch = when (selectedMemberFilter) {
                "ALL" -> true
                "UNASSIGNED" -> ticket.assignedMemberId.isBlank()
                else -> ticket.assignedMemberId == selectedMemberFilter
            }
            val statusMatch = selectedStatusFilter == null ||
                TicketStatus.fromRaw(ticket.status) == selectedStatusFilter
            roleVisible && memberMatch && statusMatch
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("add_ticket_fab"),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "নতুন সাপোর্ট টিকেট")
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
            // Team Support Distribution Board ("সবাই দেখতে পারবে কার কোন সাপোর্ট আছে")
            if (isAdmin) item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কার কোন সাপোর্ট আছে (টিম বোর্ড)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ট্যাপ করে দেখুন কোন টেকনিশিয়ানের কাছে কয়টি কাজ আছে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = onOpenTeamTab,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("manage_team_shortcut_button")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("টিম (${teamMembers.size})", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val activeAll = tickets.count { TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED }
                            TeamWorkloadChip(
                                name = "সবাই",
                                activeCount = activeAll,
                                totalCount = tickets.size,
                                selected = selectedMemberFilter == "ALL",
                                onClick = { selectedMemberFilter = "ALL" }
                            )
                        }
                        item {
                            val unassignedActive = tickets.count {
                                it.assignedMemberId.isBlank() &&
                                    TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED
                            }
                            TeamWorkloadChip(
                                name = "অনির্ধারিত",
                                activeCount = unassignedActive,
                                totalCount = tickets.count { it.assignedMemberId.isBlank() },
                                selected = selectedMemberFilter == "UNASSIGNED",
                                onClick = { selectedMemberFilter = "UNASSIGNED" }
                            )
                        }
                        items(teamMembers, key = { it.id }) { member ->
                            val memberTickets = tickets.filter { it.assignedMemberId == member.id }
                            val activeCount = memberTickets.count {
                                TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED
                            }
                            TeamWorkloadChip(
                                name = member.name,
                                activeCount = activeCount,
                                totalCount = memberTickets.size,
                                selected = selectedMemberFilter == member.id,
                                onClick = { selectedMemberFilter = member.id }
                            )
                        }
                    }
                }
            }

            // Status Filter Chips
            item {
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedStatusFilter == null,
                            onClick = { selectedStatusFilter = null },
                            label = { Text("সব স্ট্যাটাস") }
                        )
                    }
                    items(TicketStatus.entries) { status ->
                        FilterChip(
                            selected = selectedStatusFilter == status,
                            onClick = {
                                selectedStatusFilter = if (selectedStatusFilter == status) null else status
                            },
                            label = { Text(status.labelBn) }
                        )
                    }
                }
            }

            if (filteredTickets.isEmpty()) {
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
                                imageVector = Icons.Filled.SupportAgent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "কোনো সাপোর্ট টিকেট পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "WhatsApp-এ কাস্টমার সমস্যা পাঠালে বা '+' বাটনে নতুন টিকেট যোগ করলে এখানে দেখাবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTickets, key = { it.id }) { ticket ->
                    TicketCard(
                        ticket = ticket,
                        isAdmin = isAdmin,
                        currentMemberId = currentMemberId,
                        currentUserEmail = currentUserEmail,
                        onAssignClick = { assignSheetTicket = ticket },
                        onUpdateStatus = { newStatus -> onUpdateStatus(ticket.id, newStatus) },
                        onDeleteClick = { onDeleteTicket(ticket.id) },
                        onCallClick = {
                            if (ticket.customerPhone.isNotBlank()) {
                                ExternalIntents.dialPhone(context, ticket.customerPhone)
                            }
                        },
                        onWhatsAppClick = {
                            if (ticket.customerPhone.isNotBlank()) {
                                val closingMessage = if (TicketStatus.fromRaw(ticket.status) == TicketStatus.RESOLVED) {
                                    "আসসালামু আলাইকুম ${ticket.customerName}, আপনার সমস্যার সমাধান হয়েছে আশা করি। আপনার সাপোর্ট অভিজ্ঞতা জানতে ১ থেকে ৫-এর মধ্যে রেট দিন। ধন্যবাদ!"
                                } else {
                                    "আসসালামু আলাইকুম ${ticket.customerName}, আপনার Skynet Broadband Network সাপোর্ট টিকেট সম্পর্কে যোগাযোগ করছি।"
                                }
                                ExternalIntents.openWhatsAppChat(
                                    context,
                                    ticket.customerPhone,
                                    closingMessage
                                )
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateTicketDialog(
            teamMembers = teamMembers,
            isAdmin = isAdmin,
            onDismiss = { showCreateDialog = false },
            onSave = { name, phone, area, summary, category, assigned ->
                onCreateTicket(name, phone, area, summary, category, assigned)
                showCreateDialog = false
            }
        )
    }

    val targetTicket = assignSheetTicket
    if (targetTicket != null) {
        ModalBottomSheet(onDismissRequest = { assignSheetTicket = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isAdmin) "টিম মেম্বারকে দায়িত্ব দিন" else "সাপোর্ট অন্য মেম্বারকে শেয়ার করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${targetTicket.customerName} — ${targetTicket.issueSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (isAdmin) {
                    OutlinedButton(
                        onClick = {
                            onAssignTicket(targetTicket.id, null)
                            assignSheetTicket = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("দায়িত্ব সরিয়ে অনির্ধারিত রাখুন")
                    }
                }

                teamMembers
                    .filter { member ->
                        member.active && (
                            isAdmin ||
                                targetTicket.assignedMemberId.isBlank() ||
                                member.id != currentMemberId
                        )
                    }
                    .forEach { member ->
                    val currentCount = tickets.count {
                        it.assignedMemberId == member.id &&
                            TicketStatus.fromRaw(it.status) != TicketStatus.RESOLVED
                    }
                    Card(
                        onClick = {
                            if (isAdmin) {
                                onAssignTicket(targetTicket.id, member)
                            } else {
                                onShareTicket(targetTicket.id, member)
                            }
                            assignSheetTicket = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (targetTicket.assignedMemberId == member.id) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = listOf(member.area, member.phone).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "$currentCount চলমান",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TeamWorkloadChip(
    name: String,
    activeCount: Int,
    totalCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "চলমান: $activeCount | মোট: $totalCount",
                style = MaterialTheme.typography.labelSmall,
                color = if (activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TicketCard(
    ticket: SupportTicket,
    isAdmin: Boolean,
    currentMemberId: String,
    currentUserEmail: String,
    onAssignClick: () -> Unit,
    onUpdateStatus: (TicketStatus) -> Unit,
    onDeleteClick: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val category = TicketCategory.fromRaw(ticket.category)
    val status = TicketStatus.fromRaw(ticket.status)
    val source = TicketSource.fromRaw(ticket.source)
    val isResolved = status == TicketStatus.RESOLVED

    val statusColor = when (status) {
        TicketStatus.OPEN -> MaterialTheme.colorScheme.error
        TicketStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
        TicketStatus.RESOLVED -> SkynetEmerald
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = status.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = category.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = SkynetEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = source.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = SkynetEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (isAdmin) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "টিকেট মুছুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = ticket.customerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val meta = listOf(ticket.customerPhone, ticket.area).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = ticket.issueSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Assignee Highlight Bar (Visible to everyone!)
            Surface(
                color = if (ticket.assignedMemberName.isNotBlank()) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (ticket.assignedMemberName.isNotBlank()) {
                                "দায়িত্বে: ${ticket.assignedMemberName}"
                            } else {
                                "এখনো কাউকে দায়িত্ব দেওয়া হয়নি"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    val canShare = !isResolved && (
                        isAdmin ||
                            ticket.assignedMemberId.isBlank() ||
                            ticket.assignedMemberId == currentMemberId ||
                            ticket.assignedMemberEmail.equals(currentUserEmail, ignoreCase = true) ||
                            ticket.helperMemberIds.contains(currentMemberId) ||
                            ticket.helperMemberEmails.any { it.equals(currentUserEmail, ignoreCase = true) }
                    )
                    if (canShare) {
                        TextButton(
                            onClick = onAssignClick,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("assign_ticket_button_${ticket.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AssignmentInd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = if (!isAdmin) {
                                    if (ticket.assignedMemberName.isNotBlank()) "শেয়ার" else "দায়িত্ব নিন"
                                } else {
                                    if (ticket.assignedMemberName.isNotBlank()) "পরিবর্তন" else "দায়িত্ব দিন"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            if (ticket.helperMemberNames.isNotEmpty()) {
                Surface(
                    color = SkynetEmerald.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "সহায়তা করেছে: ${ticket.helperMemberNames.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkynetEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
            if (ticket.resolvedMemberNames.isNotEmpty()) {
                Surface(
                    color = SkynetEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "সমাধান করেছে (${ticket.resolvedMemberNames.size} জন): ${ticket.resolvedMemberNames.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkynetEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isResolved) {
                    if (status == TicketStatus.OPEN) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(TicketStatus.IN_PROGRESS) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("কাজ শুরু", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Button(
                        onClick = { onUpdateStatus(TicketStatus.RESOLVED) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkynetEmerald),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("সমাধান", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = SkynetEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "সম্পন্ন ও লক করা",
                            style = MaterialTheme.typography.labelSmall,
                            color = SkynetEmerald
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (ticket.customerPhone.isNotBlank()) {
                    IconButton(onClick = onCallClick) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "কল করুন",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onWhatsAppClick) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "WhatsApp মেসেজ",
                            tint = SkynetEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTicketDialog(
    teamMembers: List<TeamMember>,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        area: String,
        summary: String,
        category: TicketCategory,
        assignedMember: TeamMember?
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TicketCategory.ISSUE) }
    var selectedMember by remember { mutableStateOf<TeamMember?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন সাপোর্ট টিকেট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("কাস্টমারের নাম *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("এলাকা / ঠিকানা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("সমস্যার বিবরণ *") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TicketCategory.entries) { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.labelBn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                if (isAdmin && teamMembers.isNotEmpty()) {
                    Text(
                        text = "দায়িত্ব দিন (ঐচ্ছিক):",
                        style = MaterialTheme.typography.labelMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(teamMembers, key = { it.id }) { member ->
                            FilterChip(
                                selected = selectedMember?.id == member.id,
                                onClick = {
                                    selectedMember = if (selectedMember?.id == member.id) null else member
                                },
                                label = { Text(member.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && summary.isNotBlank()) {
                        onSave(name, phone, area, summary, category, selectedMember)
                    }
                },
                enabled = name.isNotBlank() && summary.isNotBlank()
            ) {
                Text("তৈরি করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
