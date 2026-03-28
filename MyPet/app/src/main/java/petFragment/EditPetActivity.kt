package petFragment

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import data.FirebaseDBHelper
import it.pdm.app.MainActivity
import it.pdm.app.R
import it.pdm.app.databinding.ActivityEditPetBinding
import pets.MyPet
import java.text.SimpleDateFormat
import java.util.*

class EditPetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditPetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val gender = resources.getStringArray(R.array.gender)
        val arrayAdapter = ArrayAdapter(this, R.layout.list_item, gender)
        binding.etGender.setAdapter(arrayAdapter)

        initView()

        binding.etBirthday.setOnClickListener {
            openCalendar(binding.etBirthday)
        }

        binding.button2.setOnClickListener {
            editPet()
        }
    }

    private fun initView() {
        val petReference = FirebaseDBHelper.dbRefPets
        petReference.keepSynced(true)
        petReference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val name = dataSnapshot.child("name").getValue(String::class.java)
                val birthday = dataSnapshot.child("birthday").getValue(String::class.java)
                val weight = dataSnapshot.child("weight").getValue(String::class.java)
                val height = dataSnapshot.child("height").getValue(String::class.java)
                val chipNumber = dataSnapshot.child("chipNumber").getValue(String::class.java)
                val gender = dataSnapshot.child("gender").getValue(String::class.java)
                val breed = dataSnapshot.child("breed").getValue(String::class.java)

                binding.etEdit1.hint = name
                binding.etName.hint = name
                binding.etEdit2.hint = birthday
                binding.etBirthday.hint = birthday
                binding.etEdit3.hint = "${weight}kg"
                binding.etWeight.hint = weight
                binding.etEdit4.hint = "${height}cm"
                binding.etHeight.hint = height
                binding.etEdit5.hint = chipNumber
                binding.etChipNumber.hint = chipNumber
                binding.etEdit6.hint = gender
                binding.etGender.hint = gender
                binding.etEdit7.hint = breed
                binding.etBreed.hint = breed
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Handle error
            }
        })
    }

    private fun editPet() {
        val petReference = FirebaseDBHelper.dbRefPets
        petReference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {

                val intent = Intent(this@EditPetActivity, MainActivity::class.java)

                val name: String = if (binding.etName.text?.isEmpty() == true) {
                    binding.etName.hint.toString()
                } else {
                    binding.etName.text.toString()
                }

                val birthday: String = if (binding.etBirthday.text?.isEmpty() == true) {
                    binding.etBirthday.hint.toString()
                } else {
                    binding.etBirthday.text.toString()
                }

                val weight: String = if (binding.etWeight.text?.isEmpty() == true) {
                    binding.etWeight.hint.toString()
                } else {
                    binding.etWeight.text.toString()
                }

                val height: String = if (binding.etHeight.text?.isEmpty() == true) {
                    binding.etHeight.hint.toString()
                } else {
                    binding.etHeight.text.toString()
                }

                val chipNumber: String = if (binding.etChipNumber.text?.isEmpty() == true) {
                    binding.etChipNumber.hint.toString()
                } else {
                    binding.etChipNumber.text.toString()
                }

                val gender: String = if (binding.etGender.text?.isEmpty() == true) {
                    binding.etGender.hint.toString()
                } else {
                    binding.etGender.text.toString()
                }

                val breed: String = if (binding.etBreed.text?.isEmpty() == true) {
                    binding.etBreed.hint.toString()
                } else {
                    binding.etBreed.text.toString()
                }

                val pet = MyPet(name, birthday, weight, height, chipNumber, gender, breed)
                petReference.setValue(pet)
                    .addOnSuccessListener {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            applicationContext,
                            "Something went wrong: try again",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Handle error
            }
        })
    }

    private fun openCalendar(et: EditText) {
        val builder = MaterialDatePicker.Builder.datePicker()
        val picker = builder.build()
        picker.show(supportFragmentManager, picker.toString())
        picker.addOnPositiveButtonClickListener {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = formatter.format(Date(it))
            et.setText(date)
        }
    }
}