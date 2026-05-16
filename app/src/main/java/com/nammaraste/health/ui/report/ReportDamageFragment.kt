package com.nammaraste.health.ui.report

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.gms.location.LocationServices
import com.nammaraste.health.R
import com.nammaraste.health.databinding.FragmentReportDamageBinding
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ReportDamageFragment : Fragment() {

    private var _binding: FragmentReportDamageBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportDamageViewModel by viewModels()
    private lateinit var cameraExecutor: ExecutorService
    
    private var imageCapture: ImageCapture? = null
    private var lensFacing = CameraSelector.LENS_FACING_BACK
    private var cameraProvider: ProcessCameraProvider? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.CAMERA] == true &&
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "Camera and GPS permissions are required to report damage.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportDamageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Immersive UI: Hide toolbar
        (activity as? AppCompatActivity)?.supportActionBar?.hide()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }

        binding.btnSave.setOnClickListener {
            captureAndSave()
        }
        
        binding.btnFlipCamera.setOnClickListener {
            toggleCamera()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun captureAndSave() {
        val imageCapture = imageCapture ?: return

        // Modern Visual Feedback: Flash effect
        binding.root.foreground = ColorDrawable(Color.WHITE)
        binding.root.postDelayed({ binding.root.foreground = null }, 50)

        val photoFile = File(requireContext().externalCacheDir, "IMG_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    saveReportData()
                }

                override fun onError(exc: ImageCaptureException) {
                    Log.e("CAMERA_ERROR", "Capture failed: ${exc.message}", exc)
                    saveReportData() // Still save the data even if photo fails for demo
                }
            }
        )
    }

    @SuppressLint("MissingPermission")
    private fun saveReportData() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            // Use real coordinates or fallback to Bengaluru center
            val lat = location?.latitude ?: 12.9716
            val lng = location?.longitude ?: 77.5946
            val desc = binding.editDescription.text.toString().ifEmpty { "Pothole reported" }

            viewModel.saveReport(1, desc, lat, lng)
            
            Toast.makeText(requireContext(), "Report Saved Successfully!", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.mapFragment)
        }.addOnFailureListener { e ->
            Log.e("LOCATION_ERROR", "Could not get location: ${e.message}")
            viewModel.saveReport(1, "Damage Report (No Location)", 12.9716, 77.5946)
            findNavController().navigate(R.id.mapFragment)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            
            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            try {
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(viewLifecycleOwner, cameraSelector, preview, imageCapture)
            } catch (exc: Exception) {
                Log.e("CAMERA_ERROR", "Binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun toggleCamera() {
        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        startCamera()
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? AppCompatActivity)?.supportActionBar?.show()
        _binding = null
        cameraExecutor.shutdown()
    }
}
