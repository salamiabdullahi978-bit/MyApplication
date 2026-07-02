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

        // Scientific buttons
        findViewById<MaterialButton>(R.id.btnSin).setOnClickListener { applyUnary { Math.sin(Math.toRadians(it)) } }
        findViewById<MaterialButton>(R.id.btnCos).setOnClickListener { applyUnary { Math.cos(Math.toRadians(it)) } }
        findViewById<MaterialButton>(R.id.btnTan).setOnClickListener { applyUnary { Math.tan(Math.toRadians(it)) } }
        findViewById<MaterialButton>(R.id.btnSqrt).setOnClickListener { applyUnary { Math.sqrt(it) } }
        findViewById<MaterialButton>(R.id.btnLog).setOnClickListener { applyUnary { Math.log10(it) } }
        findViewById<MaterialButton>(R.id.btnLn).setOnClickListener { applyUnary { Math.log(it) } }
        findViewById<MaterialButton>(R.id.btnSquare).setOnClickListener { applyUnary { it * it } }
        findViewById<MaterialButton>(R.id.btnPower).setOnClickListener { appendOperator("^") }

        // Physics, Chemistry and Math
        findViewById<MaterialButton>(R.id.btnPi).setOnClickListener { appendConstant(Math.PI) }
        findViewById<MaterialButton>(R.id.btnE).setOnClickListener { appendConstant(Math.E) }
        findViewById<MaterialButton>(R.id.btnFact).setOnClickListener { applyUnary { factorial(it) } }
        findViewById<MaterialButton>(R.id.btnAbs).setOnClickListener { applyUnary { Math.abs(it) } }
        
        findViewById<MaterialButton>(R.id.btnC).setOnClickListener { appendConstant(299792458.0) }
        findViewById<MaterialButton>(R.id.btnG).setOnClickListener { appendConstant(9.80665) }
        findViewById<MaterialButton>(R.id.btnNA).setOnClickListener { appendConstant(6.02214076e23) }
        findViewById<MaterialButton>(R.id.btnR).setOnClickListener { appendConstant(8.314462618) }
    }

    private fun appendConstant(value: Double) {
        currentInput = formatResult(value)
        updateDisplay()
    }

    private fun factorial(n: Double): Double {
        if (n < 0 || n > 170 || n != Math.floor(n)) return Double.NaN
        if (n == 0.0) return 1.0
        var res = 1.0
        for (i in 1..n.toInt()) res *= i
        return res
    }

    private fun applyUnary(operation: (Double) -> Double) {
        val current = currentInput.toDoubleOrNull() ?: return
        val result = operation(current)
        currentInput = formatResult(result)
        updateDisplay()
    }

    private fun formatResult(result: Double): String {
        return if (result.isNaN() || result.isInfinite()) {
            "Error"
        } else if (result % 1 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString()
        }
    }

    private fun updateDisplay() {
        if (operation != null) {
            tvPrevious.text = "$previousInput $operation $currentInput ="
            tryRealTimeCompute()
        } else {
            tvPrevious.text = ""
            tvCurrent.text = currentInput
        }
    }

    private fun tryRealTimeCompute() {
        val prev = previousInput.toDoubleOrNull() ?: return
        val current = currentInput.toDoubleOrNull() ?: return
        var result = 0.0

        when (operation) {
            "+" -> result = prev + current
            "-" -> result = prev - current
            "×" -> result = prev * current
            "÷" -> {
                if (current == 0.0) {
                    tvCurrent.text = "Error"
                    return
                }
                result = prev / current
            }
            "%" -> result = (prev / 100) * current
            "^" -> result = Math.pow(prev, current)
            else -> return
        }
        
        tvCurrent.text = formatResult(result)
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
        if (previousInput != "" && currentInput != "0") {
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
        } else if (currentInput.length <= 1) {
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
            "^" -> result = Math.pow(prev, current)
            else -> return
        }

        // Format result: remove .0 if it's an integer
        currentInput = formatResult(result)
        
        operation = null
        previousInput = ""
        updateDisplay()
    }
}
