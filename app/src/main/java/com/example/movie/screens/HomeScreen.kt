package com.example.movie.screens


import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cases
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.movie.Screens
import com.example.movie.auth.CineSphereDarkColors
import com.example.movie.auth.SessionManager
import com.example.movie.community.CommRepo
import com.example.movie.community.CommVMFac
import com.example.movie.community.CommViewModel
import com.example.movie.community.GetAllSurveysState
import com.example.movie.components.GenreHorizontalList
import com.example.movie.components.MovieVerticalList
import com.example.movie.components.RecentSurveyCard
import com.example.movie.movie.GetGenreState
import com.example.movie.movie.GetPopularMoviesState
import com.example.movie.movie.Movie
import com.example.movie.movie.MovieRepo
import com.example.movie.movie.MovieVM
import com.example.movie.movie.MovieVMFac
import com.example.movie.movie.PopularMovie
import com.example.movie.room.CacheRepo
import com.example.movie.room.CacheViewModel
import com.example.movie.room.CacheVmFac
import com.example.movie.room.DatabaseProvider
import com.example.movie.room.GenreEntity
import com.example.movie.room.GetCacheGenreState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    mainNavController: NavController,
    onLogout: () -> Unit
) {


    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val viewModel: MovieVM = viewModel(

        factory = MovieVMFac(MovieRepo(SessionManager(mainNavController.context)))
    )

    val getGenreState by viewModel.genreState.collectAsState()

    val popularMoviesState by viewModel.popularMoviesState.collectAsState()

    val context = LocalContext.current

    // Now LocalContext.current works because you are inside a Composable!
    val cacheViewModel: CacheViewModel = viewModel(
        factory = CacheVmFac(
            repository = CacheRepo(
                genreDao = DatabaseProvider.getDatabase(context).genreDao()
                ,movieDao = DatabaseProvider.getDatabase(context).movieDao()
            )
        )
    )

    val sessionManager=SessionManager(context)

    val country=sessionManager.getCountry()

    val commViewModel: CommViewModel= viewModel(
        factory = CommVMFac(
            repository = CommRepo(
                sessionManager = SessionManager(context)
            )
        )
    )



    val getAllSurveysState by commViewModel.getAllSurveysState.collectAsState()



    val genreState by cacheViewModel.getGenre.collectAsState()


    LaunchedEffect(Unit) {


        commViewModel.get_all_surveys()
        viewModel.get_genres()
        viewModel.get_popular_movies()

    }



    when(val state=genreState){
        is GetCacheGenreState.Loading -> {
            CircularProgressIndicator()
        }

        is GetCacheGenreState.Success -> {
            val genres = state.data

            if(genres.isEmpty()){
                LaunchedEffect(Unit) {
                    viewModel.get_genres()
                }
            }
        }
        is GetCacheGenreState.Error -> {
            Text(text = state.message)
        }
        else -> {

        }
    }







    val scope = rememberCoroutineScope()



    MaterialTheme(colorScheme = CineSphereDarkColors) {
        val colors = MaterialTheme.colorScheme
        ModalNavigationDrawer(

            drawerState = drawerState,
            drawerContent = {
                val colors = MaterialTheme.colorScheme

                ModalDrawerSheet(
                    modifier = Modifier.width(240.dp),
                    drawerContainerColor = Color.White
                ) {
                    // Header spacing (or add a DrawerHeader here)
                    Spacer(modifier = Modifier.height(16.dp))

                    NavigationDrawerItem(
                        label = {
                            Text(
                                "Saved Movies",
                                color = Color.Black
                            )
                        },
                        selected = false,

                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.White,
                            selectedContainerColor = Color(0xFFE0E0E0), // Light gray when selected
                            unselectedTextColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color.Black,
                            selectedIconColor = Color.Black
                        ),
                        onClick = {
                            mainNavController.navigate(Screens.OfflineSavedMoviesScreen.route)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )


                    NavigationDrawerItem(
                        label = {
                            Text(
                                "My Surveys",
                                color = Color.Black
                            )
                        },
                        selected = false,

                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.White,
                            selectedContainerColor = Color(0xFFE0E0E0), // Light gray when selected
                            unselectedTextColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color.Black,
                            selectedIconColor = Color.Black
                        ),
                        onClick = {
                            mainNavController.navigate("my_surveys")
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = {
                            Text(
                                "Plant Catalog",
                                color = Color.Black
                            )
                        },
                        selected = false,

                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.White,
                            selectedContainerColor = Color(0xFFE0E0E0), // Light gray when selected
                            unselectedTextColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color.Black,
                            selectedIconColor = Color.Black
                        ),
                        onClick = {
                            //mainNavController.navigate(Screens.PlantCatalogScreen.route)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    NavigationDrawerItem(
                        label = {
                            Text(
                                "Logout",
                                color = Color.Red
                            )
                        },
                        selected = false,

                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.White,
                            selectedContainerColor = Color(0xFFE0E0E0), // Light gray when selected
                            unselectedTextColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color.Black,
                            selectedIconColor = Color.Black
                        ),

                        onClick = {
                            sessionManager.logout()

                            mainNavController.navigate(Screens.Login.route)

                            Toast.makeText(context, "Logged Out", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    // Push the close button to the bottom of the drawer
                    Spacer(modifier = Modifier.weight(1f))

                    NavigationDrawerItem(
                        label = {
                            Text(
                                "Close",
                                color = Color.Black
                            )
                        },

                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.White,
                            selectedContainerColor = Color(0xFFE0E0E0), // Light gray when selected
                            unselectedTextColor = Color.Black,
                            selectedTextColor = Color.Black,
                            unselectedIconColor = Color.Black,
                            selectedIconColor = Color.Black
                        ),
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,



                topBar = {
                    TopAppBar(
                        modifier = Modifier.heightIn(min = 56.dp),
                        title = { Text("HomeScreen") },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch { drawerState.open() }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open navigation drawer"
                                )
                            }
                        },

                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colors.surface,
                            titleContentColor = colors.onSurface,
                            navigationIconContentColor = colors.onSurface,
                            actionIconContentColor = colors.onSurface
                        ),
                        actions = {
                            IconButton(onClick = { mainNavController.navigate("all_users") }) {
                                Icon(
                                    imageVector = Icons.Default.Message,
                                    contentDescription = "Messages"
                                )
                            }

                            IconButton(
                                onClick = {
                                    mainNavController.navigate("movie_review")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Notifications"
                                )
                            }
                        }
                    )
                },

                ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(innerPadding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {


                    when (val state = getAllSurveysState) {
                        is GetAllSurveysState.Loading -> {
                            item { CircularProgressIndicator() }
                        }

                        is GetAllSurveysState.Success -> {

                            item {
                                RecentSurveyCard(
                                    survey = state.data.data[0],
                                    onClick = {
                                        mainNavController.navigate("survey_details/${state.data.data[0].id}")

                                    }
                                )
                            }

                        }

                        is GetAllSurveysState.Error -> {
                            item { Text(text = state.message) }
                        }

                        else -> {

                        }
                    }

                    item {
                        Text(
                            "Categories",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {

                        when (val state = getGenreState) {

                            is GetGenreState.Loading -> {
                                CircularProgressIndicator()
                            }

                            is GetGenreState.Success -> {

                                val genres = state.data

                                val genreEntities = genres.genres.map { movieGenre ->
                                    GenreEntity(
                                        id = movieGenre.id,
                                        name = movieGenre.name
                                    )
                                }

                                // 2. Pass the converted list to your cache ViewModel
                                cacheViewModel.insertGenres(genreEntities)


                                GenreHorizontalList(
                                    mainNavController,
                                    genres = genres,

                                    onGenreClick = {
                                        // Handle genre click here
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            is GetGenreState.Error -> {
                                Text(text = state.message)
                            }

                            else -> {

                            }


                        }
                    }



                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Section Title
                            Text(
                                text = "Popular Movies",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // View All Action Button
                            TextButton(
                                onClick = { mainNavController.navigate(Screens.MovieGridScreen.route) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        CountryPreferenceButtonRow(
                            selectedCountryCode = country,

                            onApplyCountryPreference = { code ->
                                viewModel.get_filter_movies(
                                    with_origin_country = code
                                )

                                Log.d("cc", code)
                            },

                            onResetPreference = {
                                // Handle preference reset
                            }
                        )

                        when (val state = popularMoviesState) {
                            is GetPopularMoviesState.Loading -> {
                                CircularProgressIndicator()
                            }

                            is GetPopularMoviesState.Success -> {
                                val movies = state.data
                                MovieVerticalList(
                                    mainNavController,
                                    movies = movies.results.take(6),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            is GetPopularMoviesState.Error -> {
                                Text(text = state.message)
                            }

                            else -> {

                            }
                        }
                    }


                }


            }


        }
    }

}

@Composable
fun CountryPreferenceButtonRow(
    selectedCountryCode: String?,
    onApplyCountryPreference: (String) -> Unit,
    onResetPreference: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = !selectedCountryCode.isNullOrBlank()
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 3.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onResetPreference,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = "Reset")
        }

        Button(
            onClick = {
                selectedCountryCode?.let { code ->
                    onApplyCountryPreference(code)
                }
            },
            enabled = enabled,
            modifier = Modifier.weight(2f)
        ) {
            Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (!selectedCountryCode.isNullOrBlank()) {
                    "Apply Country ($selectedCountryCode)"
                } else {
                    "Apply Country Preference"
                }
            )
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    HomeScreen(mainNavController = NavController(LocalContext.current)) {}
}


