package com.maxx.ipwebcam

object Settings {

    // HTTP streaming port
    const val SERVER_PORT = 4443


    // Camera resolution
    const val CAMERA_WIDTH = 1280
    const val CAMERA_HEIGHT = 720


    // Target frame rate
    const val TARGET_FPS = 30


    // JPEG compression quality
    // 70 is a good balance between quality and bandwidth.
    const val JPEG_QUALITY = 70


    // Camera selection
    // 0 = rear camera
    // 1 = front camera
    const val CAMERA_FACING = 0


    // MJPEG stream boundary marker
    const val MJPEG_BOUNDARY = "frame"


    // Maximum number of simultaneous viewers.
    // Increase later if needed.
    const val MAX_CLIENTS = 5
}