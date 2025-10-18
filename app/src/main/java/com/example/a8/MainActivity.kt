package com.example.a8

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.*
import java.text.NumberFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerCpu: Spinner
    private lateinit var spinnerRam: Spinner
    private lateinit var spinnerGpu: Spinner
    private lateinit var spinnerStorage: Spinner
    private lateinit var spinnerMotherboard: Spinner
    private lateinit var spinnerPsu: Spinner
    private lateinit var spinnerCase: Spinner
    private lateinit var cbAssembly: CheckBox
    private lateinit var cbWarranty: CheckBox
    private lateinit var btnCalculate: Button
    private lateinit var resultLayout: LinearLayout
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvComponents: TextView

    private val cpuOptions = arrayOf(
        Component("Выберите процессор", 0),
        Component("Intel Core i3-12100", 12000),
        Component("Intel Core i5-12400", 18000),
        Component("Intel Core i7-12700", 28000),
        Component("AMD Ryzen 5 5600", 16000),
        Component("AMD Ryzen 7 5800", 25000)
    )

    private val ramOptions = arrayOf(
        Component("Выберите оперативную память", 0),
        Component("8GB DDR4 3200MHz", 4000),
        Component("16GB DDR4 3200MHz", 7000),
        Component("32GB DDR4 3200MHz", 12000),
        Component("16GB DDR5 4800MHz", 10000),
        Component("32GB DDR5 4800MHz", 18000)
    )

    private val gpuOptions = arrayOf(
        Component("Выберите видеокарту", 0),
        Component("NVIDIA GTX 1050 TI", 10000),
        Component("NVIDIA GTX 1650", 17000),
        Component("NVIDIA RTX 3050", 25000),
        Component("NVIDIA RTX 3060 TI", 35000),
        Component("NVIDIA RTX 4070", 60000),
        Component("AMD Radeon RX 6600", 22000),
        Component("AMD Radeon RX 6700 XT", 38000)
    )

    private val storageOptions = arrayOf(
        Component("Выберите накопитель", 0),
        Component("SSD 256GB", 3000),
        Component("SSD 512GB", 5000),
        Component("SSD 1TB", 8000),
        Component("HDD 1TB", 4000),
        Component("HDD 2TB", 6000),
        Component("SSD 1TB + HDD 2TB", 12000)
    )

    private val motherboardOptions = arrayOf(
        Component("Выберите материнскую плату", 0),
        Component("ASUS PRIME B660M-A", 8000),
        Component("Gigabyte B660 GAMING X", 10000),
        Component("MSI MAG B660 TOMAHAWK", 12000),
        Component("ASUS ROG STRIX B550-F", 15000),
        Component("Aorus Elite B550", 20000),
        Component("Gigabyte X570 AORUS ELITE", 18000)
    )

    private val psuOptions = arrayOf(
        Component("Выберите блок питания", 0),
        Component("500W 80+ Bronze", 4000),
        Component("650W 80+ Bronze", 5000),
        Component("750W 80+ Gold", 7000),
        Component("850W 80+ Gold", 9000),
        Component("1000W 80+ Platinum", 12000)
    )

    private val caseOptions = arrayOf(
        Component("Выберите корпус", 0),
        Component("Корпус Mid-Tower", 3000),
        Component("Корпус Full-Tower", 5000),
        Component("Корпус Gaming с подсветкой", 6000),
        Component("Корпус Mini-ITX", 4000)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinners()
        setupCalculateButton()
    }

    private fun initViews() {
        spinnerCpu = findViewById(R.id.spinner_cpu)
        spinnerRam = findViewById(R.id.spinner_ram)
        spinnerGpu = findViewById(R.id.spinner_gpu)
        spinnerStorage = findViewById(R.id.spinner_storage)
        spinnerMotherboard = findViewById(R.id.spinner_motherboard)
        spinnerPsu = findViewById(R.id.spinner_psu)
        spinnerCase = findViewById(R.id.spinner_case)
        cbAssembly = findViewById(R.id.cb_assembly)
        cbWarranty = findViewById(R.id.cb_warranty)
        btnCalculate = findViewById(R.id.btn_calculate)
        resultLayout = findViewById(R.id.result_layout)
        tvTotalPrice = findViewById(R.id.tv_total_price)
        tvComponents = findViewById(R.id.tv_components)
    }

    private fun setupSpinners() {
        setupSpinner(spinnerCpu, cpuOptions)
        setupSpinner(spinnerRam, ramOptions)
        setupSpinner(spinnerGpu, gpuOptions)
        setupSpinner(spinnerStorage, storageOptions)
        setupSpinner(spinnerMotherboard, motherboardOptions)
        setupSpinner(spinnerPsu, psuOptions)
        setupSpinner(spinnerCase, caseOptions)
    }

    private fun setupSpinner(spinner: Spinner, components: Array<Component>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, components.map { it.name })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun setupCalculateButton() {
        btnCalculate.setOnClickListener {
            calculateTotalPrice()
        }
    }

    private fun calculateTotalPrice() {
        var totalPrice = 0
        val selectedComponents = mutableListOf<String>()

        val cpuPrice = getSelectedPrice(spinnerCpu, cpuOptions, "Процессор", selectedComponents)
        val ramPrice = getSelectedPrice(spinnerRam, ramOptions, "ОЗУ", selectedComponents)
        val gpuPrice = getSelectedPrice(spinnerGpu, gpuOptions, "Видеокарта", selectedComponents)
        val storagePrice = getSelectedPrice(spinnerStorage, storageOptions, "Накопитель", selectedComponents)
        val motherboardPrice = getSelectedPrice(spinnerMotherboard, motherboardOptions, "Материнская плата", selectedComponents)
        val psuPrice = getSelectedPrice(spinnerPsu, psuOptions, "БП", selectedComponents)
        val casePrice = getSelectedPrice(spinnerCase, caseOptions, "Корпус", selectedComponents)

        totalPrice += cpuPrice + ramPrice + gpuPrice + storagePrice + motherboardPrice + psuPrice + casePrice

        if (cbAssembly.isChecked) {
            totalPrice += 1500
            selectedComponents.add("Сборка: 1500 руб")
        }

        if (cbWarranty.isChecked) {
            totalPrice += 2000
            selectedComponents.add("Гарантия: 2000 руб")
        }

        showResult(totalPrice, selectedComponents)
    }

    private fun getSelectedPrice(
        spinner: Spinner,
        components: Array<Component>,
        componentType: String,
        selectedComponents: MutableList<String>
    ): Int {
        val selectedPosition = spinner.selectedItemPosition
        if (selectedPosition > 0) {
            val component = components[selectedPosition]
            selectedComponents.add("$componentType: ${component.name} - ${formatPrice(component.price)}")
            return component.price
        }
        return 0
    }

    private fun showResult(totalPrice: Int, components: List<String>) {
        tvTotalPrice.text = formatPrice(totalPrice)
        tvComponents.text = components.joinToString("\n")
        resultLayout.visibility = View.VISIBLE
        resultLayout.post {
            resultLayout.requestFocus()
        }
    }

    private fun formatPrice(price: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("ru", "RU"))
        return "${formatter.format(price)} руб"
    }

    data class Component(val name: String, val price: Int) {
        override fun toString(): String {
            return "$name - ${formatPrice(price)}"
        }
        private fun formatPrice(price: Int): String {
            val formatter = NumberFormat.getNumberInstance(Locale("ru", "RU"))
            return "${formatter.format(price)} руб"
        }
    }
}