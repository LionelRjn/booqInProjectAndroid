package fr.uge.booqin.api

import android.content.Context
import fr.uge.booqin.api.book.BookService
import fr.uge.booqin.api.book.LoanableBookService
import fr.uge.booqin.api.cart.CartService
import fr.uge.booqin.api.cart.PaymentService
import fr.uge.booqin.api.collection.CollectionService
import fr.uge.booqin.api.collection.SmartCollectionService
import fr.uge.booqin.api.comment.BookCollectionCommentService
import fr.uge.booqin.api.comment.BookCommentService
import fr.uge.booqin.api.loan.BorrowingService
import fr.uge.booqin.api.loan.ShippingLabelService
import fr.uge.booqin.api.follow.SubscribeService
import fr.uge.booqin.api.notification.NotificationService
import fr.uge.booqin.api.search.SearchService
import fr.uge.booqin.api.user.PersistentCookieJar
import fr.uge.booqin.api.user.UserApiService
import fr.uge.booqin.api.vote.BookCollectionCommentVoteService
import fr.uge.booqin.api.vote.BookCollectionVoteService
import fr.uge.booqin.api.vote.BookCommentVoteService
import fr.uge.booqin.api.vote.BookVoteService
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

object RetrofitClient {
    private val json = Json { ignoreUnknownKeys = true }

    private lateinit var cookieJar: PersistentCookieJar
    private lateinit var client: OkHttpClient
    private lateinit var retrofit: Retrofit

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        if (response.code == HTTP_UNAUTHORIZED) {
            GlobalAuthState.triggerUnauthorized()
        }
        response
    }

    fun init(context: Context) {
        cookieJar = PersistentCookieJar(context)

        client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .cookieJar(cookieJar)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl("http://localhost:8080/api/v1/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
    }

    fun clearCookies() {
        if (this::cookieJar.isInitialized) {
            cookieJar.clear()
        }
    }

    fun isAuthenticated(): Boolean {
        return this::cookieJar.isInitialized && cookieJar.isAuthenticated()
    }

    // Access API services
    val bookService: BookService by lazy { retrofit.create(BookService::class.java) }
    val userApiService: UserApiService by lazy { retrofit.create(UserApiService::class.java) }
    val paymentService : PaymentService by lazy { retrofit.create(PaymentService::class.java)}
    val cartService : CartService by lazy { retrofit.create(CartService::class.java)}
    val searchService : SearchService by lazy { retrofit.create(SearchService::class.java)}
    val smartCollectionService : SmartCollectionService by lazy { retrofit.create(SmartCollectionService::class.java)}
    val subscribeService: SubscribeService by lazy { retrofit.create(SubscribeService::class.java) }


    val shippingLabelService : ShippingLabelService by lazy { retrofit.create(ShippingLabelService::class.java)}
    val borrowingService : BorrowingService by lazy { retrofit.create(BorrowingService::class.java)}
    val loanableBookService: LoanableBookService by lazy { retrofit.create(LoanableBookService::class.java) }
    val notificationService: NotificationService by lazy { retrofit.create(NotificationService::class.java) }
    val collectionService: CollectionService by lazy { retrofit.create(CollectionService::class.java) }
    val bookCollectionCommentService: BookCollectionCommentService by lazy { retrofit.create(BookCollectionCommentService::class.java) }
    val bookCommentService: BookCommentService by lazy { retrofit.create(BookCommentService::class.java) }
    val bookCollectionCommentVoteService: BookCollectionCommentVoteService by lazy { retrofit.create(BookCollectionCommentVoteService::class.java) }
    val bookCollectionVoteService: BookCollectionVoteService by lazy { retrofit.create(BookCollectionVoteService::class.java) }
    val bookCommentVoteService: BookCommentVoteService by lazy { retrofit.create(BookCommentVoteService::class.java) }
    val bookVoteService: BookVoteService by lazy { retrofit.create(BookVoteService::class.java) }
}
