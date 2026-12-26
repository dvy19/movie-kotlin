package com.example.movie.community

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movie.movie.PopularMovie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody


sealed class AddPostState{
    object Idle : AddPostState()
    object Loading : AddPostState()
    data class Success(val data: CreatePostResponse) : AddPostState()
    data class Error(val message: String) : AddPostState()
}

sealed class GetAllPostsState{
    object Idle : GetAllPostsState()
    object Loading : GetAllPostsState()
    data class Success(val data: PostResponse) : GetAllPostsState()
    data class Error(val message: String) : GetAllPostsState()
}

sealed class GetMyPostsState{
    object Idle : GetMyPostsState()
    object Loading : GetMyPostsState()
    data class Success(val data: List<Post>) : GetMyPostsState()
    data class Error(val message: String) : GetMyPostsState()
}

sealed class GetAllSurveysState {
    object Idle : GetAllSurveysState()
    object Loading : GetAllSurveysState()
    data class Success(val data: AllSurveyResponse) : GetAllSurveysState()
    data class Error(val message: String) : GetAllSurveysState()
}

sealed class GetSingleSurveyState{
    object Idle : GetSingleSurveyState()
    object Loading : GetSingleSurveyState()
    data class Success(val data: SingleSurveyResponse) : GetSingleSurveyState()
    data class Error(val message: String) : GetSingleSurveyState()
}


sealed class UserSurveyResponseState{
    object Idle : UserSurveyResponseState()
    object Loading : UserSurveyResponseState()
    data class Success(val data: List<UserSurveyResponse>) : UserSurveyResponseState()
    data class Error(val message: String) : UserSurveyResponseState()
}

sealed class LikePostState{
    object Idle : LikePostState()
    object Loading : LikePostState()
    data class Success(val data: LikeResponse) : LikePostState()
    data class Error(val message: String) : LikePostState()
}

sealed class CreateChatRoomState{
    object Idle : CreateChatRoomState()
    object Loading : CreateChatRoomState()
    data class Success(val data: CreateRoomRes) : CreateChatRoomState()
    data class Error(val message: String) : CreateChatRoomState()
}

sealed class GetChatRoomState{

    object Idle: GetChatRoomState()
    object Loading: GetChatRoomState()
    data class Success(val data: List<InboxRes>): GetChatRoomState()
    data class Error(val message: String): GetChatRoomState()
}

sealed class JoinGroupState{
    object Idle : JoinGroupState()
    object Loading : JoinGroupState()
    data class Success(val data: JoinGroupRes) : JoinGroupState()
    data class Error(val message: String) : JoinGroupState()
}

sealed class GetSingleGroupState{
    object Idle : GetSingleGroupState()
    object Loading : GetSingleGroupState()
    data class Success(val data: Group) : GetSingleGroupState()
    data class Error(val message: String) : GetSingleGroupState()
}

sealed class CreateGroupState{
    object Idle : CreateGroupState()
    object Loading : CreateGroupState()
    data class Success(val data: CreateGroupRes) : CreateGroupState()
    data class Error(val message: String) : CreateGroupState()
}

sealed class GetGroupsState{
    object Idle : GetGroupsState()
    object Loading : GetGroupsState()
    data class Success(val data: List<Group>) : GetGroupsState()
    data class Error(val message: String) : GetGroupsState()
}

sealed class SearchGroupState{
    object Idle : SearchGroupState()
    object Loading : SearchGroupState()
    data class Success(val data: List<Group>) : SearchGroupState()
    data class Error(val message: String) : SearchGroupState()
}

sealed class GetMyGroupState{
    object Idle : GetMyGroupState()
    object Loading : GetMyGroupState()
    data class Success(val data: List<Group>) : GetMyGroupState()
    data class Error(val message: String) : GetMyGroupState()
}

