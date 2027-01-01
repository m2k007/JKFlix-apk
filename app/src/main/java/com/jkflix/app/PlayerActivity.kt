package com.jkflix.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/** Plays one video. Audio track and speed are in the player's settings button. */
class PlayerActivity : ComponentActivity() {
    private var player: ExoPlayer? = null
    private lateinit var view: PlayerView
    private lateinit var uri: Uri
    private val positions by lazy { getSharedPreferences("positions", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        uri = intent.data ?: return finish()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        view = PlayerView(this).apply { setShowSubtitleButton(true) }
        setContentView(view)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, view).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onStart() {
        super.onStart()
        if (isFinishing) return
        player = ExoPlayer.Builder(this).build().also {
            view.player = it
            it.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(
                        this@PlayerActivity,
                        "${getString(R.string.play_error)} (${error.errorCodeName})",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            })
            it.setMediaItem(MediaItem.fromUri(uri), positions.getLong(uri.toString(), 0L))
            it.prepare()
            it.play()
        }
    }

    override fun onStop() {
        player?.let {
            val finished = it.playbackState == Player.STATE_ENDED
            // A failed load reports position 0; keep the earlier position then.
            if (it.playerError == null) {
                positions.edit().putLong(uri.toString(), if (finished) 0L else it.currentPosition).apply()
            }
            it.release()
        }
        player = null
        super.onStop()
    }

    companion object {
        fun start(context: Context, uri: Uri) {
            context.startActivity(Intent(context, PlayerActivity::class.java).setData(uri))
        }
    }
}
