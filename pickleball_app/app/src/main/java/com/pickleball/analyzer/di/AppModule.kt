package com.pickleball.analyzer.di

import android.content.Context
import androidx.room.Room
import com.pickleball.analyzer.analysis.AnalysisConfig
import com.pickleball.analyzer.analysis.ShotDetectionConfig
import com.pickleball.analyzer.data.local.AppDatabase
import com.pickleball.analyzer.data.local.SessionDao
import com.pickleball.analyzer.tracking.BallTrackingConfig
import com.pickleball.analyzer.tracking.SpeedEstimationConfig
import com.pickleball.analyzer.vision.BallDetector
import com.pickleball.analyzer.vision.MockBallDetector
import com.pickleball.analyzer.vision.MockPlayerDetector
import com.pickleball.analyzer.vision.PlayerDetector
import com.pickleball.analyzer.vision.YoloBallDetector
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "pickleball_analyzer.db",
        ).build()

    @Provides
    fun provideSessionDao(db: AppDatabase): SessionDao = db.sessionDao()

    @Provides
    @Singleton
    fun provideAnalysisConfig(): AnalysisConfig = AnalysisConfig()

    @Provides
    @Singleton
    fun provideBallTrackingConfig(): BallTrackingConfig = BallTrackingConfig()

    @Provides
    @Singleton
    fun provideShotDetectionConfig(): ShotDetectionConfig = ShotDetectionConfig()

    @Provides
    @Singleton
    fun provideSpeedEstimationConfig(): SpeedEstimationConfig = SpeedEstimationConfig()

    @Provides
    @Singleton
    fun provideBallDetector(yoloDetector: YoloBallDetector): BallDetector =
        if (yoloDetector.isRealModel) yoloDetector else MockBallDetector()

    @Provides
    @Singleton
    fun providePlayerDetector(): PlayerDetector = MockPlayerDetector()
}
