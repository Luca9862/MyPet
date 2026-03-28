package Notes

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.FirebaseDatabase
import data.FirebaseDBHelper
import it.pdm.app.R
import it.pdm.app.databinding.FragmentAddNotesBinding

class FragmentAddNotes : Fragment() {

    private var _binding: FragmentAddNotesBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.addNoteButton.setOnClickListener {
            val note = binding.noteEditText.text.toString()
            if (note.isNotEmpty()) {
                writeNote(note)
                Toast.makeText(context, "Registrato!", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.action_fragmentAddNotes_to_notesFragment)
            } else {
                Toast.makeText(context, "Impossibile lasciare vuoto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun writeNote(note: String) {
        FirebaseDBHelper.dbRefRT.child("Notes").push().setValue(note)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null  // evita memory leak nei Fragment
    }
}