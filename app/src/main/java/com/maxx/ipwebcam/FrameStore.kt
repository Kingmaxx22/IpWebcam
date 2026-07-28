package com.maxx.ipwebcam

object FrameStore {

    /*
     * The newest JPEG frame from the camera.
     *
     * CameraController writes here.
     * MjpegStreamer reads from here.
     */
    @Volatile
    var latestJpeg: ByteArray? = null


    /*
     * Current frames per second.
     */
    @Volatile
    var fps: Int = 0


    /*
     * Timestamp of the most recent frame.
     * Used for monitoring and debugging.
     */
    @Volatile
    var lastFrameTime: Long = 0


    /*
     * Called by CameraController whenever a new JPEG is ready.
     */
    fun updateFrame(jpeg: ByteArray) {
        latestJpeg = jpeg
        lastFrameTime = System.currentTimeMillis()
    }


    /*
     * Called when streaming stops.
     */
    fun clear() {
        latestJpeg = null
        fps = 0
        lastFrameTime = 0
    }
}