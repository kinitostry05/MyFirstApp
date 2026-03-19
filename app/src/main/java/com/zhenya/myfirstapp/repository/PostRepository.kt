package com.zhenya.myfirstapp.repository
import androidx.lifecycle.LiveData
import com.zhenya.myfirstapp.dto.Post

interface PostRepository {
    // Возвращает LiveData, на которую можно подписаться
    fun get(): LiveData<Post>

    // Лайк/дизлайк
    fun like()

    // Репост (увеличение счетчика)
    fun share()

    // Изменение просмотров (может пригодиться позже)
    fun increaseViews()

}