package com.soma.cultagent.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.soma.cultagent.R
import com.soma.cultagent.config.BookingLogStore
import com.soma.cultagent.model.BookingLog
import com.soma.cultagent.model.BookingStatus
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingLogsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_logs)

        supportActionBar?.title = "Booking Logs"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recyclerView = findViewById<RecyclerView>(R.id.rvBookingLogs)
        recyclerView.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            BookingLogStore.getLogsFlow(this@BookingLogsActivity).collect { logs ->
                recyclerView.adapter = BookingLogAdapter(logs)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

// ----------------------------
// RecyclerView Adapter
// ----------------------------

class BookingLogAdapter(
    private val logs: List<BookingLog>
) : RecyclerView.Adapter<BookingLogAdapter.LogViewHolder>() {

    // Track which items are expanded
    private val expandedPositions = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(logs[position], position)
    }

    override fun getItemCount() = logs.size

    inner class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvDate: TextView = itemView.findViewById(R.id.tvLogDate)
        private val tvWorkoutSlot: TextView = itemView.findViewById(R.id.tvLogWorkoutSlot)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvLogStatus)
        private val tvChevron: TextView = itemView.findViewById(R.id.tvChevron)
        private val layoutExpanded: LinearLayout = itemView.findViewById(R.id.layoutExpanded)
        private val tvPlanSource: TextView = itemView.findViewById(R.id.tvLogPlanSource)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvLogTimestamp)
        private val layoutFailureReason: LinearLayout = itemView.findViewById(R.id.layoutFailureReason)
        private val tvFailureReason: TextView = itemView.findViewById(R.id.tvLogFailureReason)

        fun bind(log: BookingLog, position: Int) {

            tvDate.text = log.date
            tvWorkoutSlot.text = "${log.workoutType}  •  ${log.slotTime}"

            // Status badge
            when (log.status) {
                BookingStatus.SUCCESS -> {
                    tvStatus.text = "Success"
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_success)
                    tvStatus.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                }
                BookingStatus.WAITLISTED -> {
                    tvStatus.text = "Waitlisted"
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_waitlisted)
                    tvStatus.setTextColor(itemView.context.getColor(android.R.color.holo_orange_dark))
                }
                BookingStatus.FAILED -> {
                    tvStatus.text = "Failed"
                    tvStatus.setBackgroundResource(R.drawable.bg_badge_failed)
                    tvStatus.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                }
            }

            // Expanded detail
            val isExpanded = expandedPositions.contains(position)
            layoutExpanded.visibility = if (isExpanded) View.VISIBLE else View.GONE
            tvChevron.text = if (isExpanded) "∧" else "∨"

            // Timestamp formatted
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            tvTimestamp.text = sdf.format(Date(log.timestamp))

            // Plan source — not stored yet, placeholder
            tvPlanSource.text = "Weekly Schedule"

            // Failure reason — only show for FAILED
            if (log.status == BookingStatus.FAILED && !log.failureReason.isNullOrEmpty()) {
                layoutFailureReason.visibility = View.VISIBLE
                tvFailureReason.text = log.failureReason
            } else {
                layoutFailureReason.visibility = View.GONE
            }

            // Expand / collapse on tap
            itemView.setOnClickListener {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position)
                } else {
                    expandedPositions.add(position)
                }
                notifyItemChanged(position)
            }
        }
    }
}