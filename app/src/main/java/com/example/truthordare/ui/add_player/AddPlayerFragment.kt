package com.example.truthordare.ui.add_player


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R
import com.example.truthordare.domain.model.Player

class AddPlayerFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_player, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameEditText = view.findViewById<EditText>(R.id.nameEditText)
        val maleRadio = view.findViewById<RadioButton>(R.id.maleRadio)
        val femaleRadio = view.findViewById<RadioButton>(R.id.femaleRadio)
        val malePrefCheck = view.findViewById<CheckBox>(R.id.malePrefCheck)
        val femalePrefCheck = view.findViewById<CheckBox>(R.id.femalePrefCheck)
        val confirmButton = view.findViewById<Button>(R.id.confirmButton)

        confirmButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            if (name.isNotEmpty() && (maleRadio.isChecked || femaleRadio.isChecked)) {
                val gender = if (maleRadio.isChecked) Player.Gender.MALE else Player.Gender.FEMALE

                val preferences = mutableListOf<Player.Gender>()
                if (malePrefCheck.isChecked) preferences.add(Player.Gender.MALE)
                if (femalePrefCheck.isChecked) preferences.add(Player.Gender.FEMALE)

                if (preferences.isEmpty()) {
                    preferences.addAll(listOf(Player.Gender.MALE, Player.Gender.FEMALE))
                }

                MainActivity.addGroupPlayer(name, gender, preferences)

                findNavController().popBackStack()
            } else {
                if (name.isEmpty()) {
                    nameEditText.error = "Введите имя игрока"
                }
            }
        }
    }
}