package com.rocketseat.catsimages

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.util.DebugLogger
import com.rocketseat.catsimages.data.RetrofitClient
import com.rocketseat.catsimages.ui.CatApp
import com.rocketseat.catsimages.ui.theme.CatsImagesTheme

class MainActivity : ComponentActivity(), ImageLoaderFactory {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatsImagesTheme {
                CatApp(modifier = Modifier.fillMaxSize())
            }
        }
    }

    override fun newImageLoader(): ImageLoader {
        Log.d("MainActivity", "Creating newImageLoader with unsafeOkHttpClient and Gif support")
        return ImageLoader.Builder(this)
            .okHttpClient { RetrofitClient.unsafeOkHttpClient }
            .components {
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .logger(DebugLogger())
            .build()
    }
}
