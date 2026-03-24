package com.zhenya.myfirstapp

import android.R.attr.type
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import com.zhenya.myfirstapp.databinding.ActivityMainBinding
import com.zhenya.myfirstapp.dto.Post
import com.zhenya.myfirstapp.util.FormatUtils
import java.text.DecimalFormat
import androidx.activity.viewModels
import com.zhenya.myfirstapp.viewmodel.PostViewModel
import com.zhenya.myfirstapp.adapter.PostsAdapter
import androidx.core.widget.addTextChangedListener
import com.zhenya.myfirstapp.activity.EditPostContract
import com.zhenya.myfirstapp.adapter.OnPostInteractionListener
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: PostViewModel by viewModels()
    private var editingPostId: Long = 0L
    private val interactionListener = object : OnPostInteractionListener {
        override fun onLike(post: Post) {
            viewModel.likeById(post.id)
        }
        override fun onShare(post: Post) {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, post.content)
                type = "text/plain"
            }

            val chooserIntent = Intent.createChooser(shareIntent, getString(R.string.share_post_via))
            startActivity(chooserIntent)

            viewModel.shareById(post.id)
        }

        override fun onEdit(post: Post) {
            editingPostId = post.id
            binding.content.setText(post.content)
            binding.content.setSelection(binding.content.text.length)
            binding.content.requestFocus()
            showKeyboard(binding.content)
            binding.cancelGroup.visibility = View.VISIBLE
            editPostLauncher.launch(post.content)

        }


        override fun onRemove(post: Post) {
            viewModel.removeById(post.id)
            Toast.makeText(this@MainActivity, "Пост удален", Toast.LENGTH_SHORT).show()
        }

        override fun onAvatarClick(post: Post) {
            Toast.makeText(this@MainActivity, "Профиль: ${post.author}", Toast.LENGTH_SHORT).show()
            viewModel.increaseViews(post.id)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.fab.setOnClickListener {
            editPostLauncher.launch(null)
        }
        val adapter = PostsAdapter(interactionListener)
        binding.list.adapter = adapter

        viewModel.data.observe(this) { posts ->
            adapter.submitList(posts)
        }

        binding.content.addTextChangedListener { text ->
            viewModel.changeContent(text.toString())
        }
        binding.content.addTextChangedListener { text ->
            viewModel.changeContent(text.toString())
        }
        binding.save.setOnClickListener {
            val text = binding.content.text.toString()
            if (text.isBlank()) {
                Toast.makeText(this, "Введите текст поста", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (editingPostId != 0L) {
                viewModel.saveEditedPost(editingPostId, text)
                editingPostId = 0L
            } else {
                viewModel.changeContent(text)
                viewModel.save()
            }
            binding.content.text.clear()
            binding.cancelGroup.visibility = View.GONE
            hideKeyboard(binding.content)
        }

        binding.cancel.setOnClickListener {
            editingPostId = 0L
            binding.content.text.clear()
            binding.cancelGroup.visibility = View.GONE
            hideKeyboard(binding.content)
            viewModel.cancelEdit()
        }
    }
    private fun hideKeyboard(view: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
    private fun showKeyboard(view: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.showSoftInput(view, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
    }
    private val editPostLauncher = registerForActivityResult(EditPostContract()) { result ->
        if (!result.isNullOrBlank()) {
            viewModel.changeContent(result)
            viewModel.save()
        }
    }

}