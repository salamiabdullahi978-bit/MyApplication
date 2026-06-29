package com.example.myapplication

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    private lateinit var tvPrevious: TextView
    private lateinit var tvCurrent: TextView

    private var currentInput: String = "0"
    private var previousInput: String = ""
    private var operation: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        tvPrevious = findViewById(R.id.tvPrevious)
        tvCurrent = findViewById(R.id.tvCurrent)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupButtons()
        updateDisplay()
    }

    private fun setupButtons() {
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        )

        for (id in numberButtons) {
            findViewById<MaterialButton>(id).setOnClickListener {
                appendNumber((it as MaterialButton).text.toString())
            }
        }

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener { appendOperator("+") }
        findViewById<MaterialButton>(R.id.btnSubtract).setOnClickListener { appendOperator("-") }
        findViewById<MaterialButton>(R.id.btnMultiply).setOnClickListener { appendOperator("×") }
        findViewById<MaterialButton>(R.id.btnDivide).setOnClickListener { appendOperator("÷") }
        findViewById<MaterialButton>(R.id.btnPercent).setOnClickListener { appendOperator("%") }

        findViewById<MaterialButton>(R.id.btnClear).setOnClickListener { clearDisplay() }
        findViewById<MaterialButton>(R.id.btnDelete).setOnClickListener { deleteNumber() }
        findViewById<MaterialButton>(R.id.btnEqual).setOnClickListener { compute() }
    }

    private fun updateDisplay() {
        tvCurrent.text = currentInput
        if (operation != null) {
            tvPrevious.text = "$previousInput $operation"
        } else {
            tvPrevious.text = ""
        }
    }

    private fun appendNumber(number: String) {
        if (number == "." && currentInput.contains(".")) return
        if (currentInput == "0" && number != ".") {
            currentInput = number
        } else {
            currentInput += number
        }
        updateDisplay()
    }

    private fun appendOperator(op: String) {
        if (currentInput == "" || currentInput == "Error") return
        if (previousInput != "") {
            compute()
        }
        operation = op
        previousInput = currentInput
        currentInput = "0"
        updateDisplay()
    }

    private fun clearDisplay() {
        currentInput = "0"
        previousInput = ""
        operation = null
        updateDisplay()
    }

    private fun deleteNumber() {
        if (currentInput == "Error") {
            currentInput = "0"
        } else if (currentInput.length == 1) {
            currentInput = "0"
        } else {
            currentInput = currentInput.dropLast(1)
        }
        updateDisplay()
    }

    private fun compute() {
        val prev = previousInput.toDoubleOrNull() ?: return
        val current = currentInput.toDoubleOrNull() ?: return
        var result = 0.0

        when (operation) {
            "+" -> result = prev + current
            "-" -> result = prev - current
            "×" -> result = prev * current
            "÷" -> {
                if (current == 0.0) {
                    currentInput = "Error"
                    previousInput = ""
                    operation = null
                    updateDisplay()
                    return
                }
                result = prev / current
            }
            "%" -> result = (prev / 100) * current
            else -> return
        }

        // Format result: remove .0 if it's an integer
        currentInput = if (result % 1 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString()
        }
        
        operation = null
        previousInput = ""
        updateDisplay()
    }
}
