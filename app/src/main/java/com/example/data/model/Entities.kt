package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "families")
data class Family(
    @PrimaryKey(autoGenerate = true) val familyId: Long = 0,
    val guardianName: String,
    val guardianPhone: String,
    val guardianEmail: String? = null,
    val address: String,
    val dateRegistered: Long = System.currentTimeMillis(),
    val notes: String? = null
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val studentId: Long = 0,
    val familyId: Long,
    val fullName: String,
    val dateOfBirth: String,
    val gender: String,
    val classLevel: String, // Grade/Class (e.g., "Grade 1", "JS 1", "SS 3")
    val admissionNumber: String,
    val admissionDate: String,
    val status: String, // "Active", "Withdrawn", "Graduated"
    val photoUrl: String? = null,
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "terms")
data class Term(
    @PrimaryKey(autoGenerate = true) val termId: Long = 0,
    val academicYear: String, // e.g. "2025/2026"
    val termName: String,     // "First Term", "Second Term", "Third Term"
    val startDate: String,
    val endDate: String,
    val isActive: Boolean
)

@Entity(tableName = "fee_categories")
data class FeeCategory(
    @PrimaryKey(autoGenerate = true) val categoryId: Long = 0,
    val name: String, // "Tuition", "Books", "Uniform", "Utilities", "PTA Levy", etc.
    val description: String? = null,
    val isRecurringPerTerm: Boolean = true,
    val defaultAmount: Double,
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "student_fee_assignments")
data class StudentFeeAssignment(
    @PrimaryKey(autoGenerate = true) val assignmentId: Long = 0,
    val studentId: Long,
    val termId: Long,
    val categoryId: Long,
    val amountExpected: Double,
    val amountPaid: Double = 0.0,
    val balance: Double, // amountExpected - amountPaid
    val status: String, // "Unpaid", "Partial", "Paid"
    val dueDate: String,
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val paymentId: Long = 0,
    val studentId: Long,
    val familyId: Long,
    val termId: Long,
    val categoryId: Long,
    val amountPaid: Double,
    val paymentDate: Long = System.currentTimeMillis(),
    val paymentMethod: String, // "Cash", "Bank Transfer", "POS", "Mobile Money"
    val receivedBy: String,    // "Admin", "Bursar", "System"
    val receiptNumber: String,
    val notes: String? = null,
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "school_events")
data class SchoolEvent(
    @PrimaryKey(autoGenerate = true) val eventId: Long = 0,
    val eventName: String,
    val description: String? = null,
    val date: String,
    val amountRequired: Double,
    val applicableClasses: String, // comma-separated strings (e.g., "Grade 1,Grade 2")
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "event_payments")
data class EventPayment(
    @PrimaryKey(autoGenerate = true) val eventPaymentId: Long = 0,
    val eventId: Long,
    val studentId: Long,
    val amountPaid: Double,
    val amountExpected: Double,
    val balance: Double,
    val status: String, // "Unpaid", "Partial", "Paid"
    val datePaid: Long? = null
)

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val staffId: Long = 0,
    val fullName: String,
    val role: String, // "Teacher", "Admin", "Bursar", "Support Staff"
    val phone: String,
    val email: String? = null,
    val dateEmployed: String,
    val salaryAmount: Double,
    val bankDetails: String? = null,
    val section: String = "Primary" // "Nursery", "Primary", "Secondary"
)

@Entity(tableName = "staff_payments")
data class StaffPayment(
    @PrimaryKey(autoGenerate = true) val staffPaymentId: Long = 0,
    val staffId: Long,
    val period: String, // e.g. "2026-06"
    val amountPaid: Double,
    val amountExpected: Double,
    val paymentDate: Long = System.currentTimeMillis(),
    val paymentType: String, // "Salary", "Bonus", "Allowance", "Deduction"
    val notes: String? = null
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val itemId: Long = 0,
    val itemName: String,
    val category: String, // "Books", "Uniforms", "Furniture", "Stationery", "Equipment"
    val quantityInStock: Int,
    val unitCost: Double,
    val reorderThreshold: Int,
    val supplier: String? = null,
    val lastRestockedDate: String
)

@Entity(tableName = "inventory_transactions")
data class InventoryTransaction(
    @PrimaryKey(autoGenerate = true) val transactionId: Long = 0,
    val itemId: Long,
    val type: String, // "Restock", "Issued/Sold", "Damaged/Written-off"
    val quantity: Int,
    val date: Long = System.currentTimeMillis(),
    val linkedToStudentId: Long? = null,
    val handledByStaffId: Long
)

@Entity(tableName = "alert_logs")
data class AlertLog(
    @PrimaryKey(autoGenerate = true) val alertId: Long = 0,
    val type: String, // "Overdue Fee", "Recurring Fee Reminder", "Low Stock", "Staff Payment Due"
    val targetId: Long,
    val message: String,
    val dateTriggered: Long = System.currentTimeMillis(),
    val status: String // "Sent", "Acknowledged"
)
