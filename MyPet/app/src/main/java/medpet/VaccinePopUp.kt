package medpet

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import it.pdm.app.databinding.FragmentVaccinePopUpBinding
import java.text.SimpleDateFormat
import java.util.*

class VaccinePopUp : DialogFragment() {

    private var _binding: FragmentVaccinePopUpBinding? = null
    private val binding get() = _binding!!

    private var listener: OnDialogNextBtnClickListener? = null
    val date2 = Date()
    val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    var dataSelezionata = ""
    var recallSelezionata = ""
    var dateVaccine: Boolean = false
    var recallVaccine: Boolean = false
    var dateFirst: Date = Date()
    var dateRecall: Date = Date()

    fun setListener(listener: OnDialogNextBtnClickListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVaccinePopUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        registerEvents()

        binding.dataPicker1.setOnClickListener {
            openCalendar(binding.dataPicker1)
            dateVaccine = true
        }
        binding.dataPicker2.setOnClickListener {
            openCalendar(binding.dataPicker2)
            recallVaccine = true
        }
    }

    private fun registerEvents() {
        binding.popUpNext.setOnClickListener {
            val vaccineName = binding.nameVaccine.text.toString()

            if (dateFirst.before(date2)) {
                Toast.makeText(context, "Non puoi selezionare una data già passata", Toast.LENGTH_SHORT).show()
            }
            if (dateRecall.before(dateFirst)) {
                Toast.makeText(context, "Non puoi selezionare il richiamo prima della vaccinazione", Toast.LENGTH_SHORT).show()
            } else if (dateFirst.after(date2) || dateRecall.after(dateFirst)) {
                if (vaccineName.isNotEmpty()) {
                    listener?.onSaveVaccine(vaccineName, binding.nameVaccine, dataSelezionata, recallSelezionata)
                } else {
                    Toast.makeText(context, "Non puoi lasciare il campo vuoto", Toast.LENGTH_SHORT).show()
                }
            } else {
                Log.d("La Data", "Selezionata è la stessa di quella corrente")
                if (vaccineName.isNotEmpty()) {
                    listener?.onSaveVaccine(vaccineName, binding.nameVaccine, dataSelezionata, recallSelezionata)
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
            if (dateVaccine) {
                dataSelezionata = formatter.format(Date(it))
                et.setText(dataSelezionata)
                dateVaccine = false
                dateFirst = Date(it)
            }
            if (recallVaccine) {
                recallSelezionata = formatter.format(Date(it))
                et.setText(recallSelezionata)
                recallVaccine = false
                dateRecall = Date(it)
            }
        }
    }

    interface OnDialogNextBtnClickListener {
        fun onSaveVaccine(vaccine: String, tvVaccine: TextInputEditText, date1: String, date2: String)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}