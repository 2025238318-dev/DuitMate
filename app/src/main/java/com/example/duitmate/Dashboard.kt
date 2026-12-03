package com.example.duitmate
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.ProgressBar

class Dashboard : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)
        dbHelper = DatabaseHelper(this)

        // Navigation buttons

        val btnHistory = findViewById<Button>(R.id.btnHistory)

        btnHistory.setOnClickListener {

            startActivity(Intent(this, HistoryActivity::class.java))

        }

        val btnAbout = findViewById<Button>(R.id.btnAbout)

        btnAbout.setOnClickListener {

            startActivity(Intent(this, AboutActivity::class.java))
        }

        // Connect XML components
        val etBudget = findViewById<EditText>(R.id.etBudget)
        val etExpenseName = findViewById<EditText>(R.id.etExpenseName)
        val etAmount = findViewById<EditText>(R.id.etAmount)

        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val btnAddExpense = findViewById<Button>(R.id.btnAddExpense)
        val btnReset = findViewById<Button>(R.id.btnReset)

        val tvTotalExpenses =
            findViewById<TextView>(R.id.tvTotalExpenses)

        val tvRemaining =
            findViewById<TextView>(R.id.tvRemaining)

        val tvPercentage =
            findViewById<TextView>(R.id.tvPercentage)

        val progressBudget =
            findViewById<ProgressBar>(R.id.progressBudget)

        val tvWarning =
            findViewById<TextView>(R.id.tvWarning)

        // Load saved data from SQLite
        val savedBudget = dbHelper.getBudget()
        val savedTotal = dbHelper.getTotalExpenses()

        if (savedBudget > 0) {

            // Display saved budget
            etBudget.setText(savedBudget.toString())

            // Calculate summary
            val remaining = savedBudget - savedTotal
            val percentage = (savedTotal / savedBudget) * 100
            progressBudget.progress =
                percentage.toInt().coerceIn(0, 100)

            // Display saved results
            tvTotalExpenses.text =
                "Total Expenses: RM%.2f".format(savedTotal)

            tvRemaining.text =
                "Remaining Balance: RM%.2f".format(remaining)

            tvPercentage.text =
                "Budget Used: %.1f%%".format(percentage)

            // Update warning status
            if (percentage >= 100) {

                tvWarning.text = "Warning! You have exceeded your budget."
                tvWarning.setTextColor(android.graphics.Color.RED)

            } else if (percentage >= 80) {

                tvWarning.text = "Alert! You have used 80% of your budget."
                tvWarning.setTextColor(android.graphics.Color.rgb(255, 152, 0))

            } else {

                tvWarning.text = "Good job! You are within your budget."
                tvWarning.setTextColor(android.graphics.Color.rgb(46, 125, 50))
            }
        }

        // Expense categories
        val categories = arrayOf(
            "Food",
            "Transport",
            "Shopping",
            "Education",
            "Entertainment",
            "Others"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategory.adapter = adapter

        // Add Expense Button
        btnAddExpense.setOnClickListener {

            val budgetText = etBudget.text.toString().trim()
            val expenseName = etExpenseName.text.toString().trim()
            val amountText = etAmount.text.toString().trim()

            // Validate monthly budget
            val budget = budgetText.toDoubleOrNull()

            if (budget == null || !budget.isFinite() || budget <= 0) {
                etBudget.error = "Enter a valid monthly budget"
                return@setOnClickListener
            }

            // Validate expense name
            if (expenseName.isEmpty()) {
                etExpenseName.error = "Please enter expense name"
                return@setOnClickListener
            }

            // Validate expense amount
            val amount = amountText.toDoubleOrNull()

            if (amount == null || !amount.isFinite() || amount <= 0) {
                etAmount.error = "Enter a valid expense amount"
                return@setOnClickListener
            }

            // Get selected category
            val category = spCategory.selectedItem.toString()

// Save budget into SQLite
            val budgetSaved = dbHelper.saveBudget(budget)

            if (!budgetSaved) {
                Toast.makeText(
                    this,
                    "Failed to save budget",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

// Save expense into SQLite
            val expenseSaved = dbHelper.insertExpense(
                expenseName,
                amount,
                category
            )

            if (!expenseSaved) {
                Toast.makeText(
                    this,
                    "Failed to save expense",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

// Retrieve total expenses from SQLite
            val totalExpenses = dbHelper.getTotalExpenses()

// Calculate remaining balance
            val remaining = budget - totalExpenses

// Calculate spending percentage
            val percentage = (totalExpenses / budget) * 100

            progressBudget.progress =
                percentage.toInt().coerceIn(0, 100)

// Display results
            tvTotalExpenses.text =
                "Total Expenses: RM%.2f".format(totalExpenses)

            tvRemaining.text =
                "Remaining Balance: RM%.2f".format(remaining)

            tvPercentage.text =
                "Budget Used: %.1f%%".format(percentage)

// Budget warning
            if (percentage >= 100) {

                tvWarning.text = "Warning! You have exceeded your budget."
                tvWarning.setTextColor(android.graphics.Color.RED)

            } else if (percentage >= 80) {

                tvWarning.text = "Alert! You have used 80% of your budget."
                tvWarning.setTextColor(android.graphics.Color.rgb(255, 152, 0))

            } else {

                tvWarning.text = "Good job! You are within your budget."
                tvWarning.setTextColor(android.graphics.Color.rgb(46, 125, 50))
            }

// Confirmation message
            Toast.makeText(
                this,
                "$expenseName saved successfully!",
                Toast.LENGTH_SHORT
            ).show()

// Clear expense inputs
            etExpenseName.text.clear()
            etAmount.text.clear()
        }

        // Reset Button
        btnReset.setOnClickListener {

            val builder = android.app.AlertDialog.Builder(this)

            builder.setTitle("Reset DuitMate")

            builder.setMessage(
                "Are you sure you want to delete all budget and expense records?"
            )

            builder.setPositiveButton("Yes") { _, _ ->

                val success = dbHelper.resetAllData()

                if (success) {

                    tvTotalExpenses.text = "Total Expenses: RM0.00"
                    tvRemaining.text = "Remaining Balance: RM0.00"
                    tvPercentage.text = "Budget Used: 0%"
                    progressBudget.progress = 0
                    tvWarning.text = "Your spending status will appear here."

                    tvWarning.setTextColor(
                        android.graphics.Color.BLACK
                    )

                    etBudget.text.clear()
                    etExpenseName.text.clear()
                    etAmount.text.clear()

                    Toast.makeText(
                        this,
                        "All data has been reset!",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Reset failed!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            builder.setNegativeButton("Cancel", null)

            builder.show()
        }
    }
}
