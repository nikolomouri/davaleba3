package com.example.davaleba3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.davaleba3.data.DataModel
import com.example.davaleba3.databinding.ItemNoteBinding

class RecyclerViewAdapter(private val onDeleteClick: (DataModel) -> Unit) : ListAdapter<DataModel, RecyclerViewAdapter.MyViewHolder>(DiffUtilsCallback()) {
    inner class MyViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView){
        val binding = ItemNoteBinding.bind(itemView)
        fun bind(item : DataModel) = with(binding) {
            noteTitle.text = item.title
            val contentPreview = if (item.content.length > 100) {
                "${item.content.substring(0, 100)}..."
            } else {
                item.content
            }
            noteContent.text = contentPreview
            noteTags.text = if (item.tags.isNotEmpty()) {
                item.tags.joinToString(", ")
            } else {
                "No tags"
            }
            deleteButton.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }
    class DiffUtilsCallback : DiffUtil.ItemCallback<DataModel>(){
        override fun areItemsTheSame(oldItem: DataModel, newItem: DataModel): Boolean {
            return oldItem == newItem
        }
        override fun areContentsTheSame(oldItem: DataModel, newItem:DataModel): Boolean {
            return oldItem == newItem
        }
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note,parent,false)
        return MyViewHolder(view)
    }
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}