package petFragment

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import data.FirebaseDBHelper
import it.pdm.app.MainActivity
import it.pdm.app.R
import it.pdm.app.databinding.ActivityRegisterPetBinding
import pets.MyPet
import java.text.SimpleDateFormat
import java.util.*

class RegisterPet : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterPetBinding
    private lateinit var database: DatabaseReference
    private lateinit var firebaseUser: FirebaseUser
    private lateinit var email: String
    private lateinit var uId: String

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterPetBinding.inflate(layoutInflater)
        setContentView(binding.root)  // fix: era setContentView(R.layout...) invece di binding.root

        binding.buttonSignPet.setBackgroundColor(Color.BLUE)
        binding.buttonSignPet.background = resources.getDrawable(R.drawable.countor_signuppet)

        val gender = resources.getStringArray(R.array.gender)
        val arrayAdapter = ArrayAdapter(this, R.layout.list_item, gender)
        binding.etGender.setAdapter(arrayAdapter)

        initializeUI()

        binding.buttonSignPet.setOnClickListener {
            if (everythingOk()) {
                writeUser()
                writePet()
                Toast.makeText(this, "Successful!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Please check name and birthday", Toast.LENGTH_LONG).show()
            }
        }

        binding.etBirthday.setOnClickListener {
            val builder = MaterialDatePicker.Builder.datePicker()
            val picker = builder.build()
            picker.show(supportFragmentManager, picker.toString())
            picker.addOnPositiveButtonClickListener {
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = formatter.format(Date(it))
                binding.etBirthday.setText(date)
            }
        }
    }

    private fun everythingOk(): Boolean {
        if (binding.etName.text?.isEmpty() == true) return false
        if (binding.etBirthday.text?.isEmpty() == true) return false
        return true
    }

    private fun writeUser() {
        database.child(uId)
    }

    private fun writePet() {
        val pet = MyPet(
            binding.etName.text.toString(),
            binding.etBirthday.text.toString(),
            binding.etWeight.text.toString(),
            binding.etHeight.text.toString(),
            binding.etChipNumber.text.toString(),
            binding.etGender.text.toString(),
            binding.etBreed.text.toString()
        )
        FirebaseDBHelper.dbRefPets.setValue(pet)
            .addOnSuccessListener {
                Toast.makeText(this, "Successfully", Toast.LENGTH_LONG).show()
            }
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
    }

    private fun initializeUI() {
        database = FirebaseDBHelper.dbRefRT
        firebaseUser = FirebaseAuth.getInstance().currentUser!!
        email = firebaseUser.email.toString()
        uId = firebaseUser.uid
    }
}