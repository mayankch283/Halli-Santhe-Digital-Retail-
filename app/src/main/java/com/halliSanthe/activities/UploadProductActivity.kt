package com.halliSanthe.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.halliSanthe.R
import com.halliSanthe.databinding.ActivityUploadProductBinding
import com.halliSanthe.models.Product
import com.halliSanthe.repository.ProductRepository
import com.halliSanthe.utils.ImageUtils
import com.halliSanthe.utils.PrefsHelper
import com.halliSanthe.utils.Resource
import com.halliSanthe.utils.hide
import com.halliSanthe.utils.show
import com.halliSanthe.utils.toast
import id.zelory.compressor.Compressor
import kotlinx.coroutines.launch
import java.io.File

class UploadProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUploadProductBinding
    private val repository = ProductRepository()
    private var selectedImageFile: File? = null
    private var cameraImageFile: File? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { loadImageFromUri(it) }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageFile?.let { file ->
                selectedImageFile = file
                Glide.with(this).load(file).centerCrop().into(binding.ivProductPhoto)
                binding.tvPhotoHint.hide()
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            showImagePickerDialog()
        } else {
            toast("Permission needed to select photos")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "List Your Product"

        setupCategorySpinner()
        setupImagePicker()
        setupSubmitButton()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupCategorySpinner() {
        val categories = Product.CATEGORIES.drop(1) // remove "All"
        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupImagePicker() {
        binding.cardPhotoUpload.setOnClickListener {
            checkPermissionsAndPickImage()
        }
    }

    private fun checkPermissionsAndPickImage() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.CAMERA)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA)
        }

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            showImagePickerDialog()
        } else {
            permissionLauncher.launch(permissions)
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        android.app.AlertDialog.Builder(this)
            .setTitle("Add Product Photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> launchCamera()
                    1 -> imagePickerLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun launchCamera() {
        cameraImageFile = ImageUtils.createImageFile(this)
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", cameraImageFile!!)
        cameraLauncher.launch(uri)
    }

    private fun loadImageFromUri(uri: Uri) {
        lifecycleScope.launch {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val tempFile = File.createTempFile("upload_", ".jpg", cacheDir)
                tempFile.outputStream().use { output -> inputStream?.copyTo(output) }
                selectedImageFile = Compressor.compress(this@UploadProductActivity, tempFile)
                Glide.with(this@UploadProductActivity)
                    .load(selectedImageFile)
                    .centerCrop()
                    .into(binding.ivProductPhoto)
                binding.tvPhotoHint.hide()
            } catch (e: Exception) {
                toast("Failed to load image")
            }
        }
    }

    private fun setupSubmitButton() {
        binding.btnListProduct.setOnClickListener {
            if (validateForm()) {
                uploadProduct()
            }
        }
    }

    private fun validateForm(): Boolean {
        val name = binding.etProductName.text.toString().trim()
        val price = binding.etPrice.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val village = binding.etVillage.text.toString().trim()

        if (name.isEmpty()) {
            binding.tilProductName.error = "Product name is required"
            return false
        }
        if (price.isEmpty() || price.toDoubleOrNull() == null) {
            binding.tilPrice.error = "Valid price is required"
            return false
        }
        if (description.isEmpty()) {
            binding.tilDescription.error = "Description is required"
            return false
        }
        if (village.isEmpty()) {
            binding.tilVillage.error = "Village/Location is required"
            return false
        }

        binding.tilProductName.error = null
        binding.tilPrice.error = null
        binding.tilDescription.error = null
        binding.tilVillage.error = null
        return true
    }

    private fun uploadProduct() {
        val sellerId = PrefsHelper.getUserId()
        val sellerName = PrefsHelper.getUserName(this)
        val sellerPhone = PrefsHelper.getPhone(this)

        if (sellerId.isEmpty()) {
            toast("Please set up your profile first")
            return
        }

        val category = binding.spinnerCategory.selectedItem.toString()
        val stockText = binding.etStock.text.toString().trim()

        val product = Product(
            name = binding.etProductName.text.toString().trim(),
            description = binding.etDescription.text.toString().trim(),
            price = binding.etPrice.text.toString().toDouble(),
            category = category,
            sellerName = sellerName,
            sellerId = sellerId,
            sellerPhone = sellerPhone,
            village = binding.etVillage.text.toString().trim(),
            stockCount = stockText.toIntOrNull() ?: 10,
            isAvailable = true,
            createdAt = System.currentTimeMillis()
        )

        binding.btnListProduct.isEnabled = false
        binding.progressUpload.show()

        lifecycleScope.launch {
            // Compress image before upload
            val compressedFile = selectedImageFile?.let {
                try {
                    Compressor.compress(this@UploadProductActivity, it)
                } catch (e: Exception) {
                    it
                }
            }

            when (val result = repository.uploadProduct(product, compressedFile)) {
                is Resource.Success -> {
                    binding.progressUpload.hide()
                    toast("Product listed successfully!")
                    finish()
                }
                is Resource.Error -> {
                    binding.progressUpload.hide()
                    binding.btnListProduct.isEnabled = true
                    toast(result.message ?: "Failed to list product")
                }
                is Resource.Loading -> {}
            }
        }
    }
}
