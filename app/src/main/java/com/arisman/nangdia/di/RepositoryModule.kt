package com.arisman.nangdia.di

import com.arisman.nangdia.data.repository.DetailRepositoryImpl
import com.arisman.nangdia.data.repository.HomeFeedRepositoryImpl
import com.arisman.nangdia.data.repository.ListsRepositoryImpl
import com.arisman.nangdia.data.repository.PersonRepositoryImpl
import com.arisman.nangdia.data.repository.SearchRepositoryImpl
import com.arisman.nangdia.data.repository.SeasonRepositoryImpl
import com.arisman.nangdia.data.repository.WatchlistRepositoryImpl
import com.arisman.nangdia.data.repository.SettingsRepositoryImpl
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.domain.repository.HomeFeedRepository
import com.arisman.nangdia.domain.repository.ListsRepository
import com.arisman.nangdia.domain.repository.PersonRepository
import com.arisman.nangdia.domain.repository.SearchRepository
import com.arisman.nangdia.domain.repository.SeasonRepository
import com.arisman.nangdia.domain.repository.WatchlistRepository
import com.arisman.nangdia.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSearchRepository(
        searchRepositoryImpl: SearchRepositoryImpl
    ): SearchRepository

    @Binds
    @Singleton
    abstract fun bindListsRepository(
        listsRepositoryImpl: ListsRepositoryImpl
    ): ListsRepository

    @Binds
    @Singleton
    abstract fun bindHomeFeedRepository(
        homeFeedRepositoryImpl: HomeFeedRepositoryImpl
    ): HomeFeedRepository

    @Binds
    @Singleton
    abstract fun bindDetailRepository(
        detailRepositoryImpl: DetailRepositoryImpl
    ): DetailRepository

    @Binds
    @Singleton
    abstract fun bindPersonRepository(
        personRepositoryImpl: PersonRepositoryImpl
    ): PersonRepository

    @Binds
    @Singleton
    abstract fun bindSeasonRepository(
        seasonRepositoryImpl: SeasonRepositoryImpl
    ): SeasonRepository

    @Binds
    @Singleton
    abstract fun bindWatchlistRepository(
        watchlistRepositoryImpl: WatchlistRepositoryImpl
    ): WatchlistRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository
}
