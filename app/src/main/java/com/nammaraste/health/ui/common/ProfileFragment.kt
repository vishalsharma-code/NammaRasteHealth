package com.nammaraste.health.ui.common

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nammaraste.health.data.local.entity.User
import com.nammaraste.health.databinding.FragmentProfileBinding
import java.io.File
import java.io.FileOutputStream

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()
    
    private var selectedImageUri: Uri? = null
    private var currentUser: User? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // Copy image to internal storage for permanent access
            val internalUri = saveImageToInternalStorage(it)
            if (internalUri != null) {
                selectedImageUri = internalUri
                Glide.with(this)
                    .load(internalUri)
                    .circleCrop()
                    .into(binding.profileImage)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val email = auth.currentUser?.email
        if (email != null) {
            viewModel.getUser(email).observe(viewLifecycleOwner) { user ->
                currentUser = user
                user?.let {
                    binding.editFirstName.setText(it.firstName)
                    binding.editLastName.setText(it.lastName)
                    binding.editPhone.setText(it.phoneNumber)
                    binding.editHomeLocation.setText(it.homeLocation)
                    
                    if (it.profileImageUri != null && selectedImageUri == null) {
                        Glide.with(this)
                            .load(Uri.parse(it.profileImageUri))
                            .placeholder(android.R.drawable.sym_def_app_icon)
                            .circleCrop()
                            .into(binding.profileImage)
                    }
                }
            }
        }

        binding.btnEditPhoto.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.btnSaveProfile.setOnClickListener {
            saveProfileData()
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().filesDir, "profile_photo.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveProfileData() {
        val email = auth.currentUser?.email ?: return
        val firstName = binding.editFirstName.text.toString().trim()
        val lastName = binding.editLastName.text.toString().trim()
        val phone = binding.editPhone.text.toString().trim()
        val homeLocation = binding.editHomeLocation.text.toString().trim()

        if (firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter your full name", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedUser = User(
            email = email,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phone,
            homeLocation = homeLocation,
            points = currentUser?.points ?: 0,
            trustLevel = currentUser?.trustLevel ?: "Bronze Contributor",
            profileImageUri = selectedImageUri?.toString() ?: currentUser?.profileImageUri
        )

        viewModel.saveProfile(updatedUser)
        Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
