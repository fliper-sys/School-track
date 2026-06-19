package com.example.data.repository

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.room.withTransaction
import com.example.data.database.SchoolDatabase
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class SchoolRepositoryImpl(
    private val context: Context,
    private val database: SchoolDatabase
) : SchoolRepository {

    private val dao = database.schoolDao()

    // Mock Authentication Role holder (backed by SharedPreferences for persistence)
    private val sharedPrefs = context.getSharedPreferences("school_track_prefs", Context.MODE_PRIVATE)
    private val currentUserRole = MutableStateFlow(sharedPrefs.getString("user_role", "Admin") ?: "Admin")

    override fun getCurrentUserRole(): Flow<String> = currentUserRole

    override fun setAndSaveUserRole(role: String) {
        sharedPrefs.edit().putString("user_role", role).apply()
        currentUserRole.value = role
    }

    override suspend fun seedMockDataIfEmpty() {
        withContext(Dispatchers.IO) {
            // Check if terms are already seeded. If so, don't seed again.
            val existingTerms = dao.getAllTerms().first()
            if (existingTerms.isNotEmpty()) return@withContext

            database.withTransaction {
                // 1. Seed Terms
                val term1Id = dao.insertTerm(Term(academicYear = "2025/2026", termName = "First Term", startDate = "2025-09-10", endDate = "2025-12-15", isActive = true))
                val term2Id = dao.insertTerm(Term(academicYear = "2025/2026", termName = "Second Term", startDate = "2026-01-08", endDate = "2026-04-05", isActive = false))
                val term3Id = dao.insertTerm(Term(academicYear = "2025/2026", termName = "Third Term", startDate = "2026-04-25", endDate = "2026-07-20", isActive = false))

                // 2. Seed Fee Categories
                val tuitionId = dao.insertFeeCategory(FeeCategory(name = "Tuition", description = "Standard termly tuition fee", isRecurringPerTerm = true, defaultAmount = 150000.0))
                val booksId = dao.insertFeeCategory(FeeCategory(name = "Books", description = "Course textbooks and workbooks", isRecurringPerTerm = false, defaultAmount = 25000.0))
                val uniformId = dao.insertFeeCategory(FeeCategory(name = "Uniform & Cardigan", description = "School uniform set + cardigan", isRecurringPerTerm = false, defaultAmount = 15000.0))
                val utilitiesId = dao.insertFeeCategory(FeeCategory(name = "Utilities", description = "Electricity, high-speed campus internet, water levy", isRecurringPerTerm = true, defaultAmount = 10000.0))
                val ptaId = dao.insertFeeCategory(FeeCategory(name = "PTA Levy", description = "Parent Teacher Association termly support levy", isRecurringPerTerm = true, defaultAmount = 5000.0))

                // 3. Seed Families
                val family1Id = dao.insertFamily(Family(guardianName = "David Johnson", guardianPhone = "+234 803 112 2334", guardianEmail = "david.j@example.com", address = "14 Rosewood Lane, Ikeja, Lagos", notes = "Prefers email for receipts style"))
                val family2Id = dao.insertFamily(Family(guardianName = "Cynthia Adeleke", guardianPhone = "+234 812 233 4455", guardianEmail = "cynthia.ade@example.com", address = "78 Apollo Crescent, Lekki Phase 1", notes = "Bursar contact request"))
                val family3Id = dao.insertFamily(Family(guardianName = "Florence Okafor", guardianPhone = "+234 806 677 8899", guardianEmail = null, address = "Apt 4B, Central Gardens, Abuja", notes = null))

                // 4. Seed Students
                val student1Id = dao.insertStudent(Student(familyId = family1Id, fullName = "Alice Johnson", dateOfBirth = "2015-04-12", gender = "Female", classLevel = "Grade 4", admissionNumber = "SCH-2023-0105", admissionDate = "2023-09-02", status = "Active"))
                val student2Id = dao.insertStudent(Student(familyId = family1Id, fullName = "Bob Johnson", dateOfBirth = "2018-08-22", gender = "Male", classLevel = "Grade 1", admissionNumber = "SCH-2025-0210", admissionDate = "2025-09-01", status = "Active"))
                val student3Id = dao.insertStudent(Student(familyId = family2Id, fullName = "Daniel Adeleke", dateOfBirth = "2014-11-29", gender = "Male", classLevel = "Grade 5", admissionNumber = "SCH-2022-0094", admissionDate = "2022-09-05", status = "Active"))
                val student4Id = dao.insertStudent(Student(familyId = family3Id, fullName = "Grace Okafor", dateOfBirth = "2013-05-18", gender = "Female", classLevel = "Grade 6", admissionNumber = "SCH-2021-0012", admissionDate = "2021-09-02", status = "Active"))
                val student5Id = dao.insertStudent(Student(familyId = family3Id, fullName = "Samuel Okafor", dateOfBirth = "2019-10-05", gender = "Male", classLevel = "Pre-School", admissionNumber = "SCH-2025-0301", admissionDate = "2025-09-01", status = "Active"))

                // 5. Seed Student Fee Assignments for Term 1 (Active)
                val allStudents = listOf(student1Id, student2Id, student3Id, student4Id, student5Id)
                val activeTermId = term1Id

                for (studentId in allStudents) {
                    // Assign Tuition
                    dao.insertFeeAssignment(StudentFeeAssignment(
                        studentId = studentId,
                        termId = activeTermId,
                        categoryId = tuitionId,
                        amountExpected = 150000.0,
                        amountPaid = 0.0,
                        balance = 150000.0,
                        status = "Unpaid",
                        dueDate = "2025-10-15"
                    ))
                    // Assign Utilities
                    dao.insertFeeAssignment(StudentFeeAssignment(
                        studentId = studentId,
                        termId = activeTermId,
                        categoryId = utilitiesId,
                        amountExpected = 10000.0,
                        amountPaid = 0.0,
                        balance = 10000.0,
                        status = "Unpaid",
                        dueDate = "2025-10-15"
                    ))
                    // Assign PTA Levy
                    dao.insertFeeAssignment(StudentFeeAssignment(
                        studentId = studentId,
                        termId = activeTermId,
                        categoryId = ptaId,
                        amountExpected = 5000.0,
                        amountPaid = 0.0,
                        balance = 5000.0,
                        status = "Unpaid",
                        dueDate = "2025-10-15"
                    ))
                }

                // Give Daniel Adeleke some extra Books and Uniform category assignments
                dao.insertFeeAssignment(StudentFeeAssignment(
                    studentId = student3Id,
                    termId = activeTermId,
                    categoryId = booksId,
                    amountExpected = 25000.0,
                    amountPaid = 0.0,
                    balance = 25000.0,
                    status = "Unpaid",
                    dueDate = "2025-09-20"
                ))
                dao.insertFeeAssignment(StudentFeeAssignment(
                    studentId = student3Id,
                    termId = activeTermId,
                    categoryId = uniformId,
                    amountExpected = 15000.0,
                    amountPaid = 0.0,
                    balance = 15000.0,
                    status = "Unpaid",
                    dueDate = "2025-09-20"
                ))

                // 6. Record Payments (Seed some fully paid, partial, unpaid outcomes)
                // - Alice Johnson: Fully Paid Tuition, Utilities, PTA Levy
                recordPaymentInternal(student1Id, activeTermId, tuitionId, 150000.0, "Bank Transfer", "Alice Paid Tuition fully", family1Id)
                recordPaymentInternal(student1Id, activeTermId, utilitiesId, 10000.0, "Bank Transfer", "Alice utilities", family1Id)
                recordPaymentInternal(student1Id, activeTermId, ptaId, 5000.0, "Bank Transfer", "Alice pta", family1Id)

                // - Bob Johnson: Partial Paid (paid 80,000 of Tuition)
                recordPaymentInternal(student2Id, activeTermId, tuitionId, 80000.0, "POS", "Bob Partial payment", family1Id)
                recordPaymentInternal(student2Id, activeTermId, ptaId, 5000.0, "Cash", "Bob pta", family1Id)

                // - Daniel Adeleke: Fully paid Books & Uniform, Partial on Tuition (30k paid)
                recordPaymentInternal(student3Id, activeTermId, booksId, 25000.0, "Mobile Money", "Daniel books", family2Id)
                recordPaymentInternal(student3Id, activeTermId, uniformId, 15000.0, "Mobile Money", "Daniel uniforms issued", family2Id)
                recordPaymentInternal(student3Id, activeTermId, tuitionId, 30000.0, "Bank Transfer", "Daniel Tuition partial depo", family2Id)

                // Grace Okafor & Samuel Okafor: completely Unpaid (zero payments) - perfect for Defaulters reports!

                // 7. Seed School Event
                val eventId = dao.insertEvent(SchoolEvent(
                    eventName = "Annual Science Centre Excursion",
                    description = "Educational trip to National Discovery Centre. Bus transport and entry pass included.",
                    date = "2026-06-25",
                    amountRequired = 20000.0,
                    applicableClasses = "Grade 4,Grade 5,Grade 6"
                ))

                // Assign event to Daniel Adeleke (Grade 5) and Grace Okafor (Grade 6)
                dao.insertEventPayment(EventPayment(eventId = eventId, studentId = student3Id, amountPaid = 20000.0, amountExpected = 20000.0, balance = 0.0, status = "Paid", datePaid = System.currentTimeMillis()))
                dao.insertEventPayment(EventPayment(eventId = eventId, studentId = student4Id, amountPaid = 0.0, amountExpected = 20000.0, balance = 20000.0, status = "Unpaid", datePaid = null))

                // 8. Seed Staff
                val staff1 = dao.insertStaff(Staff(fullName = "Dr. Kenneth Obi", role = "Admin", phone = "08123456789", email = "kenneth.obi@school.com", dateEmployed = "2020-01-15", salaryAmount = 200000.0, bankDetails = "Zenith Bank - 1012345678"))
                val staff2 = dao.insertStaff(Staff(fullName = "Mrs. Mary Coker", role = "Bursar", phone = "08034567890", email = "mary.coker@school.com", dateEmployed = "2021-03-01", salaryAmount = 150000.0, bankDetails = "Access Bank - 0023456789"))
                val staff3 = dao.insertStaff(Staff(fullName = "Mr. Joseph Nwachukwu", role = "Teacher", phone = "07065432109", email = "joseph.n@school.com", dateEmployed = "2022-09-01", salaryAmount = 120000.0, bankDetails = "GTBank - 0123456789"))

                // Staff payment record for May
                dao.insertStaffPayment(StaffPayment(staffId = staff1, period = "2026-05", amountPaid = 200000.0, amountExpected = 200000.0, paymentType = "Salary", notes = "May salary paid in full"))
                dao.insertStaffPayment(StaffPayment(staffId = staff2, period = "2026-05", amountPaid = 150000.0, amountExpected = 150000.0, paymentType = "Salary", notes = "May salary paid in full"))
                // Leave teacher Joseph unpaid or partially paid for June so we have pending records

                // 9. Seed Inventory Items
                dao.insertInventoryItem(InventoryItem(itemName = "Primary Science Textbook", category = "Books", quantityInStock = 12, unitCost = 2500.0, reorderThreshold = 15, supplier = "BookWorld Pub", lastRestockedDate = "2026-05-10")) // Below threshold!
                dao.insertInventoryItem(InventoryItem(itemName = "School Cardigan (S)", category = "Uniforms", quantityInStock = 5, unitCost = 6500.0, reorderThreshold = 10, supplier = "Nightingale Garments", lastRestockedDate = "2026-04-12")) // Below threshold!
                dao.insertInventoryItem(InventoryItem(itemName = "Standard Desk & Chair", category = "Furniture", quantityInStock = 45, unitCost = 15000.0, reorderThreshold = 5, supplier = "Supreme Woods", lastRestockedDate = "2025-08-30"))
                dao.insertInventoryItem(InventoryItem(itemName = "HB Pencil Box (50pcs)", category = "Stationery", quantityInStock = 8, unitCost = 1500.0, reorderThreshold = 3, supplier = "Central Stationery", lastRestockedDate = "2026-06-01"))
                dao.insertInventoryItem(InventoryItem(itemName = "Classroom Magnetic Whiteboard", category = "Equipment", quantityInStock = 2, unitCost = 18000.0, reorderThreshold = 2, supplier = "ClassGlow", lastRestockedDate = "2025-09-15"))

                // Log a small restock transaction for HB Pencil Box
                dao.insertInventoryTransaction(InventoryTransaction(itemId = 4, type = "Restock", quantity = 5, date = System.currentTimeMillis() - 86400000 * 2, handledByStaffId = staff2))

                // Invoke Alerts scanner to populate alerts list immediately!
                runScheduledBackgroundCheckInternal()
            }
        }
    }

    // Helper to record seed payments quickly
    private suspend fun recordPaymentInternal(
        studentId: Long,
        termId: Long,
        categoryId: Long,
        amount: Double,
        method: String,
        notes: String,
        familyId: Long
    ) {
        val randReceipt = "REC-SYS-" + Random.nextInt(100000, 999999)
        val p = Payment(
            studentId = studentId,
            familyId = familyId,
            termId = termId,
            categoryId = categoryId,
            amountPaid = amount,
            paymentDate = System.currentTimeMillis(),
            paymentMethod = method,
            receivedBy = "Mrs. Mary Coker",
            receiptNumber = randReceipt,
            notes = notes
        )
        dao.insertPayment(p)

        // Find assignment
        val assignmentsFlow = dao.getFeeAssignmentsByStudentAndTerm(studentId, termId).first()
        val assignment = assignmentsFlow.find { it.categoryId == categoryId }
        if (assignment != null) {
            val updatedPaid = assignment.amountPaid + amount
            val updatedBalance = assignment.amountExpected - updatedPaid
            val updatedStatus = when {
                updatedPaid <= 0 -> "Unpaid"
                updatedPaid >= assignment.amountExpected -> "Paid"
                else -> "Partial"
            }
            dao.updateFeeAssignment(assignment.copy(
                amountPaid = updatedPaid,
                balance = updatedBalance,
                status = updatedStatus
            ))
        }
    }

    // --- Families ---
    override fun getAllFamilies(): Flow<List<Family>> = dao.getAllFamilies()
    override suspend fun getFamilyById(id: Long): Family? = dao.getFamilyById(id)
    override suspend fun addFamily(family: Family): Long = dao.insertFamily(family)
    override suspend fun updateFamily(family: Family) = dao.updateFamily(family)
    override suspend fun deleteFamily(family: Family) = dao.deleteFamily(family)

    // --- Students ---
    override fun getAllStudents(): Flow<List<Student>> = dao.getAllStudents()
    override fun getStudentsByFamily(familyId: Long): Flow<List<Student>> = dao.getStudentsByFamily(familyId)
    override suspend fun getStudentById(studentId: Long): Student? = dao.getStudentById(studentId)
    override suspend fun addStudent(student: Student): Long {
        return withContext(Dispatchers.IO) {
            val studentId = dao.insertStudent(student)
            // Auto assign Tuition, Utilities and PTA to this active term for convenience!
            val activeTerm = dao.getActiveTerm()
            if (activeTerm != null) {
                val categories = dao.getAllFeeCategories().first()
                for (cat in categories) {
                    if (cat.isRecurringPerTerm) {
                        dao.insertFeeAssignment(StudentFeeAssignment(
                            studentId = studentId,
                            termId = activeTerm.termId,
                            categoryId = cat.categoryId,
                            amountExpected = cat.defaultAmount,
                            amountPaid = 0.0,
                            balance = cat.defaultAmount,
                            status = "Unpaid",
                            dueDate = activeTerm.endDate
                        ))
                    }
                }
            }
            studentId
        }
    }
    override suspend fun updateStudent(student: Student) = dao.updateStudent(student)
    override suspend fun deleteStudent(student: Student) = dao.deleteStudent(student)


    // --- Terms ---
    override fun getAllTerms(): Flow<List<Term>> = dao.getAllTerms()
    override fun getActiveTermFlow(): Flow<Term?> = dao.getActiveTermFlow()
    override suspend fun getActiveTerm(): Term? = dao.getActiveTerm()
    override suspend fun addTerm(term: Term): Long {
        return withContext(Dispatchers.IO) {
            database.withTransaction {
                if (term.isActive) {
                    // Turn off other active terms
                    val allTerms = dao.getAllTerms().first()
                    for (t in allTerms) {
                        if (t.isActive) dao.updateTerm(t.copy(isActive = false))
                    }
                }
                val termId = dao.insertTerm(term)
                // If a term is created, let's auto assign recurring fees to all existing active students for this term!
                val students = dao.getAllStudents().first().filter { it.status == "Active" }
                val categories = dao.getAllFeeCategories().first().filter { it.isRecurringPerTerm }
                for (s in students) {
                    for (cat in categories) {
                        dao.insertFeeAssignment(StudentFeeAssignment(
                            studentId = s.studentId,
                            termId = termId,
                            categoryId = cat.categoryId,
                            amountExpected = cat.defaultAmount,
                            amountPaid = 0.0,
                            balance = cat.defaultAmount,
                            status = "Unpaid",
                            dueDate = term.endDate
                        ))
                    }
                }
                termId
            }
        }
    }
    override suspend fun updateTerm(term: Term) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                if (term.isActive) {
                    val allTerms = dao.getAllTerms().first()
                    for (t in allTerms) {
                        if (t.termId != term.termId && t.isActive) {
                            dao.updateTerm(t.copy(isActive = false))
                        }
                    }
                }
                dao.updateTerm(term)
            }
        }
    }


    // --- Fee Categories ---
    override fun getAllFeeCategories(): Flow<List<FeeCategory>> = dao.getAllFeeCategories()
    override suspend fun addFeeCategory(category: FeeCategory): Long = dao.insertFeeCategory(category)


    // --- Student Fee Assignments ---
    override fun getAllFeeAssignments(): Flow<List<StudentFeeAssignment>> = dao.getAllFeeAssignments()
    override fun getFeeAssignmentsByStudent(studentId: Long): Flow<List<StudentFeeAssignment>> = dao.getFeeAssignmentsByStudent(studentId)
    override fun getFeeAssignmentsByStudentAndTerm(studentId: Long, termId: Long): Flow<List<StudentFeeAssignment>> = dao.getFeeAssignmentsByStudentAndTerm(studentId, termId)

    override suspend fun bulkAssignFeesToClass(classLevel: String, termId: Long, categoryId: Long, amount: Double) {
        withContext(Dispatchers.IO) {
            val term = dao.getAllTerms().first().find { it.termId == termId } ?: return@withContext
            database.withTransaction {
                val matchingStudents = dao.getAllStudents().first().filter { it.classLevel == classLevel && it.status == "Active" }
                for (s in matchingStudents) {
                    // Check if already assigned
                    val existing = dao.getFeeAssignmentsByStudentAndTerm(s.studentId, termId).first().find { it.categoryId == categoryId }
                    if (existing == null) {
                        dao.insertFeeAssignment(StudentFeeAssignment(
                            studentId = s.studentId,
                            termId = termId,
                            categoryId = categoryId,
                            amountExpected = amount,
                            amountPaid = 0.0,
                            balance = amount,
                            status = "Unpaid",
                            dueDate = term.endDate,
                            section = s.section
                        ))
                    } else {
                        // Update default cost
                        dao.updateFeeAssignment(existing.copy(
                            amountExpected = amount,
                            balance = amount - existing.amountPaid,
                            status = when {
                                existing.amountPaid <= 0 -> "Unpaid"
                                existing.amountPaid >= amount -> "Paid"
                                else -> "Partial"
                            }
                        ))
                    }
                }
            }
        }
    }

    override suspend fun assignFeeToStudent(
        studentId: Long,
        termId: Long,
        categoryId: Long,
        amount: Double,
        dueDate: String,
        amountPaid: Double,
        status: String
    ): Long {
        return withContext(Dispatchers.IO) {
            var assignmentId: Long = 0
            database.withTransaction {
                val existing = dao.getFeeAssignmentsByStudentAndTerm(studentId, termId).first().find { it.categoryId == categoryId }
                if (existing != null) {
                    dao.updateFeeAssignment(existing.copy(
                        amountExpected = amount,
                        amountPaid = amountPaid,
                        balance = (amount - amountPaid).coerceAtLeast(0.0),
                        status = status,
                        dueDate = dueDate
                    ))
                    assignmentId = existing.assignmentId
                } else {
                    assignmentId = dao.insertFeeAssignment(StudentFeeAssignment(
                        studentId = studentId,
                        termId = termId,
                        categoryId = categoryId,
                        amountExpected = amount,
                        amountPaid = amountPaid,
                        balance = (amount - amountPaid).coerceAtLeast(0.0),
                        status = status,
                        dueDate = dueDate
                    ))
                }
            }
            assignmentId
        }
    }


    // --- Payments ---
    override fun getAllPayments(): Flow<List<Payment>> = dao.getAllPayments()
    override fun getPaymentsByStudent(studentId: Long): Flow<List<Payment>> = dao.getPaymentsByStudent(studentId)
    override fun getPaymentsByFamily(familyId: Long): Flow<List<Payment>> = dao.getPaymentsByFamily(familyId)

    override suspend fun recordFeePayment(
        studentId: Long,
        termId: Long,
        categoryId: Long,
        amount: Double,
        method: String,
        receivedBy: String,
        notes: String?
    ): ReceiptResult {
        return withContext(Dispatchers.IO) {
            database.withTransaction {
                val student = dao.getStudentById(studentId)
                    ?: return@withTransaction ReceiptResult(0, "", false, "Student not found!")

                // Find fee assignment first or generate standard assignment if not created
                val assignmentList = dao.getFeeAssignmentsByStudentAndTerm(studentId, termId).first()
                var assignment = assignmentList.find { it.categoryId == categoryId }

                if (assignment == null) {
                    // Create implicit assignment using category fallback
                    val category = dao.getAllFeeCategories().first().find { it.categoryId == categoryId }
                    val activeTerm = dao.getAllTerms().first().find { it.termId == termId }
                    val defaultAmt = category?.defaultAmount ?: amount
                    val dueDateStr = activeTerm?.endDate ?: "2026-12-31"

                    val newAssignId = dao.insertFeeAssignment(StudentFeeAssignment(
                        studentId = studentId,
                        termId = termId,
                        categoryId = categoryId,
                        amountExpected = defaultAmt,
                        amountPaid = 0.0,
                        balance = defaultAmt,
                        status = "Unpaid",
                        dueDate = dueDateStr,
                        section = student.section
                    ))
                    assignment = dao.getFeeAssignmentById(newAssignId)
                }

                if (assignment == null) {
                    return@withTransaction ReceiptResult(0, "", false, "Failed to locate/create fee assignment")
                }

                // Check overpayment (allowed, registers as zero balance or credit)
                val newPaidTotal = assignment.amountPaid + amount
                val newBalance = (assignment.amountExpected - newPaidTotal).coerceAtLeast(0.0)
                val newStatus = when {
                    newPaidTotal <= 0.0 -> "Unpaid"
                    newPaidTotal >= assignment.amountExpected -> "Paid"
                    else -> "Partial"
                }

                // Update assignment status
                dao.updateFeeAssignment(assignment.copy(
                    amountPaid = newPaidTotal,
                    balance = newBalance,
                    status = newStatus
                ))

                // Generate Sequential Receipt
                val randomSeq = Random.nextInt(1000, 9999)
                val simpleDate = SimpleDateFormat("yyMMdd", Locale.getDefault()).format(Date())
                val generatedReceiptNumber = "TXN-$simpleDate-$randomSeq"

                // Create Payment Audit
                val payment = Payment(
                    studentId = studentId,
                    familyId = student.familyId,
                    termId = termId,
                    categoryId = categoryId,
                    amountPaid = amount,
                    paymentDate = System.currentTimeMillis(),
                    paymentMethod = method,
                    receivedBy = receivedBy,
                    receiptNumber = generatedReceiptNumber,
                    notes = notes,
                    section = student.section
                )
                val paymentId = dao.insertPayment(payment)

                // Run alert scan in background
                runScheduledBackgroundCheckInternal()

                ReceiptResult(
                    paymentId = paymentId,
                    receiptNumber = generatedReceiptNumber,
                    success = true,
                    message = "Payment recorded successfully and status updated!"
                )
            }
        }
    }


    // --- Events ---
    override fun getAllEvents(): Flow<List<SchoolEvent>> = dao.getAllEvents()
    override suspend fun getEventById(id: Long): SchoolEvent? = dao.getEventById(id)
    override suspend fun addEvent(event: SchoolEvent): Long {
        return withContext(Dispatchers.IO) {
            val eventId = dao.insertEvent(event)
            // Auto map event payments as unpaid for students in applicable class levels!
            val applicableList = event.applicableClasses.split(",").map { it.trim() }
            val students = dao.getAllStudents().first().filter { it.classLevel in applicableList && it.status == "Active" }

            val eventPayments = students.map { s ->
                EventPayment(
                    eventId = eventId,
                    studentId = s.studentId,
                    amountExpected = event.amountRequired,
                    amountPaid = 0.0,
                    balance = event.amountRequired,
                    status = "Unpaid"
                )
            }
            dao.insertEventPayments(eventPayments)
            eventId
        }
    }

    override fun getAllEventPayments(): Flow<List<EventPayment>> = dao.getAllEventPayments()
    override fun getEventPaymentsByEvent(eventId: Long): Flow<List<EventPayment>> = dao.getPaymentsByEvent(eventId)
    override fun getEventPaymentsByStudent(studentId: Long): Flow<List<EventPayment>> = dao.getEventPaymentsByStudent(studentId)

    override suspend fun recordEventPayment(eventId: Long, studentId: Long, amountPaid: Double): EventPaymentCalculation {
        return withContext(Dispatchers.IO) {
            database.withTransaction {
                val existing = dao.getEventPayment(eventId, studentId)
                if (existing != null) {
                    val updatedPaid = existing.amountPaid + amountPaid
                    val updatedBal = (existing.amountExpected - updatedPaid).coerceAtLeast(0.0)
                    val updatedStatus = when {
                        updatedPaid <= 0.0 -> "Unpaid"
                        updatedPaid >= existing.amountExpected -> "Paid"
                        else -> "Partial"
                    }
                    dao.updateEventPayment(existing.copy(
                        amountPaid = updatedPaid,
                        balance = updatedBal,
                        status = updatedStatus,
                        datePaid = System.currentTimeMillis()
                    ))
                    EventPaymentCalculation(true, updatedBal, updatedStatus)
                } else {
                    val event = dao.getEventById(eventId)
                    val amtExpected = event?.amountRequired ?: amountPaid
                    val updatedBal = (amtExpected - amountPaid).coerceAtLeast(0.0)
                    val updatedStatus = when {
                        amountPaid <= 0.0 -> "Unpaid"
                        amountPaid >= amtExpected -> "Paid"
                        else -> "Partial"
                    }
                    val newEventPayment = EventPayment(
                        eventId = eventId,
                        studentId = studentId,
                        amountPaid = amountPaid,
                        amountExpected = amtExpected,
                        balance = updatedBal,
                        status = updatedStatus,
                        datePaid = System.currentTimeMillis()
                    )
                    dao.insertEventPayment(newEventPayment)
                    EventPaymentCalculation(true, updatedBal, updatedStatus)
                }
            }
        }
    }


    // --- Staff Payments ---
    override fun getAllStaff(): Flow<List<Staff>> = dao.getAllStaff()
    override suspend fun getStaffById(id: Long): Staff? = dao.getStaffById(id)
    override suspend fun addStaff(staff: Staff): Long = dao.insertStaff(staff)
    override fun getAllStaffPayments(): Flow<List<StaffPayment>> = dao.getAllStaffPayments()
    override fun getPaymentsForStaff(staffId: Long): Flow<List<StaffPayment>> = dao.getPaymentsForStaff(staffId)

    override suspend fun recordStaffPayment(
        staffId: Long,
        period: String,
        amountPaid: Double,
        amountExpected: Double,
        paymentType: String,
        notes: String?
    ): Long {
        return withContext(Dispatchers.IO) {
            dao.insertStaffPayment(StaffPayment(
                staffId = staffId,
                period = period,
                amountPaid = amountPaid,
                amountExpected = amountExpected,
                paymentDate = System.currentTimeMillis(),
                paymentType = paymentType,
                notes = notes
            ))
        }
    }


    // --- Inventory Interface ---
    override fun getAllInventoryItems(): Flow<List<InventoryItem>> = dao.getAllInventoryItems()
    override suspend fun getInventoryItemById(id: Long): InventoryItem? = dao.getInventoryItemById(id)
    override suspend fun addInventoryItem(item: InventoryItem): Long = dao.insertInventoryItem(item)
    override suspend fun updateInventoryItem(item: InventoryItem) = dao.updateInventoryItem(item)
    override fun getAllInventoryTransactions(): Flow<List<InventoryTransaction>> = dao.getAllInventoryTransactions()

    override suspend fun recordInventoryTransaction(
        itemId: Long,
        type: String,
        quantity: Int,
        linkedToStudentId: Long?,
        handledByStaffId: Long
    ) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val item = dao.getInventoryItemById(itemId) ?: return@withTransaction
                val originalStock = item.quantityInStock

                val newStock = when (type) {
                    "Restock" -> originalStock + quantity
                    "Issued/Sold", "Damaged/Written-off" -> (originalStock - quantity).coerceAtLeast(0)
                    else -> originalStock
                }

                // Update database
                val updatedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                dao.updateInventoryItem(item.copy(
                    quantityInStock = newStock,
                    lastRestockedDate = if (type == "Restock") updatedDate else item.lastRestockedDate
                ))

                // Log audit
                dao.insertInventoryTransaction(InventoryTransaction(
                    itemId = itemId,
                    type = type,
                    quantity = quantity,
                    date = System.currentTimeMillis(),
                    linkedToStudentId = linkedToStudentId,
                    handledByStaffId = handledByStaffId
                ))

                // Run alert scan
                runScheduledBackgroundCheckInternal()
            }
        }
    }


    // --- Alert and Cloud Functions Emulation ---
    override fun getAllAlerts(): Flow<List<AlertLog>> = dao.getAllAlerts()

    override suspend fun runScheduledBackgroundAlertsCheck() {
        withContext(Dispatchers.IO) {
            runScheduledBackgroundCheckInternal()
        }
    }

    override suspend fun acknowledgeAlert(alertId: Long) {
        withContext(Dispatchers.IO) {
            dao.updateAlertStatus(alertId, "Acknowledged")
        }
    }

    // Actual internal execution of Cloud-Function emulation logic for notifications
    private suspend fun runScheduledBackgroundCheckInternal() {
        // Run checks
        val existingAlerts = dao.getAllAlerts().first()

        // 1. Check Low Inventory Stock
        val inventory = dao.getAllInventoryItems().first()
        for (item in inventory) {
            if (item.quantityInStock <= item.reorderThreshold) {
                val alertMsg = "Low Stock Alert: '${item.itemName}' is down to ${item.quantityInStock} units (Threshold: ${item.reorderThreshold}). Please restock!"
                val alertExists = existingAlerts.any { it.type == "Low Stock" && it.targetId == item.itemId && it.status == "Sent" }
                if (!alertExists) {
                    dao.insertAlert(AlertLog(
                        type = "Low Stock",
                        targetId = item.itemId,
                        message = alertMsg,
                        status = "Sent"
                    ))
                }
            }
        }

        // 2. Check Overdue Fees (comparing with current date in 2026-06-18 context)
        val feeAssignments = dao.getAllFeeAssignments().first()
        val unpaidAssignments = feeAssignments.filter { it.status != "Paid" && it.balance > 0 }
        // Simple string comparison for dates like "2025-10-15" which is overdue relative to 2026-06-18
        val currentDate = "2026-06-18"
        for (f in unpaidAssignments) {
            if (f.dueDate < currentDate) {
                val student = dao.getStudentById(f.studentId)
                val category = dao.getAllFeeCategories().first().find { it.categoryId == f.categoryId }
                val stdName = student?.fullName ?: "Student ID: ${f.studentId}"
                val catName = category?.name ?: "Fees"

                val alertMsg = "Overdue Balance: $stdName owes a balance of ₦${String.format("%,.2f", f.balance)} for $catName (Due Date: ${f.dueDate})."
                val alertExists = existingAlerts.any { it.type == "Overdue Fee" && it.targetId == f.assignmentId && it.status == "Sent" }
                if (!alertExists) {
                    dao.insertAlert(AlertLog(
                        type = "Overdue Fee",
                        targetId = f.assignmentId,
                        message = alertMsg,
                        status = "Sent"
                    ))
                }
            }
        }

        // 3. Check Pending Staff Payments (Teacher Joseph Nwachukwu unpaid for current salary month June 2026)
        val allStaff = dao.getAllStaff().first()
        val allStaffPayments = dao.getAllStaffPayments().first()
        val currentPeriod = "2026-06"
        for (staff in allStaff) {
            val hasPaidPeriod = allStaffPayments.any { it.staffId == staff.staffId && it.period == currentPeriod }
            if (!hasPaidPeriod) {
                val alertMsg = "Staff Payment Due: Salary payment of ₦${String.format("%,.2f", staff.salaryAmount)} is outstanding for ${staff.fullName} for period: $currentPeriod."
                val alertExists = existingAlerts.any { it.type == "Staff Payment Due" && it.targetId == staff.staffId && it.status == "Sent" }
                if (!alertExists) {
                    dao.insertAlert(AlertLog(
                        type = "Staff Payment Due",
                        targetId = staff.staffId,
                        message = alertMsg,
                        status = "Sent"
                    ))
                }
            }
        }
    }


    // --- PDF Receipt Generator (Native Android Canvas Exporter) ---
    override suspend fun generatePaymentReceiptPdf(paymentId: Long, targetFile: File): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val payment = dao.getAllPayments().first().find { it.paymentId == paymentId } ?: return@withContext false
                val student = dao.getStudentById(payment.studentId) ?: return@withContext false
                val family = dao.getFamilyById(payment.familyId) ?: return@withContext false
                val category = dao.getAllFeeCategories().first().find { it.categoryId == payment.categoryId }
                val term = dao.getAllTerms().first().find { it.termId == payment.termId }

                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 standard width x height
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                val titlePaint = Paint().apply {
                    color = android.graphics.Color.BLACK
                    textSize = 24f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }

                val header2Paint = Paint().apply {
                    color = android.graphics.Color.DKGRAY
                    textSize = 14f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }

                val bodyPaint = Paint().apply {
                    color = android.graphics.Color.BLACK
                    textSize = 12f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                }

                val lightGrayPaint = Paint().apply {
                    color = android.graphics.Color.LTGRAY
                    strokeWidth = 1f
                }

                // 1. Draw Title Header
                canvas.drawText("SCHOOLTRACK FEE MANAGEMENT SYSTEM", 50f, 60f, titlePaint)
                canvas.drawText("OFFICIAL PAYMENT RECEIPT", 50f, 90f, header2Paint)

                canvas.drawLine(50f, 105f, 545f, 105f, lightGrayPaint)

                // 2. Draw Receipt Context Metadata
                var y = 135f
                canvas.drawText("Receipt No:   ${payment.receiptNumber}", 50f, y, bodyPaint)
                val formattedDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(payment.paymentDate))
                canvas.drawText("Date Paid:    $formattedDate", 320f, y, bodyPaint)

                y += 25f
                canvas.drawText("Guardian Name: ${family.guardianName}", 50f, y, bodyPaint)
                canvas.drawText("Phone:        ${family.guardianPhone}", 320f, y, bodyPaint)

                y += 25f
                canvas.drawText("Student Name:  ${student.fullName}", 50f, y, bodyPaint)
                canvas.drawText("Class Level:   ${student.classLevel}", 320f, y, bodyPaint)

                y += 25f
                canvas.drawText("Academic Term: ${term?.termName ?: "N/A"} (${term?.academicYear ?: "N/A"})", 50f, y, bodyPaint)

                y += 30f
                canvas.drawLine(50f, y, 545f, y, lightGrayPaint)

                // 3. Draw Payment Ledger Grid
                y += 30f
                canvas.drawText("FEE CATEGORY DESCRIPTION", 50f, y, header2Paint)
                canvas.drawText("AMOUNT PAID", 380f, y, header2Paint)

                y += 15f
                canvas.drawLine(50f, y, 545f, y, lightGrayPaint)

                y += 30f
                val desc = category?.name ?: "School Fee Payment"
                canvas.drawText(desc, 50f, y, bodyPaint)
                val formattedAmt = "₦" + String.format("%,.2f", payment.amountPaid)
                canvas.drawText(formattedAmt, 380f, y, bodyPaint)

                y += 40f
                canvas.drawLine(50f, y, 545f, y, lightGrayPaint)

                // 4. Draw Footer
                y += 40f
                canvas.drawText("Payment Method: ${payment.paymentMethod}", 50f, y, bodyPaint)
                canvas.drawText("Received By:    ${payment.receivedBy}", 320f, y, bodyPaint)

                y += 30f
                if (!payment.notes.isNullOrBlank()) {
                    canvas.drawText("Notes: ${payment.notes}", 50f, y, bodyPaint)
                    y += 30f
                }

                canvas.drawText("Thank you for your valuable support towards academic excellence!", 50f, y + 20f, header2Paint)

                pdfDocument.finishPage(page)

                // Write PDF bytes
                val fileOutputStream = FileOutputStream(targetFile)
                pdfDocument.writeTo(fileOutputStream)
                fileOutputStream.flush()
                fileOutputStream.close()
                pdfDocument.close()

                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }


    // --- CSV Reports Exporter ---
    override suspend fun exportCollectionSummaryCsv(): String {
        return withContext(Dispatchers.IO) {
            val paymentsList = dao.getAllPayments().first()
            val categories = dao.getAllFeeCategories().first()
            val terms = dao.getAllTerms().first()

            val csv = java.lang.StringBuilder()
            csv.append("PaymentId,Receipt Number,Student Name,Term,Category,Amount Paid,Method,Date\n")

            val simpleDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            for (p in paymentsList) {
                val student = dao.getStudentById(p.studentId)
                val term = terms.find { it.termId == p.termId }
                val cat = categories.find { it.categoryId == p.categoryId }

                val stdName = student?.fullName?.replace(",", " ") ?: "Unknown"
                val termName = term?.termName ?: "Unknown"
                val catName = cat?.name ?: "Unknown"
                val dateStr = simpleDate.format(Date(p.paymentDate))

                csv.append("${p.paymentId},${p.receiptNumber},${stdName},${termName},${catName},${p.amountPaid},${p.paymentMethod},${dateStr}\n")
            }
            csv.toString()
        }
    }

    override suspend fun exportDefaultersCsv(): String {
        return withContext(Dispatchers.IO) {
            val assignments = dao.getAllFeeAssignments().first()
            val unpaid = assignments.filter { it.status == "Unpaid" && it.amountPaid == 0.0 }
            val categories = dao.getAllFeeCategories().first()
            val terms = dao.getAllTerms().first()

            val csv = java.lang.StringBuilder()
            csv.append("AssignmentId,Student Name,Class Level,Term,Category,Expected,Due Date\n")

            for (a in unpaid) {
                val student = dao.getStudentById(a.studentId) ?: continue
                val term = terms.find { it.termId == a.termId }
                val cat = categories.find { it.categoryId == a.categoryId }

                val stdName = student.fullName.replace(",", " ")
                val termName = term?.termName ?: "Unknown"
                val catName = cat?.name ?: "Unknown"

                csv.append("${a.assignmentId},${stdName},${student.classLevel},${termName},${catName},${a.amountExpected},${a.dueDate}\n")
            }
            csv.toString()
        }
    }
}
