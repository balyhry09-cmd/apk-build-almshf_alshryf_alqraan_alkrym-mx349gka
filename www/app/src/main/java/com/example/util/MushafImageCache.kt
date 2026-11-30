package com.example.util

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.MushafPageImageUrls

/**
 * Persistent on-device ImageLoader & prefetcher for Mushaf PNG/WebP pages
 * (both Standard and Colored Tajweed) stored in filesDir so Android never
 * evicts cached Quran pages offline.
 */
object MushafImageCache {

    @Volatile
    private var sharedLoader: ImageLoader? = null

    fun getImageLoader(context: Context): ImageLoader {
        return sharedLoader ?: synchronized(this) {
            sharedLoader ?: buildLoader(context.applicationContext).also { sharedLoader = it }
        }
    }

    private fun buildLoader(appContext: Context): ImageLoader {
        val cacheDir = appContext.filesDir.resolve("mushaf_image_cache")
        return ImageLoader.Builder(appContext)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(0.22)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir)
                    .maxSizeBytes(280L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(false)
            .build()
    }

    fun prefetchPageImage(
        context: Context,
        pageNumber: Int,
        tajweedEnabled: Boolean
    ) {
        val appContext = context.applicationContext
        val loader = getImageLoader(appContext)
        val primaryUrl = MushafPageImageUrls
            .candidatesForPage(pageNumber, tajweedEnabled)
            .firstOrNull() ?: return

        val request = ImageRequest.Builder(appContext)
            .data(primaryUrl)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .build()
        loader.enqueue(request)
    }
}
