package com.example.courseregistration

import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var courseSpinner: Spinner
    private lateinit var studentIdInput: EditText
    private lateinit var registerBtn: Button
    private lateinit var prefs: SharedPreferences //lateinit means "I will initialize this later before using it"


    private val courses = arrayOf(
        "Select Course",
        "Business Intelligence & Analytics",
        "Embedded Systems and Mobile Programming",
        "ICT Project Management",
        "Compiler Construction",
        "Network Programming",
        "Computer Network Security"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        courseSpinner = findViewById(R.id.courseSpinner)
        studentIdInput = findViewById(R.id.studentIDInput)
        registerBtn = findViewById(R.id.registerBtn)

        prefs = getSharedPreferences("courseApp", MODE_PRIVATE)

        setupSpinner()
        loadSavedData()

        registerBtn.setOnClickListener{
            handleRegistration()
        }
    }

    private fun setupSpinner() {
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            courses
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view as TextView
                textView.setTextColor(resources.getColor(android.R.color.black))
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val textView = view as TextView
                textView.setTextColor(resources.getColor(android.R.color.white))
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        courseSpinner.adapter = adapter
    }

    private fun handleRegistration()
    {
        val studentId = studentIdInput.text.toString().trim()
        val selectedCourse = courseSpinner.selectedItem.toString()

        if (selectedCourse == "Select Course") {
            Toast.makeText(this, "Please select a course", Toast.LENGTH_SHORT).show()
            return
        }

        if(studentId.isEmpty()){
            studentIdInput.error = "Student ID Required"
            studentIdInput.requestFocus()
            return
        }

        if(studentId.length <5 )
        {
            studentIdInput.error = "Invalid Student ID"
            return
        }

        val editor = prefs.edit()
        editor.putString("lastStudentId", studentId)
        editor.putString("lastCourse", selectedCourse)
        editor.apply()

        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, ConfirmationActivity::class.java)
        intent.putExtra("studentId", studentId)
        intent.putExtra("course", selectedCourse)
        startActivity(intent)
    }

    private fun loadSavedData()
    {
        val lastId = prefs.getString("lastStudentId", "")
        val lastCourse = prefs.getString("lastCourse", "")

        studentIdInput.setText(lastId)

        if(!lastCourse.isNullOrEmpty())
        {
            val index = courses.indexOf(lastCourse)
            if (index >= 0) courseSpinner.setSelection(index)
        }

    }
}