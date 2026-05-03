package com.halliSanthe.activities

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.halliSanthe.databinding.ActivityProfileBinding
import com.halliSanthe.repository.ProductRepository
import com.halliSanthe.utils.PrefsHelper
import com.halliSanthe.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.halliSanthe.utils.hide
import com.halliSanthe.utils.show
import com.halliSanthe.utils.toast
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val repository = ProductRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "My Profile"

        loadProfile()
        setupSaveButton()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadProfile() {
        val userId = PrefsHelper.getUserId()
        val userName = PrefsHelper.getUserName(this)
        val village = PrefsHelper.getVillage(this)
        val phone = PrefsHelper.getPhone(this)
        val isSeller = PrefsHelper.isSeller(this)

        binding.etName.setText(userName)
        binding.etVillage.setText(village)
        binding.etPhone.setText(phone)
        binding.switchSeller.isChecked = isSeller

        if (userId.isNotEmpty()) {
            loadMyProducts(userId)
        }
    }

    private fun loadMyProducts(userId: String) {
        lifecycleScope.launch {
            when (val result = repository.getSellerProducts(userId)) {
                is Resource.Success -> {
                    val count = result.data?.size ?: 0
                    binding.tvProductCount.text = "$count products listed"
                }
                else -> {}
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val village = binding.etVillage.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val isSeller = binding.switchSeller.isChecked

            if (name.isEmpty()) {
                binding.tilName.error = "Name is required"
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                binding.tilPhone.error = "Phone number is required"
                return@setOnClickListener
            }

            binding.btnSaveProfile.isEnabled = false
            
            if (FirebaseAuth.getInstance().currentUser == null) {
                FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        saveProfileData(name, isSeller, village, phone)
                    } else {
                        binding.btnSaveProfile.isEnabled = true
                        toast("Login failed: ${task.exception?.message}")
                    }
                }
            } else {
                saveProfileData(name, isSeller, village, phone)
            }
        }
    }

    private fun saveProfileData(name: String, isSeller: Boolean, village: String, phone: String) {
        PrefsHelper.saveUser(this, name, isSeller, village, phone)
        toast("Profile saved!")
        finish()
    }
}
