package com.zhenya.myfirstapp.adapter
import android.view.View
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.zhenya.myfirstapp.databinding.CardPostBinding
import com.zhenya.myfirstapp.dto.Post
import com.zhenya.myfirstapp.util.FormatUtils
import java.text.DecimalFormat
import com.zhenya.myfirstapp.R

class PostViewHolder(
    private val binding: CardPostBinding,
    private val listener: OnPostInteractionListener
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(post: Post) {
        binding.apply {
            author.text = post.author
            published.text = post.published
            content.text = post.content

            // Для кнопки лайка используем isChecked и текст
            like.isChecked = post.likedByMe
            like.text = FormatUtils.formatCount(post.likes)

            // Для репоста и просмотров - только текст
            share.text = FormatUtils.formatCount(post.shares)
            views.text = FormatUtils.formatCount(post.views)

            // Обработчики кликов
            like.setOnClickListener {
                listener.onLike(post)
            }

            share.setOnClickListener {
                listener.onShare(post)
            }

            avatar.setOnClickListener {
                listener.onAvatarClick(post)
            }

            menu.setOnClickListener { view ->
                showPopupMenu(view, post)
            }
        }
    }


    private fun showPopupMenu(anchor: View, post: Post) {
        PopupMenu(anchor.context, anchor).apply {
            // Загружаем меню из ресурса
            inflate(R.menu.post_menu)

            // Обрабатываем выбор пунктов
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.edit -> {
                        listener.onEdit(post)
                        true
                    }
                    R.id.remove -> {
                        listener.onRemove(post)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }
}

