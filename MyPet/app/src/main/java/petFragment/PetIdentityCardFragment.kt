package petFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import data.FirebaseDBHelper
import it.pdm.app.databinding.FragmentPetIdentityCardBinding

class PetIdentityCardFragment : Fragment() {

    private var _binding: FragmentPetIdentityCardBinding? = null
    private val binding get() = _binding!!

    private lateinit var uId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetIdentityCardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
        setInformation()
    }

    private fun setInformation() {
        val ref = FirebaseDBHelper.dbRefPets
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    binding.tvName.setText(snapshot.child("name").value.toString())
                    binding.tvBirthday.setText(snapshot.child("birthday").value.toString())
                    binding.tvWeight.setText("${snapshot.child("weight").value} kg")
                    binding.tvHeight.setText("${snapshot.child("height").value} cm")
                    binding.tvChipNumber.setText(snapshot.child("chipNumber").value.toString())
                    binding.tvGender.setText(snapshot.child("gender").value.toString())
                    binding.tvBreed.setText(snapshot.child("breed").value.toString())
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun init() {
        uId = FirebaseAuth.getInstance().currentUser!!.uid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}