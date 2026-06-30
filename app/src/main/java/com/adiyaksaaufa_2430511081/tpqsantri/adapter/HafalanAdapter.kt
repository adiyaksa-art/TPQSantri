package com.adiyaksaaufa_2430511081.tpqsantri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.model.Hafalan

// Adapter untuk menampilkan daftar hafalan pada RecyclerView
class HafalanAdapter(
    private var listHafalan: MutableList<Hafalan>,
    private val listener: OnHafalanActionListener
) : RecyclerView.Adapter<HafalanAdapter.HafalanViewHolder>() {

    interface OnHafalanActionListener {
        fun onEditHafalan(hafalan: Hafalan)
        fun onHapusHafalan(hafalan: Hafalan)
    }

    class HafalanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSurah: TextView = itemView.findViewById(R.id.tvItemSurah)
        val tvAyat: TextView = itemView.findViewById(R.id.tvItemAyat)
        val tvNilaiTgl: TextView = itemView.findViewById(R.id.tvItemNilaiTgl)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditHafalan)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusHafalan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HafalanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hafalan, parent, false)
        return HafalanViewHolder(view)
    }

    override fun onBindViewHolder(holder: HafalanViewHolder, position: Int) {
        val hafalan = listHafalan[position]
        holder.tvSurah.text = hafalan.surah
        holder.tvAyat.text = "Ayat: ${hafalan.ayatDari} - ${hafalan.ayatKe}"
        holder.tvNilaiTgl.text = "Nilai: ${hafalan.nilai}  |  Tanggal: ${hafalan.tgl}"

        holder.btnEdit.setOnClickListener { listener.onEditHafalan(hafalan) }
        holder.btnHapus.setOnClickListener { listener.onHapusHafalan(hafalan) }
    }

    override fun getItemCount(): Int = listHafalan.size

    fun updateData(newList: MutableList<Hafalan>) {
        listHafalan = newList
        notifyDataSetChanged()
    }
}
