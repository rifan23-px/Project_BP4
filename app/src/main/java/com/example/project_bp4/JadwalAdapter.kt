package com.example.project_bp4

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class JadwalAdapter(
    private var listJadwal: List<Jadwal>,
    private val onEditClick: (Jadwal) -> Unit
) : RecyclerView.Adapter<JadwalAdapter.JadwalViewHolder>() {

    inner class JadwalViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaOlahraga: TextView = view.findViewById(R.id.tvNamaOlahraga)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
        val btnEdit: ImageView = view.findViewById(R.id.btnEditJadwal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JadwalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_item_jadwal, parent, false)
        return JadwalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JadwalViewHolder, position: Int) {
        val jadwal = listJadwal[position]
        holder.tvNamaOlahraga.text = jadwal.namaOlahraga
        holder.tvTanggal.text = jadwal.tanggal
        holder.tvWaktu.text = holder.itemView.context.getString(R.string.jadwal_pukul, jadwal.waktu)

        holder.btnEdit.setOnClickListener {
            onEditClick(jadwal)
        }
    }

    override fun getItemCount(): Int = listJadwal.size

    fun updateData(newList: List<Jadwal>) {
        listJadwal = newList
        notifyDataSetChanged()
    }
}

