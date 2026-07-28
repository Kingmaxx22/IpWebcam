package com.maxx.ipwebcam

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Size
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import android.graphics.YuvImage
import android.graphics.Rect


class CameraController(
    private val context: Context
) {

    private val running = AtomicBoolean(false)

    private lateinit var cameraDevice: CameraDevice
    private lateinit var imageReader: ImageReader

    private lateinit var cameraThread: HandlerThread
    private lateinit var cameraHandler: Handler


    fun start() {

        if (running.get()) return

        running.set(true)

        cameraThread = HandlerThread("CameraThread")
        cameraThread.start()

        cameraHandler = Handler(cameraThread.looper)

        openCamera()
    }


    fun stop() {

        running.set(false)

        if (::imageReader.isInitialized) {
            imageReader.close()
        }

        if (::cameraDevice.isInitialized) {
            cameraDevice.close()
        }

        if (::cameraThread.isInitialized) {
            cameraThread.quitSafely()
        }

        FrameStore.clear()
    }


    private fun openCamera() {

        val manager =
            context.getSystemService(Context.CAMERA_SERVICE)
                    as CameraManager


        val cameraId =
            manager.cameraIdList.first()


        imageReader = ImageReader.newInstance(
            Settings.CAMERA_WIDTH,
            Settings.CAMERA_HEIGHT,
            ImageFormat.YUV_420_888,
            3
        )


        imageReader.setOnImageAvailableListener(
            { reader ->

                val image =
                    reader.acquireLatestImage()

                if (image != null) {
                    processImage(image)
                    image.close()
                }

            },
            cameraHandler
        )


        if (
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            )
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }


        manager.openCamera(
            cameraId,
            object : CameraDevice.StateCallback() {

                override fun onOpened(camera: CameraDevice) {

                    cameraDevice = camera
                    startCapture()
                }


                override fun onDisconnected(
                    camera: CameraDevice
                ) {
                    camera.close()
                }


                override fun onError(
                    camera: CameraDevice,
                    error: Int
                ) {
                    camera.close()
                }

            },
            cameraHandler
        )
    }


    private fun startCapture() {

        val surface =
            imageReader.surface


        val request =
            cameraDevice.createCaptureRequest(
                CameraDevice.TEMPLATE_RECORD
            )

        request.addTarget(surface)


        cameraDevice.createCaptureSession(
            listOf(surface),

            object : CameraCaptureSession.StateCallback() {

                override fun onConfigured(
                    session: CameraCaptureSession
                ) {

                    session.setRepeatingRequest(
                        request.build(),
                        null,
                        cameraHandler
                    )
                }


                override fun onConfigureFailed(
                    session: CameraCaptureSession
                ) {
                }

            },

            cameraHandler
        )
    }


    private fun processImage(image: Image) {

        val jpeg =
            yuvToJpeg(image)


        if (jpeg != null) {
            FrameStore.updateFrame(jpeg)
        }
    }


    private fun yuvToJpeg(
        image: Image
    ): ByteArray? {

        try {

            val yBuffer =
                image.planes[0].buffer

            val uBuffer =
                image.planes[1].buffer

            val vBuffer =
                image.planes[2].buffer


            val ySize =
                yBuffer.remaining()

            val uSize =
                uBuffer.remaining()

            val vSize =
                vBuffer.remaining()


            val nv21 =
                ByteArray(
                    ySize + uSize + vSize
                )


            yBuffer.get(
                nv21,
                0,
                ySize
            )

            vBuffer.get(
                nv21,
                ySize,
                vSize
            )

            uBuffer.get(
                nv21,
                ySize + vSize,
                uSize
            )


            val yuv =
                YuvImage(
                    nv21,
                    ImageFormat.NV21,
                    image.width,
                    image.height,
                    null
                )


            val output =
                ByteArrayOutputStream()


            yuv.compressToJpeg(
                Rect(
                    0,
                    0,
                    image.width,
                    image.height
                ),
                Settings.JPEG_QUALITY,
                output
            )


            return output.toByteArray()


        } catch (e: Exception) {

            e.printStackTrace()

        }

        return null
    }
}