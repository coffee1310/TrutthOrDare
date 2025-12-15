package com.example.truthordare.ui.truth_or_dare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R

class TruthOrDareFragment : Fragment() {

    private var playerIndex: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_truth_or_dare, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val playerNameTextView = view.findViewById<TextView>(R.id.playerNameTextView)
        val truthButton = view.findViewById<Button>(R.id.truthButton)
        val dareButton = view.findViewById<Button>(R.id.dareButton)

        arguments?.let {
            playerIndex = it.getInt("playerIndex", -1)
        }

        if (playerIndex == -1 || playerIndex >= MainActivity.players.size) {
            playerNameTextView.text = "Ошибка: игрок не найден"
            truthButton.isEnabled = false
            dareButton.isEnabled = false
            return
        }

        val player = MainActivity.players[playerIndex]
        playerNameTextView.text = "${player.name}, выбирай:"

        truthButton.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("playerIndex", playerIndex)
                putString("choice", "truth")
            }
            findNavController().navigate(R.id.action_truthOrDare_to_question, bundle)
        }

        dareButton.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("playerIndex", playerIndex)
                putString("choice", "dare")
            }
            findNavController().navigate(R.id.action_truthOrDare_to_question, bundle)
        }
    }
}