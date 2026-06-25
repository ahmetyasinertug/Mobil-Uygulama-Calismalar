package com.example.ders_recycle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(private val userList: List<User>) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewIsim: TextView = itemView.findViewById(R.id.textViewIsim)
        val textViewSoyisim: TextView = itemView.findViewById(R.id.textViewSoyisim)
        val textViewEmail: TextView = itemView.findViewById(R.id.textViewEmail)
        val textViewTelefon: TextView = itemView.findViewById(R.id.textViewTelefon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_liste_satiri, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]
        holder.textViewIsim.text = "İsim: ${user.isim}"
        holder.textViewSoyisim.text = "Soyisim: ${user.soyisim}"
        holder.textViewEmail.text = "Email: ${user.email}"
        holder.textViewTelefon.text = "Telefon: ${user.telefon}"
    }

    override fun getItemCount(): Int = userList.size
}
