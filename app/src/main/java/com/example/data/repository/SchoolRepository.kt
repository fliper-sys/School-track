package com.example.data.repository

import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.io.File

interface SchoolRepository {

    // --- Authentication ---
    fun getCurrentUserRole(): Flow<String> // "Admin", "Bursar", "Staff-viewer" (Read-only)
    fun setAndSaveUserRole(role: String)

    // --- Seed Demo Data ---
    suspend fun seedMockDataIfEmpty()

    // --- Families CRUD ---
    fun getAllFamilies(): Flow<List<Family>>
    suspend fun getFamilyById(id: Long): Family?
    suspend fun addFamily(family: Family): Long
    suspend fun updateFamily(family: Family)
    suspend fun deleteFamily(family: Family)

    // --- Students CRUD ---
    fun getAllStudents(): Flow<List<Student>>
    fun getStudentsByFamily(familyId: Long): Flow<List<Student>>
    suspend fun getStudentById(studentId: Long): Student?
    suspend fun addStudent(student: Student): Long
    suspend fun updateStudent(student: Student)
    suspend fun deleteStudent(student: Student)

    // --- Terms CRUD ---
    fun getAllTerms(): Flow<List<Term>>
    fun getActiveTermFlow(): Flow<Term?>
    suspend fun getActiveTerm(): Term?
    suspend fun addTerm(term: Term): Long
    suspend fun updateTerm(term: Term)

    // --- Fee Categories CRUD ---
    fun getAllFeeCategories(): Flow<List<FeeCategory>>
    suspend fun addFeeCategory(category: FeeCategory): Long

    // --- Student Fee Assignments ---
    fun getAllFeeAssignments(): Flow<List<StudentFeeAssignment>>
    fun getFeeAssignmentsByStudent(studentId: Long): Flow<List<StudentFeeAssignment>>
    fun getFeeAssignmentsByStudentAndTerm(studentId: Long, termId: Long): Flow<List<StudentFeeAssignment>>
    suspend fun bulkAssignFeesToClass(classLevel: String, termId: Long, categoryId: Long, amount: Double)
    suspend fun assignFeeToStudent(studentId: Long, termId: Long, categoryId: Long, amount: Double, dueDate: String, amountPaid: Double = 0.0, status: String = "Unpaid"): Long

    // --- Payments Recording (Transaction safe) ---
    fun getAllPayments(): Flow<List<Payment>>
    fun getPaymentsByStudent(studentId: Long): Flow<List<Payment>>
    fun getPaymentsByFamily(familyId: Long): Flow<List<Payment>>
    suspend fun recordFeePayment(
        studentId: Long,
        termId: Long,
        categoryId: Long,
        amount: Double,
        method: String,
        receivedBy: String,
        notes: String?
    ): ReceiptResult

    // --- Events CRUD ---
    fun getAllEvents(): Flow<List<SchoolEvent>>
    suspend fun getEventById(id: Long): SchoolEvent?
    suspend fun addEvent(event: SchoolEvent): Long
    fun getAllEventPayments(): Flow<List<EventPayment>>
    fun getEventPaymentsByEvent(eventId: Long): Flow<List<EventPayment>>
    fun getEventPaymentsByStudent(studentId: Long): Flow<List<EventPayment>>
    suspend fun recordEventPayment(eventId: Long, studentId: Long, amountPaid: Double): EventPaymentCalculation

    // --- Staff CRUD ---
    fun getAllStaff(): Flow<List<Staff>>
    suspend fun getStaffById(id: Long): Staff?
    suspend fun addStaff(staff: Staff): Long
    fun getAllStaffPayments(): Flow<List<StaffPayment>>
    fun getPaymentsForStaff(staffId: Long): Flow<List<StaffPayment>>
    suspend fun recordStaffPayment(staffId: Long, period: String, amountPaid: Double, amountExpected: Double, paymentType: String, notes: String?): Long

    // --- Inventory Interface ---
    fun getAllInventoryItems(): Flow<List<InventoryItem>>
    suspend fun getInventoryItemById(id: Long): InventoryItem?
    suspend fun addInventoryItem(item: InventoryItem): Long
    suspend fun updateInventoryItem(item: InventoryItem)
    fun getAllInventoryTransactions(): Flow<List<InventoryTransaction>>
    suspend fun recordInventoryTransaction(
        itemId: Long,
        type: String, // "Restock", "Issued/Sold", "Damaged/Written-off"
        quantity: Int,
        linkedToStudentId: Long?,
        handledByStaffId: Long
    )

    // --- Alert and Cloud Functions Emulation ---
    fun getAllAlerts(): Flow<List<AlertLog>>
    suspend fun runScheduledBackgroundAlertsCheck()
    suspend fun acknowledgeAlert(alertId: Long)

    // --- Document Exports ---
    suspend fun generatePaymentReceiptPdf(paymentId: Long, targetFile: File): Boolean
    suspend fun exportCollectionSummaryCsv(): String
    suspend fun exportDefaultersCsv(): String
}

data class ReceiptResult(
    val paymentId: Long,
    val receiptNumber: String,
    val success: Boolean,
    val message: String
)

data class EventPaymentCalculation(
    val success: Boolean,
    val balance: Double,
    val status: String
)
