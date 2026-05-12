package com.nammaraste.health.ui.report

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nammaraste.health.data.local.entity.DamageReport
import com.nammaraste.health.databinding.ItemReportCardBinding
import java.text.SimpleDateFormat
import java.util.*

class ReportsAdapter(private var reports: List<DamageReport>) : RecyclerView.Adapter<ReportsAdapter.ReportViewHolder>() {

    class ReportViewHolder(val binding: ItemReportCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        holder.binding.textReportDescription.text = report.description
        
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        holder.binding.textReportDate.text = sdf.format(Date(report.timestamp))
    }

    override fun getItemCount(): Int = reports.size

    fun updateData(newReports: List<DamageReport>) {
        this.reports = newReports
        notifyDataSetChanged()
    }
}
