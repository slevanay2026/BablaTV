package com.example

import android.app.Application
import android.content.Context
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.AiOrganizerRepository
import com.example.data.ChannelLogoResolver
import com.example.data.LocalPreferencesStore
import com.example.data.XtreamClient
import com.example.update.UpdateCheckWorker
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class BablaTvApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        UpdateCheckWorker.schedule(this)
    }

    val localStore: LocalPreferencesStore by lazy { LocalPreferencesStore(this) }
    val xtreamClient: XtreamClient by lazy { XtreamClient() }
    val aiOrganizer: AiOrganizerRepository by lazy { AiOrganizerRepository() }
    val logoResolver: ChannelLogoResolver by lazy { ChannelLogoResolver() }

    private val logoHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                    )
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(logoHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("channel_logos"))
                    .maxSizeBytes(24L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .allowHardware(true)
            .build()
    }

    companion object {
        @OptIn(coil.annotation.ExperimentalCoilApi::class)
        fun clearLogoCaches(context: Context) {
            runCatching {
                val loader = Coil.imageLoader(context)
                loader.memoryCache?.clear()
                loader.diskCache?.clear()
            }
        }
    }
}
