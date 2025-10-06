package com.example.libromundo
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class LibroAdapter(
    private val libros: List<Libro>,
    private val onDeleteClick: (Libro) -> Unit
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_libro, parent, false)
        return LibroViewHolder(view)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = libros[position]
        holder.tvTitulo.text = libro.titulo
        holder.tvDetalle.text = "S/. %.2f x %d (%s) = S/. %.2f".format(libro.precio, libro.cantidad, libro.categoria, libro.precio * libro.cantidad)
        holder.btnEliminar.setOnClickListener { onDeleteClick(libro) }
    }

    override fun getItemCount(): Int = libros.size

    class LibroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTitulo)
        val tvDetalle: TextView = itemView.findViewById(R.id.tvDetalle)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
    }
}
