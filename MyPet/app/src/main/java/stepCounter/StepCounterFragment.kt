package stepCounter

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import data.FirebaseDBHelper
import it.pdm.app.MySingleton
import it.pdm.app.R
import it.pdm.app.databinding.FragmentStepCounterBinding

class StepCounterFragment : Fragment() {

    private var _binding: FragmentStepCounterBinding? = null
    private val binding get() = _binding!!

    private var passiFatti = 100.00f
    var peso = 0.00f
    private var weight = ""
    private var calPerse = 0.00f
    val mySingleton = MySingleton.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStepCounterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnStop.setBackgroundColor(Color.GRAY)
        binding.btnStop.isClickable = false

        if (mySingleton.btnStartIsClickable == true) {
            binding.btnStart.setBackgroundColor(Color.GRAY)
            binding.btnStop.setBackgroundColor(Color.RED)
        } else if (mySingleton.btnStopIsClickable == true) {
            binding.btnStart.setBackgroundColor(resources.getColor(R.color.Green))
            binding.btnStop.setBackgroundColor(Color.GRAY)
        }

        binding.btnStart.setOnClickListener {
            binding.btnStart.setBackgroundColor(Color.GRAY)
            binding.btnStop.setBackgroundColor(Color.RED)
            mySingleton.btnStartIsClickable = true
            mySingleton.btnStopIsClickable = false
            binding.btnStart.isClickable = false
            binding.btnStop.isClickable = true
            val intentFg = Intent(context, StepService::class.java)
            requireActivity().startService(intentFg)
        }

        binding.btnStop.setOnClickListener {
            binding.btnStart.setBackgroundColor(resources.getColor(R.color.Green))
            binding.btnStop.setBackgroundColor(Color.GRAY)
            mySingleton.btnStartIsClickable = false
            mySingleton.btnStopIsClickable = true
            binding.btnStart.isClickable = true
            binding.btnStop.isClickable = false
            val intentFg = Intent(context, StepService::class.java)
            requireActivity().stopService(intentFg)
        }

        val myValue = mySingleton.myValue
        binding.stepsValueTv.text = myValue
        passiFatti = myValue.toFloat()
        calPerse = ((peso * 0.02) * passiFatti).toFloat()
        Log.d("tag", calPerse.toString())
        Log.d("pesoLetto", peso.toString())
        Log.d("passiLetti", passiFatti.toString())

        val ref = FirebaseDBHelper.dbRefPets
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    weight = snapshot.child("weight").value.toString()
                    if (weight.isNotEmpty()) {
                        peso = weight.toFloat()
                        calPerse = ((peso * 0.02) * passiFatti).toFloat()
                        Log.d("peso", peso.toString())
                        Log.d("passiLetti", passiFatti.toString())
                        Log.d("tag", calPerse.toString())
                        val formattedNumber = String.format("%.2f", calPerse)
                        binding.calValueTv.text = formattedNumber
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}