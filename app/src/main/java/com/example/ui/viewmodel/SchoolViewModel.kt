package com.example.ui.viewmodel

import android.app.Application
import android.os.Environment
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.SchoolTrackApplication
import com.example.data.model.*
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SchoolViewModel(
    private val application: Application,
    private val repository: SchoolRepository
) : AndroidViewModel(application) {

    // --- Flows from Repository ---
    val userRole: StateFlow<String> = repository.getCurrentUserRole()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Admin")

    val families: StateFlow<List<Family>> = repository.getAllFamilies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<Student>> = repository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val terms: StateFlow<List<Term>> = repository.getAllTerms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTerm: StateFlow<Term?> = repository.getActiveTermFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val feeCategories: StateFlow<List<FeeCategory>> = repository.getAllFeeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feeAssignments: StateFlow<List<StudentFeeAssignment>> = repository.getAllFeeAssignments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = repository.getAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<SchoolEvent>> = repository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val eventPayments: StateFlow<List<EventPayment>> = repository.getAllEventPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staff: StateFlow<List<Staff>> = repository.getAllStaff()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staffPayments: StateFlow<List<StaffPayment>> = repository.getAllStaffPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory: StateFlow<List<InventoryItem>> = repository.getAllInventoryItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryTransactions: StateFlow<List<InventoryTransaction>> = repository.getAllInventoryTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<AlertLog>> = repository.getAllAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search/Filter State variables ---
    private val _selectedSectionFilter = MutableStateFlow("All")
    val selectedSectionFilter: StateFlow<String> = _selectedSectionFilter.asStateFlow()

    fun updateSectionFilter(section: String) {
        _selectedSectionFilter.value = section
    }

    val searchStudentsQuery = MutableStateFlow("")
    val selectedClassFilter = MutableStateFlow("All")
    val selectedStatusFilter = MutableStateFlow("All")

    // Filtered Students list
    val filteredStudents: StateFlow<List<Student>> = combine(
        students,
        searchStudentsQuery,
        selectedClassFilter,
        selectedStatusFilter,
        selectedSectionFilter
    ) { list, query, cls, status, sec ->
        list.filter { s ->
            (query.isBlank() || s.fullName.contains(query, ignoreCase = true) || s.admissionNumber.contains(query, ignoreCase = true)) &&
            (cls == "All" || s.classLevel == cls) &&
            (status == "All" || s.status == status) &&
            (sec == "All" || s.section == sec)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Staff list
    val filteredStaff: StateFlow<List<Staff>> = combine(
        staff,
        selectedSectionFilter
    ) { list, sec ->
        list.filter { sec == "All" || it.section == sec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Events list
    val filteredEvents: StateFlow<List<SchoolEvent>> = combine(
        events,
        selectedSectionFilter
    ) { list, sec ->
        list.filter { sec == "All" || it.section == sec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Fee Categories list
    val filteredFeeCategories: StateFlow<List<FeeCategory>> = combine(
        feeCategories,
        selectedSectionFilter
    ) { list, sec ->
        list.filter { sec == "All" || it.section == sec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Payments list
    val filteredPayments: StateFlow<List<Payment>> = combine(
        payments,
        selectedSectionFilter
    ) { list, sec ->
        list.filter { sec == "All" || it.section == sec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Fee Assignments list
    val filteredFeeAssignments: StateFlow<List<StudentFeeAssignment>> = combine(
        feeAssignments,
        selectedSectionFilter
    ) { list, sec ->
        list.filter { sec == "All" || it.section == sec }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchFamiliesQuery = MutableStateFlow("")

    val filteredFamilies: StateFlow<List<Family>> = combine(
        families,
        searchFamiliesQuery
    ) { list, query ->
        list.filter { f ->
            query.isBlank() ||
            f.guardianName.contains(query, ignoreCase = true) ||
            f.guardianPhone.contains(query, ignoreCase = true) ||
            f.guardianEmail?.contains(query, ignoreCase = true) == true ||
            f.address.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Selection States ---
    val selectedFamily = MutableStateFlow<Family?>(null)
    val selectedStudent = MutableStateFlow<Student?>(null)
    val selectedEvent = MutableStateFlow<SchoolEvent?>(null)
    val selectedStaff = MutableStateFlow<Staff?>(null)

    // --- Passcode / Data Security States ---
    private val securityPrefs = application.getSharedPreferences("school_track_prefs", android.content.Context.MODE_PRIVATE)

    private val _onboardingCompleted = MutableStateFlow(securityPrefs.getBoolean("onboarding_completed", false))
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _userLoggedIn = MutableStateFlow(securityPrefs.getBoolean("user_logged_in", false))
    val userLoggedIn: StateFlow<Boolean> = _userLoggedIn.asStateFlow()

    private val _registeredUsername = MutableStateFlow(securityPrefs.getString("registered_username", "admin") ?: "admin")
    val registeredUsername: StateFlow<String> = _registeredUsername.asStateFlow()

    private val _registeredPassword = MutableStateFlow(securityPrefs.getString("registered_password", "admin123") ?: "admin123")
    val registeredPassword: StateFlow<String> = _registeredPassword.asStateFlow()

    private val _registeredEmail = MutableStateFlow(securityPrefs.getString("registered_email", "admin@school.edu") ?: "admin@school.edu")
    val registeredEmail: StateFlow<String> = _registeredEmail.asStateFlow()

    fun completeOnboarding() {
        securityPrefs.edit().putBoolean("onboarding_completed", true).apply()
        _onboardingCompleted.value = true
    }

    fun resetOnboarding() {
        securityPrefs.edit()
            .putBoolean("onboarding_completed", false)
            .putBoolean("user_logged_in", false)
            .apply()
        _onboardingCompleted.value = false
        _userLoggedIn.value = false
    }

    fun setLoggedIn(loggedIn: Boolean) {
        securityPrefs.edit().putBoolean("user_logged_in", loggedIn).apply()
        _userLoggedIn.value = loggedIn
    }

    fun registerCredentials(username: String, email: String, pass: String, role: String) {
        securityPrefs.edit()
            .putString("registered_username", username)
            .putString("registered_password", pass)
            .putString("registered_email", email)
            .apply()
        _registeredUsername.value = username
        _registeredPassword.value = pass
        _registeredEmail.value = email
        changeUserRole(role)
    }

    private val _isPasscodeEnabled = MutableStateFlow(securityPrefs.getBoolean("passcode_enabled", true))
    val isPasscodeEnabled: StateFlow<Boolean> = _isPasscodeEnabled.asStateFlow()

    private val _savedPasscode = MutableStateFlow(securityPrefs.getString("passcode_value", "1234") ?: "1234")
    val savedPasscode: StateFlow<String> = _savedPasscode.asStateFlow()

    val isUserAuthenticated = MutableStateFlow(false)

    fun updatePasscodeEnabled(enabled: Boolean) {
        securityPrefs.edit().putBoolean("passcode_enabled", enabled).apply()
        _isPasscodeEnabled.value = enabled
        // If disabled, user is automatically authenticated
        if (!enabled) {
            isUserAuthenticated.value = true
        }
    }

    fun updatePasscodeValue(pin: String) {
        securityPrefs.edit().putString("passcode_value", pin).apply()
        _savedPasscode.value = pin
    }

    fun authenticateWithPasscode(pin: String): Boolean {
        return if (pin == _savedPasscode.value) {
            isUserAuthenticated.value = true
            true
        } else {
            false
        }
    }

    fun lockApp() {
        if (_isPasscodeEnabled.value) {
            isUserAuthenticated.value = false
        }
    }

    // --- Theme Preference ---
    private val _themeMode = MutableStateFlow(securityPrefs.getString("theme_mode", "system") ?: "system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun updateThemeMode(mode: String) {
        securityPrefs.edit().putString("theme_mode", mode).apply()
        _themeMode.value = mode
    }

    // --- Action Triggers ---
    fun changeUserRole(role: String) {
        viewModelScope.launch {
            repository.setAndSaveUserRole(role)
        }
    }

    fun addFamily(name: String, phone: String, email: String?, address: String, notes: String?) {
        viewModelScope.launch {
            if (name.isBlank() || phone.isBlank() || address.isBlank()) return@launch
            repository.addFamily(Family(
                guardianName = name,
                guardianPhone = phone,
                guardianEmail = email?.ifBlank { null },
                address = address,
                notes = notes?.ifBlank { null }
            ))
        }
    }

    fun addStudent(familyId: Long, name: String, dob: String, gender: String, classLevel: String, admNo: String, notes: String?, section: String = "Primary") {
        viewModelScope.launch {
            if (name.isBlank() || dob.isBlank() || admNo.isBlank()) return@launch
            val simpleDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.addStudent(Student(
                familyId = familyId,
                fullName = name,
                dateOfBirth = dob,
                gender = gender,
                classLevel = classLevel,
                admissionNumber = admNo,
                admissionDate = simpleDate,
                status = "Active",
                section = section
            ))
        }
    }

    fun removeStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun updateFamily(family: Family) {
        viewModelScope.launch {
            repository.updateFamily(family)
        }
    }

    fun removeFamily(family: Family) {
        viewModelScope.launch {
            repository.deleteFamily(family)
        }
    }

    fun addTerm(year: String, name: String, start: String, end: String, active: Boolean) {
        viewModelScope.launch {
            if (year.isBlank() || name.isBlank() || start.isBlank() || end.isBlank()) return@launch
            repository.addTerm(Term(
                academicYear = year,
                termName = name,
                startDate = start,
                endDate = end,
                isActive = active
            ))
        }
    }

    fun makeTermActive(term: Term) {
        viewModelScope.launch {
            repository.updateTerm(term.copy(isActive = true))
        }
    }

    fun addFeeCategory(name: String, desc: String?, isRecurring: Boolean, defaultAmt: Double, section: String = "Primary") {
        viewModelScope.launch {
            if (name.isBlank()) return@launch
            repository.addFeeCategory(FeeCategory(
                name = name,
                description = desc?.ifBlank { null },
                isRecurringPerTerm = isRecurring,
                defaultAmount = defaultAmt,
                section = section
            ))
        }
    }

    fun updateFeeCategory(category: FeeCategory) {
        viewModelScope.launch {
            repository.addFeeCategory(category)
        }
    }

    fun bulkAssignFeeToClass(classLevel: String, termId: Long, categoryId: Long, amount: Double) {
        viewModelScope.launch {
            repository.bulkAssignFeesToClass(classLevel, termId, categoryId, amount)
        }
    }

    fun assignFeeToStudent(studentId: Long, termId: Long, categoryId: Long, amount: Double, dueDate: String, amountPaid: Double = 0.0, status: String = "Unpaid") {
        viewModelScope.launch {
            repository.assignFeeToStudent(studentId, termId, categoryId, amount, dueDate, amountPaid, status)
        }
    }

    fun recordFeePayment(
        studentId: Long,
        termId: Long,
        categoryId: Long,
        amount: Double,
        method: String,
        notes: String?,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            if (amount <= 0) {
                onComplete(false, "Amount must be greater than zero")
                return@launch
            }
            val operator = when (userRole.value) {
                "Admin" -> "Administrator"
                "Bursar" -> "Bursar Accounts Manager"
                else -> "Staff-viewer (Unauthorized)"
            }
            if (userRole.value == "Staff-viewer") {
                onComplete(false, "Perms Error: Staff-viewer has read-only clearance.")
                return@launch
            }
            val result = repository.recordFeePayment(
                studentId = studentId,
                termId = termId,
                categoryId = categoryId,
                amount = amount,
                method = method,
                receivedBy = operator,
                notes = notes
            )
            onComplete(result.success, result.message)
        }
    }

    fun addNewEvent(name: String, desc: String?, date: String, amount: Double, classes: List<String>, section: String = "Primary") {
        viewModelScope.launch {
            if (name.isBlank() || date.isBlank() || classes.isEmpty()) return@launch
            repository.addEvent(SchoolEvent(
                eventName = name,
                description = desc?.ifBlank { null },
                date = date,
                amountRequired = amount,
                applicableClasses = classes.joinToString(","),
                section = section
            ))
        }
    }

    fun recordEventPayment(eventId: Long, studentId: Long, amount: Double, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (amount <= 0) {
                onResult(false, "Amount must be valid")
                return@launch
            }
            if (userRole.value == "Staff-viewer") {
                onResult(false, "Read-only access denied.")
                return@launch
            }
            val cal = repository.recordEventPayment(eventId, studentId, amount)
            onResult(cal.success, "Payment logged. Remaining: ₦${String.format("%,.2f", cal.balance)}")
        }
    }

    fun addStaffMember(name: String, role: String, phone: String, email: String?, dateEmp: String, salary: Double, bank: String?, section: String = "Primary") {
        viewModelScope.launch {
            if (name.isBlank() || phone.isBlank() || dateEmp.isBlank()) return@launch
            repository.addStaff(Staff(
                fullName = name,
                role = role,
                phone = phone,
                email = email?.ifBlank { null },
                dateEmployed = dateEmp,
                salaryAmount = salary,
                bankDetails = bank?.ifBlank { null },
                section = section
            ))
        }
    }

    fun updateStaffMember(staff: Staff) {
        viewModelScope.launch {
            repository.addStaff(staff)
        }
    }

    fun recordStaffSalary(staffId: Long, period: String, amountPaid: Double, expected: Double, type: String, notes: String?) {
        viewModelScope.launch {
            if (userRole.value == "Staff-viewer") return@launch
            repository.recordStaffPayment(
                staffId = staffId,
                period = period,
                amountPaid = amountPaid,
                amountExpected = expected,
                paymentType = type,
                notes = notes
            )
        }
    }

    fun addInventoryItem(name: String, category: String, qty: Int, cost: Double, threshold: Int, supplier: String?) {
        viewModelScope.launch {
            if (name.isBlank()) return@launch
            val simpleDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.addInventoryItem(InventoryItem(
                itemName = name,
                category = category,
                quantityInStock = qty,
                unitCost = cost,
                reorderThreshold = threshold,
                supplier = supplier?.ifBlank { null },
                lastRestockedDate = simpleDate
            ))
        }
    }

    fun logInventoryTransaction(itemId: Long, type: String, qty: Int, studentId: Long?, staffId: Long) {
        viewModelScope.launch {
            if (qty <= 0) return@launch
            repository.recordInventoryTransaction(
                itemId = itemId,
                type = type,
                quantity = qty,
                linkedToStudentId = studentId,
                handledByStaffId = staffId
            )
        }
    }

    fun triggerCloudFunctionMock() {
        viewModelScope.launch {
            repository.runScheduledBackgroundAlertsCheck()
            Toast.makeText(application, "Simulated Cloud Job Ran: All alert conditions scanned!", Toast.LENGTH_SHORT).show()
        }
    }

    fun acknowledgeSystemAlert(alertId: Long) {
        viewModelScope.launch {
            repository.acknowledgeAlert(alertId)
        }
    }

    // --- CSV & PDF File Exporters ---
    fun exportReceiptPDF(paymentId: Long, onProduct: (File?) -> Unit) {
        viewModelScope.launch {
            try {
                val dir = application.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (dir != null && !dir.exists()) dir.mkdirs()
                val receiptFile = File(dir, "OfficialReceipt-$paymentId.pdf")
                val isDone = repository.generatePaymentReceiptPdf(paymentId, receiptFile)
                if (isDone) {
                    onProduct(receiptFile)
                } else {
                    onProduct(null)
                }
            } catch (e: Exception) {
                onProduct(null)
            }
        }
    }

    fun getCollectionSummaryCsv(onWrite: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.exportCollectionSummaryCsv()
            onWrite(csv)
        }
    }

    fun getDefaultersSummaryCsv(onWrite: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.exportDefaultersCsv()
            onWrite(csv)
        }
    }
}

class SchoolViewModelFactory(
    private val application: Application,
    private val repository: SchoolRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SchoolViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SchoolViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
