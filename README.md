DuitMate 💰

Student Budget Management Android Application

DuitMate is an Android application developed to help students manage their monthly budget and track daily expenses. The application allows users to record expenses, monitor their spending, and view their remaining balance.

Features

* Monthly Budget: Set a monthly spending budget.
* Add Expenses: Record expenses with a name, amount, and category.
* Expense Categories: Categorize expenses into Food, Transport, Shopping, Education, Entertainment, and Others.
* Budget Summary: Display total expenses, remaining balance, and percentage of budget used.
* Spending Alerts: Show warning messages when spending reaches 80% or exceeds the budget.
* Expense History: View previously recorded transactions.
* Reset Data: Clear saved budget and expense records.
* Share Feature: Share expense information using Android’s sharing function.
* About Page: Display application information.
* Monthly Savings Goal: Set and save a monthly savings target.
* Expense Breakdown: View total expenses grouped by category.
* Calendar Reminder: Create a monthly budget review reminder in the device calendar.
* Notifications: Receive notifications when an expense is added or the budget reaches alert limits.

Technologies Used

* Kotlin
* Android Studio
* SQLite Database
* XML
* Android Intents

Data Storage

DuitMate uses SQLite to store monthly budget information and expense records locally on the device.

Budget Monitoring Rules

Budget Used	Status
Below 80%	Good job! You are within your budget.
80% to below 100%	Alert! You have used 80% of your budget.
100% and above	Warning! You have exceeded your budget.

Installation and Usage

1. Clone or download this repository.
2. Open the project using Android Studio.
3. Allow Gradle to sync.
4. Run the application using an Android emulator or Android device.

Developer

Developed as part of the ICT602 Android Application Development assignment.

⸻

DuitMate – Manage Your Money Wisely!

## Screenshots

### Home Screen
![homepage.jpg](screenshot/homepage.jpg)
### Dashboard
![dashboard.jpg](screenshot/dashboard.jpg)
![dashboard(cont).jpg](screenshot/dashboard%28cont%29.jpg)
### Expense History
![expense history.jpg](screenshot/expense%20history.jpg)
### About DuitMate
![about duitmate.jpg](screenshot/about%20duitmate.jpg)
## Known Limitations

- The application stores data locally using SQLite.
- Data is stored on the device and is not synchronized across devices.
- Calendar reminders require a calendar application on the device.
- Notifications depend on device notification permissions.
