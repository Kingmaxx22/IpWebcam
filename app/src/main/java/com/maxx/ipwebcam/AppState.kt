package com.maxx.ipwebcam

object AppState {

    @Volatile
    var running: Boolean = false

    @Volatile
    var clients: Int = 0

    @Volatile
    var serverPort: Int = 4443

}