package com.gavril.finalproject.ui.home

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.crocodic.core.base.adapter.CorePagingSource
import com.crocodic.core.data.CoreSession
import com.gavril.finalproject.base.BaseViewModel
import com.gavril.finalproject.model.DataDestination
import com.gavril.finalproject.repo.DataDestinationRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val repoDataDestination: DataDestinationRepo, private val coreSession: CoreSession): BaseViewModel() {
    val queries = MutableStateFlow<Triple<String?, String?, String?>>(Triple(null, null, null))
    private val incPage = 10
    fun getPagingDestinations(): Flow<PagingData<DataDestination>> {
        return queries.flatMapLatest {
            Pager(
                config = CorePagingSource.config(incPage),
                pagingSourceFactory = {
                    CorePagingSource(0) { _, limit: Int ->
                        repoDataDestination.pagingDestination(limit, countPage()).first()
                    }
                }
            ).flow.cachedIn(viewModelScope)
        }
    }
    private fun countPage(): Int{
        val page = coreSession.getInt("page")
        coreSession.setValue("page" ,page + incPage)
        return page
    }
    private val _destination = MutableSharedFlow<List<DataDestination>>()
    val destination = _destination.asSharedFlow()
    fun getDestination(keyword: String = "") = viewModelScope.launch {
        repoDataDestination.getDestination(keyword).collect {
            _destination.emit(it)
        }
    }
}