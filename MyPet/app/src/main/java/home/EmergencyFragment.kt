package home

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import it.pdm.app.R
import it.pdm.app.databinding.FragmentEmergencyBinding

class EmergencyFragment : Fragment() {

    private var _binding: FragmentEmergencyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmergencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.card112.setOnClickListener {
            val builder = AlertDialog.Builder(context)
            builder.setTitle("Are you sure?")
            builder.setPositiveButton("Yes") { _, _ -> callNumber("112") }
            builder.setNegativeButton("Cancel") { _, _ -> }
            builder.create().show()
        }

        binding.enpaCard.setOnClickListener {
            callNumber("02.97064220")
        }

        binding.websiteCard.setOnClickListener {
            val url = "https://www.salute.gov.it/portale/caniGatti/homeCaniGatti.jsp"
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        }

        binding.backArrowCard.setOnClickListener {
            findNavController().navigate(R.id.action_emergencyNumbersFragment_to_homeFragment)
        }
    }

    private fun callNumber(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:$phoneNumber")
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}