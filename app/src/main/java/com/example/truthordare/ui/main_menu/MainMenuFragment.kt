package com.example.truthordare.ui.main_menu

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R

class MainMenuFragment : Fragment() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var configurePlayersButton: Button
    private lateinit var startButton: Button
    private lateinit var playersCountText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_main_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        radioGroup = view.findViewById(R.id.modeRadioGroup)
        configurePlayersButton = view.findViewById(R.id.configurePlayersButton)
        startButton = view.findViewById(R.id.startButton)
        playersCountText = view.findViewById(R.id.playersCountText)

        setupUI()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun setupUI() {
        if (MainActivity.gameMode == "pair") {
            radioGroup.check(R.id.pairModeRadio)
        } else {
            radioGroup.check(R.id.groupModeRadio)
        }

        updateUI()
    }

    private fun setupListeners() {
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.pairModeRadio -> {
                    switchToPairMode()
                }
                R.id.groupModeRadio -> {
                    switchToGroupMode()
                }
            }
            updateUI()
        }

        configurePlayersButton.setOnClickListener {
            navigateToConfigurePlayers()
        }

        startButton.setOnClickListener {
            if (canStartGame()) {
                navigateToPlayerConfirm()
            } else {
                showStartError()
            }
        }
    }

    private fun switchToPairMode() {
        MainActivity.gameMode = "pair"

        if (MainActivity.players.size > 2) {
            MainActivity.players.clear()
            showToast("Для режима пары нужно ровно 2 игрока. Настройте пару.")
        }
    }

    private fun switchToGroupMode() {
        MainActivity.gameMode = "group"
    }

    private fun navigateToConfigurePlayers() {
        Log.d("MainMenuFragment", "Переход к настройке игроков")
        Log.d("MainMenuFragment", "Режим: ${MainActivity.gameMode}")

        findNavController().navigate(R.id.action_mainMenu_to_addPlayer)
    }

    private fun navigateToPlayerConfirm() {
        findNavController().navigate(R.id.action_mainMenu_to_playerConfirm)
    }

    private fun canStartGame(): Boolean {
        return when (MainActivity.gameMode) {
            "pair" -> MainActivity.players.size == 2
            "group" -> MainActivity.players.size >= 2
            else -> false
        }
    }

    private fun showStartError() {
        val message = when {
            MainActivity.players.size < 2 -> "Недостаточно игроков. Нужно минимум 2."
            MainActivity.gameMode == "pair" && MainActivity.players.size != 2 ->
                "В режиме пары должно быть ровно 2 игрока"
            else -> "Невозможно начать игру"
        }
        showToast(message)
    }

    private fun updateUI() {
        updatePlayersCount()
        updateConfigurePlayersButton()
        updateStartButton()
    }

    private fun updatePlayersCount() {
        val count = MainActivity.players.size
        val modeText = if (MainActivity.gameMode == "pair") "ПАРА" else "ГРУППА"

        val statusText = when {
            MainActivity.gameMode == "pair" && count == 2 -> "✅ ГОТОВО (2 игрока)"
            MainActivity.gameMode == "pair" && count < 2 -> "⚠️ НУЖНО 2 ИГРОКА"
            MainActivity.gameMode == "pair" && count > 2 -> "❌ СЛИШКОМ МНОГО ДЛЯ ПАРЫ"
            MainActivity.gameMode == "group" && count >= 2 -> "✅ ГОТОВО ($count игроков)"
            MainActivity.gameMode == "group" && count < 2 -> "⚠️ НУЖНО МИНИМУМ 2 ИГРОКА"
            else -> "❓ НЕ НАСТРОЕНО"
        }

        val playerNames = if (MainActivity.players.isNotEmpty()) {
            if (MainActivity.gameMode == "pair" && count >= 2) {
                "\n🎮 ${MainActivity.players[0].name} и ${MainActivity.players[1].name}"
            } else if (MainActivity.gameMode == "group") {
                val names = MainActivity.players.take(3).joinToString(", ") { it.name }
                val moreText = if (count > 3) " + ещё ${count - 3}" else ""
                "\n👥 $names$moreText"
            } else {
                "\n⚙️ (Настройте игроков)"
            }
        } else {
            "\n⚙️ (Настройте игроков)"
        }

        playersCountText.text = "🎮 РЕЖИМ: $modeText\n$statusText$playerNames"
    }

    private fun updateConfigurePlayersButton() {
        configurePlayersButton.visibility = View.VISIBLE
        configurePlayersButton.alpha = 1f
        configurePlayersButton.isEnabled = true

        when (MainActivity.gameMode) {
            "pair" -> {
                when {
                    MainActivity.players.isEmpty() -> {
                        configurePlayersButton.text = "👫 СОЗДАТЬ ПАРУ"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_people, 0, 0, 0
                        )
                    }
                    MainActivity.players.size == 1 -> {
                        configurePlayersButton.text = "👫 ДОБАВИТЬ ВТОРОГО ИГРОКА"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_add, 0, 0, 0
                        )
                    }
                    MainActivity.players.size == 2 -> {
                        configurePlayersButton.text = "✏️ ИЗМЕНИТЬ ПАРУ"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_edit, 0, 0, 0
                        )
                    }
                    else -> {
                        configurePlayersButton.text = "⚙️ НАСТРОИТЬ ПАРУ"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_settings, 0, 0, 0
                        )
                    }
                }
            }
            "group" -> {
                when {
                    MainActivity.players.isEmpty() -> {
                        configurePlayersButton.text = "👥 ДОБАВИТЬ ИГРОКОВ"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_add, 0, 0, 0
                        )
                    }
                    MainActivity.players.size == 1 -> {
                        configurePlayersButton.text = "👥 ДОБАВИТЬ ВТОРОГО ИГРОКА"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_add, 0, 0, 0
                        )
                    }
                    MainActivity.canAddMorePlayers() -> {
                        configurePlayersButton.text = "➕ ДОБАВИТЬ ЕЩЁ ИГРОКА"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_add, 0, 0, 0
                        )
                    }
                    else -> {
                        configurePlayersButton.text = "👥 ИЗМЕНИТЬ ГРУППУ"
                        configurePlayersButton.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            R.drawable.ic_edit, 0, 0, 0
                        )
                    }
                }
            }
        }
    }

    private fun updateStartButton() {
        val isEnabled = canStartGame()
        startButton.isEnabled = isEnabled

        if (isEnabled) {
            startButton.text = "🚀 НАЧАТЬ ИГРУ"
            startButton.alpha = 1f
        } else {
            startButton.alpha = 0.7f
            if (MainActivity.gameMode == "pair") {
                if (MainActivity.players.size == 0) {
                    startButton.text = "👫 СОЗДАЙТЕ ПАРУ"
                } else if (MainActivity.players.size == 1) {
                    startButton.text = "👫 НУЖЕН ВТОРОЙ ИГРОК"
                } else {
                    startButton.text = "👫 НУЖНО РОВНО 2 ИГРОКА"
                }
            } else {
                if (MainActivity.players.size == 0) {
                    startButton.text = "👥 ДОБАВЬТЕ ИГРОКОВ"
                } else if (MainActivity.players.size == 1) {
                    startButton.text = "👥 НУЖЕН ЕЩЁ ОДИН ИГРОК"
                } else {
                    startButton.text = "👥 НУЖНО МИНИМУМ 2 ИГРОКА"
                }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}