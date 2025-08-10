package com.example.crypto.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crypto.data.CryptoSearchItem
import com.example.crypto.viewmodel.CryptoViewModel
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    viewModel: CryptoViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusRequester = remember { FocusRequester() }
    
    Column(modifier = modifier) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp) // Reduced vertical padding, increased horizontal padding
                .heightIn(min = 56.dp, max = 64.dp), // Added height constraints for better sizing
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.95f)
            )
        ) {
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.searchCryptos(it) },
                onSearch = { viewModel.searchCryptos(it) },
                active = false,
                onActiveChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp) // Added internal padding for better sizing
                    .heightIn(min = 48.dp, max = 56.dp) // Added height constraints for the search bar itself
                    .focusRequester(focusRequester),
                placeholder = { 
                    Text(
                        "🔍 Search cryptocurrencies...",
                        color = Color(0xFF718096),
                        fontSize = 14.sp // Reduced font size for better fit
                    ) 
                },
                leadingIcon = { 
                    Icon(
                        Icons.Default.Search, 
                        contentDescription = "Search",
                        tint = Color(0xFF667eea),
                        modifier = Modifier.size(20.dp) // Reduced icon size
                    ) 
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.clearSearch() },
                            modifier = Modifier
                                .size(32.dp) // Fixed size for the clear button
                                .background(
                                    color = Color(0xFFf56565).copy(alpha = 0.1f),
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Clear, 
                                contentDescription = "Clear search",
                                tint = Color(0xFFf56565),
                                modifier = Modifier.size(16.dp) // Reduced icon size
                            )
                        }
                    }
                },
                colors = SearchBarDefaults.colors(
                    containerColor = Color.Transparent,
                    dividerColor = Color.Transparent
                )
            ) {}
        }
        
        // Search results - only show when there's a query and results
        AnimatedVisibility(
            visible = uiState.searchQuery.isNotEmpty() && uiState.searchResults.isNotEmpty(),
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp), // Match the search bar horizontal padding
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                )
            ) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    items(uiState.searchResults) { searchItem ->
                        SearchResultItem(
                            item = searchItem,
                            onClick = {
                                // Handle item selection - select the crypto from search
                                viewModel.selectCryptoFromSearch(searchItem)
                            }
                        )
                    }
                }
            }
        }
        
        // Search error
        uiState.searchError?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp), // Match the search bar horizontal padding
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFfed7d7).copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚠️",
                        fontSize = 20.sp
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = error,
                        color = Color(0xFFc53030),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
fun SearchResultItem(
    item: CryptoSearchItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Crypto logo without background/border
            AsyncImage(
                model = item.thumb,
                contentDescription = "${item.name} icon",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1a202c)
                )

                Text(
                    text = "Rank: #${item.marketCapRank}",
                    fontSize = 13.sp,
                    color = Color(0xFF718096),
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = Color(0xFF667eea).copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                    contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "→",
                    fontSize = 16.sp,
                    color = Color(0xFF667eea),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
