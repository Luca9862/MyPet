package medpet

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentTransaction
import androidx.navigation.fragment.findNavController
import petFragment.PetInformationFragment
import it.pdm.app.R
import it.pdm.app.databinding.FragmentMedBinding

class MedFragment : Fragment() {

    private var _binding: FragmentMedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardVaccinations.setOnClickListener {
            findNavController().navigate(R.id.action_petFragment_to_vaccinationFragment)
        }

        binding.cardMedicines.setOnClickListener {
            findNavController().navigate(R.id.action_petFragment_to_notesFragment)
        }

        binding.cardVisits.setOnClickListener {
            findNavController().navigate(R.id.action_petFragment_to_visitsFragment)
        }

        binding.cardBack.setOnClickListener {
            val fragment = PetInformationFragment()
            val transaction: FragmentTransaction? = fragmentManager?.beginTransaction()
            transaction?.replace(R.id.rl_pet_fragment, fragment)
            transaction?.commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}