package com.adiyaksaaufa_2430511081.tpqsantri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas

// Adapter untuk menampilkan daftar kelas pada RecyclerView
class KelasAdapter(
    private var listKelas: MutableList<Kelas>,
    private val pengajarMap: Map<Int, String>,
    private val listener: OnKelasActionListener
) : RecyclerView.Adapter<KelasAdapter.KelasViewHolder>() {

    interface OnKelasActionListener {
        fun onEditKelas(kelas: Kelas)
        fun onHapusKelas(kelas: Kelas)
    }

    class KelasViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaKelas: TextView = itemView.findViewById(R.id.tvItemNamaKelas)
        val tvPengajar: TextView = itemView.findViewById(R.id.tvItemPengajarKelas)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditKelas)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusKelas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KelasViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kelas, parent, false)
        return KelasViewHolder(view)
    }

    override fun onBindViewHolder(holder: KelasViewHolder, position: Int) {
        val kelas = listKelas[position]
        holder.tvNamaKelas.text = kelas.namaKelas
        holder.tvPengajar.text = "Pengajar: " + (pengajarMap[kelas.pengajarId] ?: "-")

        holder.btnEdit.setOnClickListener { listener.onEditKelas(kelas) }
        holder.btnHapus.setOnClickListener { listener.onHapusKelas(kelas) }
    }

    override fun getItemCount(): Int = listKelas.size

    fun updateData(newList: MutableList<Kelas>) {
        listKelas = newList
        notifyDataSetChanged()
    }
}
