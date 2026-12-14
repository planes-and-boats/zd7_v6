package com.example.college.ui.auth

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R

data class Role(val nameResId: Int, val iconRes: Int)

class RoleAdapter(private val roles: List<Role>) : RecyclerView.Adapter<RoleAdapter.RoleViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoleViewHolder {
        return RoleViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_role_card, parent, false))
    }
    override fun onBindViewHolder(holder: RoleViewHolder, position: Int) {
        val role = roles[position]
        holder.tvName.text = holder.itemView.context.getString(role.nameResId)
        holder.ivIcon.setImageResource(role.iconRes)
    }
    override fun getItemCount(): Int = roles.size
    class RoleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvRoleName)
        val ivIcon: ImageView = itemView.findViewById(R.id.ivRoleIcon)
    }
}