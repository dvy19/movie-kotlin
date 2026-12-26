package com.example.movie

import ChatScreen
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movie.Screens.MovieDetailScreen
import com.example.movie.screens.post.AddPostScreen
import com.example.movie.screens.AddReviewScreen
import com.example.movie.screens.AllUsersScreen
import com.example.movie.screens.CreateGroupScreen
import com.example.movie.screens.GroupDetailScreen
import com.example.movie.screens.HomeScreen
import com.example.movie.screens.MovieDetailScreen
import com.example.movie.screens.post.MovieFeedScreen
import com.example.movie.screens.MovieFilterState
import com.example.movie.screens.MovieGridScreen
import com.example.movie.screens.MovieReviewScreen
import com.example.movie.screens.MovieSearchScreenState
import com.example.movie.screens.MoviesByGenre
import com.example.movie.screens.MySurveyScreen
import com.example.movie.screens.OfflineSavedMovieScreen
import com.example.movie.screens.PersonDetailScreen
import com.example.movie.screens.ProfileScreen
import com.example.movie.screens.SearchGroupScreen
import com.example.movie.screens.Settings
import com.example.movie.screens.SurveyDetailScreen
import com.example.movie.screens.UserChatScreen

@Composable
fun MainScreen(
    rootNavController: NavController,
    innerPadding: PaddingValues,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val mainNavController = rememberNavController()

    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarScreens = listOf(
        Screens.HomeScreen.route,
        Screens.ProfileScreen.route,
        Screens.MovieFeedScreen.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarScreens) {
                BottomNav(mainNavController)
            }
        }

    ) { paddingValues ->
        NavHost(
            modifier = Modifier.padding(paddingValues),
            navController = mainNavController,
            startDestination = Screens.HomeScreen.route
        ) {

            composable(Screens.HomeScreen.route) {
                HomeScreen(
                    mainNavController,
                    onLogout = onLogout
                )
            }

            composable(
                route = "user_chat_screen/{recipientId}",
                arguments = listOf(
                    navArgument("recipientId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getString("recipientId")

                UserChatScreen(
                    mainNavController = mainNavController,
                    recipientId = id
                )
            }

            composable(Screens.MovieGridScreen.route){
                MovieGridScreen(

                    mainNavController = mainNavController,
                    currentFilter = MovieFilterState(),
                    onApplyFilters = {},
                    onResetFilters = {}
                )
            }


            composable(
                route = "movies_by_genre/{genre_id}",
                arguments = listOf(
                    navArgument("genre_id") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getString("genre_id")

                MoviesByGenre(
                    genre_id = id,
                    mainNavController = mainNavController,
                    currentFilter = MovieFilterState(),
                    onApplyFilters = {},
                    onResetFilters = {}

                )
            }

            composable(
                route = "add_review/{movieTitle}/{movieId}",
                arguments = listOf(
                    navArgument("movieTitle") {
                        type = NavType.StringType
                    },
                    navArgument("movieId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val movieTitle = backStackEntry.arguments?.getString("movieTitle")
                val id = backStackEntry.arguments?.getInt("movieId") ?: 0


                AddReviewScreen(
                    mainNavController,
                    movie_id = id,
                    movieTitle = movieTitle.toString(),
                    onNavigateBack = { mainNavController.popBackStack() },
                    onSubmitReview = {}
                    //onNavigateBack = { mainNavController.popBackStack() },
                    //onSubmitReview = {}

                )
            }

            composable(Screens.Settings.route){
                Settings(
                    mainNavController,
                    onLogoutConfirm = onLogout,
                    onDeleteProfileConfirm = onAccountDeleted
                )

            }

            composable(Screens.OfflineSavedMoviesScreen.route){
                OfflineSavedMovieScreen(
                    mainNavController
                )
            }

            composable(Screens.MovieReviewScreen.route){
                MovieReviewScreen(
                    mainNavController,
                    state = MovieSearchScreenState(),
                    onQueryChange = {},
                    onSearchSubmit = {},
                    onClearQuery = {}
                )
            }




            composable(
                route = "survey_details/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getInt("id")

                SurveyDetailScreen(
                    id,
                    mainNavController,

                )


            }

            composable(Screens.CreateGroupScreen.route){
                CreateGroupScreen(
                    mainNavController,
                    isSubmitting = false,
                    errorMessage = null,
                    onBackClick = { mainNavController.popBackStack() },
                    //onCreateGroup = { title, description, iconUri ->
                        )
            }

            composable(Screens.SearchGroupScreen.route){
                SearchGroupScreen(
                    mainNavController
                )
            }

            composable(
                route = MovieDetailScreen.route,
                arguments = listOf(
                    navArgument("movie_id") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getString("movie_id")

                MovieDetailScreen(
                    mainNavController = mainNavController,
                    movie_id = id
                )
            }

            composable(
                route ="other_person/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getInt("id")

                PersonDetailScreen(
                    mainNavController,
                    id
                )
            }

            composable("my_surveys"){
                MySurveyScreen(
                    mainNavController
                )
            }

            composable(
                route = "group_details/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getInt("id")

                GroupDetailScreen(
                    mainNavController,
                    id
                )
            }



            composable(Screens.ChatScreen.route) {
                ChatScreen(
                    mainNavController,
                    communities = emptyList(),
                    chats = emptyList(),
                    onCommunityClick = { },
                    onChatClick = { },
                    onViewAllChatsClick = { }
                )


            }

            composable(Screens.MovieFeedScreen.route){
                MovieFeedScreen(
                    mainNavController,

                    onNewPostClick = { mainNavController.navigate(Screens.AddPostScreen.route)}
                )
            }

            composable(Screens.ProfileScreen.route){
                ProfileScreen(

                    onSettingsClick = { mainNavController.navigate("settings")},
                    mainNavController
                )
            }


            composable(Screens.AllUsersScreen.route){
                AllUsersScreen(
                    mainNavController,
                )
            }

            composable(Screens.AddPostScreen.route) {
                AddPostScreen(
                    mainNavController=mainNavController,
                    onNavigateBack = { mainNavController.popBackStack() },
                )
            }


        }
    }
}