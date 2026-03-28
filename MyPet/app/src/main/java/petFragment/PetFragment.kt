package it.pdm.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import data.FirebaseDBHelper
import it.pdm.app.databinding.FragmentPetBinding
import petFragment.PetInformationFragment
import petFragment.RegisterPet
import java.io.*

class Pet : Fragment() {

    private var _binding: FragmentPetBinding? = null
    private val binding get() = _binding!!

    private lateinit var user: FirebaseUser
    private lateinit var uId: String

    companion object {
        const val CAMERA_PERMISSION_CODE = 1
        const val CAMERA_REQUEST_CODE = 2
        const val GALLERY_REQUEST_CODE = 3
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        init()
        setPet()

        binding.fab.setOnClickListener {
            val intent = Intent(context, RegisterPet::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }

        binding.fabCamera.setOnClickListener {
            val builder = AlertDialog.Builder(context)
            builder.setCancelable(true)
            builder.setTitle("How?")
            builder.setMessage("Open camera or select picture from local storage?")
            builder.setPositiveButton("Camera") { _, _ -> takePicture() }
            builder.setNeutralButton("Gallery") { _, _ -> selectPictureFromDevice() }
            builder.create().show()
        }
    }

    private fun selectPictureFromDevice() {
        val intent = Intent()
        intent.type = "image/*"
        intent.action = Intent.ACTION_GET_CONTENT
        startActivityForResult(intent, GALLERY_REQUEST_CODE)
    }

    private fun takePicture() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, CAMERA_REQUEST_CODE)
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                startActivityForResult(intent, CAMERA_REQUEST_CODE)
            } else {
                Toast.makeText(context, "DENIED ACCESS, check device settings", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val imageRef = FirebaseDBHelper.dbRefST.child("images/pet_picture.jpg")
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == CAMERA_REQUEST_CODE) {
                val bitmap: Bitmap = data!!.extras!!.get("data") as Bitmap
                binding.petPicture.setImageBitmap(bitmap)
                saveBitmapToInternalStorage(bitmap)
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
                imageRef.putBytes(baos.toByteArray())
            } else if (requestCode == GALLERY_REQUEST_CODE) {
                val uri: Uri = data!!.data as Uri
                val bitmap = convertUriToBitmap(uri)
                binding.petPicture.setImageBitmap(bitmap)
                saveBitmapToInternalStorage(bitmap)
                val baos = ByteArrayOutputStream()
                bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, baos)
                imageRef.putBytes(baos.toByteArray())
            }
        }
    }

    private fun setPet() {
        val refRT = FirebaseDBHelper.dbRefRT.child("pets").child("name")
        refRT.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    setPicturePet()
                    val fragment = PetInformationFragment()
                    val transaction: FragmentTransaction? = fragmentManager?.beginTransaction()
                    transaction?.replace(R.id.rl_pet_fragment, fragment)
                    transaction?.commit()

                    val data = snapshot.getValue(String::class.java)
                    binding.tvPetName.text = data
                    setPetVisibility()
                } else {
                    binding.fab.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "loadPost:onCancelled", error.toException())
            }
        })
    }

    @SuppressLint("SuspiciousIndentation")
    private fun setPicturePet() {
        val directory = context?.getDir("imageDir", Context.MODE_PRIVATE)
        val file = File(directory, "your-image.jpg")
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            binding.petPicture.setImageBitmap(bitmap)
        } else {
            val refPicture = FirebaseDBHelper.dbRefST.child("images/pet_picture.jpg")
            refPicture.getBytes(1000000000000000000).addOnSuccessListener {
                val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size)
                binding.petPicture.setImageBitmap(bitmap)
            }
        }
    }

    private fun convertUriToBitmap(uri: Uri): Bitmap? {
        return try {
            val inputStream = context?.contentResolver?.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Something went wrong", Toast.LENGTH_LONG).show()
            null
        }
    }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap?) {
        val directory = context?.getDir("imageDir", Context.MODE_PRIVATE)
        val file = File(directory, "your-image.jpg")
        val stream = FileOutputStream(file)
        bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, stream)
        stream.flush()
        stream.close()
    }

    private fun setPetVisibility() {
        binding.petPicture.visibility = View.VISIBLE
        binding.tvPetName.visibility = View.VISIBLE
        binding.rlPetFragment.visibility = View.VISIBLE
        binding.fabCamera.visibility = View.VISIBLE
    }

    private fun init() {
        user = FirebaseAuth.getInstance().currentUser!!
        uId = user.uid
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}