package com.whatsclone.app.ui.chat

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.whatsclone.app.R
import com.whatsclone.app.databinding.ActivityChatBinding
import com.whatsclone.app.ui.adapter.MessageAdapter
import com.whatsclone.app.ui.settings.ContactAutoResponseActivity
import com.whatsclone.app.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_CONTACT_ID = "extra_contact_id"
    }
    
    private lateinit var binding: ActivityChatBinding
    private val chatViewModel: ChatViewModel by viewModels()
    private lateinit var messageAdapter: MessageAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupActionBar()
        setupRecyclerView()
        setupInputField()
        
        val contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
        if (contactId != -1L) {
            loadContact(contactId)
        }
    }
    
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }
    
    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter()
        binding.recyclerViewMessages.apply {
            adapter = messageAdapter
            layoutManager = LinearLayoutManager(this@ChatActivity)
        }
    }
    
    private fun setupInputField() {
        binding.buttonSend.setOnClickListener {
            val messageText = binding.editTextMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                chatViewModel.sendMessage(messageText)
                binding.editTextMessage.text.clear()
            }
        }
    }
    
    private fun loadContact(contactId: Long) {
        lifecycleScope.launch {
            val contact = chatViewModel.getContactById(contactId)
            contact?.let {
                chatViewModel.setCurrentContact(it)
                supportActionBar?.title = it.name
                observeMessages()
            }
        }
    }
    
    private fun observeMessages() {
        chatViewModel.messages?.observe(this) { messages ->
            messageAdapter.submitList(messages)
            if (messages.isNotEmpty()) {
                binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
            }
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_chat, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_contact_auto_responses -> {
                val contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
                if (contactId != -1L) {
                    val intent = Intent(this, ContactAutoResponseActivity::class.java)
                    intent.putExtra(ContactAutoResponseActivity.EXTRA_CONTACT_ID, contactId)
                    startActivity(intent)
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}