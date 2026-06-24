package com.example.e_commerceshoppingapp.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.model.Order

class OrderAdapter(
    private val context: Context,
    private var orderList: List<Order>
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId) // Match IDs inside item_order.xml
        val tvOrderDate: TextView = view.findViewById(R.id.tvOrderDate)
        val tvOrderItems: TextView = view.findViewById(R.id.tvOrderItemsSummary)
        val tvOrderTotal: TextView = view.findViewById(R.id.tvOrderTotalCost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orderList[position]
        holder.tvOrderId.text = "Order ID: #${order.orderId}"
        holder.tvOrderDate.text = "Date: ${order.orderDate}"
        holder.tvOrderItems.text = order.itemsSummary
        holder.tvOrderTotal.text = "Total Paid: $${String.format("%.2f", order.totalPrice)}"
    }

    override fun getItemCount(): Int = orderList.size

    fun updateData(newOrders: List<Order>) {
        orderList = newOrders
        notifyDataSetChanged()
    }
}