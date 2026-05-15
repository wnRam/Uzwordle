package uz.angrykitten.uzwordle.di

import android.content.Context
import uz.angrykitten.uzwordle.data.local.PreferencesDataSource
import uz.angrykitten.uzwordle.data.repository.WordRepository
import uz.angrykitten.uzwordle.domain.WordEvaluator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWordRepository(
        @ApplicationContext context: Context
    ): WordRepository = WordRepository(context)

    @Provides
    @Singleton
    fun providePreferencesDataSource(
        @ApplicationContext context: Context
    ): PreferencesDataSource = PreferencesDataSource(context)

    @Provides
    @Singleton
    fun provideWordEvaluator(): WordEvaluator = WordEvaluator()
}
