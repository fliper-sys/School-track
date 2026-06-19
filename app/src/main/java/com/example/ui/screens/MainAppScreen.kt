package com.example.ui.screens

import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.viewmodel.SchoolViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

sealed class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : AppTab("Dashboard", Icons.Default.Home)
    object Families : AppTab("Families", Icons.Default.People)
    object Payments : AppTab("Payments", Icons.Default.AccountBalanceWallet)
    object Events : AppTab("Events", Icons.Default.DateRange)
    object Staff : AppTab("Staff", Icons.Default.Person)
    object Inventory : AppTab("Inventory", Icons.Default.GridOn)
    object Reports : AppTab("Reports", Icons.Default.Assessment)
    object Settings : AppTab("Settings", Icons.Default.Settings)
}

@Composable
fun PasscodeLockScreen(viewModel: SchoolViewModel) {
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            // Lock Badge Header with Beautiful Cozy Illustration
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CozyArtCharacterIllustration()

                Text(
                    text = "SchoolTrack Lock",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Enter security PIN to view school registers",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Dot Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (0..3).forEach { index ->
                    val isFilled = enteredPin.length > index
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isFilled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                    )
                }
            }

            // Error Feed
            Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Simple Numeric Layout Keypad
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val buttonRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("Clear", "0", "Delete")
                )

                buttonRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        row.forEach { buttonLabel ->
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (buttonLabel != "Clear" && buttonLabel != "Delete") {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable {
                                        errorMessage = null
                                        when (buttonLabel) {
                                            "Clear" -> {
                                                enteredPin = ""
                                            }
                                            "Delete" -> {
                                                if (enteredPin.isNotEmpty()) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                }
                                            }
                                            else -> {
                                                if (enteredPin.length < 4) {
                                                    enteredPin += buttonLabel
                                                    if (enteredPin.length == 4) {
                                                        val success = viewModel.authenticateWithPasscode(enteredPin)
                                                        if (!success) {
                                                            errorMessage = "Incorrect PIN code. Try again!"
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = buttonLabel,
                                    style = if (buttonLabel == "Clear" || buttonLabel == "Delete") {
                                        MaterialTheme.typography.bodyMedium
                                    } else {
                                        MaterialTheme.typography.titleMedium
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = if (buttonLabel == "Clear") {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onBackground
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Help Notice
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "Security: Default pass-code PIN is 1234",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val userLoggedIn by viewModel.userLoggedIn.collectAsState()

    if (!onboardingCompleted) {
        OnboardingPagerScreen(viewModel = viewModel)
        return
    }

    if (!userLoggedIn) {
        WelcomeAuthScreen(viewModel = viewModel)
        return
    }

    val isPasscodeEnabled by viewModel.isPasscodeEnabled.collectAsState()
    val isUserAuthenticated by viewModel.isUserAuthenticated.collectAsState()
    
    if (isPasscodeEnabled && !isUserAuthenticated) {
        PasscodeLockScreen(viewModel = viewModel)
        return
    }
    
    var currentTab by remember { mutableStateOf<AppTab>(AppTab.Dashboard) }

    val userRole by viewModel.userRole.collectAsState()
    val activeTerm by viewModel.activeTerm.collectAsState()
    val alertsList by viewModel.alerts.collectAsState()

    // Count active alerts
    val pendingAlertsCount = remember(alertsList) {
        alertsList.count { it.status == "Sent" }
    }

    var showQuickAlertsPanel by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SchoolTrack",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (activeTerm != null) "${activeTerm?.termName} | ${activeTerm?.academicYear}" else "No active term",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Quick Role Badge
                    AssistChip(
                        onClick = { currentTab = AppTab.Settings },
                        label = {
                            Text(
                                text = when (userRole) {
                                    "Admin" -> "Admin 👑"
                                    "Bursar" -> "Bursar 💼"
                                    else -> "Staff-viewer 👓"
                                }
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    // App Lock Button
                    if (isPasscodeEnabled) {
                        IconButton(onClick = { viewModel.lockApp() }) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock App", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Notifications Badge Action
                    Box {
                        IconButton(onClick = { showQuickAlertsPanel = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts Hub")
                        }
                        if (pendingAlertsCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp),
                                containerColor = MaterialTheme.colorScheme.error
                            ) {
                                Text(text = "$pendingAlertsCount", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            CustomFloatingBottomNavBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        }
    ) { innerPadding ->
        val selectedSectionFilter by viewModel.selectedSectionFilter.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Section-Wide Segmented Selector
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val sections = listOf(
                        "All" to "All 🏢",
                        "Nursery" to "Nursery 🧸",
                        "Primary" to "Primary ✏️",
                        "Secondary" to "Secondary 🎓"
                    )
                    sections.forEach { (key, label) ->
                        val isSelected = selectedSectionFilter == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updateSectionFilter(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentTab) {
                    AppTab.Dashboard -> DashboardScreen(viewModel)
                    AppTab.Families -> FamiliesAndStudentsScreen(viewModel)
                    AppTab.Payments -> PaymentsLoggingScreen(viewModel)
                    AppTab.Events -> EventsBillingScreen(viewModel)
                    AppTab.Staff -> StaffPayrollScreen(viewModel)
                    AppTab.Inventory -> InventoryStockScreen(viewModel)
                    AppTab.Reports -> ReportingHubScreen(viewModel)
                    AppTab.Settings -> SetupConfigurationScreen(viewModel)
                }
            }
        }

            // High-fidelity Floating Quick Alerts Dialog Box
            if (showQuickAlertsPanel) {
                QuickAlertLogsTray(
                    alerts = alertsList,
                    onDismiss = { showQuickAlertsPanel = false },
                    onAcknowledge = { id -> viewModel.acknowledgeSystemAlert(id) },
                    onRunScan = { viewModel.triggerCloudFunctionMock() }
                )
            }
        }
    }

// ==========================================
// A. DASHBOARD MODULE
// ==========================================
@Composable
fun DashboardScreen(viewModel: SchoolViewModel) {
    val families by viewModel.families.collectAsState()
    val students by viewModel.filteredStudents.collectAsState()
    val feeAssignments by viewModel.filteredFeeAssignments.collectAsState()
    val payments by viewModel.filteredPayments.collectAsState()
    val terms by viewModel.terms.collectAsState()
    val feeCategories by viewModel.filteredFeeCategories.collectAsState()

    // 1. Calculate Aggregations
    val metrics = remember(feeAssignments, payments) {
        val expected = feeAssignments.sumOf { it.amountExpected }
        val collected = payments.sumOf { it.amountPaid }
        val balance = (expected - collected).coerceAtLeast(0.0)
        val rate = if (expected > 0) ((collected / expected) * 100).roundToInt() else 0
        Triple(expected, collected, Pair(balance, rate))
    }

    val totalExpected = metrics.first
    val totalCollected = metrics.second
    val remainingBalance = metrics.third.first
    val collectionRate = metrics.third.second

    // 2. Classify Student payment status
    // A student is paid if all assignments are paid, partial if some paid, unpaid if none paid.
    val studentPaymentSummary = remember(students, feeAssignments) {
        val paidList = mutableListOf<Student>()
        val partialList = mutableListOf<Student>()
        val unpaidList = mutableListOf<Student>()

        for (student in students) {
            val studentAssigns = feeAssignments.filter { it.studentId == student.studentId }
            if (studentAssigns.isEmpty()) {
                unpaidList.add(student)
                continue
            }

            val totalExpectedForS = studentAssigns.sumOf { it.amountExpected }
            val totalPaidForS = studentAssigns.sumOf { it.amountPaid }

            when {
                totalPaidForS >= totalExpectedForS -> paidList.add(student)
                totalPaidForS <= 0.0 -> unpaidList.add(student)
                else -> partialList.add(student)
            }
        }
        Triple(paidList, partialList, unpaidList)
    }

    val fullyPaidStudents = studentPaymentSummary.first
    val partialPaidStudents = studentPaymentSummary.second
    val unpaidStudents = studentPaymentSummary.third

    var activeStatusTab by remember { mutableStateOf(0) } // 0: Fully Paid, 1: Partial, 2: Defaulters (Unpaid)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Cloud Scheduler Status Triggerer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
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
                            text = "Acuity Billing Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Simulating Firebase Cloud scheduler automated triggers active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Button(
                        onClick = { viewModel.triggerCloudFunctionMock() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = "Run Alerts", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan", fontSize = 12.sp)
                    }
                }
            }
        }

        // Row of 3 KPI Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard(
                    title = "Total Expected",
                    value = "₦" + String.format("%,.0f", totalExpected),
                    iconColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Total Collected",
                    value = "₦" + String.format("%,.0f", totalCollected),
                    iconColor = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Total Pending",
                    value = "₦" + String.format("%,.0f", remainingBalance),
                    iconColor = Color(0xFFC62828),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Pending Family Fees and Upcoming Deadlines Overview Component
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⏳ Family Fee Deadlines & Balances",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Real-time summary of upcoming payment dates and total family liabilities.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    var dashboardTabSelector by remember { mutableStateOf(0) } // 0: Family Balances, 1: Upcoming Deadlines

                    TabRow(
                        selectedTabIndex = dashboardTabSelector,
                        containerColor = Color.Transparent,
                        divider = {}
                    ) {
                        Tab(
                            selected = dashboardTabSelector == 0,
                            onClick = { dashboardTabSelector = 0 },
                            text = { Text("Family Overviews", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = dashboardTabSelector == 1,
                            onClick = { dashboardTabSelector = 1 },
                            text = { Text("Upcoming Deadlines", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val helperFormatDate = remember {
                        { dateStr: String ->
                            try {
                                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                val formatter = SimpleDateFormat("MMM d, yyyy", Locale.US)
                                val date = parser.parse(dateStr)
                                if (date != null) formatter.format(date) else dateStr
                            } catch (e: Exception) {
                                dateStr
                            }
                        }
                    }

                    if (dashboardTabSelector == 0) {
                        // Group unpaid assignments by family
                        val familySummaryList = remember(families, students, feeAssignments) {
                            families.mapNotNull { family ->
                                val wards = students.filter { it.familyId == family.familyId }
                                val wardIds = wards.map { it.studentId }.toSet()
                                val unpaidWardsAssigns = feeAssignments.filter { it.studentId in wardIds && it.status != "Paid" }
                                val unpaidAmt = unpaidWardsAssigns.sumOf { it.balance }
                                val sortedDeadlines = unpaidWardsAssigns.map { it.dueDate }.sorted()
                                
                                if (unpaidAmt > 0) {
                                    val wardNames = wards.joinToString { it.fullName }
                                    Pair(family, Triple(unpaidAmt, sortedDeadlines.firstOrNull() ?: "No Deadline", wardNames))
                                } else null
                            }.sortedByDescending { it.second.first }
                        }

                        if (familySummaryList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("All families are up to date with school fees! 🎉", fontSize = 12.sp, color = Color.Gray)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                familySummaryList.take(4).forEach { (fam, info) ->
                                    val (amt, nearestDue, wards) = info
                                    val isOverdue = nearestDue < "2026-06-18"
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectedFamily.value = fam },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isOverdue) Color(0xFFFFCDD2) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = fam.guardianName,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = "Wards: $wards",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.DateRange,
                                                        contentDescription = "Due Date",
                                                        tint = if (isOverdue) Color(0xFFC62828) else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Due: ${helperFormatDate(nearestDue)}",
                                                        fontSize = 10.sp,
                                                        color = if (isOverdue) Color(0xFFC62828) else Color.DarkGray,
                                                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "₦" + String.format("%,.0f", amt),
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp,
                                                    color = if (isOverdue) Color(0xFFC62828) else MaterialTheme.colorScheme.primary
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(
                                                            if (isOverdue) Color(0xFFFFEBEE) else Color(0xFFFFF3E0)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (isOverdue) "OVERDUE" else "PENDING",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isOverdue) Color(0xFFC62828) else Color(0xFFE65100)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Upcoming Payment Deadlines
                        val upcomingDeadlinesList = remember(feeAssignments, students) {
                            feeAssignments
                                .filter { it.status != "Paid" && it.balance > 0 }
                                .mapNotNull { assign ->
                                    val student = students.find { it.studentId == assign.studentId }
                                    if (student != null) Pair(assign, student) else null
                                }
                                .sortedBy { it.first.dueDate }
                        }

                        if (upcomingDeadlinesList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No upcoming payment deadlines found. All clear!", fontSize = 12.sp, color = Color.Gray)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                upcomingDeadlinesList.take(4).forEach { (assign, student) ->
                                    val isOverdue = assign.dueDate < "2026-06-18"
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectedStudent.value = student },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isOverdue) Color(0xFFFFCDD2) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = student.fullName,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = "Class: ${student.classLevel} | Due: ${helperFormatDate(assign.dueDate)}",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "₦" + String.format("%,.0f", assign.balance),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = if (isOverdue) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(
                                                            if (isOverdue) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (isOverdue) "OVERDUE" else "AWAITING",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isOverdue) Color(0xFFC62828) else Color(0xFF2E7D32)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collection Rate Tracker Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cash Collection Efficiency Ratio",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$collectionRate%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { collectionRate / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (collectionRate > 75) Color(0xFF2E7D32) else if (collectionRate > 40) Color(0xFFEF6C00) else Color(0xFFC62828)
                    )
                }
            }
        }

        // Demographic Quick Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Families", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${families.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Students", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${students.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Filter / Status Classification Lists Tab Row
        item {
            Column {
                Text(
                    text = "Acuity Payment Classification List",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                TabRow(selectedTabIndex = activeStatusTab) {
                    Tab(
                        selected = activeStatusTab == 0,
                        onClick = { activeStatusTab = 0 },
                        text = { Text("Paid (${fullyPaidStudents.size})", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = activeStatusTab == 1,
                        onClick = { activeStatusTab = 1 },
                        text = { Text("Partial (${partialPaidStudents.size})", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = activeStatusTab == 2,
                        onClick = { activeStatusTab = 2 },
                        text = { Text("Unpaid (${unpaidStudents.size})", fontSize = 12.sp) }
                    )
                }
            }
        }

        // Scrollable list content
        val currentDisplayList = when (activeStatusTab) {
            0 -> fullyPaidStudents
            1 -> partialPaidStudents
            else -> unpaidStudents
        }

        if (currentDisplayList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty status list",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No students registered under this category status.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(currentDisplayList) { student ->
                val matchingFamily = families.find { it.familyId == student.familyId }
                val studentFeeAssigns = feeAssignments.filter { it.studentId == student.studentId }
                val bill = studentFeeAssigns.sumOf { it.amountExpected }
                val paid = studentFeeAssigns.sumOf { it.amountPaid }
                val bal = (bill - paid).coerceAtLeast(0.0)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectedStudent.value = student },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                student.fullName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Class: ${student.classLevel} | Guardian: ${matchingFamily?.guardianName ?: "No Family Linked"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            StatusLabelBadge(status = when (activeStatusTab) {
                                0 -> "Paid"
                                1 -> "Partial"
                                else -> "Unpaid"
                            })
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Bal: ₦" + String.format("%,.0f", bal),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Details Sheet overlay if student selected
    val selectedStdDetails by viewModel.selectedStudent.collectAsState()
    if (selectedStdDetails != null) {
        StudentConsolidatedBillingDialog(
            student = selectedStdDetails!!,
            viewModel = viewModel,
            onDismiss = { viewModel.selectedStudent.value = null }
        )
    }
}

@Composable
fun KpiCard(title: String, value: String, iconColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(iconColor)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

// ==========================================
// B. FAMILIES & STUDENTS MANAGEMENT REGISTRY
// ==========================================
@Composable
fun FamiliesAndStudentsScreen(viewModel: SchoolViewModel) {
    val families by viewModel.families.collectAsState()
    val fFamilies by viewModel.filteredFamilies.collectAsState()
    val searchFamVal by viewModel.searchFamiliesQuery.collectAsState()
    val rawStudents by viewModel.filteredStudents.collectAsState()
    val searchVal by viewModel.searchStudentsQuery.collectAsState()

    var showAddFamilyDialog by remember { mutableStateOf(false) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var selectedTabState by remember { mutableStateOf(0) } // 0: Students Directory, 1: Families Registry

    val currentRole by viewModel.userRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Registries Hub",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Manage core family bonds and student profiles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (currentRole != "Staff-viewer") {
                Button(
                    onClick = {
                        if (selectedTabState == 0) {
                            showAddStudentDialog = true
                        } else {
                            showAddFamilyDialog = true
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (selectedTabState == 0) "Student" else "Family", fontSize = 12.sp)
                }
            }
        }

        // Multi Toggle Registry Tabs
        TabRow(selectedTabIndex = selectedTabState) {
            Tab(selected = selectedTabState == 0, onClick = { selectedTabState = 0 }, text = { Text("Students Registry") })
            Tab(selected = selectedTabState == 1, onClick = { selectedTabState = 1 }, text = { Text("Guardian Families") })
        }

        if (selectedTabState == 0) {
            // Students Tab with instant search bar
            OutlinedTextField(
                value = searchVal,
                onValueChange = { viewModel.searchStudentsQuery.value = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by name or admission number...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                singleLine = true
            )

            if (rawStudents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = "No items", modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No matching student records found.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(rawStudents) { student ->
                        val matchingFamily = families.find { it.familyId == student.familyId }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectedStudent.value = student },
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
                                    Text(student.fullName, fontWeight = FontWeight.Bold)
                                    Text("Adm: ${student.admissionNumber} | Level: ${student.classLevel}", fontSize = 12.sp, color = Color.Gray)
                                    Text("Guardian: ${matchingFamily?.guardianName ?: "N/A"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = "View Details", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        } else {
            // Families Registry List with instant search
            OutlinedTextField(
                value = searchFamVal,
                onValueChange = { viewModel.searchFamiliesQuery.value = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by name, phone, email or address...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search families") },
                singleLine = true
            )

            if (fFamilies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = "No families", modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No matching family records found.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(fFamilies) { family ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectedFamily.value = family },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(family.guardianName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("ID: FAM-${family.familyId}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, contentDescription = "Phone", modifier = Modifier.size(14.dp), tint = Color.Gray)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(family.guardianPhone, fontSize = 12.sp)
                                }
                                if (family.guardianEmail != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(14.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(family.guardianEmail, fontSize = 12.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Location: ${family.address}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Forms Overlay
    if (showAddFamilyDialog) {
        AddFamilyModalDialog(
            onDismiss = { showAddFamilyDialog = false },
            onSubmit = { gName, gPhone, gEmail, gAddress, gNotes ->
                viewModel.addFamily(gName, gPhone, gEmail, gAddress, gNotes)
                showAddFamilyDialog = false
            }
        )
    }

    if (showAddStudentDialog) {
        AddStudentModalDialog(
            families = families,
            onDismiss = { showAddStudentDialog = false },
            onSubmit = { famId, sName, sDob, sGender, sClass, sAdmNo, sSection ->
                viewModel.addStudent(famId, sName, sDob, sGender, sClass, sAdmNo, null, sSection)
                showAddStudentDialog = false
            }
        )
    }

    // Selected Family Children Modal list
    val viewingFamily by viewModel.selectedFamily.collectAsState()
    if (viewingFamily != null) {
        FamilyDetailedProfileDialog(
            family = viewingFamily!!,
            onDismiss = { viewModel.selectedFamily.value = null },
            viewModel = viewModel
        )
    }
}

// Dialog: Family Profile with associated children lists
@Composable
fun FamilyDetailedProfileDialog(family: Family, onDismiss: () -> Unit, viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.students.collectAsState()
    val currentRole by viewModel.userRole.collectAsState()

    val familyStudents = remember(allStudents) {
        allStudents.filter { it.familyId == family.familyId }
    }

    // Edit logic states
    var isEditMode by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(family.guardianName) }
    var editPhone by remember { mutableStateOf(family.guardianPhone) }
    var editEmail by remember { mutableStateOf(family.guardianEmail ?: "") }
    var editAddress by remember { mutableStateOf(family.address) }
    var editNotes by remember { mutableStateOf(family.notes ?: "") }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val canModify = currentRole != "Staff-viewer"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditMode) "Edit Guardian Details" else "Guardian Assembly Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (canModify && !isEditMode) {
                            IconButton(onClick = { isEditMode = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Family", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { showDeleteConfirmDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Family", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                        }
                    }
                }

                if (isEditMode) {
                    // Editing Form View
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Guardian Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Contact Phone Link *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text("Guardian Email (Optional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editAddress,
                            onValueChange = { editAddress = it },
                            label = { Text("Home Mailing Address *") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editNotes,
                            onValueChange = { editNotes = it },
                            label = { Text("Internal Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditMode = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = {
                                    if (editName.isBlank() || editPhone.isBlank() || editAddress.isBlank()) {
                                        Toast.makeText(context, "Please fill in all starred properties!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    val updatedFamily = family.copy(
                                        guardianName = editName,
                                        guardianPhone = editPhone,
                                        guardianEmail = if (editEmail.isBlank()) null else editEmail,
                                        address = editAddress,
                                        notes = if (editNotes.isBlank()) null else editNotes
                                    )
                                    viewModel.updateFamily(updatedFamily)
                                    isEditMode = false
                                    Toast.makeText(context, "Guardian details successfully corrected!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Changes")
                            }
                        }
                    }
                } else {
                    // Visual information card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(family.guardianName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                            Text("📱 Contact link: ${family.guardianPhone}", fontSize = 13.sp)
                            if (!family.guardianEmail.isNullOrBlank()) {
                                Text("✉️ Email: ${family.guardianEmail}", fontSize = 13.sp)
                            }
                            Text("📍 Address: ${family.address}", fontSize = 12.sp, color = Color.DarkGray)
                            if (!family.notes.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("📝 Core Notes: ${family.notes}", fontSize = 11.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }
                        }
                    }

                    // Children linked
                    Text("Associated Ward Registrations (${familyStudents.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                    if (familyStudents.isEmpty()) {
                        Text("No students associated with this family yet.", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(familyStudents) { child ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectedStudent.value = child
                                            onDismiss()
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(child.fullName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Adm No: ${child.admissionNumber} | Class: ${child.classLevel}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Icon(Icons.Default.ArrowForward, contentDescription = "Go to profile", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete Family Register?") },
            text = { Text("Are you sure you want to permanently delete family bond for ${family.guardianName}? Note: Associated registered students may lose family ties or require reassignment!") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeFamily(family)
                        showDeleteConfirmDialog = false
                        onDismiss()
                        Toast.makeText(context, "${family.guardianName}'s register file permanently removed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Adding form components Dialogs
@Composable
fun AddFamilyModalDialog(onDismiss: () -> Unit, onSubmit: (String, String, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Register Family Bond", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Guardian Full Name *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone Link *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Guardian Email (Optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Home Mailing Address *") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Log notes / instructions") })

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(name, phone, email, address, notes) },
                        enabled = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()
                    ) {
                        Text("Register")
                    }
                }
            }
        }
    }
}

@Composable
fun AddStudentModalDialog(
    families: List<Family>,
    onDismiss: () -> Unit,
    onSubmit: (Long, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedFamilyId by remember { mutableStateOf(if (families.isNotEmpty()) families.first().familyId else 0L) }
    var dob by remember { mutableStateOf("2016-04-15") }
    var gender by remember { mutableStateOf("Male") }
    var classLevel by remember { mutableStateOf("Grade 1") }
    var admissionNo by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Primary") }

    var expandedFamDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 530.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Admit New Student", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                // Select Family Dropdown Box
                Text("Select Linked Family *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                val activeFamily = families.find { it.familyId == selectedFamilyId }
                Box {
                    Button(onClick = { expandedFamDropdown = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(activeFamily?.guardianName ?: "No family linked")
                    }
                    DropdownMenu(expanded = expandedFamDropdown, onDismissRequest = { expandedFamDropdown = false }) {
                        families.forEach { fam ->
                            DropdownMenuItem(
                                text = { Text(fam.guardianName) },
                                onClick = {
                                    selectedFamilyId = fam.familyId
                                    expandedFamDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Full Name *") }, singleLine = true)
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth (yyyy-mm-dd) *") }, singleLine = true)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Simple Gender Picker
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gender", fontSize = 11.sp)
                        val genders = listOf("Male", "Female")
                        var gExp by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { gExp = true }) { Text(gender) }
                            DropdownMenu(expanded = gExp, onDismissRequest = { gExp = false }) {
                                genders.forEach { g ->
                                    DropdownMenuItem(text = { Text(g) }, onClick = { gender = g; gExp = false })
                                }
                            }
                        }
                    }

                    // Simple Class level Picker
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Grade/Class *", fontSize = 11.sp)
                        val classes = listOf("Pre-School", "Grade 1", "Grade 2", "Grade 3", "Grade 4", "Grade 5", "Grade 6", "JS 1", "JS 2", "JS 3", "SS 1", "SS 2", "SS 3")
                        var cExp by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { cExp = true }) { Text(classLevel) }
                            DropdownMenu(expanded = cExp, onDismissRequest = { cExp = false }) {
                                classes.forEach { c ->
                                    DropdownMenuItem(text = { Text(c) }, onClick = { classLevel = c; cExp = false })
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // School Section Selector
                    Column(modifier = Modifier.weight(1f)) {
                        Text("School Section *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        val sections = listOf("Nursery", "Primary", "Secondary")
                        var sExp by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { sExp = true }) { Text(section) }
                            DropdownMenu(expanded = sExp, onDismissRequest = { sExp = false }) {
                                sections.forEach { s ->
                                    DropdownMenuItem(text = { Text(s) }, onClick = { section = s; sExp = false })
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = admissionNo,
                            onValueChange = { admissionNo = it },
                            label = { Text("Roll No *") },
                            singleLine = true
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(selectedFamilyId, name, dob, gender, classLevel, admissionNo, section) },
                        enabled = name.isNotBlank() && selectedFamilyId != 0L && admissionNo.isNotBlank()
                    ) {
                        Text("Admit")
                    }
                }
            }
        }
    }
}

// Consolidated billing dashboard per student
@Composable
fun StudentConsolidatedBillingDialog(
    student: Student,
    viewModel: SchoolViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    
    // Core data flows
    val families by viewModel.families.collectAsState()
    val terms by viewModel.terms.collectAsState()
    val feeCategories by viewModel.feeCategories.collectAsState()
    val assignments by viewModel.feeAssignments.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val eventPayments by viewModel.eventPayments.collectAsState()
    val events by viewModel.events.collectAsState()
    val inventoryTransactions by viewModel.inventoryTransactions.collectAsState()
    val inventoryItems by viewModel.inventory.collectAsState()
    val alertsList by viewModel.alerts.collectAsState()
    val currentRole by viewModel.userRole.collectAsState()

    // Resolved linked elements
    val linkedFamily = remember(families) { families.find { it.familyId == student.familyId } }
    val studentAssignments = remember(assignments) { assignments.filter { it.studentId == student.studentId } }
    val studentPayments = remember(payments) { payments.filter { it.studentId == student.studentId } }
    val studentEventPayments = remember(eventPayments) { eventPayments.filter { it.studentId == student.studentId } }
    val studentInventoryTransactions = remember(inventoryTransactions) { inventoryTransactions.filter { it.linkedToStudentId == student.studentId } }
    val studentAlerts = remember(alertsList) { alertsList.filter { it.type == "Overdue Fee" && it.message.contains(student.fullName, ignoreCase = true) } }

    // Toggle edit mode and states
    var isEditMode by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(student.fullName) }
    var editClassLevel by remember { mutableStateOf(student.classLevel) }
    var editDob by remember { mutableStateOf(student.dateOfBirth) }
    var editGender by remember { mutableStateOf(student.gender) }
    var editAdmNo by remember { mutableStateOf(student.admissionNumber) }
    var editStatus by remember { mutableStateOf(student.status) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedTabState by remember { mutableStateOf(0) } // 0: Bills, 1: Payments, 2: Events, 3: Inventory, 4: Alerts
    var showAddAssignmentDialog by remember { mutableStateOf(false) }
    var showEditAssignmentDialog by remember { mutableStateOf<StudentFeeAssignment?>(null) }

    val canModify = currentRole != "Staff-viewer"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .heightIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditMode) "Edit Student Profile" else "Student Profile Ledger",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (canModify && !isEditMode) {
                            IconButton(onClick = { isEditMode = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { showDeleteConfirmDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Student", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                        }
                    }
                }

                if (isEditMode) {
                    // Editable Form Layout
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editClassLevel,
                            onValueChange = { editClassLevel = it },
                            label = { Text("Class Level / Grade *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editAdmNo,
                            onValueChange = { editAdmNo = it },
                            label = { Text("Admission Number *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = editDob,
                            onValueChange = { editDob = it },
                            label = { Text("Date of Birth (YYYY-MM-DD) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Gender options
                            listOf("Male", "Female").forEach { g ->
                                val isSel = editGender == g
                                ElevatedButton(
                                    onClick = { editGender = g },
                                    colors = ButtonDefaults.elevatedButtonColors(
                                        containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(g)
                                }
                            }
                        }

                        // Status Options
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Status: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.width(8.dp))
                            listOf("Active", "Withdrawn", "Graduated").forEach { s ->
                                val isSel = editStatus == s
                                FilterChip(
                                    selected = isSel,
                                    onClick = { editStatus = s },
                                    label = { Text(s, fontSize = 11.sp) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        // Family Guardian association
                        Text("Associated Guardian", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(12.dp)
                        ) {
                            Text(
                                "Linked family: ${linkedFamily?.guardianName ?: "No Parent link"} (Phone: ${linkedFamily?.guardianPhone ?: "N/A"})"
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditMode = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = {
                                    if (editName.isBlank() || editClassLevel.isBlank() || editAdmNo.isBlank() || editDob.isBlank()) {
                                        Toast.makeText(context, "Please fill in all starred properties!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    val updatedStudent = student.copy(
                                        fullName = editName,
                                        classLevel = editClassLevel,
                                        admissionNumber = editAdmNo,
                                        dateOfBirth = editDob,
                                        gender = editGender,
                                        status = editStatus
                                    )
                                    viewModel.updateStudent(updatedStudent)
                                    isEditMode = false
                                    Toast.makeText(context, "Student profile successfully updated!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Profile")
                            }
                        }
                    }
                } else {
                    // Non-editing detail view and Tabs breakdown
                    
                    // Student Main Header badge
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(student.fullName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (student.status == "Active") Color(0xFFE8F5E9)
                                                else Color(0xFFFFEBEE)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(student.status.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (student.status == "Active") Color(0xFF2E7D32) else Color(0xFFC62828))
                                    }
                                }
                                Text("Adm No: ${student.admissionNumber} | Class Level: ${student.classLevel} | Sex: ${student.gender}", fontSize = 11.sp, color = Color.Gray)
                                Text("Guardian: ${linkedFamily?.guardianName ?: "No Link Parent"} (${linkedFamily?.guardianPhone ?: "No Phone"})", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                Text("Date of Birth: ${student.dateOfBirth}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Activity breakdown tabs scroll
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabState,
                        edgePadding = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(selected = selectedTabState == 0, onClick = { selectedTabState = 0 }, text = { Text("Bills (₦)", fontSize = 10.sp, fontWeight = FontWeight.Bold) })
                        Tab(selected = selectedTabState == 1, onClick = { selectedTabState = 1 }, text = { Text("Payments", fontSize = 10.sp, fontWeight = FontWeight.Bold) })
                        Tab(selected = selectedTabState == 2, onClick = { selectedTabState = 2 }, text = { Text("Events", fontSize = 10.sp, fontWeight = FontWeight.Bold) })
                        Tab(selected = selectedTabState == 3, onClick = { selectedTabState = 3 }, text = { Text("Issued Store", fontSize = 10.sp, fontWeight = FontWeight.Bold) })
                        Tab(selected = selectedTabState == 4, onClick = { selectedTabState = 4 }, text = { Text("Alerts", fontSize = 10.sp, fontWeight = FontWeight.Bold) })
                    }

                    // Tab contents layout
                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTabState) {
                            0 -> {
                                // Bills / Fee Assignments tab
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Mapped Bills",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (canModify) {
                                            IconButton(
                                                onClick = { showAddAssignmentDialog = true },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Fee Record",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    if (studentAssignments.isEmpty()) {
                                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text("No termly fee assignments mapped to student yet.", color = Color.Gray, fontSize = 12.sp)
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(studentAssignments) { assign ->
                                                val sTerm = terms.find { it.termId == assign.termId }
                                                val sCategory = feeCategories.find { it.categoryId == assign.categoryId }
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(sCategory?.name ?: "Tuition Fee", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                                Text(sTerm?.termName ?: "Term 1", fontSize = 10.sp, color = Color.Gray)
                                                            }
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                StatusLabelBadge(status = assign.status)
                                                                if (canModify) {
                                                                    Spacer(modifier = Modifier.width(8.dp))
                                                                    IconButton(
                                                                        onClick = { showEditAssignmentDialog = assign },
                                                                        modifier = Modifier.size(24.dp)
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = Icons.Default.Edit,
                                                                            contentDescription = "Edit Fee Record",
                                                                            tint = MaterialTheme.colorScheme.primary,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text("Bill: ₦${String.format("%,.0f", assign.amountExpected)}", fontSize = 11.sp)
                                                            Text("Paid: ₦${String.format("%,.0f", assign.amountPaid)}", fontSize = 11.sp, color = Color(0xFF2E7D32))
                                                            Text("Owes: ₦${String.format("%,.0f", assign.balance)}", fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                                                        }
                                                        if (assign.dueDate.isNotBlank()) {
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text("Due Date: ${assign.dueDate}", fontSize = 10.sp, color = Color.DarkGray)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (showAddAssignmentDialog) {
                                    ManageStudentFeeDialog(
                                        student = student,
                                        assignment = null,
                                        terms = terms,
                                        categories = feeCategories,
                                        onDismiss = { showAddAssignmentDialog = false },
                                        onSubmit = { termId, catId, expected, paid, due, status ->
                                            viewModel.assignFeeToStudent(student.studentId, termId, catId, expected, due, paid, status)
                                            showAddAssignmentDialog = false
                                            Toast.makeText(context, "Fee record assigned successfully!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }

                                if (showEditAssignmentDialog != null) {
                                    ManageStudentFeeDialog(
                                        student = student,
                                        assignment = showEditAssignmentDialog,
                                        terms = terms,
                                        categories = feeCategories,
                                        onDismiss = { showEditAssignmentDialog = null },
                                        onSubmit = { termId, catId, expected, paid, due, status ->
                                            viewModel.assignFeeToStudent(student.studentId, termId, catId, expected, due, paid, status)
                                            showEditAssignmentDialog = null
                                            Toast.makeText(context, "Fee record updated successfully!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                            1 -> {
                                // Payments ledger tab
                                if (studentPayments.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No fee payments processed yet.", color = Color.Gray, fontSize = 12.sp)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(studentPayments) { p ->
                                            val sCategory = feeCategories.find { it.categoryId == p.categoryId }
                                            val sTerm = terms.find { it.termId == p.termId }
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text("₦${String.format("%,.0f", p.amountPaid)} Paid", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                                                            Text("Receipt: ${p.receiptNumber} | via: ${p.paymentMethod}", fontSize = 10.sp, color = Color.Gray)
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                viewModel.exportReceiptPDF(p.paymentId) { file ->
                                                                    if (file != null) {
                                                                        shareReceiptFile(context, file)
                                                                    } else {
                                                                        Toast.makeText(context, "Error printing payment receipt!", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            },
                                                            modifier = Modifier.size(24.dp)
                                                        ) {
                                                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Receipt", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "Term: ${sTerm?.termName} | Category: ${sCategory?.name ?: "School Fee"}",
                                                        fontSize = 10.sp,
                                                        color = Color.DarkGray
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                // School Events tab
                                if (studentEventPayments.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No events ledger associated with student.", color = Color.Gray, fontSize = 12.sp)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(studentEventPayments) { ep ->
                                            val evt = events.find { it.eventId == ep.eventId }
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text(evt?.eventName ?: "School Event", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                            Text("Cost: ₦${String.format("%,.0f", ep.amountExpected)} | Date: ${evt?.date ?: "N/A"}", fontSize = 10.sp, color = Color.Gray)
                                                        }
                                                        StatusLabelBadge(status = ep.status)
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text("Amount Paid: ₦${String.format("%,.0f", ep.amountPaid)} (Owes: ₦${String.format("%,.0f", ep.balance)})", fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            3 -> {
                                // Store/Uniform Transactions
                                if (studentInventoryTransactions.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No store inventory issues recorded.", color = Color.Gray, fontSize = 12.sp)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(studentInventoryTransactions) { tx ->
                                            val baseItem = inventoryItems.find { it.itemId == tx.itemId }
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(baseItem?.itemName ?: "Store Item", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(tx.date))
                                                        Text("Issue Type: ${tx.type} | Date: $dateStr", fontSize = 10.sp, color = Color.Gray)
                                                    }
                                                    Text("${tx.quantity} units", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            4 -> {
                                // Student Alerts Tab
                                if (studentAlerts.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No pending compliance notices or alerts.", color = Color.Gray, fontSize = 12.sp)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(studentAlerts) { alert ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("Overdue Compliance Notice", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(alert.message, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete Student Record?") },
            text = { Text("Are you sure you want to permanently delete ${student.fullName}'s academic registers and billing ledgers? This cascades on all payments history metrics completely!") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeStudent(student)
                        showDeleteConfirmDialog = false
                        onDismiss()
                        Toast.makeText(context, "${student.fullName}'s files permanently deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Helper visual element Badge
@Composable
fun StatusLabelBadge(status: String) {
    val config = when (status) {
        "Paid" -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "Partial" -> Pair(Color(0xFFFFF3E0), Color(0xFFEF6C00))
        else -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(config.first)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(status, color = config.second, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}


// ==========================================
// C. PAYMENTS LOGGING & RECEIPT DRAWER
// ==========================================
@Composable
fun PaymentsLoggingScreen(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val payments by viewModel.filteredPayments.collectAsState()
    val students by viewModel.filteredStudents.collectAsState()
    val activeTerm by viewModel.activeTerm.collectAsState()
    val categories by viewModel.filteredFeeCategories.collectAsState()

    var showLogPaymentForm by remember { mutableStateOf(false) }
    val userRole by viewModel.userRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Landed Receipts Ledger",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track and authorize tuition receipts audit log.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (userRole != "Staff-viewer") {
                Button(onClick = { showLogPaymentForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Log payment")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Collect Fee", fontSize = 12.sp)
                }
            }
        }

        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No payment transactions recorded yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(payments) { pay ->
                    val matchedStd = students.find { it.studentId == pay.studentId }
                    val matchedCat = categories.find { it.categoryId == pay.categoryId }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(matchedStd?.fullName ?: "Unknown Student", fontWeight = FontWeight.Bold)
                                    Text("Receipt: ${pay.receiptNumber}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(
                                    "₦" + String.format("%,.2f", pay.amountPaid),
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2E7D32),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Allocated: ${matchedCat?.name ?: "Fees"} | Met: ${pay.paymentMethod}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        viewModel.exportReceiptPDF(pay.paymentId) { file ->
                                            if (file != null) {
                                                Toast.makeText(context, "PDF saved to Downloads directory!", Toast.LENGTH_SHORT).show()
                                                // Trigger native share intent
                                                shareReceiptFile(context, file)
                                            } else {
                                                Toast.makeText(context, "Failed to compile receipt PDF canvas.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "Receipt PDF", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Receipt PDF", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogPaymentForm) {
        CollectPaymentModalDialog(
            students = students,
            activeTerm = activeTerm,
            categories = categories,
            onDismiss = { showLogPaymentForm = false },
            onSubmit = { sId, tId, cId, amt, method, notes ->
                viewModel.recordFeePayment(sId, tId, cId, amt, method, notes) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (success) {
                        showLogPaymentForm = false
                    }
                }
            }
        )
    }
}

// Native Share Intent Trigger
fun shareReceiptFile(context: android.content.Context, file: File) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Tuition Payment Receipt"))
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open share layout", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CollectPaymentModalDialog(
    students: List<Student>,
    activeTerm: Term?,
    categories: List<FeeCategory>,
    onDismiss: () -> Unit,
    onSubmit: (Long, Long, Long, Double, String, String?) -> Unit
) {
    var studentId by remember { mutableStateOf(if (students.isNotEmpty()) students.first().studentId else 0L) }
    var categoryId by remember { mutableStateOf(if (categories.isNotEmpty()) categories.first().categoryId else 0L) }
    var amountText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Bank Transfer") }
    var notes by remember { mutableStateOf("") }

    var searchStudentInput by remember { mutableStateOf("") }
    var studentExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }

    val filteredStudents = remember(students, searchStudentInput) {
        students.filter { it.fullName.contains(searchStudentInput, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Collect Tuition / Log Fee", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                if (activeTerm == null) {
                    Text("Error: Register and set an academic term as active first inside settings!", color = Color.Red, fontSize = 12.sp)
                } else {
                    // Search and Select Student Dropdown
                    Text("Select Paying Student *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val activeStd = students.find { it.studentId == studentId }
                    Box {
                        OutlinedButton(onClick = { studentExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(activeStd?.fullName ?: "Choose Student")
                        }
                        DropdownMenu(
                            expanded = studentExpanded,
                            onDismissRequest = { studentExpanded = false },
                            modifier = Modifier.heightIn(max = 240.dp)
                        ) {
                            OutlinedTextField(
                                value = searchStudentInput,
                                onValueChange = { searchStudentInput = it },
                                placeholder = { Text("Search Students...") },
                                modifier = Modifier.padding(8.dp),
                                singleLine = true
                            )
                            filteredStudents.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.fullName} (${s.classLevel})") },
                                    onClick = {
                                        studentId = s.studentId
                                        studentExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Select Category dropdown
                    Text("Select Fee Allocation Category *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val activeCat = categories.find { it.categoryId == categoryId }
                    Box {
                        OutlinedButton(onClick = { categoryExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(activeCat?.name ?: "Choose Category")
                        }
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.name} (₦${String.format("%,.0f", cat.defaultAmount)})") },
                                    onClick = {
                                        categoryId = cat.categoryId
                                        amountText = cat.defaultAmount.toInt().toString()
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Raw payment amount input
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Payment Amount (₦) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    // Method picker
                    Text("Payment channel met", fontSize = 11.sp)
                    val channels = listOf("Cash", "Bank Transfer", "POS", "Mobile Money")
                    Box {
                        OutlinedButton(onClick = { methodExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(paymentMethod)
                        }
                        DropdownMenu(expanded = methodExpanded, onDismissRequest = { methodExpanded = false }) {
                            channels.forEach { channel ->
                                DropdownMenuItem(text = { Text(channel) }, onClick = { paymentMethod = channel; methodExpanded = false })
                            }
                        }
                    }

                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Operator remarks / memo") }, singleLine = true)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSubmit(studentId, activeTerm.termId, categoryId, amountText.toDoubleOrNull() ?: 0.0, paymentMethod, notes)
                            },
                            enabled = studentId != 0L && categoryId != 0L && amountText.isNotBlank()
                        ) {
                            Text("Collect Payment")
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// D. EVENTS PAYMENTS MODULE
// ==========================================
@Composable
fun EventsBillingScreen(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val events by viewModel.filteredEvents.collectAsState()
    val eventPayments by viewModel.eventPayments.collectAsState()
    val students by viewModel.filteredStudents.collectAsState()

    var showAddEventForm by remember { mutableStateOf(false) }
    var selectedEventDetails by remember { mutableStateOf<SchoolEvent?>(null) }
    val userRole by viewModel.userRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Special Events Escrow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track excursion and graduation fees collections.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (userRole != "Staff-viewer") {
                Button(onClick = { showAddEventForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Event")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Event", fontSize = 12.sp)
                }
            }
        }

        if (events.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No designated special school events active.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(events) { event ->
                    val matchingPaymentsSum = eventPayments.filter { it.eventId == event.eventId }.sumOf { it.amountPaid }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedEventDetails = event },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(event.eventName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Cost: ₦${String.format("%,.0f", event.amountRequired)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Scheduled: ${event.date} | Class target: ${event.applicableClasses}", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Secured Balance Pool:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₦${String.format("%,.2f", matchingPaymentsSum)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEventForm) {
        AddEventModalDialog(
            onDismiss = { showAddEventForm = false },
            onSubmit = { name, desc, date, cost, classes, sec ->
                viewModel.addNewEvent(name, desc, date, cost, classes, sec)
                showAddEventForm = false
            }
        )
    }

    if (selectedEventDetails != null) {
        EventMappedStudentsDialog(
            event = selectedEventDetails!!,
            students = students,
            eventPayments = eventPayments,
            onDismiss = { selectedEventDetails = null },
            onLogPay = { evId, stdId, amt ->
                viewModel.recordEventPayment(evId, stdId, amt) { status, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            viewModel = viewModel
        )
    }
}

@Composable
fun AddEventModalDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String?, String, Double, List<String>, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2026-06-25") }
    var costText by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Primary") }

    val classesOptions = listOf("Pre-School", "Grade 1", "Grade 2", "Grade 3", "Grade 4", "Grade 5", "Grade 6", "JS 1", "JS 2", "JS 3", "SS 1", "SS 2", "SS 3")
    val selectedClasses = remember { mutableStateListOf<String>() }
    var sExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 530.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Designate Special Event / Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Event Header (e.g. Science Visit) *") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Detailed Objective") }, singleLine = true)
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Scheduled Date (yyyy-mm-dd) *") }, singleLine = true)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        OutlinedTextField(value = costText, onValueChange = { costText = it }, label = { Text("Pass Ticket Cost (₦) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text("School Section *", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Box {
                            OutlinedButton(onClick = { sExp = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(section, maxLines = 1)
                            }
                            DropdownMenu(expanded = sExp, onDismissRequest = { sExp = false }) {
                                listOf("Nursery", "Primary", "Secondary").forEach { s ->
                                    DropdownMenuItem(text = { Text(s) }, onClick = { section = s; sExp = false })
                                }
                            }
                        }
                    }
                }

                Text("Applicable Class Cohorts *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(classesOptions) { cls ->
                        val isSel = selectedClasses.contains(cls)
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                if (isSel) selectedClasses.remove(cls) else selectedClasses.add(cls)
                            },
                            label = { Text(cls, fontSize = 10.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(name, desc.ifBlank { null }, date, costText.toDoubleOrNull() ?: 0.0, selectedClasses.toList(), section) },
                        enabled = name.isNotBlank() && costText.isNotBlank() && selectedClasses.isNotEmpty()
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

@Composable
fun EventMappedStudentsDialog(
    event: SchoolEvent,
    students: List<Student>,
    eventPayments: List<EventPayment>,
    onDismiss: () -> Unit,
    onLogPay: (Long, Long, Double) -> Unit,
    viewModel: SchoolViewModel
) {
    val activeRole by viewModel.userRole.collectAsState()
    val classesArray = remember { event.applicableClasses.split(",").map { it.trim() } }
    val matchingStudents = remember(students, classesArray) {
        students.filter { it.classLevel in classesArray }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Escrow Ledger: ${event.eventName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }

                Text("Mapped Students Billing History (${matchingStudents.size})", fontSize = 12.sp, color = Color.Gray)

                if (matchingStudents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No students currently set up in ${event.applicableClasses}", fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(matchingStudents) { mStd ->
                            val matchedBill = eventPayments.find { it.eventId == event.eventId && it.studentId == mStd.studentId }
                            val amtPaid = matchedBill?.amountPaid ?: 0.0
                            val bal = (event.amountRequired - amtPaid).coerceAtLeast(0.0)
                            val status = matchedBill?.status ?: "Unpaid"

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mStd.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Balance: ₦${String.format("%,.0f", bal)} | Status: $status", fontSize = 11.sp, color = Color.Gray)
                                    }

                                    // Direct pay button if due
                                    if (status != "Paid" && activeRole != "Staff-viewer") {
                                        Button(
                                            onClick = { onLogPay(event.eventId, mStd.studentId, event.amountRequired) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Pay ₦" + event.amountRequired.toInt(), fontSize = 10.sp)
                                        }
                                    } else {
                                        StatusLabelBadge(status = status)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// E. STAFF PAYROLL MODULE
// ==========================================
@Composable
fun StaffPayrollScreen(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val staffList by viewModel.filteredStaff.collectAsState()
    val payrollHistoricalList by viewModel.staffPayments.collectAsState()

    var showAddStaffForm by remember { mutableStateOf(false) }
    var selectedStaffMember by remember { mutableStateOf<Staff?>(null) }
    val userRole by viewModel.userRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Staff & Salaries Base",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Verify teacher payslips and bank details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (userRole != "Staff-viewer") {
                Button(onClick = { showAddStaffForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Staff")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Register Staff", fontSize = 12.sp)
                }
            }
        }

        if (staffList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No designated staff recorded.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(staffList) { employee ->
                    val totalMayPaid = payrollHistoricalList.filter { it.staffId == employee.staffId }.sumOf { it.amountPaid }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStaffMember = employee },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(employee.fullName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Role: ${employee.role} | Contacts: ${employee.phone}", fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(
                                    "₦" + String.format("%,.0f", employee.salaryAmount),
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Audited Pay: ₦${String.format("%,.0f", totalMayPaid)}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Bank: ${employee.bankDetails ?: "Pending Set"}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStaffForm) {
        AddStaffModalDialog(
            onDismiss = { showAddStaffForm = false },
            onSubmit = { name, role, phone, email, dateEmp, salary, bank, sec ->
                viewModel.addStaffMember(name, role, phone, email, dateEmp, salary, bank, sec)
                showAddStaffForm = false
            }
        )
    }

    if (selectedStaffMember != null) {
        StaffPayrollLogDialog(
            staff = selectedStaffMember!!,
            payments = payrollHistoricalList,
            onDismiss = { selectedStaffMember = null },
            onLogPayroll = { stfId, prd, amt, ex, type, notes ->
                viewModel.recordStaffSalary(stfId, prd, amt, ex, type, notes)
                Toast.makeText(context, "Salary transaction saved!", Toast.LENGTH_SHORT).show()
            },
            viewModel = viewModel
        )
    }
}

@Composable
fun AddStaffModalDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String?, String, Double, String?, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Teacher") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dateEmp by remember { mutableStateOf("2025-09-01") }
    var salaryText by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Primary") }

    var roleExp by remember { mutableStateOf(false) }
    var sectionExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 530.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Register Employee Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Staff Full Name *") }, singleLine = true)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Role Dropdown
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Designation", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Box {
                            OutlinedButton(onClick = { roleExp = true }, modifier = Modifier.fillMaxWidth()) { Text(role) }
                            DropdownMenu(expanded = roleExp, onDismissRequest = { roleExp = false }) {
                                listOf("Teacher", "Admin", "Bursar", "Support Staff").forEach { r ->
                                    DropdownMenuItem(text = { Text(r) }, onClick = { role = r; roleExp = false })
                                }
                            }
                        }
                    }

                    // Section Dropdown
                    Column(modifier = Modifier.weight(1f)) {
                        Text("School Section", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Box {
                            OutlinedButton(onClick = { sectionExp = true }, modifier = Modifier.fillMaxWidth()) { Text(section) }
                            DropdownMenu(expanded = sectionExp, onDismissRequest = { sectionExp = false }) {
                                listOf("Nursery", "Primary", "Secondary").forEach { s ->
                                    DropdownMenuItem(text = { Text(s) }, onClick = { section = s; sectionExp = false })
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Link *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = dateEmp, onValueChange = { dateEmp = it }, label = { Text("Date Employed (yyyy-mm-dd) *") }, singleLine = true)
                OutlinedTextField(value = salaryText, onValueChange = { salaryText = it }, label = { Text("Approved Base Salary (₦) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = bank, onValueChange = { bank = it }, label = { Text("Bank Details (Bank - AccNo)") }, singleLine = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(name, role, phone, email, dateEmp, salaryText.toDoubleOrNull() ?: 0.0, bank, section) },
                        enabled = name.isNotBlank() && phone.isNotBlank() && salaryText.isNotBlank()
                    ) {
                        Text("Register")
                    }
                }
            }
        }
    }
}

@Composable
fun StaffPayrollLogDialog(
    staff: Staff,
    payments: List<StaffPayment>,
    onDismiss: () -> Unit,
    onLogPayroll: (Long, String, Double, Double, String, String?) -> Unit,
    viewModel: SchoolViewModel
) {
    val activeRole by viewModel.userRole.collectAsState()
    val staffPays = remember(payments) { payments.filter { it.staffId == staff.staffId } }

    var periodInput by remember { mutableStateOf("2026-06") }
    var overrideExpectedInput by remember { mutableStateOf(staff.salaryAmount.toInt().toString()) }
    var amountPaidInput by remember { mutableStateOf(staff.salaryAmount.toInt().toString()) }
    var notesInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Payroll: ${staff.fullName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }

                // Add Salary Form if not read-only
                if (activeRole != "Staff-viewer") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Disburse Monthly Pay Slip", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = periodInput,
                                    onValueChange = { periodInput = it },
                                    label = { Text("Period") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = amountPaidInput,
                                    onValueChange = { amountPaidInput = it },
                                    label = { Text("Amt Paid") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = notesInput,
                                onValueChange = { notesInput = it },
                                label = { Text("Log remarks") },
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val amtVal = amountPaidInput.toDoubleOrNull() ?: 0.0
                                    val expVal = overrideExpectedInput.toDoubleOrNull() ?: staff.salaryAmount
                                    onLogPayroll(staff.staffId, periodInput, amtVal, expVal, "Salary", notesInput)
                                    notesInput = ""
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Disburse", fontSize = 11.sp)
                            }
                        }
                    }
                }

                Text("Audited Disbursement History", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                if (staffPays.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No paycheck logs recorded yet for staff.", fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(staffPays) { payslip ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Month: ${payslip.period}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        val formD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(payslip.paymentDate))
                                        Text("Date Paid: $formD | Remarks: ${payslip.notes ?: "None"}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Text(
                                        "₦" + String.format("%,.0f", payslip.amountPaid),
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// F. INVENTORY STOCK MANAGEMENT MODULE
// ==========================================
@Composable
fun InventoryStockScreen(viewModel: SchoolViewModel) {
    val items by viewModel.inventory.collectAsState()
    val transactionsLog by viewModel.inventoryTransactions.collectAsState()
    val students by viewModel.students.collectAsState()

    var showAddItemForm by remember { mutableStateOf(false) }
    var selectedItemDetails by remember { mutableStateOf<InventoryItem?>(null) }
    val userRole by viewModel.userRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Inventory & Uniform Depots",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Observe school cardigan levels and textbook supply.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (userRole != "Staff-viewer") {
                Button(onClick = { showAddItemForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Item", fontSize = 12.sp)
                }
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Inventory storage parameters unseeded.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(items) { depotItem ->
                    val isLowStock = depotItem.quantityInStock <= depotItem.reorderThreshold

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedItemDetails = depotItem },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(depotItem.itemName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    if (isLowStock) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFFFCDD2))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("LOW STOCK", color = Color(0xFFC62828), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text("In: ${depotItem.quantityInStock} units", fontWeight = FontWeight.Bold, color = if (isLowStock) Color(0xFFC62828) else Color(0xFF2E7D32))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Category: ${depotItem.category} | Restocked: ${depotItem.lastRestockedDate}", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Threshold limit: ${depotItem.reorderThreshold} units", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Unit Cost: ₦${String.format("%,.0f", depotItem.unitCost)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddItemForm) {
        AddInventoryItemModalDialog(
            onDismiss = { showAddItemForm = false },
            onSubmit = { name, category, qty, cost, thr, sup ->
                viewModel.addInventoryItem(name, category, qty, cost, thr, sup)
                showAddItemForm = false
            }
        )
    }

    if (selectedItemDetails != null) {
        InventoryTransactionDialog(
            item = selectedItemDetails!!,
            students = students,
            transactionsLog = transactionsLog,
            onDismiss = { selectedItemDetails = null },
            onLogTx = { itemId, type, qty, stdId ->
                viewModel.logInventoryTransaction(itemId, type, qty, stdId, 2)
            },
            viewModel = viewModel
        )
    }
}

@Composable
fun AddInventoryItemModalDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, Double, Int, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Books") }
    var qtyText by remember { mutableStateOf("") }
    var costText by remember { mutableStateOf("") }
    var thresholdText by remember { mutableStateOf("") }
    var supplierText by remember { mutableStateOf("") }

    var catExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Add Depot Stock Unit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name Header *") }, singleLine = true)

                // Category Dropdown
                Text("Select Item Category *", fontSize = 11.sp)
                Box {
                    Button(onClick = { catExp = true }, modifier = Modifier.fillMaxWidth()) { Text(category) }
                    DropdownMenu(expanded = catExp, onDismissRequest = { catExp = false }) {
                        listOf("Books", "Uniforms", "Furniture", "Stationery", "Equipment").forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catExp = false })
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qtyText, onValueChange = { qtyText = it }, label = { Text("Initial Stock *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = thresholdText, onValueChange = { thresholdText = it }, label = { Text("Limit Alert *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = costText, onValueChange = { costText = it }, label = { Text("Acquisition Unit Cost (₦) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = supplierText, onValueChange = { supplierText = it }, label = { Text("Supplier Label (Optional)") }, singleLine = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSubmit(
                                name, category,
                                qtyText.toIntOrNull() ?: 0,
                                costText.toDoubleOrNull() ?: 0.0,
                                thresholdText.toIntOrNull() ?: 0,
                                supplierText
                            )
                        },
                        enabled = name.isNotBlank() && qtyText.isNotBlank() && costText.isNotBlank() && thresholdText.isNotBlank()
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryTransactionDialog(
    item: InventoryItem,
    students: List<Student>,
    transactionsLog: List<InventoryTransaction>,
    onDismiss: () -> Unit,
    onLogTx: (Long, String, Int, Long?) -> Unit,
    viewModel: SchoolViewModel
) {
    val activeRole by viewModel.userRole.collectAsState()
    val matchingLogs = remember(transactionsLog) { transactionsLog.filter { it.itemId == item.itemId } }

    var logType by remember { mutableStateOf("Restock") }
    var qtyInput by remember { mutableStateOf("") }
    var selectedStudentId by remember { mutableStateOf<Long?>(null) }

    var typeExp by remember { mutableStateOf(false) }
    var studentExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Stock Card: ${item.itemName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }

                // Log change form
                if (activeRole != "Staff-viewer") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Post Stock Ledger Adjustment", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Transition type picker
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(onClick = { typeExp = true }, modifier = Modifier.fillMaxWidth()) { Text(logType) }
                                    DropdownMenu(expanded = typeExp, onDismissRequest = { typeExp = false }) {
                                        listOf("Restock", "Issued/Sold", "Damaged/Written-off").forEach { t ->
                                            DropdownMenuItem(text = { Text(t) }, onClick = { logType = t; typeExp = false })
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = qtyInput,
                                    onValueChange = { qtyInput = it },
                                    label = { Text("Quantity") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (logType == "Issued/Sold") {
                                // If issuing, we can optionally link to student to auto-create fee category uniforms bill later!
                                Text("Assign Issued Student link", fontSize = 10.sp)
                                val currentLink = students.find { it.studentId == selectedStudentId }
                                Box {
                                    OutlinedButton(onClick = { studentExp = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text(currentLink?.fullName ?: "Choose Link student (Optional)")
                                    }
                                    DropdownMenu(expanded = studentExp, onDismissRequest = { studentExp = false }) {
                                        DropdownMenuItem(text = { Text("No Student Link") }, onClick = { selectedStudentId = null; studentExp = false })
                                        students.forEach { s ->
                                            DropdownMenuItem(text = { Text(s.fullName) }, onClick = { selectedStudentId = s.studentId; studentExp = false })
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val qVal = qtyInput.toIntOrNull() ?: 0
                                    onLogTx(item.itemId, logType, qVal, selectedStudentId)
                                    qtyInput = ""
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Post Adjustment", fontSize = 11.sp)
                            }
                        }
                    }
                }

                Text("Audit Card Logs Tracing", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                if (matchingLogs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No stock adjustments posted.", fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(matchingLogs) { log ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(log.type, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        val formD = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(log.date))
                                        Text("Date: $formD", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Text(
                                        text = "${if (log.type == "Restock") "+" else "-"}${log.quantity} units",
                                        fontWeight = FontWeight.Bold,
                                        color = if (log.type == "Restock") Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// G. REPORTING HUB & CSV EXPORTS
// ==========================================
@Composable
fun ReportingHubScreen(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    var triggerAutoReportSettings by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Academic Exporters Hub",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Generate and schedule compliance CSV balances summaries.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Automatic Reports Dispatcher",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Configure automatic email/notification reports intervals for administrators.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Switch(
                    checked = triggerAutoReportSettings,
                    onCheckedChange = {
                        triggerAutoReportSettings = it
                        Toast.makeText(context, if (it) "Auto Reports Scheduled: Weekly compliance summaries active!" else "Auto Reports disabled.", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        Text("Available Compliance Exporters", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Fee Collections Summary Log", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Export chronological log of received tuition rates.", fontSize = 11.sp, color = Color.Gray)
                    }
                    IconButton(
                        onClick = {
                            viewModel.getCollectionSummaryCsv { csv ->
                                saveCsvAndAcknowledge(context, "CollectionsSummary", csv)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download collection csv", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Defaulters Compliance Register", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Export critical list of students with zero payments.", fontSize = 11.sp, color = Color.Gray)
                    }
                    IconButton(
                        onClick = {
                            viewModel.getDefaultersSummaryCsv { csv ->
                                saveCsvAndAcknowledge(context, "DefaultersRegister", csv)
                            }
                        }
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download defaulters csv", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

fun saveCsvAndAcknowledge(context: android.content.Context, name: String, content: String) {
    try {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val file = File(dir, "$name-${System.currentTimeMillis()}.csv")
        file.writeText(content)
        Toast.makeText(context, "SUCCESS: Saved to Downloads: ${file.name}", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "ERROR writing file.", Toast.LENGTH_SHORT).show()
    }
}


// ==========================================
// H. CONFIGURATION / ROLE SETUP SCREEN
// ==========================================
@Composable
fun SetupConfigurationScreen(viewModel: SchoolViewModel) {
    val currentRole by viewModel.userRole.collectAsState()
    val termsList by viewModel.terms.collectAsState()
    val categoriesList by viewModel.filteredFeeCategories.collectAsState()

    var showAddTermForm by remember { mutableStateOf(false) }
    var showAddCategoryForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "System Setup & Control Panel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Manage configurations, academic sessions, and test authorization levels.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Test Role Toggle
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Acting User Security Level", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text("Select role to dynamically test screen security protections instantly.", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Admin", "Bursar", "Staff-viewer").forEach { role ->
                        val isSel = currentRole == role
                        ElevatedButton(
                            onClick = { viewModel.changeUserRole(role) },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(role, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Configuration Tabs Segment
        var activeSetupSeg by remember { mutableStateOf(0) } // 0: Academic Terms, 1: Category Mappings, 2: Security PIN, 3: App Theme, 4: Section Mappings
        ScrollableTabRow(selectedTabIndex = activeSetupSeg, edgePadding = 0.dp) {
            Tab(selected = activeSetupSeg == 0, onClick = { activeSetupSeg = 0 }, text = { Text("Terms") })
            Tab(selected = activeSetupSeg == 1, onClick = { activeSetupSeg = 1 }, text = { Text("Fee Mappings") })
            Tab(selected = activeSetupSeg == 2, onClick = { activeSetupSeg = 2 }, text = { Text("Security PIN") })
            Tab(selected = activeSetupSeg == 3, onClick = { activeSetupSeg = 3 }, text = { Text("App Theme") })
            Tab(selected = activeSetupSeg == 4, onClick = { activeSetupSeg = 4 }, text = { Text("Sections") })
        }

        when (activeSetupSeg) {
            0 -> {
                // Terms Management segment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Academic Terms Setup", fontWeight = FontWeight.Bold)
                    if (currentRole == "Admin") {
                        Button(onClick = { showAddTermForm = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add term")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Term", fontSize = 12.sp)
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(termsList) { term ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(term.termName, fontWeight = FontWeight.Bold)
                                        if (term.isActive) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFE8F5E9))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("ACTIVE", color = Color(0xFF2E7D32), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text("A/Y: ${term.academicYear} | Runs: ${term.startDate} to ${term.endDate}", fontSize = 11.sp, color = Color.Gray)
                                }
                                if (!term.isActive && currentRole == "Admin") {
                                    OutlinedButton(onClick = { viewModel.makeTermActive(term) }) {
                                        Text("Activate", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Fee Categories segment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Standard Fee Specifications", fontWeight = FontWeight.Bold)
                    if (currentRole == "Admin") {
                        Button(onClick = { showAddCategoryForm = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add cat")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Specification", fontSize = 12.sp)
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(categoriesList) { cat ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cat.name, fontWeight = FontWeight.Bold)
                                    Text("₦" + String.format("%,.0f", cat.defaultAmount), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(cat.description ?: "Default fee setup specification.", fontSize = 12.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Termly Recurring: ${if (cat.isRecurringPerTerm) "Yes" else "No"}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            2 -> {
                // Security PIN configuration segment
                SecurityPasscodeSettingsSection(viewModel)
            }
            3 -> {
                // Custom visually beautiful theme picker with cozy active characters illustration preview
                val currentTheme by viewModel.themeMode.collectAsState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CozyArtCharacterIllustration()
                    BeautifulThemeSelector(
                        currentTheme = currentTheme,
                        onThemeChanged = { viewModel.updateThemeMode(it) }
                    )
                }
            }
            4 -> {
                SectionManagementSettingsSection(viewModel)
            }
        }
    }

    if (showAddTermForm) {
        AddTermModalDialog(
            onDismiss = { showAddTermForm = false },
            onSubmit = { yr, name, start, end, active ->
                viewModel.addTerm(yr, name, start, end, active)
                showAddTermForm = false
            }
        )
    }

    if (showAddCategoryForm) {
        AddCategoryModalDialog(
            onDismiss = { showAddCategoryForm = false },
            onSubmit = { name, desc, rec, amt, sec ->
                viewModel.addFeeCategory(name, desc, rec, amt, sec)
                showAddCategoryForm = false
            }
        )
    }
}

@Composable
fun SecurityPasscodeSettingsSection(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val isPasscodeEnabled by viewModel.isPasscodeEnabled.collectAsState()
    val savedPasscode by viewModel.savedPasscode.collectAsState()
    val currentRole by viewModel.userRole.collectAsState()

    var currentPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var changeError by remember { mutableStateOf<String?>(null) }

    val canModify = currentRole != "Staff-viewer"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                        Text("Passcode Lock Protection", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Require entering a 4-digit security PIN on app launch or startup.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = isPasscodeEnabled,
                        onCheckedChange = { checked ->
                            if (canModify) {
                                viewModel.updatePasscodeEnabled(checked)
                                Toast.makeText(context, "Passcode protection ${if (checked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Staff view level cannot alter passcode settings", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = canModify
                    )
                }

                if (!canModify) {
                    Text(
                        text = "🔒 Security modification is locked: staff-viewer accounts cannot change passcodes.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        if (isPasscodeEnabled) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Change Security PIN Code", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Enter old pin and choose a new 4-digit security code for verification.", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = currentPinInput,
                        onValueChange = { if (it.length <= 4) currentPinInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Current PIN Code") },
                        placeholder = { Text("e.g. 1234") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canModify
                    )

                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 4) newPinInput = it.filter { c -> c.isDigit() } },
                        label = { Text("New 4-Digit PIN Code") },
                        placeholder = { Text("e.g. 9988") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canModify
                    )

                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { if (it.length <= 4) confirmPinInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Confirm New PIN Code") },
                        placeholder = { Text("e.g. 9988") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canModify
                    )

                    if (changeError != null) {
                        Text(changeError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = {
                            if (currentPinInput != savedPasscode) {
                                changeError = "Current PIN code is incorrect!"
                                return@Button
                            }
                            if (newPinInput.length != 4) {
                                changeError = "New PIN code must be exactly 4 digits!"
                                return@Button
                            }
                            if (newPinInput != confirmPinInput) {
                                changeError = "New PIN and Confirm PIN codes do not match!"
                                return@Button
                            }

                            viewModel.updatePasscodeValue(newPinInput)
                            currentPinInput = ""
                            newPinInput = ""
                            confirmPinInput = ""
                            changeError = null
                            Toast.makeText(context, "Passcode security PIN changed successfully!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = canModify
                    ) {
                        Text("Update Security PIN")
                    }
                }
            }
        }

        // --- Onboarding & User Session Controls ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Session & Onboarding Controls 🧪", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Instantly sign out of the school administrator workspace or reset the onboarding page slider to demo the complete welcome flows.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.setLoggedIn(false)
                            Toast.makeText(context, "Logged out successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Out", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.resetOnboarding()
                            Toast.makeText(context, "Onboarding and login state reset!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset State", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Demo", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AddTermModalDialog(onDismiss: () -> Unit, onSubmit: (String, String, String, String, Boolean) -> Unit) {
    var year by remember { mutableStateOf("2026/2027") }
    var name by remember { mutableStateOf("First Term") }
    var start by remember { mutableStateOf("2026-09-10") }
    var end by remember { mutableStateOf("2026-12-15") }
    var active by remember { mutableStateOf(false) }

    var nameExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Open Academic Session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Academic Session/Year *") }, singleLine = true)

                // Name drop
                Text("Choose Term Mapping", fontSize = 11.sp)
                Box {
                    Button(onClick = { nameExp = true }, modifier = Modifier.fillMaxWidth()) { Text(name) }
                    DropdownMenu(expanded = nameExp, onDismissRequest = { nameExp = false }) {
                        listOf("First Term", "Second Term", "Third Term").forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = { name = t; nameExp = false })
                        }
                    }
                }

                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Date *") }, singleLine = true)
                OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Date *") }, singleLine = true)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Set term as active session immediately")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(year, name, start, end, active) },
                        enabled = year.isNotBlank() && start.isNotBlank() && end.isNotBlank()
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

@Composable
fun AddCategoryModalDialog(onDismiss: () -> Unit, onSubmit: (String, String?, Boolean, Double, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var recurring by remember { mutableStateOf(true) }
    var amtText by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Primary") }

    var sectionExp by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Map Standard Fee Specification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Fee Specification Header *") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Billing target explanation") })
                OutlinedTextField(value = amtText, onValueChange = { amtText = it }, label = { Text("Default billing rate (₦) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)

                // Section dropdown selection
                Text("Target School Section *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(onClick = { sectionExp = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(section)
                    }
                    DropdownMenu(expanded = sectionExp, onDismissRequest = { sectionExp = false }) {
                        listOf("Nursery", "Primary", "Secondary").forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { section = s; sectionExp = false })
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = recurring, onCheckedChange = { recurring = it })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Recurring termly specification")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(name, desc.ifBlank { null }, recurring, amtText.toDoubleOrNull() ?: 0.0, section) },
                        enabled = name.isNotBlank() && amtText.isNotBlank()
                    ) {
                        Text("Save Mapping")
                    }
                }
            }
        }
    }
}


// ==========================================
// I. NOTIFICATION TRAYS PANELS
// ==========================================
@Composable
fun QuickAlertLogsTray(
    alerts: List<AlertLog>,
    onDismiss: () -> Unit,
    onAcknowledge: (Long) -> Unit,
    onRunScan: () -> Unit
) {
    val activeAlerts = remember(alerts) { alerts.filter { it.status == "Sent" } }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Alerts Active", tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "FCM & System Alert Logs",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Unresolved critical triggers (${activeAlerts.size})", fontSize = 12.sp, color = Color.Gray)
                    IconButton(onClick = onRunScan) {
                        Icon(Icons.Default.Refresh, contentDescription = "Run Scheduler", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (activeAlerts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.0f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "System Okay", tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("All school systems checking intact. No active limits triggered!", fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1.0f)
                    ) {
                        items(activeAlerts) { alert ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (alert.type) {
                                        "Low Stock" -> Color(0xFFFFF3E0)
                                        else -> Color(0xFFFFEBEE)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = alert.type.uppercase(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.sp,
                                            color = when (alert.type) {
                                                "Low Stock" -> Color(0xFFE65100)
                                                else -> Color(0xFFB71C1C)
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(alert.message, fontSize = 11.sp, lineHeight = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { onAcknowledge(alert.alertId) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "Silence Alert", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                  }
                              }
                          }
                      }
                  }
              }
          }
      }
    }

@Composable
fun SectionManagementSettingsSection(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.students.collectAsState()
    val allStaff by viewModel.staff.collectAsState()
    val allCategories by viewModel.feeCategories.collectAsState()
    val currentRole by viewModel.userRole.collectAsState()

    var activeSecConfig by remember { mutableStateOf("Primary") }

    val sectionsInfo = listOf(
        Triple("Nursery", "Early Years Education 🧸", "Nursery & Pre-School levels (ages 2-5). Focused on play, basic numeracy & cognitive skills."),
        Triple("Primary", "Elementary Foundation ✏️", "Lower & Upper Primary cohorts (Grades 1-6). Universal basic primary educational curriculums."),
        Triple("Secondary", "Advanced Scholar Secondary 🎓", "Junior & Senior Academy cohorts (JS1-SS3). Advanced secondary subject learning prep.")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Section Configuration Hub", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                "Link billing structures and staff access to Nursery, Primary, or Secondary branches.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Section Cards selector list
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sectionsInfo.forEach { (secName, title, desc) ->
                val isSelected = activeSecConfig == secName
                val studentsCount = allStudents.count { it.section == secName }
                val staffCount = allStaff.count { it.section == secName }
                val feeCount = allCategories.count { it.section == secName }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeSecConfig = secName },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("SELECTING", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        
                        Text(text = desc, fontSize = 11.sp, color = Color.Gray, lineHeight = 14.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AssistChip(
                                onClick = {},
                                label = { Text("$studentsCount Students", fontSize = 10.sp) },
                                leadingIcon = { Icon(Icons.Default.Person, null, modifier = Modifier.size(12.dp)) }
                            )
                            AssistChip(
                                onClick = {},
                                label = { Text("$staffCount Employees", fontSize = 10.sp) },
                                leadingIcon = { Icon(Icons.Default.People, null, modifier = Modifier.size(12.dp)) }
                            )
                            AssistChip(
                                onClick = {},
                                label = { Text("$feeCount Standard Fees", fontSize = 10.sp) },
                                leadingIcon = { Icon(Icons.Default.Settings, null, modifier = Modifier.size(12.dp)) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(MaterialTheme.colorScheme.outlineVariant))

        // Mapping actions for the selected section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛠️ Mappings Panel: ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(activeSecConfig.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }

                Text(
                    "Re-link/assign available fee categories or assign designated staff personnel to this branch below.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // 1. FEE CATEGORY ASSIGNMENTS / MANAGEMENT
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Linked Fee Structures", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                    val linkedFees = allCategories.filter { it.section == activeSecConfig }
                    if (linkedFees.isEmpty()) {
                        Text("No fee categories linked to this section.", fontSize = 11.sp, color = Color.Gray)
                    } else {
                        linkedFees.forEach { fee ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fee.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("Default: ₦${String.format("%,.0f", fee.defaultAmount)} | ${if (fee.isRecurringPerTerm) "Termly" else "One-off"}", fontSize = 10.sp, color = Color.Gray)
                                }
                                if (currentRole == "Admin") {
                                    var showReassignMenu by remember { mutableStateOf(false) }
                                    Box {
                                        TextButton(onClick = { showReassignMenu = true }) {
                                            Text("Transfer", fontSize = 10.sp)
                                        }
                                        DropdownMenu(expanded = showReassignMenu, onDismissRequest = { showReassignMenu = false }) {
                                            listOf("Nursery", "Primary", "Secondary").filter { it != activeSecConfig }.forEach { targetSec ->
                                                DropdownMenuItem(
                                                    text = { Text("Move to $targetSec") },
                                                    onClick = {
                                                        viewModel.updateFeeCategory(fee.copy(section = targetSec))
                                                        showReassignMenu = false
                                                        Toast.makeText(context, "${fee.name} transfered to $targetSec branch successfully!", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Button to add existing fee to this section
                    val otherSectFees = allCategories.filter { it.section != activeSecConfig }
                    if (otherSectFees.isNotEmpty() && currentRole == "Admin") {
                        var expandedFeeAssignDropdown by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expandedFeeAssignDropdown = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Link Existing Fee Category", fontSize = 11.sp)
                            }
                            DropdownMenu(
                                expanded = expandedFeeAssignDropdown,
                                onDismissRequest = { expandedFeeAssignDropdown = false }
                            ) {
                                otherSectFees.forEach { fee ->
                                    DropdownMenuItem(
                                        text = { Text("${fee.name} (${fee.section} -> $activeSecConfig)") },
                                        onClick = {
                                            viewModel.updateFeeCategory(fee.copy(section = activeSecConfig))
                                            expandedFeeAssignDropdown = false
                                            Toast.makeText(context, "${fee.name} now mapped to $activeSecConfig!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 2. STAFF ASSIGNMENTS / MANAGEMENT
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Assigned Staff & Teachers", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)

                    val linkedStaff = allStaff.filter { it.section == activeSecConfig }
                    if (linkedStaff.isEmpty()) {
                        Text("No staff personnel assigned to this section.", fontSize = 11.sp, color = Color.Gray)
                    } else {
                        linkedStaff.forEach { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(st.fullName, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(st.role, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        }
                                    }
                                    Text("Phone: ${st.phone} | Monthly rate: ₦${String.format("%,.0f", st.salaryAmount)}", fontSize = 10.sp, color = Color.Gray)
                                }
                                if (currentRole == "Admin") {
                                    var showReassignStaff by remember { mutableStateOf(false) }
                                    Box {
                                        TextButton(onClick = { showReassignStaff = true }) {
                                            Text("Transfer", fontSize = 10.sp)
                                        }
                                        DropdownMenu(expanded = showReassignStaff, onDismissRequest = { showReassignStaff = false }) {
                                            listOf("Nursery", "Primary", "Secondary").filter { it != activeSecConfig }.forEach { targetSec ->
                                                DropdownMenuItem(
                                                    text = { Text("Move to $targetSec") },
                                                    onClick = {
                                                        viewModel.updateStaffMember(st.copy(section = targetSec))
                                                        showReassignStaff = false
                                                        Toast.makeText(context, "${st.fullName} reassigned to $targetSec branch successfully!", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Button to assign existing staff to this section
                    val otherSectStaff = allStaff.filter { it.section != activeSecConfig }
                    if (otherSectStaff.isNotEmpty() && currentRole == "Admin") {
                        var expandedStaffAssignDropdown by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expandedStaffAssignDropdown = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Assign Existing Staff Member", fontSize = 11.sp)
                            }
                            DropdownMenu(
                                expanded = expandedStaffAssignDropdown,
                                onDismissRequest = { expandedStaffAssignDropdown = false }
                            ) {
                                otherSectStaff.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text("${st.fullName} (${st.role} - from ${st.section})") },
                                        onClick = {
                                            viewModel.updateStaffMember(st.copy(section = activeSecConfig))
                                            expandedStaffAssignDropdown = false
                                            Toast.makeText(context, "${st.fullName} assigned to $activeSecConfig section!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageStudentFeeDialog(
    student: Student,
    assignment: StudentFeeAssignment?, // null when we are adding, non-null when editing
    terms: List<Term>,
    categories: List<FeeCategory>,
    onDismiss: () -> Unit,
    onSubmit: (termId: Long, categoryId: Long, amount: Double, amountPaid: Double, dueDate: String, status: String) -> Unit
) {
    var selectedTermId by remember { mutableStateOf(assignment?.termId ?: terms.firstOrNull()?.termId ?: 0L) }
    var selectedCategoryId by remember { mutableStateOf(assignment?.categoryId ?: categories.firstOrNull()?.categoryId ?: 0L) }
    var amountText by remember { mutableStateOf(assignment?.amountExpected?.toString() ?: "") }
    var amountPaidText by remember { mutableStateOf(assignment?.amountPaid?.toString() ?: "0.0") }
    var dueDateText by remember { mutableStateOf(assignment?.dueDate ?: "2026-06-30") }
    var selectedStatus by remember { mutableStateOf(assignment?.status ?: "Unpaid") }

    var termDropdownExpanded by remember { mutableStateOf(false) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    // Pre-populate amount if adding and a category is selected
    LaunchedEffect(selectedCategoryId, assignment) {
        if (assignment == null) {
            val cat = categories.find { it.categoryId == selectedCategoryId }
            if (cat != null) {
                amountText = cat.defaultAmount.toString()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (assignment == null) "Map New Fee to Ward" else "Update Fee Record",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = "Student: ${student.fullName} (${student.classLevel})",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Medium
                )

                // Term selector
                Text("Select Billing Term", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box {
                    val currentTerm = terms.find { it.termId == selectedTermId }
                    OutlinedButton(
                        onClick = { if (assignment == null) termDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = assignment == null
                    ) {
                        Text(currentTerm?.termName ?: "Choose Term")
                    }
                    if (assignment == null) {
                        DropdownMenu(
                            expanded = termDropdownExpanded,
                            onDismissRequest = { termDropdownExpanded = false }
                        ) {
                            terms.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.termName) },
                                    onClick = {
                                        selectedTermId = t.termId
                                        termDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Category selector
                Text("Select Fee Category", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box {
                    val currentCategory = categories.find { it.categoryId == selectedCategoryId }
                    OutlinedButton(
                        onClick = { if (assignment == null) categoryDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = assignment == null
                    ) {
                        Text(currentCategory?.name ?: "Choose Category")
                    }
                    if (assignment == null) {
                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            categories.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.name) },
                                    onClick = {
                                        selectedCategoryId = c.categoryId
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Amount expected input
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Bill Amount (₦) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Amount paid input
                OutlinedTextField(
                    value = amountPaidText,
                    onValueChange = { amountPaidText = it },
                    label = { Text("Amount Paid (₦)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Due date
                OutlinedTextField(
                    value = dueDateText,
                    onValueChange = { dueDateText = it },
                    label = { Text("Due Date (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Status selection
                Text("Payment Status", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(
                        onClick = { statusDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedStatus)
                    }
                    DropdownMenu(
                        expanded = statusDropdownExpanded,
                        onDismissRequest = { statusDropdownExpanded = false }
                    ) {
                        listOf("Unpaid", "Partial", "Paid").forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    selectedStatus = s
                                    statusDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            val paid = amountPaidText.toDoubleOrNull() ?: 0.0
                            onSubmit(selectedTermId, selectedCategoryId, amt, paid, dueDateText, selectedStatus)
                        },
                        enabled = selectedTermId != 0L && selectedCategoryId != 0L && amountText.isNotBlank() && dueDateText.isNotBlank()
                    ) {
                        Text(if (assignment == null) "Assign" else "Update")
                    }
                }
            }
        }
    }
}
