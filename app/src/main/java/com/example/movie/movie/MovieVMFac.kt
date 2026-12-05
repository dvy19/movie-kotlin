package com.example.movie.movie

import com.example.movie.community.CommRepo
import com.example.movie.community.CommViewModel



import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider


class MovieVMFac(
    private val repository: MovieRepo
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MovieVM::class.java)) {
            return MovieVM(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}