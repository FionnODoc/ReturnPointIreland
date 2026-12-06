package org.setu.returnpoint

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReturnPointAdapter(
    private var points: List<ReturnPoint>,
    private val onEdit: (ReturnPoint) -> Unit,
    private val onDelete: (ReturnPoint) -> Unit,
    private val onMap: (ReturnPoint) -> Unit
) : RecyclerView.Adapter<ReturnPointAdapter.PointViewHolder>() {

    class PointViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val pointImage: ImageView =
            itemView.findViewById(R.id.pointImage)

        val nameText: TextView =
            itemView.findViewById(R.id.nameText)

        val locationText: TextView =
            itemView.findViewById(R.id.locationText)

        val methodText: TextView =
            itemView.findViewById(R.id.methodText)

        val lastVisitedText: TextView =
            itemView.findViewById(R.id.lastVisitedText)

        val demoText: TextView =
            itemView.findViewById(R.id.demoText)

        val editButton: Button =
            itemView.findViewById(R.id.editButton)

        val deleteButton: Button =
            itemView.findViewById(R.id.deleteButton)

        val mapButton: Button =
            itemView.findViewById(R.id.mapButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PointViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_return_point,
                parent,
                false
            )

        return PointViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PointViewHolder,
        position: Int
    ) {

        val point = points[position]

        val imageUri = point.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.pointImage.setImageURI(imageUri)
        } else {
            holder.pointImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        holder.nameText.text = point.name

        holder.locationText.text = holder.itemView.context.getString(
            R.string.location_format,
            point.town,
            point.county
        )

        holder.methodText.text = point.returnMethod.label

        val lastVisited = point.lastVisited

        if (lastVisited != null) {
            holder.lastVisitedText.text = holder.itemView.context.getString(
                R.string.last_visited,
                formatDate(lastVisited)
            )
            holder.lastVisitedText.visibility = View.VISIBLE
        } else {
            holder.lastVisitedText.visibility = View.GONE
        }

        holder.demoText.visibility =
            if (point.isDemo) View.VISIBLE else View.GONE

        holder.editButton.setOnClickListener {
            onEdit(point)
        }

        holder.deleteButton.setOnClickListener {
            onDelete(point)
        }

        holder.mapButton.setOnClickListener {
            onMap(point)
        }
    }

    override fun getItemCount(): Int {
        return points.size
    }

    fun updatePoints(newPoints: List<ReturnPoint>) {
        points = newPoints
        notifyDataSetChanged()
    }
}