sealed class GetMySurveysState{
    object Idle : GetMySurveysState()
    object Loading : GetMySurveysState()
    data class Success(val data: List<UserAttendedSurvey>) : GetMySurveysState()
    data class Error(val message: String) : GetMySurveysState()
}


sealed class GetPersonPosts{
    object Idle : GetPersonPosts()
    object Loading : GetPersonPosts()
    data class Success(val data: PostResponse) : GetPersonPosts()
    data class Error(val message: String) : GetPersonPosts()
}
class CommViewModel(
    private val repo: CommRepo
) : ViewModel() {


    private val _addPostState = MutableStateFlow<AddPostState>(AddPostState.Idle)
    val addPostState = _addPostState.asStateFlow()

    private val _getAllPostsState = MutableStateFlow<GetAllPostsState>(GetAllPostsState.Idle)
    val getAllPostsState = _getAllPostsState.asStateFlow()

    private val _getMyPostsState = MutableStateFlow<GetMyPostsState>(GetMyPostsState.Idle)
    val getMyPostsState = _getMyPostsState.asStateFlow()


    private val _getAllSurveysState = MutableStateFlow<GetAllSurveysState>(GetAllSurveysState.Idle)
    val getAllSurveysState = _getAllSurveysState.asStateFlow()

    private val _userSurveyResponseState = MutableStateFlow<UserSurveyResponseState>(UserSurveyResponseState.Idle)
    val userSurveyResponseState = _userSurveyResponseState.asStateFlow()

    private val _likePostState = MutableStateFlow<LikePostState>(LikePostState.Idle)
    val likePostState: StateFlow<LikePostState> = _likePostState.asStateFlow()

    private val _createChatRoomState = MutableStateFlow<CreateChatRoomState>(CreateChatRoomState.Idle)
    val createChatRoomState: StateFlow<CreateChatRoomState> = _createChatRoomState.asStateFlow()

    private val _getChatRoomsState = MutableStateFlow<GetChatRoomState>(GetChatRoomState.Idle)
    val getChatRoomsState: StateFlow<GetChatRoomState> = _getChatRoomsState.asStateFlow()

    private val _getSingleSurveyState = MutableStateFlow<GetSingleSurveyState>(GetSingleSurveyState.Idle)
    val getSingleSurveyState = _getSingleSurveyState.asStateFlow()

    private val _createGroupState = MutableStateFlow<CreateGroupState>(CreateGroupState.Idle)
    val createGroupState = _createGroupState.asStateFlow()

    private val _getGroupsState = MutableStateFlow<GetGroupsState>(GetGroupsState.Idle)
    val getGroupsState = _getGroupsState.asStateFlow()

    private val _joinGroupState = MutableStateFlow<JoinGroupState>(JoinGroupState.Idle)
    val joinGroupState = _joinGroupState.asStateFlow()

    private val _searchGroupState = MutableStateFlow<SearchGroupState>(SearchGroupState.Idle)
    val searchGroupState = _searchGroupState.asStateFlow()

    private val _getMyGroupState = MutableStateFlow<GetMyGroupState>(GetMyGroupState.Idle)
    val getMyGroupState = _getMyGroupState.asStateFlow()

    private val _getSingleGroupState = MutableStateFlow<GetSingleGroupState>(GetSingleGroupState.Idle)
    val getSingleGroupState = _getSingleGroupState.asStateFlow()

    private val _getMySurveys=MutableStateFlow<GetMySurveysState>(GetMySurveysState.Idle)
    val getMySurveyState = _getMySurveys.asStateFlow()

    private val _getPersonPosts=MutableStateFlow<GetPersonPosts>(GetPersonPosts.Idle)
    val getPersonPostsState = _getPersonPosts.asStateFlow()




    fun get_my_surveys(){
        _getMySurveys.value = GetMySurveysState.Loading

        viewModelScope.launch {
            try {
                val response = repo.getMySurveys()
                Log.d("response",response.toString())
                Log.d("response",response.body().toString())
                Log.d("response",response.isSuccessful.toString())
                Log.d("response",response.code().toString())

                if (response.isSuccessful) {
                    response.body()?.let {
                        _getMySurveys.value = GetMySurveysState.Success(it)
                    } ?: throw Exception("Response body is null")
                    } else {
                    throw Exception("Failed to fetch data")
                }
            }
            catch (e: Exception) {
                _getMySurveys.value = GetMySurveysState.Error(e.message ?: "An error occurred")
            }
        }
    }






    fun get_groups(){
        _getGroupsState.value = GetGroupsState.Loading

        viewModelScope.launch {
            try{
                val response = repo.getGroups()
                if (response.isSuccessful) {
                    response.body()?.let {
                        _getGroupsState.value = GetGroupsState.Success(it)
                    } ?: throw Exception("Response body is null")
                    } else {
                    throw Exception("Failed to fetch data")
                }
            }
            catch (e: Exception) {
                _getGroupsState.value = GetGroupsState.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun create_group(
        name:String,
        description:String,
        icon: MultipartBody.Part?
    ){
        Log.d("create group","view model called")
        _createGroupState.value = CreateGroupState.Loading

        viewModelScope.launch {
            Log.d("CreateGroup", "2. Coroutine started")
            try {
                Log.d("CreateGroup", "3. Calling repository")

                val response = repo.createGroup(
                    name=name,
                    description=description,
                    icon=icon
                )
                Log.d("CreateGroup", "4. Repository returned")


                Log.d("create group",response.toString())
                Log.d("create grpup",response.body().toString())
                Log.d("create grpup",response.isSuccessful.toString())
                Log.d("create grpup",response.code().toString())

                if (response.isSuccessful) {
                    response.body()?.let {
                        _createGroupState.value = CreateGroupState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")
                }
            } catch (e: Exception) {
                _createGroupState.value = CreateGroupState.Error(e.message ?: "An error occurred")
                }
        }
    }

    fun getGroup(id:Int){
        _getSingleGroupState.value = GetSingleGroupState.Loading
        viewModelScope.launch {
            try {
                val response = repo.getGroup(id)

                if (response.isSuccessful) {
                    response.body()?.let {
                        _getSingleGroupState.value = GetSingleGroupState.Success(it)
                    } ?: throw Exception("Response body is null")
                    } else {
                    throw Exception("Failed to fetch data")
                }
            }
            catch (e: Exception) {
                _getSingleGroupState.value = GetSingleGroupState.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun searchGroup(search: String){

        _searchGroupState.value = SearchGroupState.Loading
        viewModelScope.launch {
            try{
                val response = repo.searchGroup(search)

                Log.d("response",response.toString())
                Log.d("response",response.body().toString())
                Log.d("response",response.isSuccessful.toString())
                Log.d("response",response.code().toString())

                if (response.isSuccessful) {
                    response.body()?.let {
                        _searchGroupState.value = SearchGroupState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")
                }
            }
            catch (e: Exception) {
                _searchGroupState.value = SearchGroupState.Error(e.message ?: "An error occurred")
                }
        }
    }

    fun joinGroup(req: JoinGroupReq){
        _joinGroupState.value = JoinGroupState.Loading

        viewModelScope.launch {
            try {
                val response = repo.joinGroup(req)
                if (response.isSuccessful) {
                    response.body()?.let {
                        _joinGroupState.value = JoinGroupState.Success(it)
                    } ?: throw Exception("Response body is null")
                    } else {
                    throw Exception("Failed to fetch data")
                }
            }
            catch (e: Exception) {
                _joinGroupState.value = JoinGroupState.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun getMyGroups(){
        _getMyGroupState.value = GetMyGroupState.Loading

        viewModelScope.launch {
            try {
                val response = repo.myGroups()

                if (response.isSuccessful) {
                    response.body()?.let {
                        _getMyGroupState.value = GetMyGroupState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")

                }
                }
            catch (e: Exception) {
                _getMyGroupState.value = GetMyGroupState.Error(e.message ?: "An error occurred")
            }
        }
    }


    fun get_single_survey(id: Int){
        _getSingleSurveyState.value = GetSingleSurveyState.Loading
        viewModelScope.launch {
            try {
                val response = repo.getSingleSurvey(
                    id = id
                )
                if (response.isSuccessful) {
                    response.body()?.let {
                        _getSingleSurveyState.value = GetSingleSurveyState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")

                }
            }
            catch (e: Exception) {
                _getSingleSurveyState.value =
                    GetSingleSurveyState.Error(e.message ?: "An error occurred")
            }


        }
    }



    fun like_post(
        postId: Int
    ){
        _likePostState.value = LikePostState.Loading
        viewModelScope.launch {
            try {
                val response = repo.likePost(
                    postId = postId
                )

                if (response.isSuccessful) {
                    response.body()?.let {
                        _likePostState.value = LikePostState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")
                }
            } catch (e: Exception) {
                _likePostState.value = LikePostState.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun get_person_posts(id:Int){
        _getPersonPosts.value = GetPersonPosts.Loading

        viewModelScope.launch {
            try {
                val response = repo.getPersonPosts(id)

                if (response.isSuccessful) {
                    response.body()?.let {
                        _getPersonPosts.value = GetPersonPosts.Success(it)
                    } ?: throw Exception("Response body is null")
                }
                }
            catch (e: Exception) {
                _getPersonPosts.value = GetPersonPosts.Error(e.message ?: "An error occurred")
            }


        }

    }





    fun add_post(
        title:String,
        content:String,
        image: MultipartBody.Part?,
        category:String
    ){

        _addPostState.value = AddPostState.Loading

        viewModelScope.launch {
            try {
                val response = repo.addPost(
                    title=title,
                    content=content,
                    image=image,
                    category=category
                )
                Log.d("ADD_POST", "HTTP Code: ${response.code()}")
                Log.d("ADD_POST", "Successful: ${response.isSuccessful}")
                Log.d("ADD_POST", "Response Body: ${response.body()}")
                Log.d("ADD_POST", "Error Body: ${response.errorBody()?.string()}")

                if (response.isSuccessful && response.body() != null) {

                    Log.d("ADD_POST", "Post API returned success")

                    _addPostState.value =
                        AddPostState.Success(response.body()!!)

                } else {

                    _addPostState.value =
                        AddPostState.Error(
                            response.errorBody()?.string()
                                ?: response.message()
                        )
                }
            }

            catch (e: Exception) {
                Log.d("response",e.toString())
                Log.d("response",e.message.toString())
                Log.d("response",e.stackTraceToString())
                _addPostState.value = AddPostState.Error(e.message ?: "Unknown error")
            }
        }

        }

    fun get_all_posts(
        category: String?
    ){
        _getAllPostsState.value = GetAllPostsState.Loading

        viewModelScope.launch {
            try {
                val response = repo.getAllPosts(
                    category=category
                )

                Log.d("response",response.toString())
                Log.d("response",response.body().toString())

                Log.d("response",response.isSuccessful.toString())

                Log.d("response",response.code().toString())


                if(response.isSuccessful && response.body()!=null) {
                    _getAllPostsState.value= GetAllPostsState.Success(response.body()!!)
                }
                else{
                    _getAllPostsState.value = GetAllPostsState.Error(response.message())
                }
            }

            catch (e: Exception) {

                Log.d("response",e.toString())
                Log.d("response",e.message.toString())
                Log.d("response",e.stackTraceToString())
                _getAllPostsState.value = GetAllPostsState.Error(e.message ?: "Unknown error")
            }
        }

    }


    fun get_my_posts(
        category: String?
    ){
        _getMyPostsState.value = GetMyPostsState.Loading

        viewModelScope.launch{

            _getMyPostsState.value = GetMyPostsState.Loading

            try {
                val response = repo.getMyPosts(
                    category=category
                )

                if(response.isSuccessful && response.body()!=null) {
                    _getMyPostsState.value= GetMyPostsState.Success(response.body()!!)
                }

                else{
                    _getMyPostsState.value = GetMyPostsState.Error(response.message())
                }

                }
            catch (e: Exception) {
                _getMyPostsState.value = GetMyPostsState.Error(e.message ?: "Unknown error")
            }
        }

        }

    fun get_all_surveys(){

        _getAllSurveysState.value = GetAllSurveysState.Loading

        viewModelScope.launch {

            try {
                val response = repo.getAllSurveys()
                Log.d("response",response.toString())
                Log.d("response",response.body().toString())
                Log.d("response",response.isSuccessful.toString())
                Log.d("response",response.code().toString())


                if(response.isSuccessful && response.body()!=null) {
                    _getAllSurveysState.value= GetAllSurveysState.Success(response.body()!!)
                }

                else{
                    _getAllSurveysState.value = GetAllSurveysState.Error(response.message())
                }

            }
            catch (e: Exception) {
                _getAllSurveysState.value = GetAllSurveysState.Error(e.message ?: "Unknown error")
            }
        }

    }

    fun user_survey_response(request: List<UserSurveyResponse>){
        _userSurveyResponseState.value = UserSurveyResponseState.Loading

        viewModelScope.launch {
            try {

                Log.d("response",request.toString())
                val response = repo.userSurveyResponse(request)

                Log.d("response",response.toString())
                Log.d("response",response.body().toString())
                Log.d("response",response.isSuccessful.toString())
                Log.d("response",response.code().toString())

                if(response.isSuccessful && response.body()!=null) {
                    _userSurveyResponseState.value= UserSurveyResponseState.Success(response.body()!!)
                    Log.d("response",response.body().toString())
                }

                else{
                    _userSurveyResponseState.value = UserSurveyResponseState.Error(response.message())
                }

                }
            catch (e: Exception) {

                Log.d("response",e.toString())
                Log.d("response",e.message.toString())
                Log.d("response",e.stackTraceToString())
                _userSurveyResponseState.value = UserSurveyResponseState.Error(e.message ?: "Unknown error")
            }

        }

    }

    fun create_chat_room(
        request: CreateRoomReq
    ){
        _createChatRoomState.value = CreateChatRoomState.Loading
        viewModelScope.launch {

            try {
                val response = repo.createChatRoom(
                    request
                )
                if (response.isSuccessful) {
                    response.body()?.let {
                        _createChatRoomState.value = CreateChatRoomState.Success(it)
                    } ?: throw Exception("Response body is null")
                    } else {
                    throw Exception("Failed to fetch data")
                }
            } catch (e: Exception) {
                _createChatRoomState.value = CreateChatRoomState.Error(e.message ?: "An error occurred")
                Log.d("response",e.toString())
                Log.d("response",e.message.toString())
                Log.d("response",e.stackTraceToString())
            }
        }

    }

    fun get_chat_rooms(){
        _getChatRoomsState.value = GetChatRoomState.Loading

        viewModelScope.launch {

            try {
                val response = repo.getChatRooms()
                Log.d("response",response.toString())
                Log.d("response",response.body().toString())
                Log.d("response",response.isSuccessful.toString())
                Log.d("response",response.code().toString())

                if (response.isSuccessful) {
                    response.body()?.let {
                        _getChatRoomsState.value = GetChatRoomState.Success(it)
                    } ?: throw Exception("Response body is null")
                } else {
                    throw Exception("Failed to fetch data")
                }
            }
                catch (e: Exception) {
                    Log.d("response",e.toString())
                Log.d("response",e.message.toString())
                Log.d("response",e.stackTraceToString())
                _addPostState.value = AddPostState.Error(e.message ?: "An error occurred")

                }
        }

        }







}



