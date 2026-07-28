package com.maxx.ipwebcam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.view.SurfaceView
class MainActivity : ComponentActivity() {
    private lateinit var previewView: SurfaceView
    private lateinit var statusText: TextView
    private lateinit var ipText: TextView
    private lateinit var fpsText: TextView
    private lateinit var clientsText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private lateinit var cameraController: CameraController
    private lateinit var httpServer: HttpServer

    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startStreaming()
            } else {
                statusText.text = "Camera permission denied"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraController = CameraController(this)
        httpServer = HttpServer()

        buildUi()
        updateStatus()

        startButton.setOnClickListener {
            checkPermissionAndStart()
        }

        stopButton.setOnClickListener {
            stopStreaming()
        }
    }

    private fun buildUi() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        statusText = TextView(this)
        ipText = TextView(this)
        fpsText = TextView(this)
        clientsText = TextView(this)

        startButton = Button(this).apply {
            text = "Start"
        }

        stopButton = Button(this).apply {
            text = "Stop"
        }

        layout.addView(statusText)
        layout.addView(ipText)
        layout.addView(fpsText)
        layout.addView(clientsText)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    private fun checkPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startStreaming()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startStreaming() {
        if (AppState.running) return

        cameraController.start()

        httpServer.start(4443)

        AppState.running = true

        updateStatus()
    }

    private fun stopStreaming() {
        if (!AppState.running) return

        httpServer.stop()

        cameraController.stop()

        AppState.running = false

        updateStatus()
    }

    private fun updateStatus() {
        statusText.text =
            if (AppState.running)
                "Status: Running"
            else
                "Status: Stopped"

        ipText.text = "Address: http://${NetworkUtils.getLocalIp(this)}:4443"
        fpsText.text = "FPS: ${FrameStore.fps}"
        clientsText.text = "Clients: ${AppState.clients}"
    }

    override fun onDestroy() {
        super.onDestroy()
        stopStreaming()
    }
}