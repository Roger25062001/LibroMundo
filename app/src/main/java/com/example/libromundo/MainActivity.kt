package com.example.libromundo

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private val libros = mutableListOf<Libro>()
    private lateinit var adapter: LibroAdapter

    private lateinit var etTitulo: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etCantidad: EditText
    private lateinit var spinnerCategoria: Spinner
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvSubtotal: TextView
    private lateinit var tvDescuento: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvBadge: TextView
    private lateinit var btnResumen: Button
    private lateinit var btnAgregar: Button
    private lateinit var btnLimpiar: Button
    private lateinit var btnCalcular: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTitulo = findViewById(R.id.etTitulo)
        etPrecio = findViewById(R.id.etPrecio)
        etCantidad = findViewById(R.id.etCantidad)
        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        recyclerView = findViewById(R.id.recyclerView)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvDescuento = findViewById(R.id.tvDescuento)
        tvTotal = findViewById(R.id.tvTotal)
        tvBadge = findViewById(R.id.tvBadge)
        btnResumen = findViewById(R.id.btnResumen)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        btnCalcular = findViewById(R.id.btnCalcular)


        val categorias = arrayOf("Seleccione", "Ficción", "Historia", "Ciencia", "Infantil")
        spinnerCategoria.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, categorias)

        adapter = LibroAdapter(libros) { libro ->
            AlertDialog.Builder(this)
                .setTitle("Eliminar libro")
                .setMessage("¿Eliminar '${libro.titulo}' del carrito?")
                .setPositiveButton("Sí") { _, _ ->
                    libros.remove(libro)
                    adapter.notifyDataSetChanged()
                    calcularTotal()
                    Snackbar.make(recyclerView, "Libro eliminado del carrito",
                        Snackbar.LENGTH_LONG).setBackgroundTint(0xFFFFA000.toInt()).show()
                }
                .setNegativeButton("No", null)
                .show()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnAgregar.setOnClickListener {
            val titulo = etTitulo.text.toString()
            val precio = etPrecio.text.toString().toDoubleOrNull() ?: -1.0
            val cantidad = etCantidad.text.toString().toIntOrNull() ?: -1
            val categoria = spinnerCategoria.selectedItem.toString()


            if (titulo.isBlank()) {
                AlertDialog.Builder(this).setTitle("Error").setMessage("Ingresa el título").setPositiveButton(
                    "OK", null).show()
                return@setOnClickListener
            }
            if (precio <= 0 || cantidad <= 0) {
                AlertDialog.Builder(this).setTitle("Error").setMessage("Precio y cantidad deben ser mayores a 0").setPositiveButton(
                    "OK", null).show()
                return@setOnClickListener
            }
            if (categoria == "Seleccione") {
                AlertDialog.Builder(this).setTitle("Error").setMessage("Seleccione una categoría").setPositiveButton(
                    "OK", null).show()
                return@setOnClickListener
            }

            val libro = Libro(titulo, precio, cantidad, categoria)
            libros.add(libro)
            adapter.notifyDataSetChanged()
            Snackbar.make(recyclerView, "Libro agregado", Snackbar.LENGTH_LONG).setBackgroundTint(0xFF4CAF50.toInt()).show()

            etTitulo.text.clear()
            etPrecio.text.clear()
            etCantidad.text.clear()
        }

        btnCalcular.setOnClickListener {
            if (libros.isEmpty()) {
                AlertDialog.Builder(this).setTitle("Error").setMessage("No hay libros").setPositiveButton(
                    "OK", null).show()
                return@setOnClickListener
            }
            calcularTotal()
        }

        btnLimpiar.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Confirmación")
                .setMessage("¿Está seguro de limpiar el carrito?")
                .setPositiveButton("Sí") { _, _ ->
                    libros.clear()
                    adapter.notifyDataSetChanged()
                    etTitulo.text.clear()
                    etPrecio.text.clear()
                    etCantidad.text.clear()
                    tvSubtotal.text = "Subtotal: S/. 0.00"
                    tvDescuento.text = "Descuento: S/. 0.00"
                    tvTotal.text = "Total: S/. 0.00"
                    tvBadge.text = ""
                    btnResumen.isEnabled = false
                    Snackbar.make(recyclerView, "limpiado",
                        Snackbar.LENGTH_LONG).setBackgroundTint(0xFF2196F3.toInt()).show()
                }
                .setNegativeButton("No", null)
                .show()
        }


        btnResumen.isEnabled = false
    }

    private fun calcularTotal() {
        val totalLibros = libros.sumOf { it.cantidad }
        val subtotal = libros.sumOf { it.precio * it.cantidad }

        val (descuento, porcentaje, color, mensaje) = when {
            totalLibros in 1..2 -> Quadruple(0.0, "0%", 0xFF9E9E9E.toInt(), "No hay descuento aplicado")
            totalLibros in 3..5 -> Quadruple(subtotal * 0.10, "10%", 0xFF4CAF50.toInt(), "¡Genial! Ahorraste S/. %.2f")
            totalLibros in 6..10 -> Quadruple(subtotal * 0.15, "15%", 0xFF2196F3.toInt(), "¡Excelente! Ahorraste S/. %.2f")
            totalLibros >= 11 -> Quadruple(subtotal * 0.20, "20%", 0xFFFFD700.toInt(), "¡Increíble! Ahorraste S/. %.2f")
            else -> Quadruple(0.0, "0%", 0xFF9E9E9E.toInt(), "No hay descuento aplicado")
        }

        val total = subtotal - descuento
        tvSubtotal.text = "Subtotal: S/. %.2f".format(subtotal)
        tvDescuento.text = "Descuento: S/. %.2f (%s)".format(descuento, porcentaje)
        tvTotal.text = "Total: S/. %.2f".format(total)
        tvBadge.text = porcentaje
        tvBadge.setBackgroundColor(color)
        Snackbar.make(recyclerView, mensaje.format(descuento), Snackbar.LENGTH_LONG).setBackgroundTint(color).show()
        btnResumen.isEnabled = true
    }

    data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
