Shared Office Space Booking App (COMP 2000)

A native Java Android application for managing two seminar rooms and five meeting rooms across separate Employee and Manager workflows, with adaptive portrait-phone and landscape-tablet layouts. Developed in android studio.

Built for the COMP 2000 coursework module, the app combines Volley for REST API authentication and user management, SQLite (RoomBooking.db) and SharedPreferences (UserSession) for local persistence, and ExecutorService for background database operations.

Features by User Role

Employee

View available rooms & slots: Browse meeting and seminar rooms for a chosen date. Slots already held by colleagues are masked as Booked (no colleague details exposed) and disabled from selection.

Request a booking: Select an available hourly slot, add optional notes, and submit a request. Availability is re-checked in SQLite on a background thread before inserting to prevent double bookings.

View my bookings: Inspect personal booking requests with text labels paired with colour-coded statuses (Pending, Approved, Cancel pending, Cancelled, Rejected).

Cancel a booking: Request cancellation on an approved booking, updating its status to Cancel pending for manager review.

Manager

View all rooms & statuses: Inspect all two seminar rooms and five meeting rooms (with occupancy details) and see whether each hourly slot is vacant, booked, pending, or awaiting cancellation.

Book a room: Create bookings directly for a specific date and time, or on behalf of a colleague verified via Volley. Occupied slots cannot be overwritten until cancelled.

Cancel an existing booking: Cancel occupied slots directly to free them back up as available, or approve employee cancellation requests.

Manage employee requests: View, approve, or reject employee booking requests; process cancellation requests; and open a Details dialog to inspect full records or permanently delete entries from SQLite.

User Management (REST API CRUD): List all accounts (read_all_users), look up users, create, update, and delete records via Volley, protected by client-side RBAC guards.
