package com.adiyaksaaufa_2430511081.tpqsantri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.model.Santri

// Adapter untuk menampilkan daftar santri pada RecyclerView
class SantriAdapter(
    private var listSantri: MutableList<Santri>,
    private val kelasMap: Map<Int, String>,
    private val listener: OnSantriActionListener
) : RecyclerView.Adapter<SantriAdapter.SantriViewHolder>() {

    // Listener untuk klik item (lihat detail), tombol edit, dan tombol hapus
    interface OnSantriActionListener {
        fun onClickSantri(santri: Santri)
        fun onEditSantri(santri: Santri)
        fun onHapusSantri(santri: Santri)
    }

    class SantriViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvItemNama)
        val tvKelas: TextView = itemView.findViewById(R.id.tvItemKelas)
        val tvWali: TextView = itemView.findViewById(R.id.tvItemWali)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditSantri)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusSantri)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SantriViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_santri, parent, false)
        return SantriViewHolder(view)
    }

    override fun onBindViewHolder(holder: SantriViewHolder, position: Int) {
        val santri = listSantri[position]
        holder.tvNama.text = santri.nama
        holder.tvKelas.text = "Kelas: " + (kelasMap[santri.kelasId] ?: "-")
        holder.tvWali.text = "Wali: " + santri.wali

        holder.btnEdit.setOnClickListener {
            listener.onEditSantri(santri)
        }
        holder.btnHapus.setOnClickListener {
            listener.onHapusSantri(santri)
        }
        holder.itemView.setOnClickListener {
            listener.onClickSantri(santri)
        }
    }

    override fun getItemCount(): Int {
        return listSantri.size
    }

    // Dipanggil setelah data difilter/dicari atau setelah tambah/edit/hapus
    fun updateData(newList: MutableList<Santri>) {
        listSantri = newList
        notifyDataSetChanged()
    }
}
