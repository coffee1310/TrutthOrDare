package com.example.truthordare.ui.wheel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.truthordare.MainActivity
import com.example.truthordare.R
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class WheelFragment : Fragment() {

    private lateinit var wheelView: FortuneWheelView
    private lateinit var spinButton: MaterialButton
    private var isSpinning = false
    private var lastSelectedPlayerIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_wheel_violet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        wheelView = view.findViewById(R.id.wheelView)
        spinButton = view.findViewById(R.id.spinButton)

        val playerNames = MainActivity.players.map { it.name }
        wheelView.setPlayers(playerNames)

        setupButton()
    }

    private fun setupButton() {
        spinButton.setOnClickListener {
            if (!isSpinning && MainActivity.players.size >= 2) {
                spinWheel()
            }
        }
    }

    private fun spinWheel() {
        isSpinning = true

        val sectors = MainActivity.players.size
        val randomSector = Random.nextInt(sectors)

        wheelView.spinToSector(randomSector, 3500L)

        wheelView.postDelayed({
            lastSelectedPlayerIndex = randomSector

            if (lastSelectedPlayerIndex != -1) {
                val bundle = Bundle().apply {
                    putInt("playerIndex", lastSelectedPlayerIndex)
                }
                findNavController().navigate(R.id.action_wheel_to_truthOrDare, bundle)
                lastSelectedPlayerIndex = -1
            }
            isSpinning = false
        }, 3500)
    }
}