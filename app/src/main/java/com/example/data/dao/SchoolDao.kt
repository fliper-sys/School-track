package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    // --- Families ---
    @Query("SELECT * FROM families ORDER BY guardianName ASC")
    fun getAllFamilies(): Flow<List<Family>>

    @Query("SELECT * FROM families WHERE familyId = :id LIMIT 1")
    suspend fun getFamilyById(id: Long): Family?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamily(family: Family): Long

    @Update
    suspend fun updateFamily(family: Family)

    @Delete
    suspend fun deleteFamily(family: Family)


    // --- Students ---
    @Query("SELECT * FROM students ORDER BY fullName ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE familyId = :familyId")
    fun getStudentsByFamily(familyId: Long): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE studentId = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: Long): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)


    // --- Terms ---
    @Query("SELECT * FROM terms ORDER BY startDate DESC")
    fun getAllTerms(): Flow<List<Term>>

    @Query("SELECT * FROM terms WHERE isActive = 1 LIMIT 1")
    fun getActiveTermFlow(): Flow<Term?>

    @Query("SELECT * FROM terms WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveTerm(): Term?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerm(term: Term): Long

    @Update
    suspend fun updateTerm(term: Term)


    // --- Fee Categories ---
    @Query("SELECT * FROM fee_categories ORDER BY name ASC")
    fun getAllFeeCategories(): Flow<List<FeeCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeCategory(category: FeeCategory): Long


    // --- Student Fee Assignments ---
    @Query("SELECT * FROM student_fee_assignments")
    fun getAllFeeAssignments(): Flow<List<StudentFeeAssignment>>

    @Query("SELECT * FROM student_fee_assignments WHERE studentId = :studentId")
    fun getFeeAssignmentsByStudent(studentId: Long): Flow<List<StudentFeeAssignment>>

    @Query("SELECT * FROM student_fee_assignments WHERE studentId = :studentId AND termId = :termId")
    fun getFeeAssignmentsByStudentAndTerm(studentId: Long, termId: Long): Flow<List<StudentFeeAssignment>>

    @Query("SELECT * FROM student_fee_assignments WHERE assignmentId = :assignmentId LIMIT 1")
    suspend fun getFeeAssignmentById(assignmentId: Long): StudentFeeAssignment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeAssignment(assignment: StudentFeeAssignment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeAssignments(assignments: List<StudentFeeAssignment>)

    @Update
    suspend fun updateFeeAssignment(assignment: StudentFeeAssignment)


    // --- Payments ---
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE studentId = :studentId ORDER BY paymentDate DESC")
    fun getPaymentsByStudent(studentId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE familyId = :familyId ORDER BY paymentDate DESC")
    fun getPaymentsByFamily(familyId: Long): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long


    // --- Events ---
    @Query("SELECT * FROM school_events ORDER BY date DESC")
    fun getAllEvents(): Flow<List<SchoolEvent>>

    @Query("SELECT * FROM school_events WHERE eventId = :id LIMIT 1")
    suspend fun getEventById(id: Long): SchoolEvent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SchoolEvent): Long


    // --- Event Payments ---
    @Query("SELECT * FROM event_payments")
    fun getAllEventPayments(): Flow<List<EventPayment>>

    @Query("SELECT * FROM event_payments WHERE eventId = :eventId")
    fun getPaymentsByEvent(eventId: Long): Flow<List<EventPayment>>

    @Query("SELECT * FROM event_payments WHERE studentId = :studentId")
    fun getEventPaymentsByStudent(studentId: Long): Flow<List<EventPayment>>

    @Query("SELECT * FROM event_payments WHERE eventId = :eventId AND studentId = :studentId LIMIT 1")
    suspend fun getEventPayment(eventId: Long, studentId: Long): EventPayment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventPayment(eventPayment: EventPayment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventPayments(eventPayments: List<EventPayment>)

    @Update
    suspend fun updateEventPayment(eventPayment: EventPayment)


    // --- Staff ---
    @Query("SELECT * FROM staff ORDER BY fullName ASC")
    fun getAllStaff(): Flow<List<Staff>>

    @Query("SELECT * FROM staff WHERE staffId = :id LIMIT 1")
    suspend fun getStaffById(id: Long): Staff?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: Staff): Long


    // --- Staff Payments ---
    @Query("SELECT * FROM staff_payments ORDER BY paymentDate DESC")
    fun getAllStaffPayments(): Flow<List<StaffPayment>>

    @Query("SELECT * FROM staff_payments WHERE staffId = :staffId ORDER BY paymentDate DESC")
    fun getPaymentsForStaff(staffId: Long): Flow<List<StaffPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffPayment(staffPayment: StaffPayment): Long


    // --- Inventory ---
    @Query("SELECT * FROM inventory_items ORDER BY itemName ASC")
    fun getAllInventoryItems(): Flow<List<InventoryItem>>

    @Query("SELECT * FROM inventory_items WHERE itemId = :id LIMIT 1")
    suspend fun getInventoryItemById(id: Long): InventoryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItem): Long

    @Update
    suspend fun updateInventoryItem(item: InventoryItem)


    // --- Inventory Transactions ---
    @Query("SELECT * FROM inventory_transactions ORDER BY date DESC")
    fun getAllInventoryTransactions(): Flow<List<InventoryTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryTransaction(transaction: InventoryTransaction): Long


    // --- Alerts ---
    @Query("SELECT * FROM alert_logs ORDER BY dateTriggered DESC")
    fun getAllAlerts(): Flow<List<AlertLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertLog): Long

    @Query("UPDATE alert_logs SET status = :status WHERE alertId = :alertId")
    suspend fun updateAlertStatus(alertId: Long, status: String)
}
