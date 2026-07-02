package com.rocketseat.catsimages.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.rocketseat.catsimages.data.CatImage
import com.rocketseat.catsimages.data.RetrofitClient
import coil.ImageLoader


@Composable
fun CatApp(modifier: Modifier = Modifier) {
    val catViewModel: CatViewModel = viewModel()

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Cats Images 🐾",
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = catViewModel.catUiState) {
                is CatUiState.Loading -> LoadingScreen()
                is CatUiState.Success -> CatGridScreen(
                    cats = state.cats,
                    isLoadingMore = state.isLoadingMore,
                    onLoadMore = { catViewModel.loadMoreCats() }
                )
                is CatUiState.Error -> ErrorScreen(
                    message = state.message,
                    retryAction = catViewModel::getCatImages
                )
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun ErrorScreen(message: String, retryAction: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Oops! $message",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.error
        )
        Button(
            onClick = retryAction,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("Tentar Novamente", color = MaterialTheme.colorScheme.onSecondary)
        }
    }
}

@Composable
fun CatGridScreen(
    cats: List<CatImage>,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current

    val customImageLoader = remember {
        ImageLoader.Builder(context)
            .okHttpClient { RetrofitClient.unsafeOkHttpClient }
            .build()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        itemsIndexed(cats, key = { _, cat -> cat.id }) { index, cat ->
            if (index == cats.size - 1) {
                LaunchedEffect(key1 = true) {
                    onLoadMore()
                }
            }
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                AsyncImage(
                    model = cat.imageUrl,
                    imageLoader = customImageLoader,
                    contentDescription = "Imagem de um gato fofo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

    }
}