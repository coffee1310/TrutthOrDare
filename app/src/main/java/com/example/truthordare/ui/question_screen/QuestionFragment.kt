package com.example.truthordare.ui.question_screen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R
import kotlinx.coroutines.launch

class QuestionFragment : Fragment() {

    private var playerIndex: Int = -1
    private var choice: String = "truth"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_question, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val questionTextView = view.findViewById<TextView>(R.id.questionTextView)
        val doneButton = view.findViewById<Button>(R.id.doneButton)
        val typeTextView = view.findViewById<TextView>(R.id.typeTextView)

        arguments?.let {
            playerIndex = it.getInt("playerIndex", -1)
            choice = it.getString("choice", "truth") ?: "truth"
        }

        val typeText = if (choice == "truth") "ПРАВДА" else "ДЕЙСТВИЕ"
        typeTextView.text = typeText

        if (playerIndex == -1 || playerIndex >= MainActivity.players.size) {
            questionTextView.text = "Ошибка: игрок не найден"
            doneButton.setOnClickListener {
                findNavController().navigate(R.id.action_question_to_wheel)
            }
            return
        }

        val player = MainActivity.players[playerIndex]

        lifecycleScope.launch {
            try {
                val questionText = if (choice == "truth") {
                    MainActivity.questionRepository.getRandomTruth(player, MainActivity.gameMode)
                } else {
                    MainActivity.questionRepository.getRandomDare(player, MainActivity.gameMode)
                }

                questionTextView.text = questionText
            } catch (e: Exception) {
                questionTextView.text = "Ошибка загрузки вопроса"
            }
        }

        doneButton.setOnClickListener {
            findNavController().navigate(R.id.action_question_to_wheel)
        }
    }
}