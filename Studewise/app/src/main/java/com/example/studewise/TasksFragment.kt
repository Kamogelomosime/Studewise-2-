package com.example.studewise

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studewise.databinding.FragmentTasksBinding

class TasksFragment : Fragment() {
    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var prefsManager: PrefsManager
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())
        prefsManager = PrefsManager(requireContext())

        setupRecyclerView()
        setupClickListeners()
        loadTasks()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(emptyList()) { task ->
            // Toggle task completion
            val newCompletionState = !task.isComplete
            databaseHelper.updateTaskCompletion(task.id, newCompletionState)

            val user = prefsManager.getCurrentUser()
            if (newCompletionState) {
                // Add points when task is completed
                user?.let {
                    databaseHelper.addPoints(it.id, 20)
                    prefsManager.updatePoints(it.points + 20)
                }
            }

            loadTasks() // Refresh the list
        }

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddTask.setOnClickListener {
            findNavController().navigate(R.id.action_tasksFragment_to_addTaskFragment)
        }

        // Filter buttons
        binding.btnAllTasks.setOnClickListener { loadTasks() }
        binding.btnPendingTasks.setOnClickListener { loadTasks(filterCompleted = false) }
        binding.btnCompletedTasks.setOnClickListener { loadTasks(filterCompleted = true) }
    }

    private fun loadTasks(filterCompleted: Boolean? = null) {
        val user = prefsManager.getCurrentUser()
        user?.let {
            var tasks = databaseHelper.getTasksByUser(it.id)

            filterCompleted?.let { completed ->
                tasks = tasks.filter { task -> task.isComplete == completed }
            }

            taskAdapter.updateTasks(tasks)

            // Show empty state
            if (tasks.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvTasks.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvTasks.visibility = View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}