package com.example.severna_pchela

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerRoom: Spinner
    private lateinit var tvCheckIn: TextView
    private lateinit var tvCheckOut: TextView
    private lateinit var switchLoyalty: SwitchCompat
    private lateinit var btnCalculate: Button
    private lateinit var tvResult: TextView

    private val rooms = listOf(
        "Стандарт - 3500 руб.",
        "Полулюкс - 5500 руб.",
        "Люкс - 8000 руб.",
        "Президентский - 15000 руб."
    )

    private val prices = listOf(
        3500.0,
        5500.0,
        8000.0,
        15000.0
    )

    private var checkInDate = Calendar.getInstance().apply {
        resetTime()
    }

    private var checkOutDate = Calendar.getInstance().apply {
        resetTime()
        add(Calendar.DAY_OF_MONTH, 1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerRoom = findViewById(R.id.spinnerRoom)
        tvCheckIn = findViewById(R.id.tvCheckIn)
        tvCheckOut = findViewById(R.id.tvCheckOut)
        switchLoyalty = findViewById(R.id.switchLoyalty)
        btnCalculate = findViewById(R.id.btnCalculate)
        tvResult = findViewById(R.id.tvResult)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            rooms
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRoom.adapter = adapter

        updateDates()

        tvCheckIn.setOnClickListener {
            pickDate(true)
        }

        tvCheckOut.setOnClickListener {
            pickDate(false)
        }

        btnCalculate.setOnClickListener {
            calculate()
        }
    }

    private fun pickDate(isCheckIn: Boolean) {

        val calendar = if (isCheckIn) checkInDate else checkOutDate

        DatePickerDialog(
            this,
            { _, year, month, day ->

                val selected = Calendar.getInstance().apply {
                    set(year, month, day)
                    resetTime()
                }

                if (isCheckIn) {
                    checkInDate = selected

                    if (!checkOutDate.after(checkInDate)) {
                        checkOutDate = (checkInDate.clone() as Calendar).apply {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }
                } else {
                    checkOutDate = selected
                }

                updateDates()

            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)

        ).show()
    }

    private fun updateDates() {
        val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

        tvCheckIn.text = "Заезд: ${format.format(checkInDate.time)}"
        tvCheckOut.text = "Выезд: ${format.format(checkOutDate.time)}"
    }

    private fun calculate() {

        val room = spinnerRoom.selectedItemPosition
        val price = prices[room]

        val diff = checkOutDate.timeInMillis - checkInDate.timeInMillis
        val nights = (diff / (1000 * 60 * 60 * 24)).toInt()

        if (nights <= 0) {
            tvResult.text = "Ошибка: дата выезда должна быть позже даты заезда."
            return
        }

        val total = price * nights
        val finalPrice =
            if (switchLoyalty.isChecked) total * 0.85
            else total

        tvResult.text =
            "Результат бронирования\n\n" +
                    "Номер: ${rooms[room]}\n" +
                    "Ночей: $nights\n" +
                    "Стоимость: ${finalPrice.toInt()} руб."
    }

    private fun Calendar.resetTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}