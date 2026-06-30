package com.adiyaksaaufa_2430511081.tpqsantri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.model.Pengajar

// Adapter untuk menampilkan daftar pengajar pada RecyclerView
class PengajarAdapter(
    private var listPengajar: MutableList<Pengajar>,
    private val listener: OnPengajarActionListener
) : RecyclerView.Adapter<PengajarAdapter.PengajarViewHolder>() {

    interface OnPengajarActionListener {
        fun onEditPengajar(pengajar: Pengajar)
        fun onHapusPengajar(pengajar: Pengajar)
    }

    class PengajarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvItemNamaPengajar)
        val tvTelepon: TextView = itemView.findViewById(R.id.tvItemTeleponPengajar)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditPengajar)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusPengajar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PengajarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pengajar, parent, false)
        return PengajarViewHolder(view)
    }

    override fun onBindViewHolder(holder: PengajarViewHolder, position: Int) {
        val pengajar = listPengajar[position]
        holder.tvNama.text = pengajar.nama
        holder.tvTelepon.text = "Telepon: " + pengajar.telepon

        holder.btnEdit.setOnClickListener { listener.onEditPengajar(pengajar) }
        holder.btnHapus.setOnClickListener { listener.onHapusPengajar(pengajar) }
    }

    override fun getItemCount(): Int = listPengajar.size

    fun updateData(newList: MutableList<Pengajar>) {
        listPengajar = newList
        notifyDataSetChanged()
    }
}
