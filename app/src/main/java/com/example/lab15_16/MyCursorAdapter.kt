package com.example.lab15_16

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

class MyCursorAdapter(
    private val context: Context,
    private var records: List<String>,
    var isDarkTheme: Boolean = false,
    var isBigFont: Boolean = false
) : RecyclerView.Adapter<MyCursorAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int = records.size

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.text.text = records[position]

        // Применяем цвета и размер шрифта в зависимости от настроек
        if (isDarkTheme) {
            holder.text.setTextColor(Color.WHITE)
        } else {
            holder.text.setTextColor(Color.parseColor("#006064"))
        }

        if (isBigFont) {
            holder.text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
        } else {
            holder.text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
        }

        // Получаем id записи из БД по текущей позиции
        val db = context.openOrCreateDatabase("DBName", Context.MODE_PRIVATE, null)
        val cursor = db.rawQuery("SELECT * FROM MyTable5", null)
        cursor.moveToPosition(position)
        val id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"))
        cursor.close()
        db.close()

        // Удаление
        holder.butdel.setOnClickListener {
            val db2 = context.openOrCreateDatabase("DBName", Context.MODE_PRIVATE, null)
            db2.execSQL("DELETE FROM MyTable5 WHERE _id=$id")
            db2.close()
            Toast.makeText(context, "Строка удалена", Toast.LENGTH_SHORT).show()
            updateList()
        }

        // Редактирование
        holder.butedit.setOnClickListener {
            val dialog = AlertDialog.Builder(context)
            dialog.setMessage("Введите новое значение:")
            dialog.setTitle("Изменение записи")
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog, null)
            dialog.setView(dialogView)

            val edit2 = dialogView.findViewById<EditText>(R.id.editTextChangeDBRecord)
            edit2.setText(holder.text.text.toString())

            dialog.setNeutralButton("OK") { dialogInterface, _ ->
                val db2 = context.openOrCreateDatabase("DBName", Context.MODE_PRIVATE, null)
                db2.execSQL("UPDATE MyTable5 SET Name='${edit2.text}' WHERE _id=$id")
                db2.close()
                Toast.makeText(context, "Запись обновлена", Toast.LENGTH_SHORT).show()
                dialogInterface.dismiss()
                updateList()
            }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
    }

    fun updateList() {
        val db = context.openOrCreateDatabase("DBName", Context.MODE_PRIVATE, null)
        val cursor = db.rawQuery("SELECT * FROM MyTable5", null)
        val data = mutableListOf<String>()
        while (cursor.moveToNext()) {
            data.add(cursor.getString(cursor.getColumnIndexOrThrow("Name")))
        }
        cursor.close()
        db.close()
        records = data
        notifyDataSetChanged()
    }

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val text: TextView = itemView.findViewById(R.id.textViewListItem)
        val butdel: Button = itemView.findViewById(R.id.deleteButton)
        val butedit: Button = itemView.findViewById(R.id.editButton)
    }
}