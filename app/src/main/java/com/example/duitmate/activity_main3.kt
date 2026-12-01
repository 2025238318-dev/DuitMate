package com.example.duitmate

import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.ArrayAdapter
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mainactivity2)

        // Connect database
        dbHelper = DatabaseHelper(this)

        // Connect XML components
        val tvHistoryTotal =
            findViewById<TextView>(R.id.tvHistoryTotal)

        val lvExpenses =
            findViewById<ListView>(R.id.lvExpenses)

        val btnShare =
            findViewById<Button>(R.id.btnShare)

        val btnBack =
            findViewById<Button>(R.id.btnBack)

        // Retrieve total expenses
        val total = dbHelper.getTotalExpenses()

        tvHistoryTotal.text =
            "Total Expenses: RM%.2f".format(total)

        // Retrieve expense records
        val expenses = dbHelper.getAllExpenses()

        // Display records in ListView
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            expenses
        )

        lvExpenses.adapter = adapter

        // Share Spending Summary
        btnShare.setOnClickListener {

            val budget = dbHelper.getBudget()

            val remaining = budget - total

            val summary = """
                DuitMate Spending Summary

                Monthly Budget: RM%.2f
                Total Expenses: RM%.2f
                Remaining Balance: RM%.2f

                Manage your money wisely with DuitMate!
            """.trimIndent().format(budget, total, remaining)

            val shareIntent = Intent(Intent.ACTION_SEND)

            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_TEXT, summary)

            startActivity(
                Intent.createChooser(
                    shareIntent,
                    "Share Spending Summary"
                )
            )
        }

        // Back to Dashboard
        btnBack.setOnClickListener {
            finish()
        }
    }
}