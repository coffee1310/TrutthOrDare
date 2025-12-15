package com.example.truthordare.ui.player_confirm


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R
import com.example.truthordare.domain.model.Player

class PlayerConfirmFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_player_confirm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val playersContainer = view.findViewById<LinearLayout>(R.id.playersContainer)
        val startButton = view.findViewById<Button>(R.id.startButton)
        val modeInfoText = view.findViewById<TextView>(R.id.modeInfoText)

        updateModeInfo(modeInfoText)

        updatePlayersList(playersContainer)

        updateStartButton(startButton)
        startButton.setOnClickListener {
            if (MainActivity.players.size >= 2) {
                if (MainActivity.gameMode == "pair" && MainActivity.players.size != 2) {
                    Toast.makeText(
                        requireContext(),
                        "В режиме пары должно быть ровно 2 игрока",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                findNavController().navigate(R.id.action_playerConfirm_to_wheel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.let {
            val playersContainer = it.findViewById<LinearLayout>(R.id.playersContainer)
            val modeInfoText = it.findViewById<TextView>(R.id.modeInfoText)
            val startButton = it.findViewById<Button>(R.id.startButton)

            updatePlayersList(playersContainer)
            updateModeInfo(modeInfoText)
            updateStartButton(startButton)
        }
    }

    private fun updateModeInfo(textView: TextView) {
        val modeText = if (MainActivity.gameMode == "pair") {
            "Режим: ПАРА (2 игрока)"
        } else {
            "Режим: ГРУППА (${MainActivity.players.size} игроков)"
        }
        textView.text = modeText
    }

    private fun updatePlayersList(container: LinearLayout) {
        container.removeAllViews()

        MainActivity.players.forEachIndexed { index, player ->
            val playerView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_player, container, false)

            val nameTextView = playerView.findViewById<TextView>(R.id.playerNameTextView)
            val genderTextView = playerView.findViewById<TextView>(R.id.playerGenderTextView)
            val prefsTextView = playerView.findViewById<TextView>(R.id.playerPrefsTextView)

            nameTextView.text = player.name
            genderTextView.text = when (player.gender) {
                Player.Gender.MALE -> "Мужской"
                Player.Gender.FEMALE -> "Женский"
            }

            val prefs = player.preferences.joinToString(", ") {
                when (it) {
                    Player.Gender.MALE -> "Мужчины"
                    Player.Gender.FEMALE -> "Женщины"
                }
            }
            prefsTextView.text = "Предпочтения: $prefs"

            container.addView(playerView)
        }
    }

    private fun updateStartButton(button: Button) {
        val isEnabled = when {
            MainActivity.gameMode == "pair" -> MainActivity.players.size == 2
            MainActivity.gameMode == "group" -> MainActivity.players.size >= 2
            else -> false
        }
        button.isEnabled = isEnabled

        if (!isEnabled) {
            if (MainActivity.gameMode == "pair" && MainActivity.players.size != 2) {
                button.text = "Нужно ровно 2 игрока"
            } else if (MainActivity.gameMode == "group" && MainActivity.players.size < 2) {
                button.text = "Нужно минимум 2 игрока"
            }
        } else {
            button.text = "Начать игру"
        }
    }
}