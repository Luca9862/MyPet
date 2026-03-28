package authentication

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import data.FirebaseDBHelper
import it.pdm.app.R
import it.pdm.app.databinding.ActivityRegisterBinding
import java.io.ByteArrayOutputStream

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mAuth = FirebaseAuth.getInstance()

        binding.buttonSignUp.setOnClickListener {
            registerNewUser()
        }

        binding.tvSignup.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun registerNewUser() {
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()
        val confirmation = binding.etConfirmPassword.text.toString()
        binding.progressBarSignup.visibility = View.VISIBLE

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(applicationContext, "Please, enter email", Toast.LENGTH_LONG).show()
            return
        }
        if (TextUtils.isEmpty(password) || password.length < 6) {
            Toast.makeText(applicationContext, "Invalid password", Toast.LENGTH_LONG).show()
            return
        }
        if (TextUtils.isEmpty(confirmation)) {
            Toast.makeText(applicationContext, "Please confirm password", Toast.LENGTH_LONG).show()
            return
        }
        if (password != confirmation) {
            Toast.makeText(applicationContext, "Password error: try again", Toast.LENGTH_LONG).show()
            return
        }

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    initFirebaseStorage()
                    Toast.makeText(applicationContext, "Registration successful!", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                } else {
                    Toast.makeText(applicationContext, "Registration failed!", Toast.LENGTH_LONG).show()
                    binding.progressBarSignup.visibility = View.INVISIBLE
                }
            }
    }

    private fun initFirebaseStorage() {
        val imageRef = FirebaseDBHelper.dbRefST.child("images/pet_picture.jpg")
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.default_picture)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()
        imageRef.putBytes(data)
    }
}