package com.gavril.finalproject.di.modul

import com.gavril.finalproject.repo.DataDestinationRepo
import com.gavril.finalproject.repo.DataDestinationRepoImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class RepoModule {
    @Singleton
    @Binds
    abstract fun bindDataDestinationRepo(implDataDestinationRepo: DataDestinationRepoImpl): DataDestinationRepo
}