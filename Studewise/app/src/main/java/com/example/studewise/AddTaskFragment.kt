package com.example.studewise


import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.studewise.databinding.FragmentAddTaskBinding
import java.util.*

class AddTaskFragment : Fragment() {

    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var prefsManager: PrefsManager
    private var dueDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())
        prefsManager = PrefsManager(requireContext())

        setupPrioritySpinner()
        setupClickListeners()
    }

    private fun setupPrioritySpinner() {
        val priorities = arrayOf("Low", "Medium", "High")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnSelectDueDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSaveTask.setOnClickListener {
            saveTask()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = Calendar.getInstance().apply {
                set(selectedYear, selectedMonth, selectedDay)
            }
            dueDate = selectedDate.time
            binding.btnSelectDueDate.text = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
        }, year, month, day)

        datePicker.show()
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text.toString().trim()
        val description = binding.etTaskDescription.text.toString().trim()
        val priority = binding.spinnerPriority.selectedItem.toString()

        if (title.isEmpty()) {
            binding.etTaskTitle.error = "Please enter a title"
            return
        }

        val user = prefsManager.getCurrentUser()
        user?.let {
            val task = Task(
                userId = it.id,
                title = title,
                description = description,
                dueDate = dueDate,
                priority = priority,
                isComplete = false
            )

            val result = databaseHelper.addTask(task)
            if (result != -1L) {
                // Add points for completing a task
                databaseHelper.addPoints(it.id, 10)
                prefsManager.updatePoints(it.points + 10)

                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}