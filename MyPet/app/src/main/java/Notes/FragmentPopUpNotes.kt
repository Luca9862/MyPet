package Notes

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.fragment.app.DialogFragment
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import it.pdm.app.databinding.FragmentPopUpNotesBinding
import java.text.SimpleDateFormat
import java.util.*


class FragmentPopUpNotes : DialogFragment() {

    private var _binding: FragmentPopUpNotesBinding? = null
    private val binding get() = _binding!!

    private var listener: OnDialogNextBtnClickListener? = null

    @RequiresApi(Build.VERSION_CODES.O)
    val date2 = Date()
    private val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private var dataSelezionata = ""
    private var dateString = ""
    private var date1: Date = Date()

    fun setListener(listener: OnDialogNextBtnClickListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPopUpNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        registerEvents()
        binding.dataPicker.setOnClickListener {
            openCalendar(binding.dataPicker)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun registerEvents() {
        binding.popUpNext.setOnClickListener {
            val noteTask = binding.tvNote.text.toString()
            val bodyTask = binding.tvNoteBody.text.toString()

            if (date1.before(date2)) {
                Toast.makeText(context, "Non puoi selezionare una data già passata", Toast.LENGTH_SHORT).show()
            } else if (date1.after(date2)) {
                if (noteTask.isNotEmpty()) {
                    listener?.onSaveTask(noteTask, binding.tvNote, dataSelezionata, bodyTask, binding.tvNoteBody)
                } else {
                    Toast.makeText(context, "Non puoi lasciare il campo vuoto", Toast.LENGTH_SHORT).show()
                }
            } else {
                Log.d("La Data", "Selezionata è la stessa di quella corrente")
                if (noteTask.isNotEmpty()) {
                    listener?.onSaveTask(noteTask, binding.tvNote, dataSelezionata, bodyTask, binding.tvNoteBody)
                } else {
                    Toast.makeText(context, "Non puoi lasciare il campo vuoto", Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.popUpClose.setOnClickListener {
            dismiss()
        }
    }

    private fun openCalendar(et: Button) {
        val builder = MaterialDatePicker.Builder.datePicker()
        val picker = builder.build()
        picker.show(childFragmentManager, picker.toString())
        picker.addOnPositiveButtonClickListener {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            dataSelezionata = formatter.format(Date(it))
            et.setText(dataSelezionata)
            date1 = Date(it)
            dateString = dateFormat.format(date1)
        }
    }

    interface OnDialogNextBtnClickListener {
        fun onSaveTask(note: String, tvNote: TextInputEditText, date: String, body: String, tvNoteBody: TextInputEditText)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}