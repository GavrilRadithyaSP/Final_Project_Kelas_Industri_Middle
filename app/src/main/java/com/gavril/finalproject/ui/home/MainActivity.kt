package com.gavril.finalproject.ui.home

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.crocodic.core.base.activity.CoreActivity
import com.crocodic.core.base.adapter.PaginationAdapter
import com.crocodic.core.base.adapter.PaginationLoadState
import com.crocodic.core.base.adapter.ReactiveListAdapter
import com.crocodic.core.data.CoreSession
import com.crocodic.core.extension.openActivity
import com.crocodic.core.extension.toJson
import com.gavril.finalproject.DetailDestinationActivity
import com.gavril.finalproject.R
import com.gavril.finalproject.SettingActivity
import com.gavril.finalproject.databinding.ActivityMainBinding
import com.gavril.finalproject.databinding.ItemTourBinding
import com.gavril.finalproject.model.DataDestination
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : CoreActivity<ActivityMainBinding, MainViewModel>(R.layout.activity_main) {
    @Inject
    lateinit var gson: Gson
    var inputKeyword = ""
    private val adapterCore by lazy {
        ReactiveListAdapter<ItemTourBinding, DataDestination>(R.layout.item_tour).initItem { position, data ->
            openActivity <DetailDestinationActivity> {
                val dataProduct = data.toJson(gson)
                putExtra(DetailDestinationActivity.DATA, dataProduct)
            }
        }
    }
    @Inject
    lateinit var session: CoreSession
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.activity = this
        binding.rvShowData.adapter = adapterCore
        binding.ftbSetting.setOnClickListener(this)
        binding.etSearch.editText?.doOnTextChanged { text, start, before, count ->
            val query = text.toString().trim()
            viewModel.setSearchQuery(query)
        }
        observe()
        viewModel.loadDestination()
    }
    private fun observe(){
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED){
                launch {
                    viewModel.destinationList.collect { data ->
                        adapterCore.submitList(data)
                    }
                }
                launch {
                    viewModel.loading.collect { isLoading ->
                        binding.progressBar.visibility =
                            if (isLoading) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }
    override fun onClick(v: View?){
        when(v){
            binding.ftbSetting -> openActivity<SettingActivity>()
        }
    }
}