package ru.yarsu.web.domain.storage

import ru.yarsu.web.domain.FilterParams
import ru.yarsu.web.domain.article.Article
import ru.yarsu.web.domain.article.ArticleCreationParams
import ru.yarsu.web.users.User
import java.time.LocalDateTime
import kotlin.math.ceil

const val INPAGE = 10

class ArticleStorage(articles: List<Article>) {
    private var articlesMap: Map<Int, Article> = articles.associateBy({ it.id }, { it })

    /*!
    Тип: действие
     */
    fun getArticle(id: Int): Article? = getArticleFromStorage(id)

    /*!
    Тип: действие
    Функция по получению статьи из хранилища по её ID
    Оперирует: строение ArticleStorage
     */
    private fun getArticleFromStorage(id: Int): Article? = getValueFromMap(id, articlesMap)

    /*!
    Тип: действие
    Функция по получению всех статей из хранилища
    Оперирует: строение ArticleStorage
     */
    fun getAllArticles() = getAllValuesFromMap(articlesMap)

    /*!
    Тип: действие
    Функция по удалению статьи из хранилища.
    Является обёрткой для removeArticleAndGetStorage()
    Оперирует: строение ArticleStorage
     */
    fun deleteArticle(id: Int) {
        articlesMap = removeArticleAndGetStorage(id, articlesMap)
    }

    /*!
    Функция по удалению статьи из предложенной коллекции.
    Является обёрткой для removeValueFromMap()
    Оперирует: бизнес-логика
     */
    private fun removeArticleAndGetStorage(id: Int, storage: Map<Int, Article>) =
        removeValueFromMap(id, storage)

    /*!
    Тип: действие
    Функция по сортировке и фильтрации статей из хранилища.
    Является обёрткой для sortAndFilterArticles()
    Оперирует: строение ArticleStorage
     */
    fun sortAndFilterArticlesFromStorage(filterParams: FilterParams): List<Article> {
        var result = getAllArticles()
        result = sortAndFilterArticles(result, filterParams)
        return result
    }

    /*!
    Тип: вычисление
    Функция по сортировке и фильтрации предложенной коллекции статей
    Оперирует: ?
     */
    private fun sortAndFilterArticles(articles: List<Article>, filterParams: FilterParams): List<Article> {
        return if (filterParams.error) {
            articles.sortedBy { it.dateAdd }
        } else
            articles
                .filter { filterParams.ageParams.isEmpty() || filterParams.ageParams.contains(it.censorAge) }
                .filter { filterParams.formParams.isEmpty() || filterParams.formParams.contains(it.formArt) }
                .sortedBy(Article::dateAdd)
    }

    /*!
    Тип: действие
    Функция по получению свободного ID среди статей хранилища
    Оперирует: строение ArticleStorage
     */
    private fun newIdForStorage(): Int {
        return newIdForMap(articlesMap)
    }

    /*!
    Тип: действие
    Функция по добавлению объекта Article в хранилище.
    Является обёрткой для addArticleAndGetStorage()
    Оперирует: структура ArticleStorage
     */
    private fun addArticleToStorage(article: Article): Int {
        articlesMap = addArticleAndGetStorage(article, articlesMap)
        return article.id
    }

    /*!
    Тип: действие
    Функция по созданию Article из параметров и добавление его в хранилище
    Оперирует: структура Article, структура ArticleStorage
     */
    fun createAndPushArticle(
        dateTime: LocalDateTime,
        name: String,
        creationParams: ArticleCreationParams,
        annotation: String,
        login: String
    ): Int {
        val id = newIdForStorage()
        val article = createArticle(dateTime, name, creationParams, annotation, id, login)
        return addArticleToStorage(article)
    }

    /*!
    Тип: вычисление, конструктор
    Функция по созданию объекта класса Article из параметров
    Оперирует: структура Article
     */
    private fun createArticle(
        dateTime: LocalDateTime,
        name: String,
        creationParams: ArticleCreationParams,
        annotation: String,
        id: Int,
        login: String
    ) =
        Article(
            dateTime,
            name,
            creationParams.age,
            creationParams.form,
            emptyList(),
            creationParams.genre,
            annotation,
            emptyList(),
            id,
            login,
        )

    /*!
    Тип: действие (вызывает действие)
    Функция по обновлению существующей статьи и сохранению её в хранилище.
    */
    fun updateArticleAndPush(
        originalArticle: Article,
        newName: String,
        creationParams: ArticleCreationParams,
        annotation: String,
        login: String,
        tags: List<Int>,
        chapters: List<Int>
    ): Int {
        val updatedArticle = createCopyOfArticle(
            article = originalArticle,
            newName = newName,
            creationParams = creationParams,
            annotation = annotation,
            login = login,
            tags = tags,
            chapters = chapters
        )
        return addArticleToStorage(updatedArticle)
    }

    /*!
    Тип: вычисление
    Функция по созданию копии Article с обновлёнными данными
    Оперирует: строение Article
     */
    private fun createCopyOfArticle(
        article: Article,
        newName: String = article.nameArt,
        creationParams: ArticleCreationParams = ArticleCreationParams(article.censorAge, article.formArt, article.genre),
        annotation: String = article.annotation,
        login: String = article.user,
        tags: List<Int> = article.tagsArt,
        chapters: List<Int> = article.chapters
    ): Article {
        return article.copy(
            nameArt = newName,
            censorAge = creationParams.age,
            formArt = creationParams.form,
            genre = creationParams.genre,
            annotation = annotation,
            user = login,
            tagsArt = tags,
            chapters = chapters
        )
    }

    /*!
    Тип: вычисление
    Функция по добавлению объекта Article в предложенную коллекцию.
    Является обёрткой для addValueToMap()
    Оперирует: ?
     */
    private fun addArticleAndGetStorage(article: Article, storage: Map<Int, Article>) =
        addValueToMap(article.id, article, storage)

    /*!
    Тип: вычисление
    Функция по расчёту количества страниц для предложенной коллекции
    Оперирует: бизнес-логика
     */
    fun pageAmount(articles: List<Article>): Int {
        return getPageAmount(INPAGE, articles)
    }

    /*!
    Тип: вычисление
    Функция по получению списка статей по заданному номеру страницы из предложенной коллекции.
    Является оболочкой valuesByPage()
    Оперирует: бизнес-логика
     */
    fun articlesByPageNumber(
        pageNumber: Int,
        articles: List<Article>,
    ): List<Article> {
        return valuesByPage(pageNumber, articles)
    }
}
