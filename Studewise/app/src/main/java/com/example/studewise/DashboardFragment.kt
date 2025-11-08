package com.example.studewise

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studewise.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var prefsManager: PrefsManager
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var flashcardAdapter: FlashcardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())
        prefsManager = PrefsManager(requireContext())

        setupRecyclerViews()
        loadUserData()
        setupClickListeners()
    }

    private fun setupRecyclerViews() {
        taskAdapter = TaskAdapter(emptyList()) { task ->
            // Handle task click
            Toast.makeText(requireContext(), "Clicked: ${task.title}", Toast.LENGTH_SHORT).show()
        }

        flashcardAdapter = FlashcardAdapter(emptyList()) { flashcard ->
            // Handle flashcard click
            Toast.makeText(requireContext(), "Clicked: ${flashcard.title}", Toast.LENGTH_SHORT).show()
        }

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }

        binding.rvFlashcards.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = flashcardAdapter
        }
    }

    private fun loadUserData() {
        val user = prefsManager.getCurrentUser()
        user?.let {
            binding.tvWelcome.text = "Welcome, ${it.displayName}!"
            binding.tvPoints.text = "Points: ${it.points}"

            val tasks = databaseHelper.getTasksByUser(it.id).take(3)
            val flashcards = databaseHelper.getFlashcardsByUser(it.id).take(3)

            taskAdapter.updateTasks(tasks)
            flashcardAdapter.updateFlashcards(flashcards)
        }
    }

    private fun setupClickListeners() {
        // Use direct ID references instead of finding by position
        binding.cardFlashcards.setOnClickListener {
            // Navigate to flashcards fragment
            findNavController().navigate(R.id.flashcardsFragment)
        }

        binding.cardCamera.setOnClickListener {
            // Navigate to camera fragment or show message
            Toast.makeText(requireContext(), "Camera feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}