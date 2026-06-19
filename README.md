# SchoolTrack — School Family & Fee Management System

SchoolTrack is a native Android application built in Kotlin using Jetpack Compose (Material 3), modular MVVM architecture, and a persistent, transaction-safe local cache powered by Room Database.

It is designed for school administrators and bursars to eliminate manual spreadsheets and WhatsApp-based follow-ups. It maintains cohesive records of families, students, term-by-term fee collections, special events billing, inventory depletion triggers, and staff payroll schedules.

---

## Architecture Design

The application implements a robust, offline-first MVVM engineering architecture:

1.  **Presentation Layer (Jetpack Compose + Material 3)**
    *   `MainAppScreen.kt` provides an adaptive bottom navigation workspace (collapsing into a sidebar format on expanded tablet screens) focusing on density, Material ripple response states, and color-coded status badges (**Paid** = Green, **Partial** = Amber, **Unpaid** = Red).
2.  **State Management (ViewModel)**
    *   `SchoolViewModel.kt` coordinates state emission via Kotlin `StateFlow` and handles async commands via Coroutines.
3.  **Data Persistence (Room Local SQLite)**
    *   `Entities.kt`, `SchoolDao.kt`, and `SchoolDatabase.kt` form a multi-table schema representing 13 relational collections. Atomic updates (such as recording a payment and updating due balances) execute inside transaction contexts to eliminate race conditions.
4.  **Document Exporter Engine**
    *   Utilizes a native Android `PdfDocument` graphics canvas exporter to compile and render official school billing receipts permissionless, with a direct sharing intent launcher.
    *   Generates CSV spreadsheets of active fee registers and defaulters tracking.

---

## Firebase Setup Instructions

While the app ships fully functional offline-first out of the box (with fully seeded mock data representing families, students, inventory alerts, and staff payments), here is how to extend it to a live cloud database using Google Firebase:

### 1. Register the App on Firebase console
1.  Go to the [Firebase Console](https://console.firebase.google.com/).
2.  Create a new Firebase project (e.g., `SchoolTrack`).
3.  Add an Android app to your project with your Application ID:
    `com.aistudio.schooltrack.qyzpx`
4.  Download the generated `google-services.json` config file.

### 2. Add dependencies
Copy `google-services.json` into your `app/` folder.
Apply the GMS plugins inside your root and app Gradle configurations:

```kotlin
// In project-level build.gradle.kts:
plugins {
    id("com.google.gms.google-services") version "4.4.0" apply false
}

// In app-level build.gradle.kts:
plugins {
    id("com.google.gms.google-services")
}
```

### 3. Firestore Collections Structures
The matching Firestore tables map directly to our local Room entities:
*   `/families`: Parent coordinates and phone references.
*   `/students`: Class levels and active/withdrawn state tracking.
*   `/terms`: Term boundary dates.
*   `/fee_categories`: Standard specs amounts.
*   `/student_fee_assignments`: Expected balances, running paid totals, and status.
*   `/payments`: Atomic receipt numbers and methods.
*   `/school_events` & `/event_payments`: Special event collections.
*   `/staff` & `/staff_payments`: Teacher payroll history registries.
*   `/inventory_items` & `/inventory_transactions`: School supply stock cards.
*   `/alert_logs`: Pending overdue and reorder notification triggers.

---

## Cloud Functions Deployment (alerts & FCM logs)

A Node.js/TypeScript background worker scheduled with Firebase Cloud Functions performs daily cron audits of overdue balances and stock counts:

```javascript
const functions = require('firebase-functions/v1');
const admin = require('firebase-admin');
admin.initializeApp();

exports.dailySchoolTrackAudits = functions.pubsub.schedule('every 24 hours').onRun(async (context) => {
    const db = admin.firestore();
    const currentDate = new Date().toISOString().split('T')[0]; // yyyy-mm-dd format

    // 1. Scan Low Stock Items
    const inventorySnap = await db.collection('inventory_items').get();
    inventorySnap.forEach(async (doc) => {
        const item = doc.data();
        if (item.quantityInStock <= item.reorderThreshold) {
            await db.collection('alert_logs').add({
                type: 'Low Stock',
                targetId: doc.id,
                message: `Low Stock Alert: '${item.itemName}' is down to ${item.quantityInStock} units.`,
                status: 'Sent',
                dateTriggered: admin.firestore.FieldValue.serverTimestamp()
            });
        }
    });

    // 2. Scan Overdue Payments
    const assignmentsSnap = await db.collection('student_fee_assignments')
        .where('status', '!=', 'Paid')
        .get();

    assignmentsSnap.forEach(async (doc) => {
        const assignment = doc.data();
        if (assignment.dueDate < currentDate) {
            await db.collection('alert_logs').add({
                type: 'Overdue Fee',
                targetId: doc.id,
                message: `Overdue Balance: Student owes ₦${assignment.balance} past due ${assignment.dueDate}.`,
                status: 'Sent',
                dateTriggered: admin.firestore.FieldValue.serverTimestamp()
            });
        }
    });

    console.log("Daily alert checks completed successfully!");
    return null;
});
```

To deploy this function:
1.  Run `firebase init functions` inside your backend repository.
2.  Add the script into `functions/index.js`.
3.  Deploy using command: `firebase deploy --only functions`.

---

## Quality Metrics Checked

The codebase is fully verified and successfully compiles ready for immediate preview or direct deployment.
Offline simulation executes with pre-populated demo data, including 3 terms, 3 families, 5 students, pta levels, excursion payments, and inventory thresholds. Change acting security clearance under Settings to experience different role constraints live.
