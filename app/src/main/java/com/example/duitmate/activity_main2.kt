package com.example.duitmate

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "DuitMate.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_BUDGET = "Budget"
        private const val TABLE_EXPENSES = "Expenses"

        private const val TABLE_SAVINGS = "SavingGoal"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createBudgetTable = """
            CREATE TABLE $TABLE_BUDGET (
                id INTEGER PRIMARY KEY,
                monthly_budget REAL NOT NULL
            )
        """.trimIndent()

        db.execSQL(createBudgetTable)

        val createSavingsTable = """
    CREATE TABLE $TABLE_SAVINGS (
        id INTEGER PRIMARY KEY,
        savings_target REAL NOT NULL
    )
""".trimIndent()

        db.execSQL(createSavingsTable)

        val createExpensesTable = """
            CREATE TABLE $TABLE_EXPENSES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                expense_name TEXT NOT NULL,
                amount REAL NOT NULL,
                category TEXT NOT NULL,
                expense_date TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createExpensesTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            db.execSQL("""
            CREATE TABLE $TABLE_SAVINGS (
                id INTEGER PRIMARY KEY,
                savings_target REAL NOT NULL
            )
        """.trimIndent())
        }
    }

    // Save monthly budget
    fun saveBudget(budget: Double): Boolean {

        val db = writableDatabase
        val values = ContentValues()

        values.put("id", 1)
        values.put("monthly_budget", budget)

        val result = db.insertWithOnConflict(
            TABLE_BUDGET,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        return result != -1L
    }

    // Get saved budget
    fun getBudget(): Double {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT monthly_budget FROM $TABLE_BUDGET WHERE id = 1",
            null
        )

        var budget = 0.0

        if (cursor.moveToFirst()) {
            budget = cursor.getDouble(0)
        }

        cursor.close()

        return budget
    }

    // Insert new expense
    fun insertExpense(
        name: String,
        amount: Double,
        category: String
    ): Boolean {

        val db = writableDatabase
        val values = ContentValues()

        val date = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(Date())

        values.put("expense_name", name)
        values.put("amount", amount)
        values.put("category", category)
        values.put("expense_date", date)

        val result = db.insert(
            TABLE_EXPENSES,
            null,
            values
        )

        return result != -1L
    }

    // Calculate total expenses
    fun getTotalExpenses(): Double {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT SUM(amount) FROM $TABLE_EXPENSES",
            null
        )

        var total = 0.0

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0)
        }

        cursor.close()

        return total
    }

    // Get all expense records
    fun getAllExpenses(): List<String> {

        val expenseList = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT expense_name, amount, category, expense_date
            FROM $TABLE_EXPENSES
            ORDER BY id DESC
            """.trimIndent(),
            null
        )

        if (cursor.moveToFirst()) {

            do {
                val name = cursor.getString(0)
                val amount = cursor.getDouble(1)
                val category = cursor.getString(2)
                val date = cursor.getString(3)

                val expense = """
                    $name
                    RM%.2f | $category
                    $date
                """.trimIndent().format(amount)

                expenseList.add(expense)

            } while (cursor.moveToNext())
        }

        cursor.close()

        return expenseList
    }

    // Save monthly savings goal
    fun saveSavingsGoal(target: Double): Boolean {

        val db = writableDatabase
        val values = ContentValues()

        values.put("id", 1)
        values.put("savings_target", target)

        val result = db.insertWithOnConflict(
            TABLE_SAVINGS,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        return result != -1L
    }

    // Get saved savings goal
    fun getSavingsGoal(): Double {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT savings_target FROM $TABLE_SAVINGS WHERE id = 1",
            null
        )

        var target = 0.0

        if (cursor.moveToFirst()) {
            target = cursor.getDouble(0)
        }

        cursor.close()

        return target
    }
    fun getExpensesByCategory(): Map<String, Double> {
        val db = readableDatabase
        val result = mutableMapOf<String, Double>()

        val cursor = db.rawQuery(
            "SELECT category, SUM(amount) FROM Expenses GROUP BY category",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val category = cursor.getString(0)
                val total = cursor.getDouble(1)
                result[category] = total
            } while (cursor.moveToNext())
        }

        cursor.close()
        return result
    }
    // Reset all budget and expense records
    fun resetAllData(): Boolean {

        val db = writableDatabase

        return try {

            db.delete(TABLE_EXPENSES, null, null)
            db.delete(TABLE_BUDGET, null, null)
            db.delete(TABLE_SAVINGS, null, null)

            true

        } catch (e: Exception) {

            false
        }
    }
}