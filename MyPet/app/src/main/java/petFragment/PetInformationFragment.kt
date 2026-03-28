package petFragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.navigation.fragment.findNavController
import it.pdm.app.R
import it.pdm.app.databinding.FragmentPetInformationBinding
import medpet.MedFragment

class PetInformationFragment : Fragment() {

    private var _binding: FragmentPetInformationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetInformationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardInformation.setOnClickListener {
            findNavController().navigate(R.id.action_petFragment_to_petIdentityCardFragment)
        }

        binding.cardMedical.setOnClickListener {
            val fragment = MedFragment()
            val transaction: FragmentTransaction? = fragmentManager?.beginTransaction()
            transaction?.replace(R.id.rl_pet_fragment, fragment)
            transaction?.commit()
        }

        binding.cardRun.setOnClickListener {
            findNavController().navigate(R.id.action_petFragment_to_blankFragment)
        }

        binding.editPetCard.setOnClickListener {
            val intent = Intent(activity, EditPetActivity::class.java)
            FragmentManager.POP_BACK_STACK_INCLUSIVE
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}