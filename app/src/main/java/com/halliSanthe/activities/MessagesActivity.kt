package com.halliSanthe.activities

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.halliSanthe.adapters.MessageAdapter
import com.halliSanthe.databinding.ActivityMessagesBinding
import com.halliSanthe.repository.MessageRepository
import com.halliSanthe.utils.PrefsHelper
import com.halliSanthe.utils.Resource
import com.halliSanthe.utils.hide
import com.halliSanthe.utils.show
import com.halliSanthe.utils.toast
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MessagesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessagesBinding
    private val repository = MessageRepository()
    private lateinit var messageAdapter: MessageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessagesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Messages"

        setupRecyclerView()
        loadMessages()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter()
        binding.rvMessages.apply {
            adapter = messageAdapter
            layoutManager = LinearLayoutManager(this@MessagesActivity)
        }
    }

    private fun loadMessages() {
        val userId = PrefsHelper.getUserId()
        if (userId.isEmpty()) {
            binding.emptyState.root.show()
            return
        }

        repository.getUserMessages(userId)
            .onEach { resource ->
                when (resource) {
                    is Resource.Loading -> binding.progressBar.show()
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        val messages = resource.data ?: emptyList()
                        if (messages.isEmpty()) {
                            binding.rvMessages.hide()
                            binding.emptyState.root.show()
                        } else {
                            binding.rvMessages.show()
                            binding.emptyState.root.hide()
                            messageAdapter.submitList(messages)
                        }
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
                        toast(resource.message ?: "Failed to load messages")
                    }
                }
            }
            .launchIn(lifecycleScope)
    }
}
