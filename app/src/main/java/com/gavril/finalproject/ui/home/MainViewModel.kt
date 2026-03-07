package com.gavril.finalproject.ui.home

import android.util.Log
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.crocodic.core.base.adapter.CorePagingSource
import com.crocodic.core.data.CoreSession
import com.gavril.finalproject.api.response.ProfileData
import com.gavril.finalproject.base.BaseViewModel
import com.gavril.finalproject.model.DataDestination
import com.gavril.finalproject.repo.DataDestinationRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val repoDataDestination: DataDestinationRepo, private val coreSession: CoreSession): BaseViewModel() {
    val _destinationList = MutableStateFlow<List<DataDestination>>(emptyList())
    val destinationList = _destinationList.asStateFlow()

    val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()


    private val searchQuery = MutableStateFlow("")

    init {
        observeSearch()
    }

    fun loadDestination() {
        viewModelScope.launch {
            _loading.value = true
            val token = coreSession.getString(CoreSession.PREF_UID) ?: ""
            _destinationList.value = repoDataDestination.getAllDestination(token)
            _loading.value = false
        }
    }
    fun getDestination(query: String = "") = viewModelScope.launch {
        val token = coreSession.getString(CoreSession.PREF_UID) ?: ""
        if (query.isEmpty()) {
            loadDestination()
            return@launch
        }
        _destinationList.value = repoDataDestination.getDestination(token, query)
    }
    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    private fun observeSearch() {
        viewModelScope.launch {

            searchQuery
                .debounce(500) // delay 0.5 detik
                .collect { query ->

                    val token = coreSession.getString(CoreSession.PREF_UID) ?: ""

                    _loading.value = true

                    val data = if (query.isEmpty()) {
                        repoDataDestination.getAllDestination(token)
                    } else {
                        repoDataDestination.getDestination(token, query)
                    }

                    _destinationList.value = data

                    _loading.value = false
                }
        }
    }
}

/*val queries = MutableStateFlow<Triple<String?, String?, String?>>(Triple(null, null, null))
    private val incPage = 3
    fun getPagingDestinations(): Flow<PagingData<DataDestination>> {
        return queries.flatMapLatest {
            Pager(
                config = CorePagingSource.config(incPage),
                pagingSourceFactory = {
                    CorePagingSource(0) { _, limit: Int ->
                        val token = coreSession.getString(CoreSession.PREF_UID) ?: ""
                        val pageNow = countPage()
                        Log.d("PAGE_CHECK", "Request page = $pageNow")
                        repoDataDestination.pagingDestination(token, countPage(), limit).first()
                    }
                }
            ).flow.cachedIn(viewModelScope)
        }
    }
    private fun countPage(): Int{
        val page = coreSession.getInt("page")
        coreSession.setValue("page" ,page + incPage)
        return page
    }*/