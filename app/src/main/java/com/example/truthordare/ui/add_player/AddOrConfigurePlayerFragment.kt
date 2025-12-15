package com.example.truthordare.ui.add_player

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R
import com.example.truthordare.domain.model.Player

class AddOrConfigurePlayerFragment : Fragment() {

    private var isPairMode: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        arguments?.let {
            isPairMode = it.getBoolean("isPairMode", false)
        }

        return if (isPairMode) {
            inflater.inflate(R.layout.fragment_configure_pair, container, false)
        } else {
            inflater.inflate(R.layout.fragment_add_player, container, false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isPairMode) {
            setupPairConfiguration(view)
        } else {
            setupGroupPlayerAddition(view)
        }
    }

    private fun setupPairConfiguration(view: View) {
        val player1NameEdit = view.findViewById<EditText>(R.id.player1NameEdit)
        val player1MaleRadio = view.findViewById<RadioButton>(R.id.player1MaleRadio)
        val player1FemaleRadio = view.findViewById<RadioButton>(R.id.player1FemaleRadio)

        val player2NameEdit = view.findViewById<EditText>(R.id.player2NameEdit)
        val player2MaleRadio = view.findViewById<RadioButton>(R.id.player2MaleRadio)
        val player2FemaleRadio = view.findViewById<RadioButton>(R.id.player2FemaleRadio)

        val saveButton = view.findViewById<Button>(R.id.saveButton)

        if (MainActivity.players.size >= 1) {
            val player1 = MainActivity.players[0]
            player1NameEdit.setText(player1.name)
            player1MaleRadio.isChecked = player1.gender == Player.Gender.MALE
            player1FemaleRadio.isChecked = player1.gender == Player.Gender.FEMALE
        }

        if (MainActivity.players.size >= 2) {
            val player2 = MainActivity.players[1]
            player2NameEdit.setText(player2.name)
            player2MaleRadio.isChecked = player2.gender == Player.Gender.MALE
            player2FemaleRadio.isChecked = player2.gender == Player.Gender.FEMALE
        }

        saveButton.setOnClickListener {
            val player1Name = player1NameEdit.text.toString().trim()
            val player2Name = player2NameEdit.text.toString().trim()

            if (player1Name.isNotEmpty() && player2Name.isNotEmpty()) {
                val player1Gender = if (player1MaleRadio.isChecked())
                    Player.Gender.MALE else Player.Gender.FEMALE
                val player2Gender = if (player2MaleRadio.isChecked())
                    Player.Gender.MALE else Player.Gender.FEMALE

                MainActivity.setPairPlayers(
                    player1Name, player1Gender,
                    player2Name, player2Gender
                )

                findNavController().popBackStack()
            } else {
                if (player1Name.isEmpty()) {
                    player1NameEdit.error = "Введите имя"
                    Toast.makeText(requireContext(), "Введите имя первого игрока", Toast.LENGTH_SHORT).show()
                }
                if (player2Name.isEmpty()) {
                    player2NameEdit.error = "Введите имя"
                    Toast.makeText(requireContext(), "Введите имя второго игрока", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupGroupPlayerAddition(view: View) {
        val nameEditText = view.findViewById<EditText>(R.id.nameEditText)
        val maleRadio = view.findViewById<RadioButton>(R.id.maleRadio)
        val femaleRadio = view.findViewById<RadioButton>(R.id.femaleRadio)
        val malePrefCheck = view.findViewById<CheckBox>(R.id.malePrefCheck)
        val femalePrefCheck = view.findViewById<CheckBox>(R.id.femalePrefCheck)
        val confirmButton = view.findViewById<Button>(R.id.confirmButton)

        confirmButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            if (name.isNotEmpty() && (maleRadio.isChecked || femaleRadio.isChecked)) {

                if (!MainActivity.canAddMorePlayers()) {
                    Toast.makeText(
                        requireContext(),
                        "Достигнуто максимальное количество игроков",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val gender = if (maleRadio.isChecked) Player.Gender.MALE else Player.Gender.FEMALE
                val preferences = mutableListOf<Player.Gender>()
                if (malePrefCheck.isChecked) preferences.add(Player.Gender.MALE)
                if (femalePrefCheck.isChecked) preferences.add(Player.Gender.FEMALE)

                if (preferences.isEmpty()) {
                    preferences.addAll(listOf(Player.Gender.MALE, Player.Gender.FEMALE))
                }

                MainActivity.addGroupPlayer(name, gender, preferences)

                nameEditText.text.clear()
                maleRadio.isChecked = false
                femaleRadio.isChecked = false

                Toast.makeText(
                    requireContext(),
                    "Игрок $name добавлен. Игроков: ${MainActivity.players.size}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                if (name.isEmpty()) {
                    nameEditText.error = "Введите имя игрока"
                    Toast.makeText(requireContext(), "Введите имя игрока", Toast.LENGTH_SHORT).show()
                } else if (!maleRadio.isChecked && !femaleRadio.isChecked) {
                    Toast.makeText(requireContext(), "Выберите пол игрока", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}