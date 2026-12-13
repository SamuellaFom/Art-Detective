package fr.esgi.artdetective

import android.app.Application

class ArtDetectiveApplication : Application() {
    val container by lazy { AppContainer(this) }
}