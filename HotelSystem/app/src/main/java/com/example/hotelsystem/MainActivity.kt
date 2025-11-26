package com.example.hotelsystem

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

data class Booking(
    val id: Int,
    val guestName: String,
    val roomNumber: String,
    val arrivalDate: Date,
    val departureDate: Date,
    var active: Boolean = true
)

class MainActivity : AppCompatActivity() {

    private val bookings = mutableListOf<Booking>()
    private lateinit var adapter: BookingAdapter
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        bookings.addAll(
            listOf(
                Booking(1, "Jan Kowalski", "101", sdf.parse("2025-11-25")!!, sdf.parse("2025-11-28")!!),
                Booking(2, "Anna Nowak", "102", sdf.parse("2025-11-26")!!, sdf.parse("2025-11-30")!!),
                Booking(3, "Marek Wiśniewski", "103", sdf.parse("2025-11-27")!!, sdf.parse("2025-12-01")!!)
            )
        )

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewBookings)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookings)
        recyclerView.adapter = adapter

        val editSearchName = findViewById<EditText>(R.id.editSearchName)
        val editSearchRoom = findViewById<EditText>(R.id.editSearchRoom)

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterBookings(editSearchName.text.toString(), editSearchRoom.text.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        editSearchName.addTextChangedListener(watcher)
        editSearchRoom.addTextChangedListener(watcher)
    }

    private fun filterBookings(nameFilter: String, roomFilter: String) {
        val filtered = bookings.filter {
            it.active &&
            it.guestName.contains(nameFilter, ignoreCase = true) &&
            it.roomNumber.contains(roomFilter, ignoreCase = true)
        }
        adapter.updateList(filtered)
    }

    inner class BookingAdapter(private var bookingList: List<Booking>) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

        inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val textGuestName: TextView = itemView.findViewById(R.id.textGuestName)
            val textRoomNumber: TextView = itemView.findViewById(R.id.textRoomNumber)
            val textArrival: TextView = itemView.findViewById(R.id.textArrival)
            val textDeparture: TextView = itemView.findViewById(R.id.textDeparture)
            val btnCancel: Button = itemView.findViewById(R.id.btnCancel)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
            return BookingViewHolder(view)
        }

        override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
            val booking = bookingList[position]
            holder.textGuestName.text = booking.guestName
            holder.textRoomNumber.text = booking.roomNumber
            holder.textArrival.text = "Arrival: ${sdf.format(booking.arrivalDate)}"
            holder.textDeparture.text = "Departure: ${sdf.format(booking.departureDate)}"
            holder.btnCancel.setOnClickListener {
                booking.active = false
                filterBookings("", "")
                Toast.makeText(this@MainActivity, "Booking cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        override fun getItemCount(): Int = bookingList.size

        fun updateList(newList: List<Booking>) {
            bookingList = newList
            notifyDataSetChanged()
        }
    }
}